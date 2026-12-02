package bank.view;

import bank.database.Database;
import bank.model.Customer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterView {
    @FXML private TextField customerIdField;
    @FXML private TextField fullNameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private Navigator nav;

    public void init(Navigator nav) {
        this.nav = nav;
        if (errorLabel != null) errorLabel.setText("");
    }

    @FXML
    private void onRegister() {
        String id = customerIdField.getText() == null ? "" : customerIdField.getText().trim().toUpperCase();
        String name = fullNameField.getText() == null ? "" : fullNameField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        if (id.isEmpty() || name.isEmpty() || pass.length() < 4) {
            errorLabel.setText("Enter ID, full name, and a password (min 4 chars).");
            return;
        }
        String sql = "INSERT INTO customers (customer_id, password_hash, full_name) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, Customer.hashPassword(pass));
            ps.setString(3, name);
            ps.executeUpdate();
            nav.showLogin();
        } catch (SQLException e) {
            errorLabel.setText("Customer ID already exists or invalid input.");
        }
    }

    @FXML
    private void onBackToLogin() {
        nav.showLogin();
    }
}
