package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.port.out.AccountResultWriter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;

public class CsvResultsWriter implements AccountResultWriter {

    private final Path outputPath;

    public CsvResultsWriter(Path outputPath) {
        this.outputPath = outputPath;
    }

    @Override
    public void write(Map<String, AccountModel> accounts) {
        String csvContent = accounts.values().stream()
                .map(this::toCsvRow)
                .collect(Collectors.joining("\n", "accountId,balance\n", ""));

        try {
            Path parentDir = outputPath.getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }
            Files.writeString(outputPath, csvContent);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write accounts to: " + outputPath, e);
        }
    }

    private String toCsvRow(AccountModel account) {
        return account.getAccountID() + "," + account.getBalance();
    }
}
