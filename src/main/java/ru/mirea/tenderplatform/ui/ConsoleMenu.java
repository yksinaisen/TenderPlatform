package ru.mirea.tenderplatform.ui;

import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.service.TenderApplicationService;
import ru.mirea.tenderplatform.service.TenderService;
import ru.mirea.tenderplatform.service.UserService;
import ru.mirea.tenderplatform.util.ExcelExporter;
import ru.mirea.tenderplatform.service.StatisticsService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final UserMenu userMenu;
    private final TenderMenu tenderMenu;
    private final ApplicationMenu applicationMenu;

    private final UserService userService;
    private final TenderService tenderService;
    private final TenderApplicationService applicationService;
    private final StatisticsService statisticsService;

    private final Scanner scanner;

    public ConsoleMenu(
        UserService userService,
        TenderService tenderService,
        TenderApplicationService applicationService,
        Scanner scanner
    ) {
        this.userService = userService;
        this.tenderService = tenderService;
        this.applicationService = applicationService;
        this.scanner = scanner;

        // Создаём меню управления пользователями.
        this.userMenu = new UserMenu(userService, scanner);

        // Создаём меню управления тендерами.
        this.tenderMenu = new TenderMenu(tenderService, scanner);

        // Создаём меню управления заявками.
        this.applicationMenu = new ApplicationMenu(
                applicationService,
                scanner
        );

        // Создаём сервис для формирования статистики.
        this.statisticsService = new StatisticsService(
                userService,
                tenderService,
                applicationService
        );
    }

    // Запускает главное меню приложения.
    public void show() {

        while (true) {

            System.out.println();
            System.out.println("==========================================");
            System.out.println("             TENDER PLATFORM");
            System.out.println("==========================================");
            System.out.println("1. Управление пользователями");
            System.out.println("2. Управление тендерами");
            System.out.println("3. Управление заявками");
            System.out.println("4. Статистика платформы");
            System.out.println("5. Экспорт данных в Excel");
            System.out.println("0. Выход из приложения");
            System.out.println("==========================================");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1" -> userMenu.show();

                    case "2" -> tenderMenu.show();

                    case "3" -> applicationMenu.show();

                    case "4" -> showStatistics();

                    case "5" -> exportData();

                    case "0" -> {
                        System.out.println();
                        System.out.println("Работа приложения завершена. До свидания!");
                        return;
                    }

                    default -> System.out.println(
                            "Ошибка: выберите существующий пункт меню."
                    );
                }

            } catch (SQLException e) {

                System.out.println(
                        "Ошибка работы с базой данных: " + e.getMessage()
                );

            } catch (IOException e) {

                System.out.println(
                        "Ошибка при создании Excel-файла: " + e.getMessage()
                );

            } catch (RuntimeException e) {

                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
            System.out.println("Нажмите Enter, чтобы продолжить...");
            scanner.nextLine();
        }
    }

    // Экспортирует пользователей, тендеры и заявки в Excel.
    private void exportData() throws SQLException, IOException {

        System.out.println();
        System.out.println("--- ЭКСПОРТ ДАННЫХ В EXCEL ---");

        // Получаем актуальные данные из базы данных.
        List<User> users = userService.findAll();
        List<Tender> tenders = tenderService.findAll();
        List<TenderApplication> applications =
                applicationService.findAll();

        // Передаём данные экспортеру.
        String filePath = "reports/tender-platform-report.xlsx";

        ExcelExporter.exportToExcel(
                users,
                tenders,
                applications,
                filePath
        );

        System.out.println();
        System.out.println("Экспорт успешно завершён!");
        System.out.println("Количество пользователей: " + users.size());
        System.out.println("Количество тендеров: " + tenders.size());
        System.out.println("Количество заявок: " + applications.size());
        System.out.println("Файл сохранён: " + filePath);
    }

    // Получает и выводит статистику платформы.
    private void showStatistics() throws SQLException {

        System.out.println();
        System.out.println("--- СТАТИСТИКА ПЛАТФОРМЫ ---");

        String report = statisticsService.generateReport();

        System.out.println(report);
}
}