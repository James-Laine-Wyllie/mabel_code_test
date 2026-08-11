package com.mabel.app.domain.models;

import com.mabel.app.adapter.out.csv.TransactionDTO;

import java.math.BigDecimal;
import java.util.Objects;

public class TransactionModel {

    private String sourceAccountId;
    private String targetAccountId;
    private BigDecimal amount;


    public TransactionModel(String sourceAccountId, String targetAccountId, BigDecimal amount) {
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.amount = amount;
    }

    public static TransactionModel fromRecord(TransactionDTO record) {
        BigDecimal amount = new BigDecimal(record.amount());
        return new TransactionModel(
                record.sourceAccountId(),
                record.targetAccountId(),
                amount
        );
    }


    public void setSourceAccountId(String targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    public void setTargetAccountId(String targetAccountId) {
        this.targetAccountId = targetAccountId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getSourceAccountId(){
        return this.sourceAccountId;
    }

    public String getTargetAccountId() {
        return this.targetAccountId;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }



    // NOTE: This is boilerplate and looks like quite overkill - needed to simplify Map type equality checks
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransactionModel that = (TransactionModel) o;

        // Use compareTo for BigDecimal to ignore scale differences (2.0 vs 2.00)
        return  Objects.equals(sourceAccountId, that.sourceAccountId) &&
                Objects.equals(targetAccountId, that.targetAccountId) &&
                (amount == null ? that.amount == null : amount.compareTo(that.amount) == 0);
    }

    @Override
    public int hashCode() {
        // Strip trailing zeros so different scales produce the same hash code
        Object amountKey = (amount == null) ? null : amount.stripTrailingZeros();
        return Objects.hash(sourceAccountId, targetAccountId, amountKey);
    }


}
