package bank.controller;

import bank.database.AccountDAO;
import bank.database.Database;
import bank.model.Account;
import bank.model.InterestBearing;
import bank.model.InterestPayment;
import bank.model.InterestResult;

public class InterestController {
        public java.util.List<InterestResult> payInterest(AccountDAO accountDAO, java.time.YearMonth month) {
            java.util.List<InterestResult> report = new java.util.ArrayList<>();
            for (Account listed : accountDAO.findAll()) {
            if (!(listed instanceof InterestBearing ib)) continue;        
            String no = listed.getAccountNumber();
            if (accountDAO.hasInterestFor(no, month)) {                  
                report.add(new InterestResult(no, listed.getAccountType(), 0, "ALREADY PAID", 0));
                continue;
            }

            Runnable credit = () -> Database.transaction(() -> {
                Account fresh = accountDAO.findByNumber(no).orElseThrow();
                ((InterestBearing) fresh).payInterest();
                accountDAO.update(fresh);
                accountDAO.saveTransaction(fresh.getLastTransaction());
            });
            InterestPayment payment = new InterestPayment(ib, credit);
            InterestPayment.State finalState = payment.run();
            report.add(new InterestResult(no, listed.getAccountType(), payment.getInterest(),
                    finalState.name(), payment.getAttempts()));
        }
        return report;
    }
}