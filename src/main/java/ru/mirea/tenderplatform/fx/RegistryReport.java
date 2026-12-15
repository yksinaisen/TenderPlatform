package ru.mirea.tenderplatform.fx;

import java.io.IOException;
import java.math.*;
import java.nio.file.*;
import java.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ru.mirea.tenderplatform.model.*;
import static ru.mirea.tenderplatform.fx.Presentation.*;

final class RegistryReport {
    static String summary(List<Tender> rows) {
        if (rows.isEmpty()) return "Нет тендеров по заданным условиям.";
        var prices = rows.stream().map(Tender::getInitialPrice).sorted().toList();
        var sum = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        var average = sum.divide(BigDecimal.valueOf(rows.size()), 2, RoundingMode.HALF_UP);
        var text = new StringBuilder("Всего тендеров — " + rows.size());
        for (var status : TenderStatus.values()) {
            text.append("\n").append(label(status)).append(" — ")
                    .append(rows.stream().filter(t -> t.getStatus() == status).count());
        }
        return text + "\n\nСумма начальных цен — " + money(sum)
                + "\nСредняя цена — " + money(average)
                + "\nМинимум — " + money(prices.getFirst())
                + "\nМаксимум — " + money(prices.getLast());
    }

    static void write(Path path, List<Tender> rows, Map<Long,User> people) throws IOException {
        try (var book = new XSSFWorkbook()) {
            var sheet = book.createSheet("Тендеры");
            var header = sheet.createRow(0);
            String[] names = {"Тендер", "Статус", "Категория", "Начальная цена, ₽", "Приём до", "Заказчик", "Описание"};
            int[] widths = {40,20,25,24,24,45,65};
            for (int i = 0; i < names.length; i++) {
                header.createCell(i).setCellValue(names[i]);
                sheet.setColumnWidth(i, widths[i] * 256);
            }
            sheet.createFreezePane(0, 1);
            var amount = book.createCellStyle();
            amount.setDataFormat(book.createDataFormat().getFormat("#,##0.00"));
            var date = book.createCellStyle();
            date.setDataFormat(book.createDataFormat().getFormat("dd.mm.yyyy hh:mm"));
            for (Tender t : rows) {
                var row = sheet.createRow(sheet.getLastRowNum() + 1);
                row.createCell(0).setCellValue(t.getTitle());
                row.createCell(1).setCellValue(label(t.getStatus()));
                row.createCell(2).setCellValue(t.getCategory());
                row.createCell(3).setCellValue(t.getInitialPrice().doubleValue());
                row.getCell(3).setCellStyle(amount);
                row.createCell(4).setCellValue(t.getDeadline());
                row.getCell(4).setCellStyle(date);
                row.createCell(5).setCellValue(person(people.get(t.getCustomerId())));
                row.createCell(6).setCellValue(t.getDescription());
            }
            try (var out = Files.newOutputStream(path)) { book.write(out); }
        }
    }
}
