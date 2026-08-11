package com.mabel.app.service;


import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.models.TransactionModel;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;
import com.mabel.app.domain.service.TransactionProcessing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionProcessingTest {


    Map<String, AccountModel> ACCOUNTS = Map.of("A1", new AccountModel("A1", BigDecimal.TEN), "A2", new AccountModel("A2", BigDecimal.ZERO));
    List<TransactionModel> TRANSACTIONS = List.of(new TransactionModel("A1", "A2", BigDecimal.ONE));

    Map<String, AccountModel> ACCOUNTS_START_REFERENCE = Map.of("A1", new AccountModel("A1", BigDecimal.TEN), "A2", new AccountModel("A2", BigDecimal.ZERO));
    Map<String, AccountModel> ACCOUNTS_EXPECTED_STATE = Map.of("A1", new AccountModel("A1", new BigDecimal("9")), "A2", new AccountModel("A2", BigDecimal.ONE));

    @Mock
    AccountAndTransactionsLoader accountAndTransactionsLoader;
    @InjectMocks
    TransactionProcessing subject;

    // TODO - paramterize these tests to clean up the data
    @BeforeEach
    void setUp() {

        when(accountAndTransactionsLoader.loadAllAccounts()).thenReturn(ACCOUNTS);
        when(accountAndTransactionsLoader.loadAllTransactions()).thenReturn(TRANSACTIONS);
    }

    @Test
    void whenTransactionsAreAllValid__thenAllTransactionsAreApplied() {
        Map<String, AccountModel> result = subject.process();
        assertEquals(ACCOUNTS_EXPECTED_STATE, result);
    }

    @Test
    void whenTransactionIsNotValid__asIdIncorrect__thenTransactionIsNotApplied() {

        List<TransactionModel> INVALID_TRANSACTIONS = List.of(
                new TransactionModel("", "", new BigDecimal("5")),
                new TransactionModel("invalid", "A1", new BigDecimal("5")),
                new TransactionModel("A1", "Invalid", new BigDecimal("5")),
                new TransactionModel("A1", "A1", new BigDecimal("5")));

        when(accountAndTransactionsLoader.loadAllTransactions()).thenReturn(INVALID_TRANSACTIONS);

        Map<String, AccountModel> result = subject.process();

        // Expect no changes, result should equal loaded in ACCOUNTS
        assertEquals(ACCOUNTS_START_REFERENCE, result);
    }

    @Test
    void whenTransactionIsNotValid__asAmountGreaterThanBalance__thenTransactionIsNotApplied() {

        List<TransactionModel> INVALID_TRANSACTIONS = List.of(
                new TransactionModel("A1", "A2", new BigDecimal("20")),
                new TransactionModel("A2", "A1", new BigDecimal("5")));

        when(accountAndTransactionsLoader.loadAllTransactions()).thenReturn(INVALID_TRANSACTIONS);

        Map<String, AccountModel> result = subject.process();

        // Expect no changes, result should equal loaded in ACCOUNTS
        assertEquals(ACCOUNTS_START_REFERENCE, result);
    }


    @Test
    void whenSomeTransactionsAreNotValid__andSomeAre__thenOnlyValidTransactionsAreApplied() {

        Map<String, AccountModel> ACCOUNTS_EXPECTED_STATE = Map.of(
                "A1", new AccountModel("A1", new BigDecimal("3")),
                "A2", new AccountModel("A2", new BigDecimal("7")));

        List<TransactionModel> INVALID_TRANSACTIONS = List.of(
                new TransactionModel("A1", "A2", new BigDecimal("20")),
                new TransactionModel("A2", "A1", new BigDecimal("5")),
                new TransactionModel("A1", "A2", new BigDecimal("5")),
                new TransactionModel("A1", "A2", new BigDecimal("2")));

        when(accountAndTransactionsLoader.loadAllTransactions()).thenReturn(INVALID_TRANSACTIONS);

        Map<String, AccountModel> result = subject.process();

        assertEquals(ACCOUNTS_EXPECTED_STATE, result);
    }

}