package bank.view;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;

public final class Ui {
    private Ui() {}

    public static void showError(Label label, String message) {
        if (label != null) {
            label.setText(message);
            label.setStyle("-fx-text-fill: #c62828;");
        }
    }

    public static void showInfo(Label label, String message) {
        if (label != null) {
            label.setText(message);
            label.setStyle("-fx-text-fill: #2e7d32;");
        }
    }

    public static void alertError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
