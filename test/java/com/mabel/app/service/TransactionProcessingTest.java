package com.mabel.app.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessingTest {

    TransactionProcessing subject = new TransactionProcessing();

    @Test
    void shouldRead() throws IOException {
        subject.readData();
    }
}