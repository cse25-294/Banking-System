package bank.view;

import bank.model.Account;
import bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;

/** Boundary class for DashboardView.fxml: the customer's accounts and total balance. */
public class DashboardView {
    @FXML private Label welcomeLabel;
    @FXML private Label idLabel;
    @FXML private Label totalLabel;
    @FXML private Label message;
    @FXML private TableView<Account> accountTable;
    @FXML private TableColumn<Account, String> colNumber;
    @FXML private TableColumn<Account, String> colType;
    @FXML private TableColumn<Account, String> colBranch;
    @FXML private TableColumn<Account, String> colOpened;
    @FXML private TableColumn<Account, String> colBalance;
    @FXML private Button manageButton;

    private Navigator nav;
    private Customer customer;

    /** Runs automatically right after the FXML file is loaded (before init). Pure screen set-up. */
    @FXML
    private void initialize() {
        Ui.bind(colNumber, Account::getAccountNumber);
        Ui.bind(colType, Account::getAccountType);
        Ui.bind(colBranch, Account::getBranch);
        Ui.bind(colOpened, a -> a.getDateOpened().toString());
        Ui.bind(colBalance, a -> Ui.money(a.getBalance()));
        manageButton.disableProperty().bind(accountTable.getSelectionModel().selectedItemProperty().isNull());
    }

    void init(Navigator nav, Customer customer) {
        this.nav = nav;
        this.customer = customer;
        welcomeLabel.setText("Welcome, " + customer.getFullName());
        idLabel.setText("Customer ID: " + customer.getCustomerId());
        try {
            accountTable.setItems(FXCollections.observableArrayList(nav.accounts().getAccounts(customer)));
            totalLabel.setText(Ui.money(nav.accounts().getTotalBalance(customer)));
        } catch (RuntimeException ex) {
            Ui.showError(message, "Could not load your accounts: " + ex.getMessage());
        }
    }

    @FXML private void onOpenAccount() { nav.showOpenAccount(customer); }
    @FXML private void onManage() { nav.showAccount(customer, accountTable.getSelectionModel().getSelectedItem()); }
    @FXML private void onLogout() { nav.showLogin(); }

    @FXML
    private void onTableClicked(MouseEvent e) {
        if (e.getClickCount() == 2 && accountTable.getSelectionModel().getSelectedItem() != null)
            onManage();
    }
}
