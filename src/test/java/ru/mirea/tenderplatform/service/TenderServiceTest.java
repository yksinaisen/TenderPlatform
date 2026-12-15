package ru.mirea.tenderplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;

import ru.mirea.tenderplatform.repository.TenderRepository;
import ru.mirea.tenderplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TenderServiceTest {

    // Создаём имитацию репозитория тендеров.
    @Mock
    private TenderRepository tenderRepository;

    // Создаём имитацию репозитория пользователей.
    @Mock
    private UserRepository userRepository;

    // Создаём настоящий сервис и передаём ему моки.
    @InjectMocks
    private TenderService tenderService;

    private User customer;
    private User participant;

    @BeforeEach
    void setUp() {

        // Подготавливаем пользователя-заказчика.
        customer = new User(
                1L,
                "Иванов Иван Иванович",
                "ivanov@example.com",
                "+79991234567",
                "СтройИнвест",
                UserRole.CUSTOMER,
                LocalDateTime.now()
        );

        // Подготавливаем пользователя-участника.
        participant = new User(
                2L,
                "Смирнов Алексей Петрович",
                "smirnov@example.com",
                "+79997654321",
                "IT Solutions",
                UserRole.PARTICIPANT,
                LocalDateTime.now()
        );
    }

    // Создаём тестовый тендер с заданной ценой и заказчиком.
    private Tender createTestTender(BigDecimal price, Long customerId) {

        return new Tender(
                null,
                "Строительство офисного здания",
                "Строительство административного здания",
                price,
                "Строительство",
                LocalDateTime.now().plusDays(30),
                TenderStatus.DRAFT,
                customerId,
                LocalDateTime.now()
        );
    }

    @Test
    void testCreateTenderWithNegativePrice() throws SQLException {

        // Создаём тендер с отрицательной ценой.
        Tender tender = createTestTender(
                new BigDecimal("-1000"),
                1L
        );

        // Проверяем, что сервис выбрасывает бизнес-исключение.
        assertThrows(
                BusinessException.class,
                () -> tenderService.create(tender)
        );

        // Проверяем, что обращение к репозиториям не произошло.
        verifyNoInteractions(userRepository, tenderRepository);
    }

    @Test
    void testParticipantCannotCreateTender() throws SQLException {

        // Настраиваем имитацию: пользователь с ID 2 существует.
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(participant));

        // Создаём корректный тендер от имени участника.
        Tender tender = createTestTender(
                new BigDecimal("1000000"),
                2L
        );

        // Проверяем запрет создания тендера участником.
        assertThrows(
                BusinessException.class,
                () -> tenderService.create(tender)
        );

        // Проверяем, что сохранение тендера не выполнялось.
        verify(tenderRepository, never()).create(any(Tender.class));
    }

    @Test
    void testCustomerCanCreateTender() throws SQLException {

        // Настраиваем имитацию существующего заказчика.
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        // Создаём корректный тендер.
        Tender tender = createTestTender(
                new BigDecimal("1500000"),
                1L
        );

        // Настраиваем имитацию сохранения тендера.
        when(tenderRepository.create(any(Tender.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Вызываем настоящий метод сервиса.
        Tender result = tenderService.create(tender);

        // Проверяем результат.
        assertNotNull(result);
        assertEquals(
                new BigDecimal("1500000"),
                result.getInitialPrice()
        );
        assertEquals(TenderStatus.DRAFT, result.getStatus());
        assertEquals(1L, result.getCustomerId());

        // Проверяем, что репозиторий действительно вызван.
        verify(tenderRepository, times(1))
                .create(any(Tender.class));
    }
}
