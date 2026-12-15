package ru.mirea.tenderplatform.service;

import ru.mirea.tenderplatform.model.ApplicationStatus;
import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.model.TenderStatus;
import ru.mirea.tenderplatform.model.User;
import ru.mirea.tenderplatform.model.UserRole;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatisticsService {

    private final UserService userService;
    private final TenderService tenderService;
    private final TenderApplicationService applicationService;

    // Получаем сервисы, из которых будем загружать данные.
    public StatisticsService(
            UserService userService,
            TenderService tenderService,
            TenderApplicationService applicationService
    ) {
        this.userService = userService;
        this.tenderService = tenderService;
        this.applicationService = applicationService;
    }

    // Формирует полный текстовый отчёт со статистикой платформы.
    public String generateReport() throws SQLException {

        // Получаем актуальные данные из базы данных.
        List<User> users = userService.findAll();
        List<Tender> tenders = tenderService.findAll();
        List<TenderApplication> applications =
                applicationService.findAll();

        StringBuilder report = new StringBuilder();

        report.append("\n==========================================\n");
        report.append("       СТАТИСТИКА TENDER PLATFORM\n");
        report.append("==========================================\n");

        // Общая статистика пользователей.
        report.append("\n--- ПОЛЬЗОВАТЕЛИ ---\n");

        report.append("Всего пользователей: ")
                .append(users.size())
                .append("\n");

        long customersCount = users.stream()
                .filter(user -> user.getRole() == UserRole.CUSTOMER)
                .count();

        long participantsCount = users.stream()
                .filter(user -> user.getRole() == UserRole.PARTICIPANT)
                .count();

        report.append("Заказчиков: ")
                .append(customersCount)
                .append("\n");

        report.append("Участников: ")
                .append(participantsCount)
                .append("\n");

        // Статистика тендеров.
        report.append("\n--- ТЕНДЕРЫ ---\n");

        report.append("Всего тендеров: ")
                .append(tenders.size())
                .append("\n");

        // Группируем тендеры по статусам и подсчитываем количество.
        Map<TenderStatus, Long> tendersByStatus = tenders.stream()
                .collect(Collectors.groupingBy(
                        Tender::getStatus,
                        Collectors.counting()
                ));

        report.append("Распределение по статусам:\n");

        for (TenderStatus status : TenderStatus.values()) {

            long count = tendersByStatus.getOrDefault(status, 0L);

            report.append("  ")
                    .append(status)
                    .append(": ")
                    .append(count)
                    .append("\n");
        }

        // Рассчитываем среднюю начальную цену тендера.
        BigDecimal averageTenderPrice = calculateAverageTenderPrice(
                tenders
        );

        report.append("Средняя начальная цена тендера: ")
                .append(averageTenderPrice.toPlainString())
                .append("\n");

        // Статистика заявок.
        report.append("\n--- ЗАЯВКИ ---\n");

        report.append("Всего заявок: ")
                .append(applications.size())
                .append("\n");

        // Группируем заявки по статусам.
        Map<ApplicationStatus, Long> applicationsByStatus =
                applications.stream()
                        .collect(Collectors.groupingBy(
                                TenderApplication::getStatus,
                                Collectors.counting()
                        ));

        report.append("Распределение по статусам:\n");

        for (ApplicationStatus status : ApplicationStatus.values()) {

            long count = applicationsByStatus.getOrDefault(
                    status,
                    0L
            );

            report.append("  ")
                    .append(status)
                    .append(": ")
                    .append(count)
                    .append("\n");
        }

        // Рассчитываем среднюю цену предложения участников.
        BigDecimal averageProposalPrice =
                calculateAverageProposalPrice(applications);

        report.append("Средняя цена предложения: ")
                .append(averageProposalPrice.toPlainString())
                .append("\n");

        report.append("\n==========================================\n");

        return report.toString();
    }

    // Рассчитывает среднюю начальную цену всех тендеров.
    private BigDecimal calculateAverageTenderPrice(
            List<Tender> tenders
    ) {

        if (tenders.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPrice = tenders.stream()
                .map(Tender::getInitialPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalPrice.divide(
                BigDecimal.valueOf(tenders.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

    // Рассчитывает среднюю цену всех поданных заявок.
    private BigDecimal calculateAverageProposalPrice(
            List<TenderApplication> applications
    ) {

        if (applications.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPrice = applications.stream()
                .map(TenderApplication::getProposalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalPrice.divide(
                BigDecimal.valueOf(applications.size()),
                2,
                RoundingMode.HALF_UP
        );
    }
}