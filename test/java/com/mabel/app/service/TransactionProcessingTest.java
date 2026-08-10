package com.mabel.app.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessingTest {

    TransactionProcessing subject = new TransactionProcessing();

    @Test
    void shouldProcess() throws IOException {
        subject.process();
    }


    @Test
    void shouldCalculateBalancesCorrectly() {

    }

}