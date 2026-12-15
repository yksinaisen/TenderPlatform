package ru.mirea.tenderplatform.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseManager {

    private static final String CONFIG_FILE = "/db.properties";

    private DatabaseManager() {
        // Запрещаем создание экземпляров класса.
    }

    public static Connection getConnection() throws SQLException {

        Properties properties = new Properties();

        try (InputStream input = DatabaseManager.class
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new SQLException(
                        "Не найден файл db.properties"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new SQLException(
                    "Ошибка чтения настроек базы данных", e
            );
        }

        String url = System.getenv().getOrDefault("TENDER_URL", properties.getProperty("db.url"));
        String username = System.getenv().getOrDefault("TENDER_USER", properties.getProperty("db.username"));
        String password = System.getenv().getOrDefault("TENDER_PASSWORD", properties.getProperty("db.password"));

        if (url == null || username == null || password == null) {
            throw new SQLException(
                    "Не все параметры подключения указаны"
            );
        }

        return DriverManager.getConnection(
                url, username, password
        );
    }
}
