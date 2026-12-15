package ru.mirea.tenderplatform.ui;

import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.service.TenderService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class TenderMenu {

    private final TenderService tenderService;
    private final Scanner scanner;

    // Получаем сервис тендеров и общий объект Scanner.
    public TenderMenu(TenderService tenderService, Scanner scanner) {
        this.tenderService = tenderService;
        this.scanner = scanner;
    }

    // Запускает меню управления тендерами.
    public void show() {

        while (true) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("          УПРАВЛЕНИЕ ТЕНДЕРАМИ");
            System.out.println("======================================");
            System.out.println("1. Создать тендер");
            System.out.println("2. Показать все тендеры");
            System.out.println("3. Найти тендер по ID");
            System.out.println("4. Поиск по названию или описанию");
            System.out.println("5. Фильтрация по статусу");
            System.out.println("6. Фильтрация по категории");
            System.out.println("7. Фильтрация по диапазону цен");
            System.out.println("8. Сортировка по цене");
            System.out.println("9. Сортировка по сроку окончания");
            System.out.println("10. Редактировать тендер");
            System.out.println("11. Изменить статус тендера");
            System.out.println("12. Удалить тендер");
            System.out.println("0. Вернуться в главное меню");
            System.out.println("======================================");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createTender();
                    case "2" -> showAllTenders();
                    case "3" -> findTenderById();
                    case "4" -> searchTenders();
                    case "5" -> filterByStatus();
                    case "6" -> filterByCategory();
                    case "7" -> filterByPriceRange();
                    case "8" -> sortByPrice();
                    case "9" -> sortByDeadline();
                    case "10" -> updateTender();
                    case "11" -> changeTenderStatus();
                    case "12" -> deleteTender();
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

    // Создаёт новый тендер.
    private void createTender() throws SQLException {

        System.out.println();
        System.out.println("--- СОЗДАНИЕ ТЕНДЕРА ---");

        System.out.print("Введите название тендера: ");
        String title = scanner.nextLine().trim();

        System.out.print("Введите описание тендера: ");
        String description = scanner.nextLine().trim();

        BigDecimal initialPrice = readBigDecimal(
                "Введите начальную цену: "
        );

        System.out.print("Введите категорию: ");
        String category = scanner.nextLine().trim();

        LocalDateTime deadline = readDateTime(
                "Введите срок окончания (например, 2027-01-30T18:00): "
        );

        Long customerId = readLong(
                "Введите ID пользователя-заказчика: "
        );

        // Новый тендер всегда создаётся в статусе DRAFT.
        Tender tender = new Tender(
                null,
                title,
                description,
                initialPrice,
                category,
                deadline,
                TenderStatus.DRAFT,
                customerId,
                null
        );

        Tender createdTender = tenderService.create(tender);

        System.out.println();
        System.out.println("Тендер успешно создан!");
        System.out.println(createdTender.getDisplayInfo());
    }

    // Выводит все тендеры.
    private void showAllTenders() throws SQLException {

        System.out.println();
        System.out.println("--- СПИСОК ВСЕХ ТЕНДЕРОВ ---");

        List<Tender> tenders = tenderService.findAll();

        printTenders(tenders);
    }

    // Ищет тендер по идентификатору.
    private void findTenderById() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ТЕНДЕРА ПО ID ---");

        Long id = readLong("Введите ID тендера: ");

        Tender tender = tenderService.findById(id);

        System.out.println();
        System.out.println("Найден тендер:");
        System.out.println(tender.getDisplayInfo());
    }

    // Выполняет поиск по названию или описанию.
    private void searchTenders() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ТЕНДЕРОВ ---");

        System.out.print("Введите поисковый запрос: ");
        String query = scanner.nextLine().trim();

        List<Tender> tenders = tenderService.searchByText(query);

        printTenders(tenders);
    }

    // Фильтрует тендеры по статусу.
    private void filterByStatus() throws SQLException {

        System.out.println();
        System.out.println("--- ФИЛЬТРАЦИЯ ПО СТАТУСУ ---");

        TenderStatus status = readTenderStatus();

        List<Tender> tenders = tenderService.findByStatus(status);

        System.out.println("Тендеры со статусом " + status + ":");
        printTenders(tenders);
    }

    // Фильтрует тендеры по категории.
    private void filterByCategory() throws SQLException {

        System.out.println();
        System.out.println("--- ФИЛЬТРАЦИЯ ПО КАТЕГОРИИ ---");

        System.out.print("Введите категорию: ");
        String category = scanner.nextLine().trim();

        List<Tender> tenders = tenderService.findByCategory(category);

        printTenders(tenders);
    }

    // Фильтрует тендеры по минимальной и максимальной цене.
    private void filterByPriceRange() throws SQLException {

        System.out.println();
        System.out.println("--- ФИЛЬТРАЦИЯ ПО ДИАПАЗОНУ ЦЕН ---");

        BigDecimal minPrice = readBigDecimal(
                "Введите минимальную цену: "
        );

        BigDecimal maxPrice = readBigDecimal(
                "Введите максимальную цену: "
        );

        List<Tender> tenders = tenderService.findByPriceRange(
                minPrice,
                maxPrice
        );

        printTenders(tenders);
    }

    // Сортирует тендеры по начальной цене.
    private void sortByPrice() throws SQLException {

        System.out.println();
        System.out.println("--- СОРТИРОВКА ПО ЦЕНЕ ---");

        boolean ascending = readSortDirection();

        List<Tender> tenders = tenderService.findAllSortedByPrice(
                ascending
        );

        printTenders(tenders);
    }

    // Сортирует тендеры по сроку окончания.
    private void sortByDeadline() throws SQLException {

        System.out.println();
        System.out.println("--- СОРТИРОВКА ПО СРОКУ ОКОНЧАНИЯ ---");

        boolean ascending = readSortDirection();

        List<Tender> tenders = tenderService.findAllSortedByDeadline(
                ascending
        );

        printTenders(tenders);
    }

    // Редактирует данные существующего тендера.
    private void updateTender() throws SQLException {

        System.out.println();
        System.out.println("--- РЕДАКТИРОВАНИЕ ТЕНДЕРА ---");

        Long id = readLong("Введите ID тендера: ");

        Tender tender = tenderService.findById(id);

        System.out.println();
        System.out.println("Текущие данные тендера:");
        System.out.println(tender.getDisplayInfo());

        System.out.println();
        System.out.println("Введите новые данные.");

        System.out.print("Новое название: ");
        tender.setTitle(scanner.nextLine().trim());

        System.out.print("Новое описание: ");
        tender.setDescription(scanner.nextLine().trim());

        tender.setInitialPrice(
                readBigDecimal("Новая начальная цена: ")
        );

        System.out.print("Новая категория: ");
        tender.setCategory(scanner.nextLine().trim());

        tender.setDeadline(
                readDateTime(
                        "Новый срок окончания (например, 2027-01-30T18:00): "
                )
        );

        // Статус и заказчика здесь не меняем.
        // Для изменения статуса предусмотрен отдельный пункт меню.
        boolean updated = tenderService.update(tender);

        if (updated) {
            System.out.println("Тендер успешно обновлён!");
            System.out.println(tender.getDisplayInfo());
        } else {
            System.out.println("Не удалось обновить тендер.");
        }
    }

    // Изменяет статус тендера с учётом бизнес-правил сервиса.
    private void changeTenderStatus() throws SQLException {

        System.out.println();
        System.out.println("--- ИЗМЕНЕНИЕ СТАТУСА ТЕНДЕРА ---");

        Long id = readLong("Введите ID тендера: ");

        Tender tender = tenderService.findById(id);

        System.out.println();
        System.out.println("Текущий тендер:");
        System.out.println(tender.getDisplayInfo());

        System.out.println();
        System.out.println("Выберите новый статус:");

        TenderStatus newStatus = readTenderStatus();

        // Метод возвращает true, если изменение прошло успешно.
        boolean updated = tenderService.changeStatus(id, newStatus);

        if (updated) {
           System.out.println("Статус тендера успешно изменён!");

           // Повторно получаем тендер, чтобы показать обновлённые данные.
          Tender updatedTender = tenderService.findById(id);

          System.out.println(updatedTender.getDisplayInfo());

         } else {
           System.out.println("Не удалось изменить статус тендера.");
         }
    }   

    // Удаляет тендер по ID.
    private void deleteTender() throws SQLException {

        System.out.println();
        System.out.println("--- УДАЛЕНИЕ ТЕНДЕРА ---");

        Long id = readLong("Введите ID тендера: ");

        Tender tender = tenderService.findById(id);

        System.out.println();
        System.out.println("Вы собираетесь удалить тендер:");
        System.out.println(tender.getDisplayInfo());

        System.out.print("Вы действительно хотите удалить его? (да/нет): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("да")) {
            System.out.println("Удаление отменено.");
            return;
        }

        boolean deleted = tenderService.delete(id);

        if (deleted) {
            System.out.println("Тендер успешно удалён.");
        } else {
            System.out.println("Не удалось удалить тендер.");
        }
    }

    // Выводит список тендеров в консоль.
    private void printTenders(List<Tender> tenders) {

        if (tenders == null || tenders.isEmpty()) {
            System.out.println("Тендеры не найдены.");
            return;
        }

        System.out.println("Найдено тендеров: " + tenders.size());
        System.out.println("--------------------------------------");

        for (Tender tender : tenders) {
            System.out.println(tender.getDisplayInfo());
            System.out.println("--------------------------------------");
        }
    }

    // Считывает статус тендера.
    private TenderStatus readTenderStatus() {

        while (true) {

            System.out.println("1. DRAFT — черновик");
            System.out.println("2. PUBLISHED — опубликован");
            System.out.println("3. IN_PROGRESS — в процессе");
            System.out.println("4. COMPLETED — завершён");
            System.out.println("5. CANCELLED — отменён");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return TenderStatus.DRAFT;

                case "2":
                    return TenderStatus.PUBLISHED;

                case "3":
                    return TenderStatus.IN_PROGRESS;

                case "4":
                    return TenderStatus.COMPLETED;

                case "5":
                    return TenderStatus.CANCELLED;

                default:
                    System.out.println(
                            "Ошибка: выберите число от 1 до 5."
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

    // Считывает положительное число типа Long.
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

    // Считывает денежное значение.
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
                        "Цена должна быть больше нуля."
                );

            } catch (NumberFormatException e) {
                System.out.println(
                        "Ошибка: введите корректное число."
                );
            }
        }
    }

    // Считывает дату и время в формате ISO_LOCAL_DATE_TIME.
    private LocalDateTime readDateTime(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            try {
                return LocalDateTime.parse(value);

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Неверный формат даты. "
                                + "Пример правильного значения: "
                                + "2027-01-30T18:00"
                );
            }
        }
    }
}