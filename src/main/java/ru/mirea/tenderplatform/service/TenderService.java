package ru.mirea.tenderplatform.service;

import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.exception.EntityNotFoundException;
import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.repository.TenderRepository;
import ru.mirea.tenderplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Класс отвечает за бизнес-логику работы с тендерами.
// Здесь проверяются права пользователей и правила изменения тендеров.
public class TenderService {

    // Репозитории для работы с тендерами и пользователями.
    private final TenderRepository tenderRepository;
    private final UserRepository userRepository;

    // Конструктор принимает необходимые зависимости.
    public TenderService(
            TenderRepository tenderRepository,
            UserRepository userRepository
    ) {
        this.tenderRepository = tenderRepository;
        this.userRepository = userRepository;
    }

    // Создание нового тендера.
    public Tender create(Tender tender) throws SQLException {

        // Проверяем заполнение полей и корректность цены.
        validateTender(tender);

        // Новый тендер должен начинаться со статуса DRAFT.
        if (tender.getStatus() != TenderStatus.DRAFT) {
            throw new BusinessException(
                    "Новый тендер должен иметь статус DRAFT"
            );
        }

        // Проверяем, что заказчик существует и имеет нужную роль.
        validateCustomer(tender.getCustomerId());

        // Срок подачи заявок должен быть в будущем.
        if (!tender.getDeadline().isAfter(LocalDateTime.now())) {
            throw new BusinessException(
                    "Срок окончания тендера должен быть в будущем"
            );
        }

        // Убираем лишние пробелы из текстовых полей.
        normalizeTender(tender);

        // Сохраняем тендер в базе данных.
        return tenderRepository.create(tender);
    }

    // Поиск тендера по ID.
    public Tender findById(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new BusinessException(
                    "ID тендера должен быть положительным числом"
            );
        }

