package com.mabel.app;

import com.mabel.app.adapter.out.csv.CsvAccountTransactionLoader;
import com.mabel.app.adapter.out.csv.CsvReader;
import com.mabel.app.adapter.out.csv.CsvResultsWriter;
import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;
import com.mabel.app.domain.port.out.AccountResultWriter;
import com.mabel.app.domain.service.TransactionProcessing;

import java.nio.file.Path;
import java.util.Map;

public class Main {

     static void main(String[] args) {
        CsvReader csvReader = new CsvReader();
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                "/mable_transactions.csv",
                "/mable_account_balances.csv"
        );

        TransactionProcessing processor = new TransactionProcessing(loader);
        AccountResultWriter writer = new CsvResultsWriter(Path.of("output/accounts_post_processing.csv"));

        Map<String, AccountModel> accountsPostProcessing = processor.process();

        writer.write(accountsPostProcessing);
    }
}

