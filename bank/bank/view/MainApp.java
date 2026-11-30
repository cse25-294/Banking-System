package bank.view;

import bank.controller.AccountController;
import bank.controller.RegistrationController;
import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.Database;
import bank.util.SampleData;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX entry point: opens the database, loads sample data on first run, shows the login screen. */
public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        Database.init(System.getProperty("bank.db.url", Database.DEFAULT_URL));
        CustomerDAO customerDAO = new CustomerDAO();
        SampleData.seedIfEmpty(customerDAO, new RegistrationController(customerDAO),
                new AccountController(new AccountDAO(customerDAO)));

        Navigator nav = new Navigator(stage);
        nav.showLogin();
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        stage.show();
    }

    @Override
    public void stop() { Database.close(); }
}
