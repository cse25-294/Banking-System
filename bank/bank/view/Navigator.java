package bank.view;

import bank.controller.*;
import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.model.Account;
import bank.model.Customer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Screen switching + access to the controllers. Each screen is an .fxml file designed in Scene Builder;
 * the FXML loader creates the screen and its boundary class (the fx:controller), then we hand that class
 * the Navigator. Views talk ONLY to the business controllers handed out here.
 */
public class Navigator {
    private final Stage stage;
    private final LoginController loginController;
    private final RegistrationController registrationController;
    private final AccountController accountController;
    private final InterestController interestController;
    private Scene scene;

    public Navigator(Stage stage) {
        this.stage = stage;
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO(customerDAO);
        this.loginController = new LoginController(customerDAO);
        this.registrationController = new RegistrationController(customerDAO);
        this.accountController = new AccountController(accountDAO);
        this.interestController = new InterestController(accountDAO);
    }

    public LoginController login() { return loginController; }
    public RegistrationController registration() { return registrationController; }
    public AccountController accounts() { return accountController; }
    public InterestController interest() { return interestController; }

    public void showLogin() {
        show("LoginView.fxml", "Banking System - Login", (LoginView v) -> v.init(this));
    }
    public void showRegister() {
        show("RegisterView.fxml", "Banking System - Register", (RegisterView v) -> v.init(this));
    }
    public void showDashboard(Customer c) {
        show("DashboardView.fxml", "Banking System - " + c.getFullName(), (DashboardView v) -> v.init(this, c));
    }
    public void showAccount(Customer c, Account a) {
        show("AccountView.fxml", "Account " + a.getAccountNumber(), (AccountView v) -> v.init(this, c, a));
    }
    public void showOpenAccount(Customer c) {
        show("OpenAccountView.fxml", "Open a new account", (OpenAccountView v) -> v.init(this, c));
    }
    public void showInterest() {
        show("InterestView.fxml", "Bank Assistant - Monthly Interest", (InterestView v) -> v.init(this));
    }

    /** Loads /bank/view/<fxml>, gives its boundary class the data it needs, and puts it on the stage. */
    private <T> void show(String fxml, String title, Consumer<T> init) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/bank/view/" + fxml));
            Parent root = loader.load();
            T boundary = loader.getController();
            init.accept(boundary);
            if (scene == null) {
                scene = new Scene(root, 900, 620);
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.setTitle(title);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load screen " + fxml, e);
        }
    }
}
