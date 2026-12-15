package ru.mirea.tenderplatform.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenderRepositoryTest {

    private TenderRepository tenderRepository;
    private UserRepository userRepository;

    private User customer;
    private Tender tender;

    @BeforeEach
    void setUp() throws Exception {
        tenderRepository = new TenderRepository();
        userRepository = new UserRepository();

        // Для тестов создаём отдельного заказчика.
        customer = new User(
                null,
                "Тестовый Заказчик",
                "customer_" + UUID.randomUUID() + "@example.com",
                "+79990000001",
                "Тестовая Компания",
                UserRole.CUSTOMER,
                null
        );

        customer = userRepository.create(customer);

        // Создаём тестовый тендер.
        tender = createTestTender();
    }

    // Создаёт тендер с корректными тестовыми данными.
    private Tender createTestTender() throws Exception {

        Tender testTender = new Tender(
                null,
                "Тестовый тендер " + UUID.randomUUID(),
                "Описание тестового тендера",
                new BigDecimal("100000.00"),
                "Тестовая категория",
                LocalDateTime.now().plusDays(30),
                TenderStatus.DRAFT,
                customer.getId(),
                null
        );

        return tenderRepository.create(testTender);
    }

    // Удаляем созданные тестовые записи.
    private void cleanup() throws Exception {
        if (tender != null && tender.getId() != null) {
            tenderRepository.delete(tender.getId());
        }

        if (customer != null && customer.getId() != null) {
            userRepository.delete(customer.getId());
        }
    }

    @Test
    void createShouldSaveTender() throws Exception {

        try {
            // Тендер уже создаётся в setUp().
            assertNotNull(tender.getId());
            assertNotNull(tender.getCreatedAt());

            assertEquals(
                    new BigDecimal("100000.00"),
                    tender.getInitialPrice()
            );

            assertEquals(
                    TenderStatus.DRAFT,
                    tender.getStatus()
            );

            assertEquals(
                    customer.getId(),
                    tender.getCustomerId()
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void findByIdShouldReturnExistingTender() throws Exception {

        try {
            Optional<Tender> result =
                    tenderRepository.findById(tender.getId());

            assertTrue(result.isPresent());

            assertEquals(
                    tender.getId(),
                    result.get().getId()
            );

            assertEquals(
                    tender.getTitle(),
                    result.get().getTitle()
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void findByIdShouldReturnEmptyForMissingTender() throws Exception {

        Optional<Tender> result =
                tenderRepository.findById(Long.MAX_VALUE);

        assertTrue(result.isEmpty());

        cleanup();
    }

    @Test
    void findAllShouldContainCreatedTender() throws Exception {

        try {
            List<Tender> tenders =
                    tenderRepository.findAll();

            assertFalse(tenders.isEmpty());

            assertTrue(
                    tenders.stream().anyMatch(
                            item -> item.getId().equals(tender.getId())
                    )
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void searchByTextShouldFindTender() throws Exception {

        try {
            List<Tender> result =
                    tenderRepository.searchByText(
                            tender.getTitle()
                    );

            assertTrue(
                    result.stream().anyMatch(
                            item -> item.getId().equals(tender.getId())
                    )
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void findByStatusShouldReturnMatchingTenders() throws Exception {

        try {
            List<Tender> result =
                    tenderRepository.findByStatus(
                            TenderStatus.DRAFT
                    );

            assertFalse(result.isEmpty());

            assertTrue(
                    result.stream().allMatch(
                            item -> item.getStatus() == TenderStatus.DRAFT
                    )
            );

            assertTrue(
                    result.stream().anyMatch(
                            item -> item.getId().equals(tender.getId())
                    )
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void findByCategoryShouldReturnMatchingTenders() throws Exception {

        try {
            List<Tender> result =
                    tenderRepository.findByCategory(
                            "Тестовая категория"
                    );

            assertFalse(result.isEmpty());

            assertTrue(
                    result.stream().allMatch(
                            item -> item.getCategory().equals(
                                    "Тестовая категория"
                            )
                    )
            );

        } finally {
            cleanup();
        }
    }

    
    
    @Test
    void findAllSortedShouldSortTendersByPrice() throws Exception {

        try {
            List<Tender> result =
                    tenderRepository.findAllSorted(
                            "price",
                            true
                    );

            assertFalse(result.isEmpty());

            // Проверяем, что цены расположены по возрастанию.
            for (int i = 1; i < result.size(); i++) {
                assertTrue(
                        result.get(i - 1).getInitialPrice()
                                .compareTo(result.get(i).getInitialPrice()) <= 0
                );
            }

        } finally {
            cleanup();
        }
    }

    @Test
    void updateShouldModifyExistingTender() throws Exception {

        try {
            tender.setTitle("Изменённый тестовый тендер");
            tender.setCategory("Новая категория");
            tender.setInitialPrice(new BigDecimal("150000.00"));

            boolean updated =
                    tenderRepository.update(tender);

            assertTrue(updated);

            Optional<Tender> result =
                    tenderRepository.findById(tender.getId());

            assertTrue(result.isPresent());

            assertEquals(
                    "Изменённый тестовый тендер",
                    result.get().getTitle()
            );

            assertEquals(
                    "Новая категория",
                    result.get().getCategory()
            );

            assertEquals(
                    new BigDecimal("150000.00"),
                    result.get().getInitialPrice()
            );

        } finally {
            cleanup();
        }
    }

    @Test
    void deleteShouldRemoveExistingTender() throws Exception {

        try {
            boolean deleted =
                    tenderRepository.delete(tender.getId());

            assertTrue(deleted);

            Optional<Tender> result =
                    tenderRepository.findById(tender.getId());

            assertTrue(result.isEmpty());

            // Не удаляем тендер повторно в cleanup().
            tender = null;

        } finally {
            cleanup();
        }
    }

    @Test
    void deleteShouldReturnFalseForMissingTender() throws Exception {

        try {
            boolean deleted =
                    tenderRepository.delete(Long.MAX_VALUE);

            assertFalse(deleted);

        } finally {
            cleanup();
        }
    }
}
