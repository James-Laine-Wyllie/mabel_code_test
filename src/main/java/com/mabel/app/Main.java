package com.mabel.app;

import com.mabel.app.adapter.out.Transformer;
import com.mabel.app.adapter.out.csv.CsvAccountTransactionLoader;
import com.mabel.app.adapter.out.csv.CsvReader;
import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;
import com.mabel.app.domain.service.TransactionProcessing;

import java.util.Map;

public class Main {

     public static void main(String[] args) {
        CsvReader csvReader = new CsvReader();
        Transformer transformer = new Transformer();
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                transformer,
                "/resources/mable_transactions.csv",
                "/resources/mable_account_balances.csv"
        );

        TransactionProcessing processor = new TransactionProcessing(loader);

        Map<String, AccountModel> accountsPostProcessing = processor.process();

        // TODO - put all the logging into a logger helper / function
        System.out.println("----------");
        System.out.println("ACCOUNTS:");
        for (Map.Entry<String, AccountModel> entry : accountsPostProcessing.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue().getBalance());
        }
        System.out.println("----------");

    }
}

