package ru.mirea.tenderplatform.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // Перед каждым тестом создаём новый экземпляр репозитория.
        userRepository = new UserRepository();
    }

    // Создаёт уникального тестового пользователя.
    // UUID позволяет избежать конфликтов с уже существующими email.
    private User createTestUser() {
        String uniqueEmail =
                "test_" + UUID.randomUUID() + "@example.com";

        return new User(
                null,
                "Тестовый Пользователь",
                uniqueEmail,
                "+79990000000",
                "Тестовая Компания",
                UserRole.PARTICIPANT,
                null
        );
    }

    // Удаляет тестового пользователя после проверки.
    private void cleanup(User user) throws Exception {
        if (user.getId() != null) {
            userRepository.delete(user.getId());
        }
    }

    @Test
    void createShouldSaveUser() throws Exception {

        User user = createTestUser();

        try {
            User savedUser = userRepository.create(user);

            // Проверяем, что база данных присвоила ID.
            assertNotNull(savedUser.getId());

            // Проверяем, что база данных сформировала дату регистрации.
            assertNotNull(savedUser.getCreatedAt());

            // Проверяем, что данные сохранились правильно.
            assertEquals(
                    user.getFullName(),
                    savedUser.getFullName()
            );

            assertEquals(
                    user.getEmail(),
                    savedUser.getEmail()
            );

        } finally {
            cleanup(user);
        }
    }

    @Test
    void findByIdShouldReturnExistingUser() throws Exception {

        User user = userRepository.create(createTestUser());

        try {
            Optional<User> result =
                    userRepository.findById(user.getId());

            assertTrue(result.isPresent());

            assertEquals(
                    user.getId(),
                    result.get().getId()
            );

            assertEquals(
                    user.getEmail(),
                    result.get().getEmail()
            );

        } finally {
            cleanup(user);
        }
    }

    @Test
    void findByIdShouldReturnEmptyForMissingUser() throws Exception {

        Optional<User> result =
                userRepository.findById(Long.MAX_VALUE);

        assertTrue(result.isEmpty());
    }

    @Test
    void findAllShouldContainCreatedUser() throws Exception {

        User user = userRepository.create(createTestUser());

        try {
            List<User> users = userRepository.findAll();

            // Проверяем, что список не пуст.
            assertFalse(users.isEmpty());

            // Проверяем, что созданный пользователь присутствует в списке.
            assertTrue(
                    users.stream().anyMatch(
                            item -> item.getId().equals(user.getId())
                    )
            );

        } finally {
            cleanup(user);
        }
    }

    @Test
    void findByEmailShouldReturnExistingUser() throws Exception {

        User user = userRepository.create(createTestUser());

        try {
            Optional<User> result =
                    userRepository.findByEmail(user.getEmail());

            assertTrue(result.isPresent());

            assertEquals(
                    user.getId(),
                    result.get().getId()
            );

        } finally {
            cleanup(user);
        }
    }

    @Test
    void findByEmailShouldReturnEmptyForMissingUser() throws Exception {

        Optional<User> result =
                userRepository.findByEmail(
                        "nonexistent_" + UUID.randomUUID() + "@example.com"
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void updateShouldModifyExistingUser() throws Exception {

        User user = userRepository.create(createTestUser());

        try {
            // Изменяем данные пользователя.
            user.setFullName("Изменённое Имя");
            user.setCompanyName("Новая Компания");

            boolean updated = userRepository.update(user);

            assertTrue(updated);

            // Повторно получаем пользователя из базы.
            Optional<User> result =
                    userRepository.findById(user.getId());

            assertTrue(result.isPresent());

            assertEquals(
                    "Изменённое Имя",
                    result.get().getFullName()
            );

            assertEquals(
                    "Новая Компания",
                    result.get().getCompanyName()
            );

        } finally {
            cleanup(user);
        }
    }

    @Test
    void deleteShouldRemoveExistingUser() throws Exception {

        User user = userRepository.create(createTestUser());

        // Удаляем пользователя.
        boolean deleted = userRepository.delete(user.getId());

        assertTrue(deleted);

        // Проверяем, что пользователь больше не существует.
        Optional<User> result =
                userRepository.findById(user.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteShouldReturnFalseForMissingUser() throws Exception {

        boolean deleted =
                userRepository.delete(Long.MAX_VALUE);

        assertFalse(deleted);
    }
}
