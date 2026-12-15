package ru.mirea.tenderplatform.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.mirea.tenderplatform.model.ApplicationStatus;
import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenderApplicationRepositoryTest {

    private final TenderApplicationRepository applicationRepository =
            new TenderApplicationRepository();

    private final TenderRepository tenderRepository =
            new TenderRepository();

    private final UserRepository userRepository =
            new UserRepository();

    private User customer;
    private User participant;
    private Tender tender;
    private TenderApplication application;

    // Перед каждым тестом создаём необходимые связанные записи.
    @BeforeEach
    void setUp() throws Exception {

        String uniqueId = UUID.randomUUID().toString();

        // Создаём заказчика.
        customer = new User();
        customer.setFullName("Тестовый заказчик");
        customer.setEmail("customer_" + uniqueId + "@test.ru");
        customer.setPhone("+79990000001");
        customer.setCompanyName("Тестовая компания заказчика");
        customer.setRole(UserRole.CUSTOMER);

        customer = userRepository.create(customer);

        // Создаём участника.
        participant = new User();
        participant.setFullName("Тестовый участник");
        participant.setEmail("participant_" + uniqueId + "@test.ru");
        participant.setPhone("+79990000002");
        participant.setCompanyName("Тестовая компания участника");
        participant.setRole(UserRole.PARTICIPANT);

        participant = userRepository.create(participant);

        // Создаём тендер, принадлежащий заказчику.
        tender = new Tender();
        tender.setTitle("Тестовый тендер " + uniqueId);
        tender.setDescription("Описание тестового тендера");
        tender.setInitialPrice(new BigDecimal("100000.00"));
        tender.setCategory("Тестирование");
        tender.setDeadline(LocalDateTime.now().plusDays(30));
        tender.setStatus(TenderStatus.PUBLISHED);
        tender.setCustomerId(customer.getId());

        tender = tenderRepository.create(tender);

        // Создаём заявку участника.
        application = new TenderApplication();
        application.setTenderId(tender.getId());
        application.setParticipantId(participant.getId());
        application.setProposalPrice(new BigDecimal("90000.00"));
        application.setMessage("Тестовая заявка");
        application.setStatus(ApplicationStatus.SUBMITTED);

        application = applicationRepository.create(application);
    }

    // После каждого теста удаляем созданные записи.
    @AfterEach
    void tearDown() throws Exception {

        if (application != null && application.getId() != null) {
            applicationRepository.delete(application.getId());
        }

        if (tender != null && tender.getId() != null) {
            tenderRepository.delete(tender.getId());
        }

        if (participant != null && participant.getId() != null) {
            userRepository.delete(participant.getId());
        }

        if (customer != null && customer.getId() != null) {
            userRepository.delete(customer.getId());
        }
    }

    // Проверяем создание заявки.
    @Test
    void createShouldSaveApplication() {

        assertNotNull(application.getId());
        assertNotNull(application.getCreatedAt());

        assertEquals(tender.getId(), application.getTenderId());
        assertEquals(participant.getId(), application.getParticipantId());

        assertEquals(
                0,
                new BigDecimal("90000.00")
                        .compareTo(application.getProposalPrice())
        );

        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
    }

    // Проверяем поиск существующей заявки по ID.
    @Test
    void findByIdShouldReturnApplication() throws Exception {

        var result = applicationRepository.findById(application.getId());

        assertTrue(result.isPresent());
        assertEquals(application.getId(), result.get().getId());
    }

    // Проверяем поиск заявки с несуществующим ID.
    @Test
    void findByIdShouldReturnEmptyForMissingId() throws Exception {

        var result = applicationRepository.findById(-1L);

        assertTrue(result.isEmpty());
    }

    // Проверяем получение всех заявок.
    @Test
    void findAllShouldContainCreatedApplication() throws Exception {

        List<TenderApplication> result =
                applicationRepository.findAll();

        assertFalse(result.isEmpty());

        assertTrue(
                result.stream().anyMatch(
                        item -> item.getId().equals(application.getId())
                )
        );
    }

    // Проверяем поиск заявок по ID тендера.
    @Test
    void findByTenderIdShouldReturnApplications() throws Exception {

        List<TenderApplication> result =
                applicationRepository.findByTenderId(tender.getId());

        assertFalse(result.isEmpty());

        assertTrue(
                result.stream().anyMatch(
                        item -> item.getId().equals(application.getId())
                )
        );
    }

    // Проверяем поиск заявок по ID участника.
    @Test
    void findByParticipantIdShouldReturnApplications() throws Exception {

        List<TenderApplication> result =
                applicationRepository.findByParticipantId(
                        participant.getId()
                );

        assertFalse(result.isEmpty());

        assertTrue(
                result.stream().anyMatch(
                        item -> item.getId().equals(application.getId())
                )
        );
    }

    // Проверяем фильтрацию заявок по статусу.
    @Test
    void findByStatusShouldReturnApplications() throws Exception {

        List<TenderApplication> result =
                applicationRepository.findByStatus(
                        ApplicationStatus.SUBMITTED
                );

        assertTrue(
                result.stream().anyMatch(
                        item -> item.getId().equals(application.getId())
                )
        );
    }

    // Проверяем обновление всей информации о заявке.
    @Test
    void updateShouldModifyApplication() throws Exception {

        application.setProposalPrice(new BigDecimal("85000.00"));
        application.setMessage("Обновлённое предложение");

        boolean updated =
                applicationRepository.update(application);

        assertTrue(updated);

        var result =
                applicationRepository.findById(application.getId());

        assertTrue(result.isPresent());

        assertEquals(
                0,
                new BigDecimal("85000.00")
                        .compareTo(result.get().getProposalPrice())
        );

        assertEquals(
                "Обновлённое предложение",
                result.get().getMessage()
        );
    }

    // Проверяем изменение только статуса заявки.
    @Test
    void updateStatusShouldChangeApplicationStatus() throws Exception {

        boolean updated = applicationRepository.updateStatus(
                application.getId(),
                ApplicationStatus.ACCEPTED
        );

        assertTrue(updated);

        var result =
                applicationRepository.findById(application.getId());

        assertTrue(result.isPresent());

        assertEquals(
                ApplicationStatus.ACCEPTED,
                result.get().getStatus()
        );
    }

    // Проверяем удаление существующей заявки.
    @Test
    void deleteShouldRemoveApplication() throws Exception {

        boolean deleted =
                applicationRepository.delete(application.getId());

        assertTrue(deleted);

        var result =
                applicationRepository.findById(application.getId());

        assertTrue(result.isEmpty());

        // Чтобы повторная очистка в tearDown не была необходима.
        application = null;
    }

    // Проверяем удаление заявки с несуществующим ID.
    @Test
    void deleteShouldReturnFalseForMissingId() throws Exception {

        boolean deleted =
                applicationRepository.delete(-1L);

        assertFalse(deleted);
    }
}
