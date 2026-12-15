package ru.mirea.tenderplatform.service;

import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.exception.EntityNotFoundException;
import ru.mirea.tenderplatform.model.ApplicationStatus;
import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.repository.TenderApplicationRepository;
import ru.mirea.tenderplatform.repository.TenderRepository;
import ru.mirea.tenderplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class TenderApplicationService {

    private final TenderApplicationRepository applicationRepository;
    private final TenderRepository tenderRepository;
    private final UserRepository userRepository;

    // Получаем репозитории через конструктор.
    public TenderApplicationService(
            TenderApplicationRepository applicationRepository,
            TenderRepository tenderRepository,
            UserRepository userRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.tenderRepository = tenderRepository;
        this.userRepository = userRepository;
    }

    // Создаёт новую заявку участника на тендер.
    public TenderApplication submit(
            TenderApplication application
    ) throws SQLException {

        validateApplication(application);

        if (application.getStatus() != null
                && application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BusinessException(
                    "Новая заявка должна иметь статус SUBMITTED"
            );
        }

        // Проверяем, что пользователь существует и является участником.
        User participant = findUser(application.getParticipantId());

        if (participant.getRole() != UserRole.PARTICIPANT) {
            throw new BusinessException(
                    "Подавать заявки могут только участники"
            );
        }

        // Проверяем существование тендера и возможность подачи заявки.
        Tender tender = findTender(application.getTenderId());

        if (tender.getStatus() != TenderStatus.PUBLISHED
                && tender.getStatus() != TenderStatus.IN_PROGRESS) {
            throw new BusinessException(
                    "На этот тендер сейчас нельзя подать заявку"
            );
        }

        // Проверяем, что срок подачи заявок ещё не истёк.
        if (!tender.getDeadline().isAfter(LocalDateTime.now())) {
            throw new BusinessException(
                    "Срок подачи заявок на этот тендер истёк"
            );
        }

        // Заказчик не может подать заявку на собственный тендер.
        if (tender.getCustomerId().equals(application.getParticipantId())) {
            throw new BusinessException(
                    "Нельзя подать заявку на собственный тендер"
            );
        }

        // Проверяем, что участник ещё не подавал заявку на этот тендер.
        boolean alreadySubmitted = applicationRepository
                .findByTenderId(application.getTenderId())
                .stream()
                .anyMatch(existing ->
                        existing.getParticipantId()
                                .equals(application.getParticipantId())
                );

        if (alreadySubmitted) {
            throw new BusinessException(
                    "Вы уже подавали заявку на этот тендер"
            );
        }

        // Устанавливаем начальный статус и нормализуем сообщение.
        application.setStatus(ApplicationStatus.SUBMITTED);

        application.setMessage(
                application.getMessage() == null
                        ? ""
                        : application.getMessage().trim()
        );

        return applicationRepository.create(application);
    }

    // Возвращает заявку по идентификатору.
    public TenderApplication findById(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new BusinessException(
                    "Идентификатор заявки должен быть положительным"
            );
        }

        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Заявка с ID " + id + " не найдена"
                ));
    }

    // Возвращает все заявки.
    public List<TenderApplication> findAll() throws SQLException {
        return applicationRepository.findAll();
    }

    // Возвращает все заявки на конкретный тендер.
    public List<TenderApplication> findByTenderId(
            Long tenderId
    ) throws SQLException {

        findTender(tenderId);

        return applicationRepository.findByTenderId(tenderId);
    }

    // Возвращает все заявки конкретного участника.
    public List<TenderApplication> findByParticipantId(
            Long participantId
    ) throws SQLException {

        User participant = findUser(participantId);

        if (participant.getRole() != UserRole.PARTICIPANT) {
            throw new BusinessException(
                    "Указанный пользователь не является участником"
            );
        }

        return applicationRepository.findByParticipantId(participantId);
    }

    // Возвращает заявки с указанным статусом.
    public List<TenderApplication> findByStatus(
            ApplicationStatus status
    ) throws SQLException {

        if (status == null) {
            throw new BusinessException(
                    "Статус заявки не должен быть пустым"
            );
        }

        return applicationRepository.findByStatus(status);
    }

    // Сортирует заявки по стоимости предложения.
    public List<TenderApplication> findAllSortedByPrice(
            boolean ascending
    ) throws SQLException {

        Comparator<TenderApplication> comparator =
                Comparator.comparing(
                        TenderApplication::getProposalPrice
                );

        if (!ascending) {
            comparator = comparator.reversed();
        }

        return applicationRepository.findAll()
                .stream()
                .sorted(comparator)
                .toList();
    }

    // Изменяет статус заявки с учётом роли пользователя.
    public TenderApplication changeStatus(
            Long applicationId,
            Long actorId,
            ApplicationStatus newStatus
    ) throws SQLException {

        if (newStatus == null) {
            throw new BusinessException(
                    "Новый статус заявки не должен быть пустым"
            );
        }

        TenderApplication application = findById(applicationId);
        User actor = findUser(actorId);
        Tender tender = findTender(application.getTenderId());

        // Изменять статус можно только у необработанной заявки.
        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BusinessException(
                    "Статус этой заявки уже нельзя изменить"
            );
        }

        if (actor.getRole() == UserRole.CUSTOMER) {

            // Заказчик может принять или отклонить заявку
            // только на собственный тендер.
            if (!tender.getCustomerId().equals(actor.getId())) {
                throw new BusinessException(
                        "Вы не можете изменять заявки на чужой тендер"
                );
            }

            if (newStatus != ApplicationStatus.ACCEPTED
                    && newStatus != ApplicationStatus.REJECTED) {
                throw new BusinessException(
                        "Заказчик может принять или отклонить заявку"
                );
            }

        } else if (actor.getRole() == UserRole.PARTICIPANT) {

            // Участник может отозвать только собственную заявку.
            if (!application.getParticipantId().equals(actor.getId())) {
                throw new BusinessException(
                        "Вы не можете изменять чужую заявку"
                );
            }

            if (newStatus != ApplicationStatus.WITHDRAWN) {
                throw new BusinessException(
                        "Участник может только отозвать свою заявку"
                );
            }

        } else {
            throw new BusinessException(
                    "У пользователя нет прав на изменение заявки"
            );
        }

        application.setStatus(newStatus);

        boolean updated = applicationRepository.update(application);

        if (!updated) {
            throw new EntityNotFoundException(
                    "Не удалось обновить заявку с ID " + applicationId
            );
        }

        return application;
    }

    // Удаляет заявку.
    public void delete(
            Long applicationId,
            Long actorId
    ) throws SQLException {

        TenderApplication application = findById(applicationId);
        User actor = findUser(actorId);

        // Участник может удалить только собственную заявку.
        if (actor.getRole() != UserRole.PARTICIPANT
                || !application.getParticipantId().equals(actor.getId())) {
            throw new BusinessException(
                    "Удалять заявку может только подавший её участник"
            );
        }

        // Удалять можно только необработанную заявку.
        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BusinessException(
                    "Можно удалить только необработанную заявку"
            );
        }

        boolean deleted = applicationRepository.delete(applicationId);

        if (!deleted) {
            throw new EntityNotFoundException(
                    "Не удалось удалить заявку с ID " + applicationId
            );
        }
    }

    // Проверяет обязательные поля заявки.
    private void validateApplication(TenderApplication application) {

        if (application == null) {
            throw new BusinessException(
                    "Данные заявки не должны быть пустыми"
            );
        }

        if (application.getTenderId() == null
                || application.getTenderId() <= 0) {
            throw new BusinessException(
                    "Необходимо указать корректный ID тендера"
            );
        }

        if (application.getParticipantId() == null
                || application.getParticipantId() <= 0) {
            throw new BusinessException(
                    "Необходимо указать корректный ID участника"
            );
        }

        BigDecimal price = application.getProposalPrice();

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                    "Цена предложения должна быть больше нуля"
            );
        }
    }

    // Ищет пользователя и сообщает об ошибке, если он не найден.
    private User findUser(Long userId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new BusinessException(
                    "Идентификатор пользователя должен быть положительным"
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Пользователь с ID " + userId + " не найден"
                ));
    }

    // Ищет тендер и сообщает об ошибке, если он не найден.
    private Tender findTender(Long tenderId) throws SQLException {

        if (tenderId == null || tenderId <= 0) {
            throw new BusinessException(
                    "Идентификатор тендера должен быть положительным"
            );
        }

        return tenderRepository.findById(tenderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Тендер с ID " + tenderId + " не найден"
                ));
    }
}
