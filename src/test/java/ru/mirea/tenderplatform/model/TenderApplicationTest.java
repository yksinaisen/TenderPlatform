package ru.mirea.tenderplatform.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TenderApplicationTest {

    @Test
    void testApplicationConstructor() {

        // Подготавливаем данные заявки.
        BigDecimal proposalPrice = new BigDecimal("1400000.00");
        LocalDateTime createdAt = LocalDateTime.now();

        // Создаём заявку.
        TenderApplication application = new TenderApplication(
                1L,
                1L,
                4L,
                proposalPrice,
                "Готовы выполнить работы в установленные сроки",
                ApplicationStatus.SUBMITTED,
                createdAt
        );

        // Проверяем все поля.
        assertEquals(1L, application.getId());
        assertEquals(1L, application.getTenderId());
        assertEquals(4L, application.getParticipantId());
        assertEquals(proposalPrice, application.getProposalPrice());
        assertEquals(
                "Готовы выполнить работы в установленные сроки",
                application.getMessage()
        );
        assertEquals(
                ApplicationStatus.SUBMITTED,
                application.getStatus()
        );
        assertEquals(createdAt, application.getCreatedAt());
    }

    @Test
    void testApplicationSetters() {

        // Создаём пустую заявку.
        TenderApplication application = new TenderApplication();

        // Заполняем поля.
        application.setId(2L);
        application.setTenderId(3L);
        application.setParticipantId(5L);
        application.setProposalPrice(new BigDecimal("2000000.00"));
        application.setMessage("Готовы поставить оборудование");
        application.setStatus(ApplicationStatus.ACCEPTED);

        LocalDateTime createdAt = LocalDateTime.now();
        application.setCreatedAt(createdAt);

        // Проверяем результаты.
        assertEquals(2L, application.getId());
        assertEquals(3L, application.getTenderId());
        assertEquals(5L, application.getParticipantId());
        assertEquals(
                new BigDecimal("2000000.00"),
                application.getProposalPrice()
        );
        assertEquals(
                "Готовы поставить оборудование",
                application.getMessage()
        );
        assertEquals(
                ApplicationStatus.ACCEPTED,
                application.getStatus()
        );
        assertEquals(createdAt, application.getCreatedAt());
    }

    @Test
    void testGetDisplayInfo() {

        TenderApplication application = new TenderApplication(
                1L,
                1L,
                4L,
                new BigDecimal("1400000.00"),
                "Предложение участника",
                ApplicationStatus.SUBMITTED,
                LocalDateTime.now()
        );

        assertNotNull(application.getDisplayInfo());
        assertFalse(application.getDisplayInfo().isBlank());
    }
}
