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
                "/mable_transactions.csv",
                "/mable_account_balances.csv"
        );

        TransactionProcessing processor = new TransactionProcessing(loader);

        Map<String, AccountModel> accountsPostProcessing = processor.process();

        // TODO - EXTENSION - Do something with the output - write to a csv, save to a Db, etc, etc

    }
}

