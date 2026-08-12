package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.AccountModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvResultsWriterTest {

    @Test
    void writesHeaderAndAccountRowsToFile(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("accounts.csv");
        CsvResultsWriter writer = new CsvResultsWriter(outputPath);

        Map<String, AccountModel> accounts = new LinkedHashMap<>();
        accounts.put("A", new AccountModel("A", new BigDecimal("100.50")));
        accounts.put("B", new AccountModel("B", new BigDecimal("25.00")));

        writer.write(accounts);

        String content = Files.readString(outputPath);
        String[] lines = content.split("\n");

        assertEquals("accountId,balance", lines[0]);
        assertEquals(3, lines.length);
        assertTrue(content.contains("A,100.50"));
        assertTrue(content.contains("B,25.00"));
    }

    @Test
    void writesHeaderOnlyWhenAccountsMapIsEmpty(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("accounts.csv");
        CsvResultsWriter writer = new CsvResultsWriter(outputPath);

        writer.write(Map.of());

        String content = Files.readString(outputPath);

        assertEquals("accountId,balance\n", content);
    }

    @Test
    void createsParentDirectoriesIfTheyDoNotExist(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("nested/subdir/accounts.csv");
        CsvResultsWriter writer = new CsvResultsWriter(outputPath);

        Map<String, AccountModel> accounts = Map.of(
                "A", new AccountModel("A", new BigDecimal("100.00"))
        );

        writer.write(accounts);

        assertTrue(Files.exists(outputPath));
    }

    @Test
    void throwsUncheckedIOExceptionWhenOutputPathIsInvalid() {
        Path invalidPath = Path.of("");
        CsvResultsWriter writer = new CsvResultsWriter(invalidPath);

        Map<String, AccountModel> accounts = Map.of(
                "A", new AccountModel("A", new BigDecimal("100.00"))
        );

        assertThrows(UncheckedIOException.class, () -> writer.write(accounts));
    }

}