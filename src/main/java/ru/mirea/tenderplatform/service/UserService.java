package ru.mirea.tenderplatform.service;

import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.exception.EntityNotFoundException;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.repository.UserRepository;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

// Класс отвечает за бизнес-логику работы с пользователями.
// Здесь выполняются проверки перед обращением к репозиторию.
public class UserService {

    // Репозиторий используется для взаимодействия с базой данных.
    private final UserRepository userRepository;

    // Конструктор принимает репозиторий и сохраняет его.
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Регистрация нового пользователя.
    public User register(User user) throws SQLException {

        // Проверяем корректность переданных данных.
        validateUser(user);

        // Проверяем, зарегистрирован ли уже такой email.
        Optional<User> existingUser =
                userRepository.findByEmail(user.getEmail());

        if (existingUser.isPresent()) {
            throw new BusinessException(
                    "Пользователь с таким email уже зарегистрирован"
            );
        }

        // Перед сохранением убираем лишние пробелы.
        normalizeUser(user);

        // Передаём проверенного пользователя в репозиторий.
        return userRepository.create(user);
    }

    // Поиск пользователя по ID.
    // Если пользователь не найден, выбрасываем исключение.
    public User findById(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new BusinessException(
                    "ID пользователя должен быть положительным числом"
            );
        }

        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Пользователь с ID " + id + " не найден"
                ));
    }

    // Получение списка всех пользователей.
    public List<User> findAll() throws SQLException {
        return userRepository.findAll();
    }

    // Поиск пользователя по электронной почте.
    public User findByEmail(String email) throws SQLException {

        if (email == null || email.isBlank()) {
            throw new BusinessException(
                    "Email не должен быть пустым"
            );
        }

        String normalizedEmail = email.trim();

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Пользователь с email " +
                        normalizedEmail + " не найден"
                ));
    }

    // Получение пользователей с определённой ролью.
    public List<User> findByRole(UserRole role)
            throws SQLException {

        if (role == null) {
            throw new BusinessException(
                    "Необходимо указать роль пользователя"
            );
        }

        // Получаем пользователей и фильтруем их с помощью Stream API.
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == role)
                .collect(Collectors.toList());
    }

    // Поиск пользователей по имени или названию компании.
    public List<User> searchByNameOrCompany(String searchText)
            throws SQLException {

        if (searchText == null || searchText.isBlank()) {
            throw new BusinessException(
                    "Строка поиска не должна быть пустой"
            );
        }

        String search = searchText.trim().toLowerCase(Locale.ROOT);

        // Stream API позволяет отфильтровать пользователей
        // без написания отдельного SQL-запроса.
        return userRepository.findAll()
                .stream()
                .filter(user ->
                        user.getFullName().toLowerCase(Locale.ROOT)
                                .contains(search)
                        ||
                        user.getCompanyName().toLowerCase(Locale.ROOT)
                                .contains(search)
                )
                .collect(Collectors.toList());
    }

    // Сортировка пользователей по полному имени.
    public List<User> findAllSortedByName()
            throws SQLException {

        return userRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(
                                User::getFullName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .collect(Collectors.toList());
    }

    // Изменение данных существующего пользователя.
    public boolean update(User user) throws SQLException {

        validateUser(user);

        if (user.getId() == null || user.getId() <= 0) {
            throw new BusinessException(
                    "Для изменения пользователя необходимо указать ID"
            );
        }

        // Проверяем, существует ли пользователь.
        User existingUser = findById(user.getId());

        // Проверяем, не занят ли новый email другим пользователем.
        Optional<User> userWithEmail =
                userRepository.findByEmail(user.getEmail());

        if (userWithEmail.isPresent()
                && !userWithEmail.get().getId().equals(user.getId())) {

            throw new BusinessException(
                    "Этот email уже используется другим пользователем"
            );
        }

        // Сохраняем дату первоначальной регистрации.
        user.setCreatedAt(existingUser.getCreatedAt());

        normalizeUser(user);

        return userRepository.update(user);
    }

    // Удаление пользователя по ID.
    public boolean delete(Long id) throws SQLException {

        if (id == null || id <= 0) {
            throw new BusinessException(
                    "ID пользователя должен быть положительным числом"
            );
        }

        // Проверяем существование пользователя.
        findById(id);

        // Передаём команду удаления в репозиторий.
        return userRepository.delete(id);
    }

    // Проверка корректности данных пользователя.
    private void validateUser(User user) {

        if (user == null) {
            throw new BusinessException(
                    "Данные пользователя не должны быть пустыми"
            );
        }

        if (user.getFullName() == null
                || user.getFullName().isBlank()) {

            throw new BusinessException(
                    "ФИО пользователя обязательно для заполнения"
            );
        }

        if (user.getEmail() == null
                || user.getEmail().isBlank()) {

            throw new BusinessException(
                    "Email обязателен для заполнения"
            );
        }

        // Проверяем формат электронной почты.
        String emailRegex =
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!user.getEmail().trim().matches(emailRegex)) {
            throw new BusinessException(
                    "Указан некорректный формат email"
            );
        }

        if (user.getCompanyName() == null
                || user.getCompanyName().isBlank()) {

            throw new BusinessException(
                    "Название компании обязательно для заполнения"
            );
        }

        if (user.getRole() == null) {
            throw new BusinessException(
                    "Необходимо указать роль пользователя"
            );
        }
    }

    // Удаление лишних пробелов в текстовых полях.
    private void normalizeUser(User user) {

        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setCompanyName(user.getCompanyName().trim());

        // Телефон необязателен, поэтому проверяем его на null.
        if (user.getPhone() != null) {
            user.setPhone(user.getPhone().trim());
        }
    }
}
