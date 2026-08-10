package com.mabel.app.domain.service;

import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.models.TransactionModel;

import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

public class TransactionProcessing {

    private final AccountAndTransactionsLoader accountAndTransactionsLoader;

    public TransactionProcessing(AccountAndTransactionsLoader accountAndTransactionsLoader) {
        this.accountAndTransactionsLoader = accountAndTransactionsLoader;
    }

    public Map<String, AccountModel> process() {

        Map<String, AccountModel> accounts = accountAndTransactionsLoader.loadAllAccounts();
        List<TransactionModel> transactions = accountAndTransactionsLoader.loadAllTransactions();

        basicLogging(accounts, transactions);
        applyTransactions(accounts, transactions); // TODO - mutating the orginal, better to return a new variable?
        basicLogging(accounts, transactions);
        return accounts;
    }


    // Improvements,
    //      - Mark the failed transactions
    //      - ordering: By timestamp in reality -> no timestamp data here, assumed it's already ordered
    //      - Set a non-void return, boolean, list of failures, or any other type
    private Map<String, AccountModel> applyTransactions(Map<String, AccountModel> accounts, List<TransactionModel> transactions) {

        for(TransactionModel transaction : transactions) {
            // look up the account in the accounts, using source
            AccountModel sourceAccount = accounts.get(transaction.getSourceAccountId());
            AccountModel targetAccount = accounts.get(transaction.getTargetAccountId());

            // Fail fast, only check same account if preceding checks pass
            if (sourceAccount == null || targetAccount == null || (sourceAccount == targetAccount)) {
                continue;
            }

            // TODO - refactor post tests
            BigDecimal newBalance = sourceAccount.getBalance().subtract(transaction.getAmount()).setScale(2, RoundingMode.HALF_DOWN);
            // Assume transfer is positive, and the numbers in the balance sheet are, not necessarily the case
            //      - Add negative check, convert to absolute (or on data read in), or call out assumption in README
            if( newBalance.compareTo(BigDecimal.ZERO) < 0) {
                continue;
            }
            // Deduct + Add : new amounts
            sourceAccount.setBalance(newBalance);
            targetAccount.setBalance(targetAccount.getBalance().add(transaction.getAmount()).setScale(2, RoundingMode.HALF_DOWN)); // TODO - do we really need to set the scale?
        }

        return accounts;
    }

    public void basicLogging(Map<String, AccountModel> accounts, List<TransactionModel> transactions) {
        System.out.println("----------");
        System.out.println("ACCOUNTS:");
        for (Map.Entry<String, AccountModel> entry : accounts.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue().getBalance());
        }
        System.out.println("TRANSACTIONS:");
        System.out.println(transactions.getFirst().getAmount());
        System.out.println("----------");
    }

}
