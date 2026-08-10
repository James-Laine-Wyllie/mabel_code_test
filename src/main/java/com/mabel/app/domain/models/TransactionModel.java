package com.mabel.app.domain.models;

import com.mabel.app.adapter.out.csv.TransactionDTO;

import java.math.BigDecimal;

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






}
