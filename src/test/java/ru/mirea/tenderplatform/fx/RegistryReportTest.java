package ru.mirea.tenderplatform.fx;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.mirea.tenderplatform.model.*;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class RegistryReportTest {
    private Tender row(String title, String amount) {
        return new Tender(1L, title, "Описание", new BigDecimal(amount), "ИТ",
                LocalDateTime.now(), TenderStatus.DRAFT, 1L, null);
    }

    @Test void summaryCountsSelection() {
        assertTrue(RegistryReport.summary(List.of()).contains("Нет тендеров"));
        String report = RegistryReport.summary(List.of(row("А", "10"), row("Б", "20")));
        assertTrue(report.contains("Черновик — 2"));
        assertTrue(report.contains("Средняя цена — " + Presentation.money(new BigDecimal("15"))));
    }

    @Test void spreadsheetKeepsOrderAndNumericPrices(@TempDir Path dir) throws Exception {
        Path path = dir.resolve("export.xlsx");
        RegistryReport.write(path, List.of(row("Б", "12.55"), row("А", "10")), Map.of());
        try (var book = new XSSFWorkbook(path.toFile())) {
            var sheet = book.getSheetAt(0);
            assertEquals(2, sheet.getLastRowNum());
            assertEquals("Б", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals(12.55, sheet.getRow(1).getCell(3).getNumericCellValue());
        }
    }
}
