package bank.view;

import bank.controller.AccountController;
import bank.controller.InterestController;
import bank.controller.LoginController;
import bank.database.AccountDAO;
import bank.database.CustomerDAO;
import bank.database.Database;
import bank.model.Customer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

public class Navigator extends Application {
    private Stage stage;
    private Scene scene;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final LoginController loginController = new LoginController(customerDAO);
    private final AccountController accountController = new AccountController(accountDAO);
    private final InterestController interestController = new InterestController();

    private Customer currentCustomer;

    @Override
    public void start(Stage primaryStage) {
        Database.init();
        this.stage = primaryStage;
        showLogin();
        stage.show();
    }

    public LoginController login() { return loginController; }
    public AccountController accounts() { return accountController; }
    public InterestController interest() { return interestController; }
    public Customer getCurrentCustomer() { return currentCustomer; }

    public void showLogin() {
        this.currentCustomer = null;
        show("LoginView.fxml", "Bank Login", (LoginView v) -> v.init(this));
    }

    public void showRegister() {
        show("RegisterView.fxml", "Create Customer Account", (RegisterView v) -> v.init(this));
    }

    public void showDashboard(Customer customer) {
        this.currentCustomer = customer;
        show("DashboardView.fxml", "Customer Dashboard - " + customer.getCustomerId(),
                (DashboardView v) -> v.init(this, customer));
    }

    private <T> void show(String fxml, String title, Consumer<T> init) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Navigator.class.getResource("/bank/view/" + fxml));
            Parent root = loader.load();
            T boundary = loader.getController();
            init.accept(boundary);
            if (scene == null) {
                scene = new Scene(root, 900, 620);
                scene.getStylesheets().add(Navigator.class.getResource("/style.css").toExternalForm());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.setTitle(title);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load screen " + fxml, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    public AccountDAO accountDAO() { return accountDAO; }
}