        return tenderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Тендер с ID " + id + " не найден"
                ));
    }

    // Получение всех тендеров.
    public List<Tender> findAll() throws SQLException {
        return tenderRepository.findAll();
    }

    // Поиск тендеров по названию или описанию.
    public List<Tender> searchByText(String searchText)
            throws SQLException {

        if (searchText == null || searchText.isBlank()) {
            throw new BusinessException(
                    "Строка поиска не должна быть пустой"
            );
        }

        return tenderRepository.searchByText(searchText.trim());
    }

    // Фильтрация тендеров по статусу.
    public List<Tender> findByStatus(TenderStatus status)
            throws SQLException {

        if (status == null) {
            throw new BusinessException(
                    "Необходимо указать статус тендера"
            );
        }

        return tenderRepository.findByStatus(status);
    }

    // Фильтрация тендеров по категории.
    public List<Tender> findByCategory(String category)
            throws SQLException {

        if (category == null || category.isBlank()) {
            throw new BusinessException(
                    "Категория не должна быть пустой"
            );
        }

        return tenderRepository.findByCategory(category.trim());
    }

    // Фильтрация тендеров по диапазону начальной цены.
    public List<Tender> findByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) throws SQLException {

        if (minPrice == null || maxPrice == null) {
            throw new BusinessException(
                    "Необходимо указать обе границы цены"
            );
        }

        if (minPrice.compareTo(BigDecimal.ZERO) <= 0
                || maxPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                    "Границы цены должны быть положительными"
            );
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessException(
                    "Минимальная цена не может быть больше максимальной"
            );
        }

        // Получаем все тендеры и оставляем только подходящие по цене.
        return tenderRepository.findAll()
                .stream()
                .filter(tender ->
                        tender.getInitialPrice().compareTo(minPrice) >= 0
                        &&
                        tender.getInitialPrice().compareTo(maxPrice) <= 0
                )
                .collect(Collectors.toList());
    }

    // Сортировка тендеров по начальной цене.
    public List<Tender> findAllSortedByPrice(boolean ascending)
            throws SQLException {

        return tenderRepository.findAllSorted("price", ascending);
    }

    // Сортировка тендеров по сроку окончания.
    public List<Tender> findAllSortedByDeadline(boolean ascending)
            throws SQLException {

        return tenderRepository.findAllSorted("deadline", ascending);
    }

    // Изменение данных существующего тендера.
    public boolean update(Tender tender) throws SQLException {

        validateTender(tender);

        if (tender.getId() == null || tender.getId() <= 0) {
            throw new BusinessException(
                    "Для изменения тендера необходимо указать ID"
            );
        }

        // Получаем существующий тендер.
        Tender existingTender = findById(tender.getId());

        // Завершённые и отменённые тендеры нельзя изменять.
        if (isFinalStatus(existingTender.getStatus())) {
            throw new BusinessException(
                    "Нельзя изменять завершённый или отменённый тендер"
            );
        }

        // Заказчика существующего тендера менять нельзя.
        if (!existingTender.getCustomerId().equals(tender.getCustomerId())) {
            throw new BusinessException(
                    "Нельзя изменить заказчика существующего тендера"
            );
        }

        // Проверяем допустимость изменения статуса.
        validateStatusTransition(
                existingTender.getStatus(),
                tender.getStatus()
        );

        // При публикации срок окончания должен быть в будущем.
        if (tender.getStatus() == TenderStatus.PUBLISHED
                && !tender.getDeadline().isAfter(LocalDateTime.now())) {

            throw new BusinessException(
                    "Нельзя опубликовать тендер с истёкшим сроком"
            );
        }

        // Сохраняем первоначальную дату создания.
        tender.setCreatedAt(existingTender.getCreatedAt());

        normalizeTender(tender);

        return tenderRepository.update(tender);
    }

    // Изменение только статуса тендера.
    public boolean changeStatus(Long id, TenderStatus newStatus)
            throws SQLException {

        if (newStatus == null) {
            throw new BusinessException(
                    "Необходимо указать новый статус"
            );
        }

        // Получаем тендер, который необходимо изменить.
        Tender tender = findById(id);

        // Проверяем допустимость перехода между статусами.
        validateStatusTransition(tender.getStatus(), newStatus);

        // Перед публикацией проверяем срок окончания.
        if (newStatus == TenderStatus.PUBLISHED
                && !tender.getDeadline().isAfter(LocalDateTime.now())) {

            throw new BusinessException(
                    "Нельзя опубликовать тендер с истёкшим сроком"
            );
        }

        tender.setStatus(newStatus);

        return tenderRepository.update(tender);
    }

    // Удаление тендера по ID.
    public boolean delete(Long id) throws SQLException {

        Tender tender = findById(id);

        // Завершённые и отменённые тендеры нельзя удалять.
        if (isFinalStatus(tender.getStatus())) {
            throw new BusinessException(
                    "Нельзя удалить завершённый или отменённый тендер"
            );
        }

        return tenderRepository.delete(id);
    }

    // Проверка обязательных полей тендера.
    private void validateTender(Tender tender) {

        if (tender == null) {
            throw new BusinessException(
                    "Данные тендера не должны быть пустыми"
            );
        }

        if (tender.getTitle() == null
                || tender.getTitle().isBlank()) {

            throw new BusinessException(
                    "Название тендера обязательно для заполнения"
            );
        }

        if (tender.getDescription() == null
                || tender.getDescription().isBlank()) {

            throw new BusinessException(
                    "Описание тендера обязательно для заполнения"
            );
        }

        if (tender.getInitialPrice() == null
                || tender.getInitialPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Начальная цена должна быть больше нуля"
            );
        }

        if (tender.getCategory() == null
                || tender.getCategory().isBlank()) {

            throw new BusinessException(
                    "Категория тендера обязательна для заполнения"
            );
        }

        if (tender.getTitle().strip().length() > 200)
            throw new BusinessException("Название должно содержать до 200 символов");
        if (tender.getCategory().strip().length() > 100)
            throw new BusinessException("Категория должна содержать до 100 символов");
        if (tender.getInitialPrice().stripTrailingZeros().scale() > 2
                || tender.getInitialPrice().compareTo(BigDecimal.TEN.pow(13)) >= 0)
            throw new BusinessException("Цена допускает до 13 цифр до запятой и до 2 после");

        if (tender.getDeadline() == null) {
            throw new BusinessException(
                    "Необходимо указать срок окончания тендера"
            );
        }

        if (tender.getStatus() == null) {
            throw new BusinessException(
                    "Необходимо указать статус тендера"
            );
        }

        if (tender.getCustomerId() == null
                || tender.getCustomerId() <= 0) {

            throw new BusinessException(
                    "Необходимо указать корректный ID заказчика"
            );
        }
    }

    // Проверка существования заказчика и его роли.
    private void validateCustomer(Long customerId)
            throws SQLException {

        Optional<User> customer =
                userRepository.findById(customerId);

        if (customer.isEmpty()) {
            throw new EntityNotFoundException(
                    "Заказчик с ID " + customerId + " не найден"
            );
        }

        if (customer.get().getRole() != UserRole.CUSTOMER) {
            throw new BusinessException(
                    "Создавать тендеры могут только заказчики"
            );
        }
    }

    // Проверка допустимости перехода между статусами.
    private void validateStatusTransition(
            TenderStatus currentStatus,
            TenderStatus newStatus
    ) {

        if (currentStatus == null || newStatus == null) {
            throw new BusinessException(
                    "Статус тендера не может быть пустым"
            );
        }

        if (currentStatus == newStatus) {
            return;
        }

        if (!canTransition(currentStatus, newStatus)) {
            throw new BusinessException("Недопустимый переход статуса. Обновите список тендеров");
        }
    }

    public static boolean canTransition(TenderStatus currentStatus, TenderStatus newStatus) {
        return currentStatus == newStatus || switch (currentStatus) {
            case DRAFT ->
                    newStatus == TenderStatus.PUBLISHED
                    || newStatus == TenderStatus.CANCELLED;

            case PUBLISHED ->
                    newStatus == TenderStatus.IN_PROGRESS
                    || newStatus == TenderStatus.CANCELLED;

            case IN_PROGRESS ->
                    newStatus == TenderStatus.COMPLETED
                    || newStatus == TenderStatus.CANCELLED;

            case COMPLETED, CANCELLED -> false;
        };

    }

    // Проверка, является ли статус окончательным.
    private boolean isFinalStatus(TenderStatus status) {
        return status == TenderStatus.COMPLETED
                || status == TenderStatus.CANCELLED;
    }

    // Удаление лишних пробелов из текстовых полей.
    private void normalizeTender(Tender tender) {
        tender.setTitle(tender.getTitle().trim());
        tender.setDescription(tender.getDescription().trim());
        tender.setCategory(tender.getCategory().trim());
    }
}
