package ru.mirea.tenderplatform.ui;

import ru.mirea.tenderplatform.model.ApplicationStatus;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.service.TenderApplicationService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ApplicationMenu {

    private final TenderApplicationService applicationService;
    private final Scanner scanner;

    // Получаем сервис заявок и общий объект Scanner.
    public ApplicationMenu(
            TenderApplicationService applicationService,
            Scanner scanner
    ) {
        this.applicationService = applicationService;
        this.scanner = scanner;
    }

    // Запускает меню управления заявками.
    public void show() {

        while (true) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("          УПРАВЛЕНИЕ ЗАЯВКАМИ");
            System.out.println("======================================");
            System.out.println("1. Подать заявку на тендер");
            System.out.println("2. Показать все заявки");
            System.out.println("3. Найти заявку по ID");
            System.out.println("4. Показать заявки тендера");
            System.out.println("5. Показать заявки участника");
            System.out.println("6. Фильтрация по статусу");
            System.out.println("7. Сортировка по цене предложения");
            System.out.println("8. Изменить статус заявки");
            System.out.println("9. Удалить заявку");
            System.out.println("0. Вернуться в главное меню");
            System.out.println("======================================");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> submitApplication();
                    case "2" -> showAllApplications();
                    case "3" -> findApplicationById();
                    case "4" -> showApplicationsByTender();
                    case "5" -> showApplicationsByParticipant();
                    case "6" -> filterByStatus();
                    case "7" -> sortByPrice();
                    case "8" -> changeApplicationStatus();
                    case "9" -> deleteApplication();
                    case "0" -> {
                        System.out.println("Возвращение в главное меню...");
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

            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
            System.out.println("Нажмите Enter, чтобы продолжить...");
            scanner.nextLine();
        }
    }

    // Создаёт новую заявку участника на тендер.
    private void submitApplication() throws SQLException {

        System.out.println();
        System.out.println("--- ПОДАЧА ЗАЯВКИ ---");

        Long tenderId = readLong("Введите ID тендера: ");

        Long participantId = readLong(
                "Введите ID пользователя-участника: "
        );

        BigDecimal proposalPrice = readBigDecimal(
                "Введите цену предложения: "
        );

        System.out.print("Введите сообщение заказчику: ");
        String message = scanner.nextLine().trim();

        // Каждая новая заявка получает статус SUBMITTED.
        TenderApplication application = new TenderApplication(
                null,
                tenderId,
                participantId,
                proposalPrice,
                message,
                ApplicationStatus.SUBMITTED,
                null
        );

        TenderApplication createdApplication =
                applicationService.submit(application);

        System.out.println();
        System.out.println("Заявка успешно подана!");
        System.out.println(createdApplication.getDisplayInfo());
    }

    // Выводит все заявки.
    private void showAllApplications() throws SQLException {

        System.out.println();
        System.out.println("--- СПИСОК ВСЕХ ЗАЯВОК ---");

        List<TenderApplication> applications =
                applicationService.findAll();

        printApplications(applications);
    }

    // Ищет заявку по идентификатору.
    private void findApplicationById() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ЗАЯВКИ ПО ID ---");

        Long id = readLong("Введите ID заявки: ");

        TenderApplication application =
                applicationService.findById(id);

        System.out.println();
        System.out.println("Найдена заявка:");
        System.out.println(application.getDisplayInfo());
    }

    // Показывает все заявки, поданные на конкретный тендер.
    private void showApplicationsByTender() throws SQLException {

        System.out.println();
        System.out.println("--- ЗАЯВКИ ПО ТЕНДЕРУ ---");

        Long tenderId = readLong("Введите ID тендера: ");

        List<TenderApplication> applications =
                applicationService.findByTenderId(tenderId);

        printApplications(applications);
    }

    // Показывает все заявки конкретного участника.
    private void showApplicationsByParticipant() throws SQLException {

        System.out.println();
        System.out.println("--- ЗАЯВКИ УЧАСТНИКА ---");

        Long participantId = readLong(
                "Введите ID участника: "
        );

        List<TenderApplication> applications =
                applicationService.findByParticipantId(participantId);

        printApplications(applications);
    }

    // Фильтрует заявки по статусу.
    private void filterByStatus() throws SQLException {

        System.out.println();
        System.out.println("--- ФИЛЬТРАЦИЯ ПО СТАТУСУ ---");

        ApplicationStatus status = readApplicationStatus();

        List<TenderApplication> applications =
                applicationService.findByStatus(status);

        System.out.println("Заявки со статусом " + status + ":");
        printApplications(applications);
    }

    // Сортирует заявки по цене предложения.
    private void sortByPrice() throws SQLException {

        System.out.println();
        System.out.println("--- СОРТИРОВКА ПО ЦЕНЕ ПРЕДЛОЖЕНИЯ ---");

        boolean ascending = readSortDirection();

        List<TenderApplication> applications =
                applicationService.findAllSortedByPrice(ascending);

        printApplications(applications);
    }

    // Изменяет статус заявки.
    private void changeApplicationStatus() throws SQLException {

        System.out.println();
        System.out.println("--- ИЗМЕНЕНИЕ СТАТУСА ЗАЯВКИ ---");

        Long applicationId = readLong("Введите ID заявки: ");

        TenderApplication application =
                applicationService.findById(applicationId);

        System.out.println();
        System.out.println("Текущая заявка:");
        System.out.println(application.getDisplayInfo());

        Long actorId = readLong(
                "Введите ID пользователя, выполняющего действие: "
        );

        System.out.println();
        System.out.println("Выберите новый статус:");

        ApplicationStatus newStatus = readApplicationStatus();

        TenderApplication updatedApplication =
                applicationService.changeStatus(
                        applicationId,
                        actorId,
                        newStatus
                );

        System.out.println();
        System.out.println("Статус заявки успешно изменён!");
        System.out.println(updatedApplication.getDisplayInfo());
    }

    // Удаляет заявку.
    private void deleteApplication() throws SQLException {

        System.out.println();
        System.out.println("--- УДАЛЕНИЕ ЗАЯВКИ ---");

        Long applicationId = readLong("Введите ID заявки: ");

        TenderApplication application =
                applicationService.findById(applicationId);

        System.out.println();
        System.out.println("Вы собираетесь удалить заявку:");
        System.out.println(application.getDisplayInfo());

        Long actorId = readLong(
                "Введите ID участника, выполняющего удаление: "
        );

        System.out.print(
                "Вы действительно хотите удалить заявку? (да/нет): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("да")) {
            System.out.println("Удаление отменено.");
            return;
        }

        applicationService.delete(applicationId, actorId);

        System.out.println("Заявка успешно удалена.");
    }

    // Выводит список заявок в консоль.
    private void printApplications(List<TenderApplication> applications) {

        if (applications == null || applications.isEmpty()) {
            System.out.println("Заявки не найдены.");
            return;
        }

        System.out.println("Найдено заявок: " + applications.size());
        System.out.println("--------------------------------------");

        for (TenderApplication application : applications) {
            System.out.println(application.getDisplayInfo());
            System.out.println("--------------------------------------");
        }
    }

    // Считывает статус заявки.
    private ApplicationStatus readApplicationStatus() {

        while (true) {

            System.out.println("1. SUBMITTED — отправлена");
            System.out.println("2. ACCEPTED — принята");
            System.out.println("3. REJECTED — отклонена");
            System.out.println("4. WITHDRAWN — отозвана");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return ApplicationStatus.SUBMITTED;

                case "2":
                    return ApplicationStatus.ACCEPTED;

                case "3":
                    return ApplicationStatus.REJECTED;

                case "4":
                    return ApplicationStatus.WITHDRAWN;

                default:
                    System.out.println(
                            "Ошибка: выберите число от 1 до 4."
                    );
            }
        }
    }

    // Считывает направление сортировки.
    private boolean readSortDirection() {

        while (true) {

            System.out.println("1. По возрастанию");
            System.out.println("2. По убыванию");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return true;

                case "2":
                    return false;

                default:
                    System.out.println(
                            "Ошибка: выберите 1 или 2."
                    );
            }
        }
    }

    // Считывает положительное целое число типа Long.
    private Long readLong(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            try {
                Long number = Long.parseLong(value);

                if (number > 0) {
                    return number;
                }

                System.out.println(
                        "Число должно быть больше нуля."
                );

            } catch (NumberFormatException e) {
                System.out.println(
                        "Ошибка: необходимо ввести целое число."
                );
            }
        }
    }

    // Считывает положительное денежное значение.
    private BigDecimal readBigDecimal(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine()
                    .trim()
                    .replace(',', '.');

            try {
                BigDecimal number = new BigDecimal(value);

                if (number.compareTo(BigDecimal.ZERO) > 0) {
                    return number;
                }

                System.out.println(
                        "Цена предложения должна быть больше нуля."
                );

            } catch (NumberFormatException e) {
                System.out.println(
                        "Ошибка: введите корректное число."
                );
            }
        }
    }
}