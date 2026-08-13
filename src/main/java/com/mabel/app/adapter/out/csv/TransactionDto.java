package com.mabel.app.adapter.out.csv;

public record TransactionDto(String sourceAccountId, String targetAccountId, String amount) {
}
