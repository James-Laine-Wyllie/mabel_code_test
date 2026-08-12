package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.models.TransactionModel;
import com.mabel.app.domain.port.out.AccountAndTransactionsLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CsvAccountTransactionLoader implements AccountAndTransactionsLoader {

    private final CsvReader csvReader;
    private final String resourcePathTransactions;
    private final String resourcePathAccounts;

    public CsvAccountTransactionLoader(CsvReader csvReader, String resourcePathTransactions, String resourcePathAccounts) {
        this.csvReader = csvReader;
        this.resourcePathTransactions = resourcePathTransactions;
        this.resourcePathAccounts = resourcePathAccounts;
    }

    @Override
    public List<TransactionModel> loadAllTransactions() {
        try(InputStream input = getClass().getResourceAsStream(resourcePathTransactions)) {

            List<TransactionDTO> dtos = csvReader.parse(input,
                    fields -> new TransactionDTO(fields[0], fields[1], fields[2]));

            return dtos.stream()
                    .map(TransactionDtoMapper::toDomainModel)
                    .toList();

        } catch(IOException e) {
            throw new UncheckedIOException("Failed to read transactions from: " + resourcePathTransactions, e);
        }
    }

    @Override
    public Map<String, AccountModel> loadAllAccounts() {
        try(InputStream input = getClass().getResourceAsStream(resourcePathAccounts)) {

            List<AccountDTO> dtos = csvReader.parse(input,
                    fields -> new AccountDTO(fields[0], fields[1]));
            return dtos.stream()
                    .collect(Collectors.toMap(AccountDTO::accountId, AccountDtoMapper::toDomainModel));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read accounts from: " + resourcePathAccounts, e);
        }
    }
}
