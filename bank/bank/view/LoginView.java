package bank.view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Boundary class for LoginView.fxml: reads the fields, passes them to the controller. No business logic. */
public class LoginView {
    @FXML private TextField idField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;

    private Navigator nav;

    void init(Navigator nav) { this.nav = nav; }

    @FXML
    private void onLogin() {
        nav.login().login(idField.getText(), passwordField.getText(),
                nav::showDashboard,                                                  // ShowDashboard
                msg -> { passwordField.clear(); Ui.showError(message, msg); });      // showError
    }

    @FXML private void onRegister() { nav.showRegister(); }
    @FXML private void onStaff() { nav.showInterest(); }
}
