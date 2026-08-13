package com.mabel.app;

import com.mabel.app.adapter.out.csv.AccountDto;
import com.mabel.app.adapter.out.csv.AccountDtoMapper;
import com.mabel.app.adapter.out.csv.CsvAccountTransactionLoader;
import com.mabel.app.adapter.out.csv.CsvReader;
import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;
import com.mabel.app.domain.service.TransactionProcessing;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransactionProcessingIntegrationTest {

    private final CsvReader csvReader = new CsvReader();

    @Test
    void whenAllTransactionsSucceed__producesExpectedOutput() throws IOException {
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                "/integration/mable_transactions.csv",
                "/integration/mable_account_balances.csv"
        );
        TransactionProcessing processor = new TransactionProcessing(loader);
        Map<String, AccountModel> expectedAccounts = readExpectedAccounts("/integration/expected_account_state.csv");

        Map<String, AccountModel> results = processor.process();

        assertEquals(expectedAccounts, results);

    }

    @Test
    void whenSomeTransactionFail__producesExpectedOutput() throws IOException {
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                "/integration/mable_transactions_some_failures.csv",
                "/integration/mable_account_balances.csv"
        );
        TransactionProcessing processor = new TransactionProcessing(loader);
        Map<String, AccountModel> expectedAccounts = readExpectedAccounts("/integration/expected_account_state_some_failures.csv");

        Map<String, AccountModel> results = processor.process();

        assertEquals(expectedAccounts, results);
    }

    @Test
    void whenAllTransactionsFail__thenAccountsAreNotChanged() throws IOException {
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                "/integration/mable_transactions_all_failures.csv",
                "/integration/mable_account_balances.csv"
        );
        TransactionProcessing processor = new TransactionProcessing(loader);
        Map<String, AccountModel> expectedAccounts = readExpectedAccounts("/integration/mable_account_balances.csv");

        Map<String, AccountModel> results = processor.process();

        assertEquals(expectedAccounts, results);
    }


    // TODO - Extension - Put into helper function OR exposes a read in method that allows resource path
    private Map<String, AccountModel> readExpectedAccounts(String resourcePath) throws IOException {
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            List<AccountDto> accountDtoList = csvReader.parse(input, fields ->
                    new AccountDto(fields[0], fields[1])
            );

            return accountDtoList.stream()
                    .collect(Collectors.toMap(AccountDto::accountId, AccountDtoMapper::toDomainModel));
        }
    }
}
