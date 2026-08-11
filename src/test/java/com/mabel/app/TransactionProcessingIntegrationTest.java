package com.mabel.app;

import com.mabel.app.adapter.out.Transformer;
import com.mabel.app.adapter.out.csv.AccountDTO;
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


import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransactionProcessingIntegrationTest {

    private final CsvReader csvReader = new CsvReader();
    private final Transformer transformer = new Transformer();

    @Test
    void processTransactions__producesExpectedOutput() throws IOException {
        AccountAndTransactionsLoader loader = new CsvAccountTransactionLoader(
                csvReader,
                transformer,
                "/integration/mable_transactions.csv",
                "/integration/mable_account_balances.csv"
        );
        TransactionProcessing processor = new TransactionProcessing(loader);
        Map<String, AccountModel> expectedAccounts = readExpectedAccounts("/integration/expected-account-state.csv");

        Map<String, AccountModel> results = processor.process();

        assertEquals(expectedAccounts, results);

    }

    // TODO - Extension - Put into helper function OR exposes a read in method that allows resource path
    private Map<String, AccountModel> readExpectedAccounts(String resourcePath) throws IOException {
        try (InputStream input = getClass().getResourceAsStream(resourcePath)) {
            List<AccountDTO> accountDTOList = csvReader.parse(input, fields ->
                    new AccountDTO(fields[0], fields[1])
            );

            return transformer.transformDtoToDomainModel(accountDTOList, AccountDTO::accountId, AccountModel::fromRecord);
        }
    }
}
