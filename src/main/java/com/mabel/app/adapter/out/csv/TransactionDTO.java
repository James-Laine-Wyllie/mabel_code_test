package com.mabel.app.adapter.out.csv;

public record TransactionDTO(String sourceAccountId, String targetAccountId, String amount) {
}
