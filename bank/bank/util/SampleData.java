package bank.util;

import bank.controller.AccountController;
import bank.controller.RegistrationController;
import bank.dao.CustomerDAO;
import bank.model.AccountType;
import bank.model.Customer;

/** Inserts 10 sample customers (with accounts and transactions) the first time the app starts. */
public final class SampleData {
    public static final String PASSWORD = "Password1";

    private SampleData() {}

    // first, surname, address, phone, savings, investment, cheque, employer, employer address (0 = no such account)
    private static final Object[][] ROWS = {
        {"Kabo", "Mokgosi", "Plot 1021, Phakalane, Gaborone", "71234501", 2500.0, 5000.0, 12000.0, "Choppies Enterprises", "Plot 20, Broadhurst, Gaborone"},
        {"Neo", "Seretse", "Plot 77, Block 8, Gaborone", "72345602", 1800.0, 0.0, 0.0, "", ""},
        {"Thato", "Molefe", "Plot 340, Tlokweng", "73456703", 0.0, 1500.0, 8500.0, "Botswana Power Corporation", "Plot 9, Main Mall, Gaborone"},
        {"Lorato", "Kgosi", "Plot 58, Mogoditshane", "74567804", 3200.0, 0.0, 15000.0, "First National Bank Botswana", "Plot 54264, CBD, Gaborone"},
        {"Tumelo", "Sebego", "Plot 12, Francistown", "75678905", 900.0, 2000.0, 0.0, "", ""},
        {"Boitumelo", "Phiri", "Plot 233, Maun", "76789006", 0.0, 0.0, 6400.0, "Maun General Hospital", "Plot 5, Maun"},
        {"Kagiso", "Ditshwanelo", "Plot 804, Lobatse", "77890107", 4100.0, 3000.0, 9800.0, "Botswana Railways", "Plot 3, Lobatse"},
        {"Mpho", "Tau", "Plot 6, Palapye", "71901208", 650.0, 0.0, 0.0, "", ""},
        {"Onkabetse", "Moalosi", "Plot 91, Serowe", "72012309", 0.0, 7500.0, 11250.0, "Serowe Teaching Hospital", "Plot 15, Serowe"},
        {"Naledi", "Mmusi", "Plot 450, Kasane", "73123410", 5200.0, 1000.0, 0.0, "", ""},
    };

    public static void seedIfEmpty(CustomerDAO customerDAO, RegistrationController registration, AccountController accounts) {
        if (customerDAO.count() > 0) return;
        for (Object[] r : ROWS) {
            Customer c = registration.register((String) r[0], (String) r[1], (String) r[2], (String) r[3], PASSWORD, PASSWORD);
            double savings = (double) r[4], investment = (double) r[5], cheque = (double) r[6];
            if (savings > 0) accounts.openAccount(c, AccountType.SAVINGS, String.valueOf(savings), null, null);
            if (investment > 0) accounts.openAccount(c, AccountType.INVESTMENT, String.valueOf(investment), null, null);
            if (cheque > 0) accounts.openAccount(c, AccountType.CHEQUE, String.valueOf(cheque), (String) r[7], (String) r[8]);
        }
    }
}
