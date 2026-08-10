package com.mabel.app.service;

import com.mabel.app.adapter.out.csv.CsvAccountTransactionLoader;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;
import com.mabel.app.domain.service.TransactionProcessing;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class TransactionProcessingTest {

    // TODO - fix this later
    TransactionProcessing subject = new TransactionProcessing(null);

    @Test
    void shouldProcess() throws IOException {
        subject.process();
    }


    @Test
    void shouldCalculateBalancesCorrectly() {

    }

}