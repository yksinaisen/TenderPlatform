
package ru.mirea.tenderplatform;

import ru.mirea.tenderplatform.repository.UserRepository;
import ru.mirea.tenderplatform.repository.TenderRepository;
import ru.mirea.tenderplatform.repository.TenderApplicationRepository;

import ru.mirea.tenderplatform.service.UserService;
import ru.mirea.tenderplatform.service.TenderService;
import ru.mirea.tenderplatform.service.TenderApplicationService;

import ru.mirea.tenderplatform.ui.ConsoleMenu;
import ru.mirea.tenderplatform.util.DatabaseManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("          TENDER PLATFORM");
        System.out.println("  Информационная система тендерной площадки");
        System.out.println("==========================================");

        // Проверяем подключение к базе данных.
        try (Connection connection = DatabaseManager.getConnection()) {

            System.out.println("Подключение к PostgreSQL успешно!");
            System.out.println("База данных: " + connection.getCatalog());
            System.out.println(
                    "СУБД: " +
                    connection.getMetaData().getDatabaseProductName()
            );

        } catch (SQLException e) {

            System.out.println("Ошибка подключения к базе данных!");
            System.out.println("Причина: " + e.getMessage());

            return;
        }

        // Создаём репозитории для работы с таблицами базы данных.
        UserRepository userRepository = new UserRepository();

        TenderRepository tenderRepository = new TenderRepository();

        TenderApplicationRepository applicationRepository =
                new TenderApplicationRepository();

        // Создаём сервисы, которые реализуют бизнес-логику.
        UserService userService = new UserService(userRepository);

        TenderService tenderService = new TenderService(
                tenderRepository,
                userRepository
        );

        TenderApplicationService applicationService =
                new TenderApplicationService(
                        applicationRepository,
                        tenderRepository,
                        userRepository
                );

        // Создаём сканер для чтения команд пользователя.
        try (Scanner scanner = new Scanner(System.in)) {

            // Создаём главное меню приложения.
            ConsoleMenu consoleMenu = new ConsoleMenu(
                    userService,
                    tenderService,
                    applicationService,
                    scanner
            );

            // Запускаем приложение.
            consoleMenu.show();
        }

        System.out.println("\nРабота программы завершена.");
    }
}
