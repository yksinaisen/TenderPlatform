package ru.mirea.tenderplatform.fx;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import ru.mirea.tenderplatform.exception.*;
import ru.mirea.tenderplatform.model.*;
import ru.mirea.tenderplatform.repository.*;
import ru.mirea.tenderplatform.service.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.*;
import java.util.stream.Collectors;
import static ru.mirea.tenderplatform.fx.Presentation.*;

public class RegistryController {
    @FXML private TableView<Tender> table;
    @FXML private TextField query;
    @FXML private ComboBox<TenderStatus> status;
    @FXML private ComboBox<String> category;
    @FXML private Label count, message;
    @FXML private TextArea details;
    @FXML private Button edit, delete;
    private final UserRepository users = new UserRepository();
    private final TenderService service = new TenderService(new TenderRepository(), users);
    private final ObservableList<Tender> rows = FXCollections.observableArrayList();
    private final FilteredList<Tender> filtered = new FilteredList<>(rows);
    private Map<Long,User> people = Map.of();
    private Map<Long,List<TenderApplication>> proposals = Map.of();

    @FXML private void initialize() {
        column("Тендер", 260, Tender::getTitle, Function.identity());
        column("Статус", 145, t -> label(t.getStatus()), Function.identity());
        column("Категория", 155, Tender::getCategory, Function.identity());
        column("Начальная цена", 175, Tender::getInitialPrice, Presentation::money);
        column("Приём до", 160, Tender::getDeadline, DATE::format);
        column("Заказчик", 190, this::owner, Function.identity());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        SortedList<Tender> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.getSelectionModel().selectedItemProperty().addListener((o, old, t) -> select(t));
        select(null);
        status.setConverter(display(Presentation::label));
        status.getItems().addAll(TenderStatus.values());
        query.textProperty().addListener(o -> filter());
        status.valueProperty().addListener(o -> filter());
        category.valueProperty().addListener(o -> filter());
        refresh();
    }

