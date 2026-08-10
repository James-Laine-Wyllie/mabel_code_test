package com.mabel.app.input;

import com.mabel.app.adapter.out.csv.CsvReader;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class CsvReaderTest {

    private final CsvReader subject = new CsvReader();


    @Test
    void parseMultipleLinesToObjects() throws IOException {
        String csv = "1,Alice\n2,Bob\n3,Charlie";
        InputStream input = toStream(csv);

        List<String> results = subject.parse(input, fields -> fields[0] + ":" + fields[1]);

        assertThat(results).containsExactly("1:Alice", "2:Bob", "3:Charlie");

    }

    @Test
    void returnsEmptyListForEmptyInput() throws IOException {
        InputStream input = toStream("");
        List<String> result = subject.parse(input, fields -> fields[0]);
        assertThat(result).isEmpty();
    }

    @Test
    void parsesSingleLineWithNoTrailingNewline() throws IOException {
        InputStream input = toStream("11,string");
        List<String> results = subject.parse(input, fields -> fields[0]);
        assertThat(results).containsExactly("11");
    }

    @Test
    void passesSplitFieldsToMapper() throws IOException {
        InputStream input = toStream("id-1,10.50,ACTIVE");

        List<Object[]> results = subject.parse(input, fields -> fields);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst()).containsExactly("id-1", "10.50", "ACTIVE");
    }

    // Test if exception from caller provided function is surfaced, not swallowed by parse method
    @Test
    void propagatesExceptionThrownByMapper() {
        InputStream input = toStream("bad-row");

        assertThatThrownBy(() ->
                subject.parse(input, fields ->{
                    throw new IllegalArgumentException("invalid fields" + fields[0]);
                })
        ).isInstanceOf(IllegalArgumentException.class)
         .hasMessageContaining("bad-row");
    }

    // Test if exception from stream error is surfaced, not swallowed by parse method
    @Test
    void propagatesExceptionFromStream() {
        InputStream failingInput = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("stream failure");
            }
        };

        assertThatThrownBy(() -> subject.parse(failingInput, fields -> fields[0]))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("stream failure");
    }

    private InputStream toStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

}