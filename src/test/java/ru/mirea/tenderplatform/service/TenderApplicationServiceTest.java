package ru.mirea.tenderplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.mirea.tenderplatform.exception.BusinessException;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TenderApplicationServiceTest {

    @Mock
    private TenderApplicationRepository applicationRepository;

    @Mock
    private TenderRepository tenderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TenderApplicationService applicationService;

    private User customer;
    private User participant;
    private User anotherParticipant;

    private Tender tender;
    private TenderApplication application;

    @BeforeEach
    void setUp() {
        // Создаём заказчика.
        customer = createUser(
                1L,
                "Иван Иванов",
                UserRole.CUSTOMER
        );

        // Создаём участника, который подаёт заявку.
        participant = createUser(
                2L,
                "Пётр Петров",
                UserRole.PARTICIPANT
        );

        // Создаём другого участника для проверки прав доступа.
        anotherParticipant = createUser(
                3L,
                "Алексей Сидоров",
                UserRole.PARTICIPANT
        );

        // Создаём опубликованный тендер с будущим сроком окончания.
        tender = createTender(
                10L,
                customer.getId(),
                TenderStatus.PUBLISHED,
                LocalDateTime.now().plusDays(5)
        );

        // Создаём заявку участника.
        application = createApplication(
                100L,
                tender.getId(),
                participant.getId(),
                ApplicationStatus.SUBMITTED
        );
    }

    // Проверяем успешную подачу заявки участником.
    @Test
    void submitShouldCreateApplication() throws SQLException {

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        when(applicationRepository.findByTenderId(tender.getId()))
                .thenReturn(List.of());

        when(applicationRepository.create(any(TenderApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TenderApplication result =
                applicationService.submit(application);

        assertNotNull(result);
        assertEquals(
                ApplicationStatus.SUBMITTED,
                result.getStatus()
        );
        assertEquals(
                participant.getId(),
                result.getParticipantId()
        );

        verify(applicationRepository).create(application);
    }

    // Проверяем, что заказчик не может подавать заявки.
    @Test
    void submitShouldRejectCustomer() throws SQLException {

        when(userRepository.findById(customer.getId()))
                .thenReturn(Optional.of(customer));

        TenderApplication customerApplication =
                createApplication(
                        null,
                        tender.getId(),
                        customer.getId(),
                        ApplicationStatus.SUBMITTED
                );

        assertThrows(
                BusinessException.class,
                () -> applicationService.submit(customerApplication)
        );

        verify(applicationRepository, never())
                .create(any(TenderApplication.class));
    }

    // Проверяем запрет подачи заявки на закрытый тендер.
    @Test
    void submitShouldRejectClosedTender() throws SQLException {

        tender.setStatus(TenderStatus.COMPLETED);

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        assertThrows(
                BusinessException.class,
                () -> applicationService.submit(application)
        );

        verify(applicationRepository, never())
                .create(any(TenderApplication.class));
    }

    // Проверяем запрет подачи заявки после окончания срока.
    @Test
    void submitShouldRejectExpiredTender() throws SQLException {

        tender.setDeadline(LocalDateTime.now().minusDays(1));

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        assertThrows(
                BusinessException.class,
                () -> applicationService.submit(application)
        );

        verify(applicationRepository, never())
                .create(any(TenderApplication.class));
    }

    // Проверяем запрет повторной подачи заявки на один тендер.
    @Test
    void submitShouldRejectDuplicateApplication()
            throws SQLException {

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        when(applicationRepository.findByTenderId(tender.getId()))
                .thenReturn(List.of(application));

        assertThrows(
                BusinessException.class,
                () -> applicationService.submit(application)
        );

        verify(applicationRepository, never())
                .create(any(TenderApplication.class));
    }

    // Проверяем, что заказчик может принять заявку на собственный тендер.
    @Test
    void changeStatusShouldAllowCustomerToAcceptApplication()
            throws SQLException {

        when(applicationRepository.findById(application.getId()))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(customer.getId()))
                .thenReturn(Optional.of(customer));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        when(applicationRepository.update(application))
                .thenReturn(true);

        TenderApplication result = applicationService.changeStatus(
                application.getId(),
                customer.getId(),
                ApplicationStatus.ACCEPTED
        );

        assertEquals(
                ApplicationStatus.ACCEPTED,
                result.getStatus()
        );

        verify(applicationRepository).update(application);
    }

    // Проверяем, что заказчик не может изменять заявку на чужой тендер.
    @Test
    void changeStatusShouldRejectAnotherCustomer()
            throws SQLException {

        User anotherCustomer = createUser(
                4L,
                "Сергей Сергеев",
                UserRole.CUSTOMER
        );

        when(applicationRepository.findById(application.getId()))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(anotherCustomer.getId()))
                .thenReturn(Optional.of(anotherCustomer));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        assertThrows(
                BusinessException.class,
                () -> applicationService.changeStatus(
                        application.getId(),
                        anotherCustomer.getId(),
                        ApplicationStatus.ACCEPTED
                )
        );

        verify(applicationRepository, never()).update(any());
    }

    // Проверяем, что участник может отозвать собственную заявку.
    @Test
    void changeStatusShouldAllowParticipantToWithdraw()
            throws SQLException {

        when(applicationRepository.findById(application.getId()))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(tenderRepository.findById(tender.getId()))
                .thenReturn(Optional.of(tender));

        when(applicationRepository.update(application))
                .thenReturn(true);

        TenderApplication result = applicationService.changeStatus(
                application.getId(),
                participant.getId(),
                ApplicationStatus.WITHDRAWN
        );

        assertEquals(
                ApplicationStatus.WITHDRAWN,
                result.getStatus()
        );

        verify(applicationRepository).update(application);
    }

    // Проверяем успешное удаление собственной заявки участником.
    @Test
    void deleteShouldAllowParticipantToDeleteOwnApplication()
            throws SQLException {

        when(applicationRepository.findById(application.getId()))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(participant.getId()))
                .thenReturn(Optional.of(participant));

        when(applicationRepository.delete(application.getId()))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> applicationService.delete(
                        application.getId(),
                        participant.getId()
                )
        );

        verify(applicationRepository).delete(application.getId());
    }

    // Проверяем, что участник не может удалить чужую заявку.
    @Test
    void deleteShouldRejectAnotherParticipant()
            throws SQLException {

        when(applicationRepository.findById(application.getId()))
                .thenReturn(Optional.of(application));

        when(userRepository.findById(anotherParticipant.getId()))
                .thenReturn(Optional.of(anotherParticipant));

        assertThrows(
                BusinessException.class,
                () -> applicationService.delete(
                        application.getId(),
                        anotherParticipant.getId()
                )
        );

        verify(applicationRepository, never()).delete(anyLong());
    }

    // Создаёт тестового пользователя.
    private User createUser(
            Long id,
            String fullName,
            UserRole role
    ) {
        User user = new User();

        user.setId(id);
        user.setFullName(fullName);
        user.setEmail("user" + id + "@example.com");
        user.setPhone("+79990000000");
        user.setCompanyName("ООО Компания");
        user.setRole(role);

        return user;
    }

    // Создаёт тестовый тендер.
    private Tender createTender(
            Long id,
            Long customerId,
            TenderStatus status,
            LocalDateTime deadline
    ) {
        Tender result = new Tender();

        result.setId(id);
        result.setTitle("Поставка оборудования");
        result.setDescription("Тестовое описание тендера");
        result.setInitialPrice(new BigDecimal("100000.00"));
        result.setCategory("Оборудование");
        result.setDeadline(deadline);
        result.setStatus(status);
        result.setCustomerId(customerId);

        return result;
    }

    // Создаёт тестовую заявку.
    private TenderApplication createApplication(
            Long id,
            Long tenderId,
            Long participantId,
            ApplicationStatus status
    ) {
        TenderApplication result = new TenderApplication();

        result.setId(id);
        result.setTenderId(tenderId);
        result.setParticipantId(participantId);
        result.setProposalPrice(new BigDecimal("90000.00"));
        result.setMessage("Тестовое предложение");
        result.setStatus(status);

        return result;
    }
}
