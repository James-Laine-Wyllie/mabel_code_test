package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.AccountModel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountDtoMapperTest {

    @Test
    void mapsAccountDtoFieldsToDomainModel() {
        AccountDTO dto = new AccountDTO("A", "150.75");

        AccountModel result = AccountDtoMapper.toDomainModel(dto);

        assertEquals("A", result.getAccountID());
        assertEquals(new BigDecimal("150.75"), result.getBalance());
    }

}