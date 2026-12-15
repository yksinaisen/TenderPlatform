package ru.mirea.tenderplatform.fx;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

// Requires a desktop session and a populated KR1 database. Read-only.
class RegistryIT {
    @Test void loadBothViewsAndFilter() throws Exception {
        var done = new CompletableFuture<Void>();
        Platform.startup(() -> {
            try {
                var editor = new Scene(FXMLLoader.load(getClass().getResource("/editor.fxml")));
                editor.getRoot().applyCss();
                var loader = new FXMLLoader(getClass().getResource("/registry.fxml"));
                var scene = new Scene(loader.load(), 1180, 740);
                scene.getRoot().applyCss();
                TableView<?> table = (TableView<?>) loader.getNamespace().get("table");
                Label message = (Label) loader.getNamespace().get("message");
                message.textProperty().addListener((o, old, value) -> {
                    try {
                        assertEquals("Данные обновлены", value);
                        int size = table.getItems().size();
                        assertTrue(size > 0);
                        table.getSelectionModel().selectFirst();
                        assertFalse(((TextArea) loader.getNamespace().get("details")).getText().isBlank());
                        var search = (TextField) loader.getNamespace().get("query");
                        search.setText("NO_MATCH_7d2c49");
                        assertTrue(table.getItems().isEmpty());
                        search.clear();
                        assertEquals(size, table.getItems().size());
                        done.complete(null);
                    } catch (Throwable ex) { done.completeExceptionally(ex); }
                });
            } catch (Throwable ex) { done.completeExceptionally(ex); }
        });
        try { done.get(20, TimeUnit.SECONDS); }
        finally { Platform.exit(); }
    }
}
