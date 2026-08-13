package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.AccountModel;

import java.math.BigDecimal;

public class AccountDtoMapper {

    public static AccountModel toDomainModel(AccountDto record) {
        BigDecimal balance = new BigDecimal(record.balance());
        return new AccountModel(
                record.accountId(),
                balance
        );
    }
}
