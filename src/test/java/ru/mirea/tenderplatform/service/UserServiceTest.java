package ru.mirea.tenderplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.exception.EntityNotFoundException;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.repository.UserRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User customer;
    private User participant;

    @BeforeEach
    void setUp() {
        customer = createUser(
                1L,
                "Иван Иванов",
                "ivan@example.com",
                "ООО Ромашка",
                UserRole.CUSTOMER
        );

        participant = createUser(
                2L,
                "Пётр Петров",
                "petr@example.com",
                "ООО Строитель",
                UserRole.PARTICIPANT
        );
    }

    // Проверяем успешную регистрацию пользователя.
    @Test
    void registerShouldCreateUser() throws SQLException {

        when(userRepository.findByEmail("ivan@example.com"))
                .thenReturn(Optional.empty());

        when(userRepository.create(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(customer);

        assertNotNull(result);
        assertEquals("Иван Иванов", result.getFullName());
        assertEquals("ivan@example.com", result.getEmail());

        verify(userRepository).findByEmail("ivan@example.com");
        verify(userRepository).create(customer);
    }

    // Проверяем запрет регистрации с уже существующим email.
    @Test
    void registerShouldThrowExceptionWhenEmailAlreadyExists()
            throws SQLException {

        when(userRepository.findByEmail("ivan@example.com"))
                .thenReturn(Optional.of(customer));

        assertThrows(
                BusinessException.class,
                () -> userService.register(customer)
        );

        verify(userRepository).findByEmail("ivan@example.com");
        verify(userRepository, never()).create(any(User.class));
    }

    // Проверяем, что пользователь с пустым именем не регистрируется.
    @Test
    void registerShouldThrowExceptionWhenFullNameIsEmpty() {

        User invalidUser = createUser(
                null,
                "   ",
                "invalid@example.com",
                "ООО Компания",
                UserRole.CUSTOMER
        );

        assertThrows(
                BusinessException.class,
                () -> userService.register(invalidUser)
        );

        verifyNoInteractions(userRepository);
    }

    // Проверяем поиск существующего пользователя по ID.
    @Test
    void findByIdShouldReturnUser() throws SQLException {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        User result = userService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Иван Иванов", result.getFullName());

        verify(userRepository).findById(1L);
    }

    // Проверяем исключение, если пользователь не найден.
    @Test
    void findByIdShouldThrowExceptionWhenUserDoesNotExist()
            throws SQLException {

        when(userRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> userService.findById(100L)
        );

        verify(userRepository).findById(100L);
    }

    // Проверяем фильтрацию пользователей по роли.
    @Test
    void findByRoleShouldReturnOnlyCustomers() throws SQLException {

        when(userRepository.findAll())
                .thenReturn(List.of(customer, participant));

        List<User> result =
                userService.findByRole(UserRole.CUSTOMER);

        assertEquals(1, result.size());
        assertEquals(UserRole.CUSTOMER, result.get(0).getRole());

        verify(userRepository).findAll();
    }

    // Проверяем поиск по имени или названию компании.
    @Test
    void searchByNameOrCompanyShouldReturnMatchingUsers()
            throws SQLException {

        when(userRepository.findAll())
                .thenReturn(List.of(customer, participant));

        List<User> result =
                userService.searchByNameOrCompany("строитель");

        assertEquals(1, result.size());
        assertEquals("Пётр Петров", result.get(0).getFullName());

        verify(userRepository).findAll();
    }

    // Вспомогательный метод для создания тестовых пользователей.
    private User createUser(
            Long id,
            String fullName,
            String email,
            String companyName,
            UserRole role
    ) {
        User user = new User();

        user.setId(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone("+79990000000");
        user.setCompanyName(companyName);
        user.setRole(role);

        return user;
    }
}
