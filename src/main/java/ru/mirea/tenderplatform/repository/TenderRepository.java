package ru.mirea.tenderplatform.repository;

import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Класс отвечает за взаимодействие с таблицей tenders в PostgreSQL.
// Здесь находятся SQL-запросы для работы с тендерами.
public class TenderRepository {

    // Добавление нового тендера.
    // RETURNING возвращает ID и дату создания, сформированные базой данных.
    private static final String INSERT_TENDER =
            "INSERT INTO tenders " +
            "(title, description, initial_price, category, deadline, status, customer_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) " +
            "RETURNING id, created_at";

    // Поиск тендера по ID.
    private static final String SELECT_BY_ID =
            "SELECT * FROM tenders WHERE id = ?";

    // Получение всех тендеров.
    private static final String SELECT_ALL =
            "SELECT * FROM tenders ORDER BY id";

    // Изменение информации о тендере.
    private static final String UPDATE_TENDER =
            "UPDATE tenders SET title = ?, description = ?, " +
            "initial_price = ?, category = ?, deadline = ?, " +
            "status = ?, customer_id = ? WHERE id = ?";

    // Удаление тендера по ID.
    private static final String DELETE_TENDER =
            "DELETE FROM tenders WHERE id = ?";

    // Добавление нового тендера в базу данных.
    public Tender create(Tender tender) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_TENDER)) {

            // Передаём значения полей объекта в SQL-запрос.
            statement.setString(1, tender.getTitle());
            statement.setString(2, tender.getDescription());
            statement.setBigDecimal(3, tender.getInitialPrice());
            statement.setString(4, tender.getCategory());

            statement.setTimestamp(
                    5, Timestamp.valueOf(tender.getDeadline())
            );

            statement.setString(6, tender.getStatus().name());
            statement.setLong(7, tender.getCustomerId());

            // Выполняем INSERT и получаем созданную запись.
            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    // Сохраняем ID, присвоенный PostgreSQL.
                    tender.setId(resultSet.getLong("id"));

                    // Получаем дату создания из базы данных.
                    tender.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }
            }
        }

        return tender;
    }

    // Поиск тендера по его идентификатору.
    public Optional<Tender> findById(Long id) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapTender(resultSet));
                }
            }
        }

        // Если запись не найдена, возвращаем пустой Optional.
        return Optional.empty();
    }

    // Получение всех тендеров из базы данных.
    public List<Tender> findAll() throws SQLException {

        List<Tender> tenders = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            // Преобразуем каждую строку таблицы в объект Tender.
            while (resultSet.next()) {
                tenders.add(mapTender(resultSet));
            }
        }

        return tenders;
    }

    // Поиск тендеров по названию или описанию.
    // ILIKE выполняет поиск без учёта регистра в PostgreSQL.
    public List<Tender> searchByText(String searchText)
            throws SQLException {

        List<Tender> tenders = new ArrayList<>();

        String sql =
                "SELECT * FROM tenders " +
                "WHERE title ILIKE ? OR description ILIKE ? " +
                "ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            // Символы % позволяют искать текст в любой части строки.
            String searchPattern = "%" + searchText + "%";

            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tenders.add(mapTender(resultSet));
                }
            }
        }

        return tenders;
    }

    // Фильтрация тендеров по статусу.
    public List<Tender> findByStatus(TenderStatus status)
            throws SQLException {

        List<Tender> tenders = new ArrayList<>();

        String sql =
                "SELECT * FROM tenders " +
                "WHERE status = ? ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tenders.add(mapTender(resultSet));
                }
            }
        }

        return tenders;
    }

    // Фильтрация тендеров по категории.
    public List<Tender> findByCategory(String category)
            throws SQLException {

        List<Tender> tenders = new ArrayList<>();

        String sql =
                "SELECT * FROM tenders " +
                "WHERE category ILIKE ? ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, category);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    tenders.add(mapTender(resultSet));
                }
            }
        }

        return tenders;
    }

    // Сортировка тендеров по выбранному полю.
    // Направление сортировки задаётся параметром ascending.
    public List<Tender> findAllSorted(
            String sortField,
            boolean ascending
    ) throws SQLException {

        // Разрешаем сортировку только по заранее определённым полям.
        // Это защищает SQL-запрос от вставки произвольного SQL-кода.
        String columnName = switch (sortField) {
            case "price" -> "initial_price";
            case "deadline" -> "deadline";
            case "title" -> "title";
            case "createdAt" -> "created_at";
            default -> throw new IllegalArgumentException(
                    "Недопустимое поле для сортировки: " + sortField
            );
        };

        // Направление сортировки также выбирается из двух вариантов.
        String direction = ascending ? "ASC" : "DESC";

        String sql =
                "SELECT * FROM tenders ORDER BY " +
                columnName + " " + direction;

        List<Tender> tenders = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tenders.add(mapTender(resultSet));
            }
        }

        return tenders;
    }

    // Изменение существующего тендера.
    public boolean update(Tender tender) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_TENDER)) {

            statement.setString(1, tender.getTitle());
            statement.setString(2, tender.getDescription());
            statement.setBigDecimal(3, tender.getInitialPrice());
            statement.setString(4, tender.getCategory());

            statement.setTimestamp(
                    5, Timestamp.valueOf(tender.getDeadline())
            );

            statement.setString(6, tender.getStatus().name());
            statement.setLong(7, tender.getCustomerId());
            statement.setLong(8, tender.getId());

            // executeUpdate возвращает количество изменённых строк.
            return statement.executeUpdate() > 0;
        }
    }

    // Удаление тендера по ID.
    public boolean delete(Long id) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_TENDER)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Преобразование строки ResultSet в объект Tender.
    // Метод используется внутри этого класса.
    private Tender mapTender(ResultSet resultSet) throws SQLException {

        Tender tender = new Tender();

        tender.setId(resultSet.getLong("id"));
        tender.setTitle(resultSet.getString("title"));
        tender.setDescription(resultSet.getString("description"));
        tender.setInitialPrice(
                resultSet.getBigDecimal("initial_price")
        );
        tender.setCategory(resultSet.getString("category"));

        // Преобразуем SQL Timestamp в LocalDateTime.
        tender.setDeadline(
                resultSet.getTimestamp("deadline").toLocalDateTime()
        );

        // Преобразуем строку из базы данных в Java enum.
        tender.setStatus(
                TenderStatus.valueOf(resultSet.getString("status"))
        );

        tender.setCustomerId(resultSet.getLong("customer_id"));

        tender.setCreatedAt(
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );

        return tender;
    }
}
