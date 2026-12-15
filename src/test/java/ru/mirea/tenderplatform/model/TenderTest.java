package ru.mirea.tenderplatform.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TenderTest {

    @Test
    void testTenderConstructor() {

        // Подготавливаем данные тендера.
        BigDecimal price = new BigDecimal("1500000.00");
        LocalDateTime deadline = LocalDateTime.now().plusDays(30);
        LocalDateTime createdAt = LocalDateTime.now();

        // Создаём тендер.
        Tender tender = new Tender(
                1L,
                "Строительство офисного здания",
                "Строительство административного здания",
                price,
                "Строительство",
                deadline,
                TenderStatus.DRAFT,
                1L,
                createdAt
        );

        // Проверяем значения всех полей.
        assertEquals(1L, tender.getId());
        assertEquals(
                "Строительство офисного здания",
                tender.getTitle()
        );
        assertEquals(
                "Строительство административного здания",
                tender.getDescription()
        );
        assertEquals(price, tender.getInitialPrice());
        assertEquals("Строительство", tender.getCategory());
        assertEquals(deadline, tender.getDeadline());
        assertEquals(TenderStatus.DRAFT, tender.getStatus());
        assertEquals(1L, tender.getCustomerId());
        assertEquals(createdAt, tender.getCreatedAt());
    }

    @Test
    void testTenderSetters() {

        // Создаём пустой объект.
        Tender tender = new Tender();

        // Заполняем поля.
        tender.setId(2L);
        tender.setTitle("Закупка компьютеров");
        tender.setDescription("Поставка компьютерной техники");
        tender.setInitialPrice(new BigDecimal("2500000.00"));
        tender.setCategory("IT");
        tender.setDeadline(LocalDateTime.now().plusDays(20));
        tender.setStatus(TenderStatus.PUBLISHED);
        tender.setCustomerId(2L);
        tender.setCreatedAt(LocalDateTime.now());

        // Проверяем результаты.
        assertEquals(2L, tender.getId());
        assertEquals("Закупка компьютеров", tender.getTitle());
        assertEquals("Поставка компьютерной техники", tender.getDescription());
        assertEquals(
                new BigDecimal("2500000.00"),
                tender.getInitialPrice()
        );
        assertEquals("IT", tender.getCategory());
        assertEquals(TenderStatus.PUBLISHED, tender.getStatus());
        assertEquals(2L, tender.getCustomerId());
        assertNotNull(tender.getDeadline());
        assertNotNull(tender.getCreatedAt());
    }

    @Test
    void testGetDisplayInfo() {

        Tender tender = new Tender(
                1L,
                "Строительство офисного здания",
                "Строительство административного здания",
                new BigDecimal("1500000.00"),
                "Строительство",
                LocalDateTime.now().plusDays(30),
                TenderStatus.DRAFT,
                1L,
                LocalDateTime.now()
        );

        assertNotNull(tender.getDisplayInfo());
        assertFalse(tender.getDisplayInfo().isBlank());
    }
}
