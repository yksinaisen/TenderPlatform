package ru.mirea.tenderplatform.fx;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.mirea.tenderplatform.exception.BusinessException;
import ru.mirea.tenderplatform.model.*;
import ru.mirea.tenderplatform.service.TenderService;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class EditorController {
    @FXML private TextField title, category, price, time;
    @FXML private TextArea description;
    @FXML private ComboBox<User> customer;
    @FXML private ComboBox<TenderStatus> status;
    @FXML private DatePicker date;
    @FXML private Label error;
    private Tender original;

    void populate(Tender tender, Collection<User> users) {
        original = tender;
        customer.setConverter(Presentation.display(u -> Presentation.person(u) + " · " + u.getEmail()));
        customer.getItems().setAll(users.stream().filter(u -> u.getRole() == UserRole.CUSTOMER)
                .sorted(Comparator.comparing(User::getCompanyName)).toList());
        status.setConverter(Presentation.display(Presentation::label));
        if (tender == null) {
            status.getItems().add(TenderStatus.DRAFT);
            status.setValue(TenderStatus.DRAFT);
            status.setDisable(true);
            date.setValue(LocalDate.now().plusDays(7));
            time.setText("18:00");
            return;
        }
        title.setText(tender.getTitle());
        description.setText(tender.getDescription());
        category.setText(tender.getCategory());
        price.setText(tender.getInitialPrice().toPlainString());
        date.setValue(tender.getDeadline().toLocalDate());
        time.setText(tender.getDeadline().toLocalTime().toString());
        customer.getItems().stream().filter(u -> u.getId().equals(tender.getCustomerId()))
                .findFirst().ifPresent(customer::setValue);
        customer.setDisable(true);
        status.getItems().setAll(Arrays.stream(TenderStatus.values())
                .filter(s -> TenderService.canTransition(tender.getStatus(), s)).toList());
        status.setValue(tender.getStatus());
    }

    Tender read() {
        if (customer.getValue() == null) throw new BusinessException("Выберите заказчика");
        String amount = price.getText().strip().replace(',', '.');
        if (!amount.matches("[0-9]{1,13}([.][0-9]{1,2})?"))
            throw new BusinessException("Введите цену в рублях, например 12500,50");
        if (date.getValue() == null) throw new BusinessException("Выберите дату окончания");
        LocalDateTime deadline;
        try {
            deadline = date.getValue().atTime(LocalTime.parse(time.getText().strip()));
        } catch (DateTimeException e) {
            throw new BusinessException("Введите время от 00:00 до 23:59");
        }
        if (original != null && !deadline.equals(original.getDeadline()) && !deadline.isAfter(LocalDateTime.now()))
            throw new BusinessException("Новый срок окончания должен быть в будущем");
        return new Tender(original == null ? null : original.getId(), title.getText().strip(),
                description.getText().strip(), new BigDecimal(amount), category.getText().strip(),
                deadline, status.getValue(), customer.getValue().getId(), null);
    }

    void showError(String message) { error.setText(message); }
}
