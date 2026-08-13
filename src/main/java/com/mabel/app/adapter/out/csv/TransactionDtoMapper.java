package com.mabel.app.adapter.out.csv;

import com.mabel.app.domain.models.TransactionModel;

import java.math.BigDecimal;

public class TransactionDtoMapper {

    public static TransactionModel toDomainModel(TransactionDto record) {
        BigDecimal amount = new BigDecimal(record.amount());
        return new TransactionModel(
                record.sourceAccountId(),
                record.targetAccountId(),
                amount
        );
    }
}
