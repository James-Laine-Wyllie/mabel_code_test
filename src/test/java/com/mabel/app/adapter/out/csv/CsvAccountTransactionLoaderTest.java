package com.mabel.app.adapter.out.csv;

import com.mabel.app.adapter.out.Transformer;
import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.models.TransactionModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CsvAccountTransactionLoaderTest {

    @Mock
    private CsvReader csvReader;
    @Mock
    private Transformer transformer;

    private CsvAccountTransactionLoader subject;

    // TODO - clean up the data and types in this class

    @BeforeEach
    void setUp() {
        subject = new CsvAccountTransactionLoader(csvReader, transformer, "transactions.csv", "accounts.csv");
    }

    @Test
    void shouldLoadALlTransactions() throws IOException {
        List<TransactionModel> expected = List.of(new TransactionModel("T1", "A1", new BigDecimal("100.00")));

        when(csvReader.parse(any(), any())).thenReturn(Collections.singletonList(List.of(new TransactionDTO("T1", "A1", "100.00"))));
        when(transformer.transformDtoToDomainModel(any(), any())).thenReturn(List.of(new TransactionModel("T1", "A1", new BigDecimal("100.00"))));

        List<TransactionModel> result = subject.loadAllTransactions();

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void loadAllTransactions__mapperBuildsModelCorrectly() throws IOException {

        ArgumentCaptor<Function<String[], TransactionDTO>> mapperCaptor = ArgumentCaptor.forClass(Function.class);
        when(csvReader.parse(any(), mapperCaptor.capture())).thenReturn(List.of());
        when(transformer.transformDtoToDomainModel(any(), any())).thenReturn(List.of());

        subject.loadAllTransactions();

        TransactionDTO dto = mapperCaptor.getValue().apply(new String[]{"T1", "A1", "100.00"});

        assertThat(dto).isEqualTo(new TransactionDTO("T1", "A1", "100.00"));
    }


    @Test
    void loadAllTransactions__wrapsIOException() throws IOException {

        when(csvReader.parse(any(), any())).thenThrow(new IOException("failure"));

        assertThatThrownBy(() -> subject.loadAllTransactions())
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("transactions.csv")
                .cause()
                .isInstanceOf(IOException.class)
                .hasMessageContaining("failure");
    }


    @Test
    void shouldLoadAllAccounts() throws IOException {
        Map<String, AccountModel> expected = Map.of("A1", new AccountModel("A1", new BigDecimal("500.00")));

        when(csvReader.parse(any(), any())).thenReturn(List.of(new AccountDTO("A1", "500.00")));
        when(transformer.transformDtoToDomainModel(any(), any(), any())).thenReturn(Map.of("A1", new AccountModel("A1", new BigDecimal("500.00"))));

        Map<String, AccountModel> result = subject.loadAllAccounts();

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void loadAllAccounts_mapperCorrectlyBuildsAccountDtoFromFields() throws IOException {
        ArgumentCaptor<Function<String[], AccountDTO>> mapperCaptor = ArgumentCaptor.forClass(Function.class);
        when(csvReader.parse(any(), mapperCaptor.capture())).thenReturn(List.of());
        when(transformer.transformDtoToDomainModel(any(), any(), any())).thenReturn(Map.of());

        subject.loadAllAccounts();

        AccountDTO dto = mapperCaptor.getValue().apply(new String[]{"A1", "500.00"});

        assertThat(dto).isEqualTo(new AccountDTO("A1", "500.00"));
    }

    @Test
    void loadAllAccounts_wrapsIOExceptionFromCsvReader() throws IOException {
        when(csvReader.parse(any(), any())).thenThrow(new IOException("failure"));

        assertThatThrownBy(() -> subject.loadAllAccounts())
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("accounts.csv")
                .cause()
                .isInstanceOf(IOException.class)
                .hasMessageContaining("failure");
    }

}