    private <T> void column(String name, int width, Function<Tender,T> value, Function<T,String> format) {
        TableColumn<Tender,T> column = new TableColumn<>(name);
        column.setPrefWidth(width);
        column.setMinWidth(115);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
        column.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                String text = empty || item == null ? null : format.apply(item);
                setText(text);
                setTooltip(text == null ? null : new Tooltip(text));
            }
        });
        table.getColumns().add(column);
    }

    private String owner(Tender t) { return person(people.get(t.getCustomerId())); }

    private void select(Tender t) {
        boolean locked = t == null || t.getStatus() == TenderStatus.COMPLETED || t.getStatus() == TenderStatus.CANCELLED;
        edit.setDisable(locked);
        var bids = t == null ? List.<TenderApplication>of() : proposals.getOrDefault(t.getId(), List.of());
        delete.setDisable(locked || !bids.isEmpty());
        if (t == null) {
            details.clear();
            return;
        }
        var text = new StringBuilder(t.getTitle()).append("  •  ").append(owner(t))
                .append("\n").append(t.getDescription()).append("\nПредложений — ").append(bids.size());
        if (locked) text.append("   ·   Тендер закрыт для изменений");
        else if (!bids.isEmpty()) text.append("   ·   Удаление недоступно при наличии заявок");
        for (var bid : bids) {
            String state = switch (bid.getStatus()) {
                case SUBMITTED -> "Подана";
                case ACCEPTED -> "Принята";
                case REJECTED -> "Отклонена";
                case WITHDRAWN -> "Отозвана";
            };
            text.append("\n").append(person(people.get(bid.getParticipantId()))).append("  •  ")
                    .append(money(bid.getProposalPrice())).append("  •  ").append(state)
                    .append("  ").append(Objects.toString(bid.getMessage(), ""));
        }
        details.setText(text.toString());
    }

    private void filter() {
        String q = query.getText().strip().toLowerCase(Locale.ROOT);
        filtered.setPredicate(t -> (status.getValue() == null || t.getStatus() == status.getValue())
                && (category.getValue() == null || category.getValue().equals(t.getCategory()))
                && String.join(" ", t.getTitle(), t.getDescription(), owner(t), t.getCategory())
                    .toLowerCase(Locale.ROOT).contains(q));
        count.setText("Показано " + filtered.size() + " из " + rows.size());
    }

    @FXML private void reset() {
        query.clear();
        status.setValue(null);
        category.setValue(null);
    }

    private record Data(List<Tender> tenders, Map<Long,User> people, Map<Long,List<TenderApplication>> bids) {}

    @FXML private void refresh() {
        Tender selected = table.getSelectionModel().getSelectedItem();
        load(selected == null ? null : selected.getId(), "Данные обновлены");
    }

    private void load(Long id, String result) {
        message.setText("Загрузка…");
        run(() -> new Data(service.findAll(),
                users.findAll().stream().collect(Collectors.toMap(User::getId, Function.identity())),
                new TenderApplicationRepository().findAll().stream()
                        .collect(Collectors.groupingBy(TenderApplication::getTenderId))), data -> {
            table.getSelectionModel().clearSelection();
            people = data.people();
            proposals = data.bids();
            String previous = category.getValue();
            category.getItems().setAll(data.tenders().stream().map(Tender::getCategory).distinct().sorted().toList());
            category.setValue(category.getItems().contains(previous) ? previous : null);
            rows.setAll(data.tenders());
            filter();
            if (id != null) filtered.stream().filter(t -> id.equals(t.getId())).findFirst().ifPresent(t -> {
                table.getSelectionModel().select(t);
                table.scrollTo(t);
            });
            message.setText(result);
        });
    }

    @FXML private void create() { open(null); }
    @FXML private void edit() { open(table.getSelectionModel().getSelectedItem()); }

    private void open(Tender original) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/editor.fxml"));
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(table.getScene().getWindow());
        dialog.setTitle(original == null ? "Новый тендер" : "Изменение тендера");
        var pane = dialog.getDialogPane();
        try {
            pane.setContent(loader.load());
        } catch (IOException e) {
            failure(e);
            return;
        }
        EditorController form = loader.getController();
        form.populate(original, people.values());
        var save = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(save, ButtonType.CANCEL);
        pane.lookupButton(save).addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            try {
                Tender draft = form.read();
                pane.setDisable(true);
                dialog.setOnCloseRequest(e -> { if (pane.isDisabled()) e.consume(); });
                background(() -> {
                    if (original == null) return service.create(draft);
                    if (!service.update(draft)) throw new BusinessException("Тендер уже удалён");
                    return draft;
                }, saved -> {
                    pane.setDisable(false);
                    dialog.close();
                    reset();
                    load(saved.getId(), "Тендер сохранён");
                }, e -> {
                    pane.setDisable(false);
                    form.showError(explain(e));
                    dialog.getDialogPane().getScene().getWindow().sizeToScene();
                });
            } catch (BusinessException e) {
                form.showError(e.getMessage());
                pane.getScene().getWindow().sizeToScene();
            }
        });
        dialog.showAndWait();
    }

    @FXML private void delete() {
        Tender t = table.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Восстановить запись будет невозможно.");
        confirm.initOwner(table.getScene().getWindow());
        confirm.setHeaderText("Удалить тендер «" + t.getTitle() + "»?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
            run(() -> service.delete(t.getId()), ok -> load(null, ok ? "Тендер удалён" : "Запись уже удалена"));
    }

    @FXML private void statistics() {
        Alert report = new Alert(Alert.AlertType.INFORMATION, RegistryReport.summary(filtered));
        report.setHeaderText("Статистика по текущей выборке");
        report.setTitle("Статистика");
        report.initOwner(table.getScene().getWindow());
        report.showAndWait();
    }

    @FXML private void export() {
        if (filtered.isEmpty()) {
            message.setText("Нет данных для экспорта. Проверьте фильтры.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("Тендеры.xlsx");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel", "*.xlsx"));
        File file = chooser.showSaveDialog(table.getScene().getWindow());
        if (file == null) return;
        var snapshot = List.copyOf(table.getItems());
        run(() -> {
            RegistryReport.write(file.toPath(), snapshot, people);
            return file;
        }, saved -> message.setText("Сохранено в " + saved));
    }

    private <T> void run(Callable<T> work, Consumer<T> success) {
        var root = table.getParent();
        root.setDisable(true);
        background(work, value -> {
            root.setDisable(false);
            success.accept(value);
        }, error -> {
            root.setDisable(false);
            failure(error);
        });
    }

    private <T> void background(Callable<T> work, Consumer<T> success, Consumer<Throwable> fail) {
        Task<T> task = new Task<>() {
            @Override protected T call() throws Exception { return work.call(); }
        };
        task.setOnSucceeded(e -> success.accept(task.getValue()));
        task.setOnFailed(e -> fail.accept(task.getException()));
        Thread.startVirtualThread(task);
    }

    private String explain(Throwable error) {
        if (error instanceof BusinessException || error instanceof EntityNotFoundException) return error.getMessage();
        System.getLogger(getClass().getName()).log(System.Logger.Level.ERROR, "Ошибка операции", error);
        if (error instanceof SQLException sql) return switch (sql.getSQLState()) {
            case "23503" -> "Проверьте заказчика и связанные заявки. Обновите список.";
            case "23514" -> "Проверьте цену и срок окончания. Срок должен быть позже даты создания.";
            case "28P01" -> "Проверьте имя пользователя и пароль PostgreSQL.";
            case null, default -> "Проверьте подключение к PostgreSQL и наличие таблиц КР №1.";
        };
        if (error instanceof IOException) return "Не удалось открыть файл. Проверьте путь и права доступа.";
        return "Не удалось выполнить операцию. Обновите список и повторите попытку.";
    }

    private void failure(Throwable error) {
        message.setText("Ошибка операции");
        Alert alert = new Alert(Alert.AlertType.ERROR, explain(error));
        alert.setHeaderText("Операция не выполнена");
        alert.showAndWait();
    }
}
