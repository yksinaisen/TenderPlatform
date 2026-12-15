package ru.mirea.tenderplatform.fx;

import javafx.util.StringConverter;
import ru.mirea.tenderplatform.model.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

final class Presentation {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    static String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("ru-RU")).format(value);
    }

    static String person(User user) {
        return user == null ? "Нет данных" : user.getCompanyName() + " · " + user.getFullName();
    }

    static String label(TenderStatus status) {
        return switch (status) {
            case DRAFT -> "Черновик";
            case PUBLISHED -> "Опубликован";
            case IN_PROGRESS -> "В работе";
            case COMPLETED -> "Завершён";
            case CANCELLED -> "Отменён";
        };
    }

    static <T> StringConverter<T> display(Function<T, String> format) {
        return new StringConverter<>() {
            public String toString(T value) { return value == null ? "" : format.apply(value); }
            public T fromString(String value) { throw new UnsupportedOperationException(); }
        };
    }
}
