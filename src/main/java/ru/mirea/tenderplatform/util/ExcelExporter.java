package ru.mirea.tenderplatform.util;

import ru.mirea.tenderplatform.model.Tender;
import ru.mirea.tenderplatform.model.TenderApplication;
import ru.mirea.tenderplatform.model.User;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelExporter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Экспортирует пользователей, тендеры и заявки в один Excel-файл.
    public static void exportToExcel(
            List<User> users,
            List<Tender> tenders,
            List<TenderApplication> applications,
            String filePath
    ) throws IOException {

        // Создаём новую рабочую книгу Excel.
        try (Workbook workbook = new XSSFWorkbook()) {

            // Создаём общий стиль для заголовков.
            CellStyle headerStyle = createHeaderStyle(workbook);

            // Создаём три листа.
            createUsersSheet(workbook, users, headerStyle);
            createTendersSheet(workbook, tenders, headerStyle);
            createApplicationsSheet(workbook, applications, headerStyle);

            // Получаем путь к файлу.
            Path path = Path.of(filePath);

            // Создаём родительские папки, если их ещё нет.
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            // Записываем рабочую книгу в файл.
            try (OutputStream outputStream =
                         Files.newOutputStream(path)) {

                workbook.write(outputStream);
            }
        }
    }

    // Создаёт лист с информацией о пользователях.
    private static void createUsersSheet(
            Workbook workbook,
            List<User> users,
            CellStyle headerStyle
    ) {

        Sheet sheet = workbook.createSheet("Пользователи");

        String[] headers = {
                "ID",
                "ФИО",
                "Email",
                "Телефон",
                "Компания",
                "Роль",
                "Дата регистрации"
        };

        createHeaderRow(sheet, headers, headerStyle);

        int rowIndex = 1;

        for (User user : users) {

            Row row = sheet.createRow(rowIndex++);

            setCellValue(row, 0, user.getId());
            setCellValue(row, 1, user.getFullName());
            setCellValue(row, 2, user.getEmail());
            setCellValue(row, 3, user.getPhone());
            setCellValue(row, 4, user.getCompanyName());
            setCellValue(row, 5, user.getRole());
            setCellValue(row, 6, formatDate(user.getCreatedAt()));
        }

        autoSizeColumns(sheet, headers.length);
    }

    // Создаёт лист с информацией о тендерах.
    private static void createTendersSheet(
            Workbook workbook,
            List<Tender> tenders,
            CellStyle headerStyle
    ) {

        Sheet sheet = workbook.createSheet("Тендеры");

        String[] headers = {
                "ID",
                "Название",
                "Описание",
                "Начальная цена",
                "Категория",
                "Срок окончания",
                "Статус",
                "ID заказчика",
                "Дата создания"
        };

        createHeaderRow(sheet, headers, headerStyle);

        int rowIndex = 1;

        for (Tender tender : tenders) {

            Row row = sheet.createRow(rowIndex++);

            setCellValue(row, 0, tender.getId());
            setCellValue(row, 1, tender.getTitle());
            setCellValue(row, 2, tender.getDescription());
            setCellValue(row, 3, tender.getInitialPrice());
            setCellValue(row, 4, tender.getCategory());
            setCellValue(row, 5, formatDate(tender.getDeadline()));
            setCellValue(row, 6, tender.getStatus());
            setCellValue(row, 7, tender.getCustomerId());
            setCellValue(row, 8, formatDate(tender.getCreatedAt()));
        }

        autoSizeColumns(sheet, headers.length);
    }

    // Создаёт лист с информацией о заявках.
    private static void createApplicationsSheet(
            Workbook workbook,
            List<TenderApplication> applications,
            CellStyle headerStyle
    ) {

        Sheet sheet = workbook.createSheet("Заявки");

        String[] headers = {
                "ID",
                "ID тендера",
                "ID участника",
                "Цена предложения",
                "Сообщение",
                "Статус",
                "Дата подачи"
        };

        createHeaderRow(sheet, headers, headerStyle);

        int rowIndex = 1;

        for (TenderApplication application : applications) {

            Row row = sheet.createRow(rowIndex++);

            setCellValue(row, 0, application.getId());
            setCellValue(row, 1, application.getTenderId());
            setCellValue(row, 2, application.getParticipantId());
            setCellValue(row, 3, application.getProposalPrice());
            setCellValue(row, 4, application.getMessage());
            setCellValue(row, 5, application.getStatus());
            setCellValue(row, 6, formatDate(application.getCreatedAt()));
        }

        autoSizeColumns(sheet, headers.length);
    }

    // Создаёт строку с названиями столбцов.
    private static void createHeaderRow(
            Sheet sheet,
            String[] headers,
            CellStyle headerStyle
    ) {

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {

            Cell cell = headerRow.createCell(i);

            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Закрепляем строку заголовков при прокрутке.
        sheet.createFreezePane(0, 1);
    }

    // Создаёт стиль заголовков таблицы.
    private static CellStyle createHeaderStyle(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 11);

        style.setFont(font);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        style.setWrapText(true);

        return style;
    }

    // Записывает значение в ячейку с учётом типа данных.
    private static void setCellValue(
            Row row,
            int columnIndex,
            Object value
    ) {

        Cell cell = row.createCell(columnIndex);

        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Long number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Integer number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof BigDecimal number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Enum<?> enumValue) {
            cell.setCellValue(enumValue.name());
        } else {
            cell.setCellValue(value.toString());
        }
    }

    // Преобразует дату и время в строку.
    private static String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "";
        }

        return dateTime.format(DATE_FORMAT);
    }

    // Автоматически подбирает ширину столбцов.
    private static void autoSizeColumns(
            Sheet sheet,
            int numberOfColumns
    ) {

        for (int i = 0; i < numberOfColumns; i++) {

            sheet.autoSizeColumn(i);

            // Ограничиваем максимальную ширину столбца.
            if (sheet.getColumnWidth(i) > 15000) {
                sheet.setColumnWidth(i, 15000);
            }
        }
    }
}
