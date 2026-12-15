package ru.mirea.tenderplatform.repository;

import ru.mirea.tenderplatform.model.ApplicationStatus;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Класс отвечает за взаимодействие с таблицей tender_applications.
// Здесь реализованы операции для работы с заявками участников.
public class TenderApplicationRepository {

    // SQL-запрос для создания новой заявки.
    // RETURNING позволяет получить ID и дату создания записи.
    private static final String INSERT_APPLICATION =
            "INSERT INTO tender_applications " +
            "(tender_id, participant_id, proposal_price, message, status) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "RETURNING id, created_at";

    // Поиск заявки по ID.
    private static final String SELECT_BY_ID =
            "SELECT * FROM tender_applications WHERE id = ?";

    // Получение всех заявок.
    private static final String SELECT_ALL =
            "SELECT * FROM tender_applications ORDER BY id";

    // Изменение данных существующей заявки.
    private static final String UPDATE_APPLICATION =
            "UPDATE tender_applications SET " +
            "tender_id = ?, participant_id = ?, proposal_price = ?, " +
            "message = ?, status = ? WHERE id = ?";

    // Удаление заявки по ID.
    private static final String DELETE_APPLICATION =
            "DELETE FROM tender_applications WHERE id = ?";

    // Создание новой заявки на участие в тендере.
    public TenderApplication create(TenderApplication application)
            throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_APPLICATION)) {

            // Передаём данные заявки в SQL-запрос.
            statement.setLong(1, application.getTenderId());
            statement.setLong(2, application.getParticipantId());
            statement.setBigDecimal(3, application.getProposalPrice());
            statement.setString(4, application.getMessage());
            statement.setString(5, application.getStatus().name());

            // Выполняем INSERT и получаем созданную запись.
            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    // Получаем ID, автоматически присвоенный PostgreSQL.
                    application.setId(resultSet.getLong("id"));

                    // Получаем дату создания заявки.
                    application.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }
            }
        }

        return application;
    }

    // Поиск заявки по её идентификатору.
    public Optional<TenderApplication> findById(Long id)
            throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapApplication(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    // Получение всех заявок из базы данных.
    public List<TenderApplication> findAll() throws SQLException {

        List<TenderApplication> applications = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                applications.add(mapApplication(resultSet));
            }
        }

        return applications;
    }

    // Получение всех заявок, поданных на определённый тендер.
    public List<TenderApplication> findByTenderId(Long tenderId)
            throws SQLException {

        List<TenderApplication> applications = new ArrayList<>();

        String sql =
                "SELECT * FROM tender_applications " +
                "WHERE tender_id = ? ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, tenderId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    // Получение всех заявок, поданных конкретным участником.
    public List<TenderApplication> findByParticipantId(Long participantId)
            throws SQLException {

        List<TenderApplication> applications = new ArrayList<>();

        String sql =
                "SELECT * FROM tender_applications " +
                "WHERE participant_id = ? ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, participantId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    // Получение заявок с определённым статусом.
    public List<TenderApplication> findByStatus(ApplicationStatus status)
            throws SQLException {

        List<TenderApplication> applications = new ArrayList<>();

        String sql =
                "SELECT * FROM tender_applications " +
                "WHERE status = ? ORDER BY id";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    // Изменение информации о существующей заявке.
    public boolean update(TenderApplication application)
            throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_APPLICATION)) {

            statement.setLong(1, application.getTenderId());
            statement.setLong(2, application.getParticipantId());
            statement.setBigDecimal(3, application.getProposalPrice());
            statement.setString(4, application.getMessage());
            statement.setString(5, application.getStatus().name());
            statement.setLong(6, application.getId());

            // Возвращаем true, если хотя бы одна строка была изменена.
            return statement.executeUpdate() > 0;
        }
    }

    // Изменение только статуса заявки.
    public boolean updateStatus(Long id, ApplicationStatus status)
            throws SQLException {

        String sql =
                "UPDATE tender_applications " +
                "SET status = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status.name());
            statement.setLong(2, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Удаление заявки по её идентификатору.
    public boolean delete(Long id) throws SQLException {

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_APPLICATION)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Преобразование строки ResultSet в объект TenderApplication.
    // Метод используется только внутри этого репозитория.
    private TenderApplication mapApplication(ResultSet resultSet)
            throws SQLException {

        TenderApplication application = new TenderApplication();

        application.setId(resultSet.getLong("id"));
        application.setTenderId(resultSet.getLong("tender_id"));
        application.setParticipantId(
                resultSet.getLong("participant_id")
        );

        application.setProposalPrice(
                resultSet.getBigDecimal("proposal_price")
        );

        application.setMessage(resultSet.getString("message"));

        application.setStatus(
                ApplicationStatus.valueOf(
                        resultSet.getString("status")
                )
        );

        Timestamp createdAt = resultSet.getTimestamp("created_at");

        application.setCreatedAt(
                createdAt == null ? null : createdAt.toLocalDateTime()
        );

        return application;
    }
}
