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
        applyTransactions(accounts, transactions);
        basicLogging(accounts, transactions);
        return accounts;
    }

    private void applyTransactions(Map<String, AccountModel> accounts, List<TransactionModel> transactions) {

        for(TransactionModel transaction : transactions) {
            AccountModel sourceAccount = accounts.get(transaction.getSourceAccountId());
            AccountModel targetAccount = accounts.get(transaction.getTargetAccountId());

            if (sourceAccount == null || targetAccount == null || (sourceAccount.getAccountID().equals(targetAccount.getAccountID()))) {
                continue;
            }

            BigDecimal exactNewBalance = sourceAccount.getBalance().subtract(transaction.getAmount());

            if(exactNewBalance.compareTo(BigDecimal.ZERO) < 0) {
                continue;
            }

            sourceAccount.setBalance(exactNewBalance.setScale(2, RoundingMode.HALF_UP));
            targetAccount.setBalance(targetAccount.getBalance().add(transaction.getAmount()).setScale(2, RoundingMode.HALF_UP));
        }
    }

    public void basicLogging(Map<String, AccountModel> accounts, List<TransactionModel> transactions) {
        System.out.println("ACCOUNTS:");
        for (Map.Entry<String, AccountModel> entry : accounts.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue().getBalance());
        }
        System.out.println("TRANSACTIONS:");
        for(TransactionModel transactionModel: transactions) {
            System.out.println("sourceAccountID:" + transactionModel.getSourceAccountId() + ", targetAccountId: " + transactionModel.getTargetAccountId() + ", amount: " + transactionModel.getAmount());
        }
        System.out.println("----------");
    }

}
