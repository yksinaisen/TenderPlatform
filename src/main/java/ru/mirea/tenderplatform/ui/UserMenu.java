package ru.mirea.tenderplatform.ui;

import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;
import ru.mirea.tenderplatform.service.UserService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class UserMenu {

    private final UserService userService;
    private final Scanner scanner;

    // Получаем сервис пользователей и общий объект Scanner.
    public UserMenu(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    // Запускает меню управления пользователями.
    public void show() {

        while (true) {

            System.out.println();
            System.out.println("======================================");
            System.out.println("       УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ");
            System.out.println("======================================");
            System.out.println("1. Зарегистрировать пользователя");
            System.out.println("2. Показать всех пользователей");
            System.out.println("3. Найти пользователя по ID");
            System.out.println("4. Найти пользователя по Email");
            System.out.println("5. Поиск по имени или компании");
            System.out.println("6. Фильтрация по роли");
            System.out.println("7. Сортировка по имени");
            System.out.println("8. Редактировать пользователя");
            System.out.println("9. Удалить пользователя");
            System.out.println("0. Вернуться в главное меню");
            System.out.println("======================================");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> registerUser();
                    case "2" -> showAllUsers();
                    case "3" -> findUserById();
                    case "4" -> findUserByEmail();
                    case "5" -> searchUsers();
                    case "6" -> filterUsersByRole();
                    case "7" -> sortUsersByName();
                    case "8" -> updateUser();
                    case "9" -> deleteUser();
                    case "0" -> {
                        System.out.println("Возвращение в главное меню...");
                        return;
                    }
                    default -> System.out.println(
                            "Ошибка: выберите существующий пункт меню."
                    );
                }
            } catch (SQLException e) {
                System.out.println("Ошибка работы с базой данных: "
                        + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
            System.out.println("Нажмите Enter, чтобы продолжить...");
            scanner.nextLine();
        }
    }

    // Регистрирует нового пользователя.
    private void registerUser() throws SQLException {

        System.out.println();
        System.out.println("--- РЕГИСТРАЦИЯ ПОЛЬЗОВАТЕЛЯ ---");

        System.out.print("Введите ФИО: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Введите Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Введите телефон (можно оставить пустым): ");
        String phone = scanner.nextLine().trim();

        System.out.print("Введите название компании: ");
        String companyName = scanner.nextLine().trim();

        UserRole role = readRole();

        User user = new User(
                null,
                fullName,
                email,
                phone,
                companyName,
                role,
                null
        );

        User createdUser = userService.register(user);

        System.out.println();
        System.out.println("Пользователь успешно зарегистрирован!");
        System.out.println(createdUser.getDisplayInfo());
    }

    // Выводит список всех пользователей.
    private void showAllUsers() throws SQLException {

        System.out.println();
        System.out.println("--- СПИСОК ПОЛЬЗОВАТЕЛЕЙ ---");

        List<User> users = userService.findAll();

        printUsers(users);
    }

    // Ищет пользователя по ID.
    private void findUserById() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ПОЛЬЗОВАТЕЛЯ ПО ID ---");

        Long id = readLong("Введите ID пользователя: ");

        User user = userService.findById(id);

        System.out.println();
        System.out.println("Найден пользователь:");
        System.out.println(user.getDisplayInfo());
    }

    // Ищет пользователя по электронной почте.
    private void findUserByEmail() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ПО EMAIL ---");

        System.out.print("Введите Email: ");
        String email = scanner.nextLine().trim();

        User user = userService.findByEmail(email);

        System.out.println();
        System.out.println("Найден пользователь:");
        System.out.println(user.getDisplayInfo());
    }

    // Ищет пользователей по имени или названию компании.
    private void searchUsers() throws SQLException {

        System.out.println();
        System.out.println("--- ПОИСК ПО ИМЕНИ ИЛИ КОМПАНИИ ---");

        System.out.print("Введите поисковый запрос: ");
        String query = scanner.nextLine().trim();

        List<User> users = userService.searchByNameOrCompany(query);

        printUsers(users);
    }

    // Фильтрует пользователей по роли.
    private void filterUsersByRole() throws SQLException {

        System.out.println();
        System.out.println("--- ФИЛЬТРАЦИЯ ПО РОЛИ ---");

        UserRole role = readRole();

        List<User> users = userService.findByRole(role);

        System.out.println("Пользователи с ролью " + role + ":");

        printUsers(users);
    }

    // Сортирует пользователей по имени.
    private void sortUsersByName() throws SQLException {

        System.out.println();
        System.out.println("--- СОРТИРОВКА ПО ИМЕНИ ---");

        List<User> users = userService.findAllSortedByName();

        printUsers(users);
    }

    // Редактирует данные существующего пользователя.
    private void updateUser() throws SQLException {

        System.out.println();
        System.out.println("--- РЕДАКТИРОВАНИЕ ПОЛЬЗОВАТЕЛЯ ---");

        Long id = readLong("Введите ID пользователя: ");

        User user = userService.findById(id);

        System.out.println();
        System.out.println("Текущие данные:");
        System.out.println(user.getDisplayInfo());

        System.out.println();
        System.out.println("Введите новые данные.");

        System.out.print("Новое ФИО: ");
        user.setFullName(scanner.nextLine().trim());

        System.out.print("Новый Email: ");
        user.setEmail(scanner.nextLine().trim());

        System.out.print("Новый телефон: ");
        user.setPhone(scanner.nextLine().trim());

        System.out.print("Новая компания: ");
        user.setCompanyName(scanner.nextLine().trim());

        // Роль пользователя не изменяем.
        boolean updated = userService.update(user);

        if (updated) {
            System.out.println("Данные пользователя успешно обновлены!");
            System.out.println(user.getDisplayInfo());
        } else {
            System.out.println("Не удалось обновить пользователя.");
        }
    }

    // Удаляет пользователя по ID.
    private void deleteUser() throws SQLException {

        System.out.println();
        System.out.println("--- УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ ---");

        Long id = readLong("Введите ID пользователя: ");

        User user = userService.findById(id);

        System.out.println();
        System.out.println("Вы собираетесь удалить пользователя:");
        System.out.println(user.getDisplayInfo());

        System.out.print("Вы действительно хотите удалить его? (да/нет): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("да")) {
            System.out.println("Удаление отменено.");
            return;
        }

        boolean deleted = userService.delete(id);

        if (deleted) {
            System.out.println("Пользователь успешно удалён.");
        } else {
            System.out.println("Не удалось удалить пользователя.");
        }
    }

    // Выводит список пользователей в консоль.
    private void printUsers(List<User> users) {

        if (users == null || users.isEmpty()) {
            System.out.println("Пользователи не найдены.");
            return;
        }

        System.out.println("Найдено пользователей: " + users.size());
        System.out.println("--------------------------------------");

        for (User user : users) {
            System.out.println(user.getDisplayInfo());
            System.out.println("--------------------------------------");
        }
    }

    // Считывает и проверяет роль пользователя.
    private UserRole readRole() {

        while (true) {

            System.out.println();
            System.out.println("Выберите роль пользователя:");
            System.out.println("1. CUSTOMER — заказчик");
            System.out.println("2. PARTICIPANT — участник");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return UserRole.CUSTOMER;

                case "2":
                    return UserRole.PARTICIPANT;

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
}
