package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.TransactionModel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionDtoMapperTest {

    @Test
    void mapsTransactionDtoFieldsToDomainModel() {
        TransactionDTO dto = new TransactionDTO("A", "B", "99.99");

        TransactionModel result = TransactionDtoMapper.toDomainModel(dto);

        assertEquals("A", result.getSourceAccountId());
        assertEquals("B", result.getTargetAccountId());
        assertEquals(new BigDecimal("99.99"), result.getAmount());
    }
}