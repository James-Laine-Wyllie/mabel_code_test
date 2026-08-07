package com.mabel.app.models.dto;

public record TransactionDTO(String sourceAccountId, String targetAccountId, String amount) {
}
