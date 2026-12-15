package ru.mirea.tenderplatform.repository;

import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Класс отвечает за взаимодействие с таблицей users в PostgreSQL.
// Здесь находятся SQL-запросы и методы для выполнения CRUD-операций.
public class UserRepository {

    // SQL-запрос для добавления нового пользователя.
    // RETURNING позволяет получить ID и дату регистрации,
    // которые автоматически сформировала база данных.
    private static final String INSERT_USER =
            "INSERT INTO users (full_name, email, phone, company_name, role) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "RETURNING id, created_at";

    // SQL-запрос для поиска пользователя по ID.
    private static final String SELECT_BY_ID =
            "SELECT * FROM users WHERE id = ?";

    // SQL-запрос для получения всех пользователей.
    private static final String SELECT_ALL =
            "SELECT * FROM users ORDER BY id";

    // SQL-запрос для поиска пользователя по электронной почте.
    private static final String SELECT_BY_EMAIL =
            "SELECT * FROM users WHERE email = ?";

    // SQL-запрос для изменения информации о пользователе.
    private static final String UPDATE_USER =
            "UPDATE users SET full_name = ?, email = ?, phone = ?, " +
            "company_name = ?, role = ? WHERE id = ?";

    // SQL-запрос для удаления пользователя по ID.
    private static final String DELETE_USER =
            "DELETE FROM users WHERE id = ?";

    // Добавление нового пользователя в базу данных.
    public User create(User user) throws SQLException {

        // Получаем соединение с базой данных
        // и подготавливаем SQL-запрос с параметрами.
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_USER)) {

            // Устанавливаем значения параметров SQL-запроса.
            // Нумерация параметров начинается с единицы.
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getCompanyName());
            statement.setString(5, user.getRole().name());

            // Выполняем INSERT и получаем данные созданной записи.
            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    // Сохраняем ID, присвоенный PostgreSQL.
                    user.setId(resultSet.getLong("id"));

                    // Получаем дату регистрации из базы данных
                    // и преобразуем Timestamp в LocalDateTime.
                    user.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }
            }
        }

        // Возвращаем пользователя с заполненными ID и датой регистрации.
        return user;
    }

    // Поиск пользователя по его уникальному идентификатору.
    public Optional<User> findById(Long id) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_ID)) {

            // Передаём ID в первый параметр SQL-запроса.
            statement.setLong(1, id);

            // Выполняем запрос и читаем результат.
            try (ResultSet resultSet = statement.executeQuery()) {

                // Если запись найдена, преобразуем её в объект User.
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
        }

        // Если пользователь не найден, возвращаем пустой Optional.
        return Optional.empty();
    }

    // Получение списка всех пользователей системы.
    public List<User> findAll() throws SQLException {

        // Создаём пустой список, в который будем добавлять пользователей.
        List<User> users = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            // Перебираем все строки, полученные из базы данных.
            while (resultSet.next()) {

                // Преобразуем текущую строку в объект User
                // и добавляем его в список.
                users.add(mapUser(resultSet));
            }
        }

        // Возвращаем список найденных пользователей.
        return users;
    }

    // Поиск пользователя по адресу электронной почты.
    public Optional<User> findByEmail(String email) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_EMAIL)) {

            // Устанавливаем адрес электронной почты
            // в первый параметр SQL-запроса.
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                // Если пользователь найден, возвращаем его объект.
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
        }

        // Возвращаем пустой Optional, если совпадений нет.
        return Optional.empty();
    }

    // Изменение информации о существующем пользователе.
    public boolean update(User user) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_USER)) {

            // Передаём новые значения полей пользователя.
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getCompanyName());
            statement.setString(5, user.getRole().name());

            // Последним параметром передаём ID записи,
            // которую необходимо изменить.
            statement.setLong(6, user.getId());

            // executeUpdate() возвращает количество изменённых строк.
            // Если результат больше нуля, обновление прошло успешно.
            return statement.executeUpdate() > 0;
        }
    }

    // Удаление пользователя по его идентификатору.
    public boolean delete(Long id) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_USER)) {

            // Устанавливаем ID удаляемого пользователя.
            statement.setLong(1, id);

            // Возвращаем true, если была удалена хотя бы одна запись.
            return statement.executeUpdate() > 0;
        }
    }

    // Преобразование строки ResultSet в объект Java User.
    // Метод private, потому что он используется только внутри репозитория.
    private User mapUser(ResultSet resultSet) throws SQLException {

        return new User(
                resultSet.getLong("id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("company_name"),

                // Преобразуем строку из PostgreSQL в значение enum UserRole.
                UserRole.valueOf(resultSet.getString("role")),

                // Преобразуем SQL Timestamp в Java LocalDateTime.
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
