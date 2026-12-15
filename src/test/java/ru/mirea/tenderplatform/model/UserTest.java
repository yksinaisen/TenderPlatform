package ru.mirea.tenderplatform.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserConstructor() {

        // Подготавливаем данные пользователя.
        LocalDateTime createdAt = LocalDateTime.now();

        // Создаём пользователя через полный конструктор.
        User user = new User(
                1L,
                "Иванов Иван Иванович",
                "ivanov@example.com",
                "+79991234567",
                "СтройИнвест",
                UserRole.CUSTOMER,
                createdAt
        );

        // Проверяем, что все поля получили правильные значения.
        assertEquals(1L, user.getId());
        assertEquals("Иванов Иван Иванович", user.getFullName());
        assertEquals("ivanov@example.com", user.getEmail());
        assertEquals("+79991234567", user.getPhone());
        assertEquals("СтройИнвест", user.getCompanyName());
        assertEquals(UserRole.CUSTOMER, user.getRole());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserSetters() {

        // Создаём пустой объект пользователя.
        User user = new User();

        // Заполняем его поля через сеттеры.
        user.setId(2L);
        user.setFullName("Петров Пётр Петрович");
        user.setEmail("petrov@example.com");
        user.setPhone("+79997654321");
        user.setCompanyName("ТехноСтрой");
        user.setRole(UserRole.PARTICIPANT);

        LocalDateTime createdAt = LocalDateTime.now();
        user.setCreatedAt(createdAt);

        // Проверяем результаты заполнения.
        assertEquals(2L, user.getId());
        assertEquals("Петров Пётр Петрович", user.getFullName());
        assertEquals("petrov@example.com", user.getEmail());
        assertEquals("+79997654321", user.getPhone());
        assertEquals("ТехноСтрой", user.getCompanyName());
        assertEquals(UserRole.PARTICIPANT, user.getRole());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testGetDisplayInfo() {

        User user = new User(
                1L,
                "Иванов Иван Иванович",
                "ivanov@example.com",
                "+79991234567",
                "СтройИнвест",
                UserRole.CUSTOMER,
                LocalDateTime.now()
        );

        // Проверяем, что метод возвращает непустую строку.
        assertNotNull(user.getDisplayInfo());
        assertFalse(user.getDisplayInfo().isBlank());
    }
}
