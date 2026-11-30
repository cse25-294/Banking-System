package bank.view;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;

/** Small presentation helpers shared by the views (formatting only - no business rules). */
final class Ui {
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() {}

    static String money(double v) { return String.format(Locale.US, "BWP %,.2f", v); }

    /** Tells a table column (declared in the .fxml file) which text to show for each row object. */
    static <T> void bind(TableColumn<T, String> column, Function<T, String> text) {
        column.setCellValueFactory(cell -> new SimpleStringProperty(text.apply(cell.getValue())));
    }

    static void info(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(message);
        a.showAndWait();
    }

    static void showError(Label target, String message) {
        target.getStyleClass().remove("success");
        if (!target.getStyleClass().contains("error")) target.getStyleClass().add("error");
        target.setText(message);
    }

    static void showSuccess(Label target, String message) {
        target.getStyleClass().remove("error");
        if (!target.getStyleClass().contains("success")) target.getStyleClass().add("success");
        target.setText(message);
    }
}
