package bank.view;

import bank.model.BankException;
import bank.model.Customer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Boundary class for RegisterView.fxml: customer registration form. */
public class RegisterView {
    @FXML private TextField firstField;
    @FXML private TextField surnameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private Label message;

    private Navigator nav;

    void init(Navigator nav) { this.nav = nav; }

    @FXML
    private void onCreate() {
        try {
            Customer c = nav.registration().register(firstField.getText(), surnameField.getText(),
                    addressField.getText(), phoneField.getText(), passwordField.getText(), confirmField.getText());
            Ui.info("Registration successful", "Welcome, " + c.getFullName() + "!\n\nYour customer ID is "
                    + c.getCustomerId() + ".\nUse it to log in.");
            nav.showLogin();
        } catch (BankException ex) {
            Ui.showError(message, ex.getMessage());
        }
    }

    @FXML private void onBack() { nav.showLogin(); }
}
