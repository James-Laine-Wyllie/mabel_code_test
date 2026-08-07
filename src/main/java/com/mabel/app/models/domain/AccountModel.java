package com.mabel.app.models.domain;

import com.mabel.app.models.dto.AccountDTO;

import java.math.BigDecimal;

public class AccountModel {

    private String accountID;
    private BigDecimal balance;

    public AccountModel(String accountID, BigDecimal balance) {
        this.accountID = accountID;
        this.balance = balance;
    }

    public static AccountModel fromRecord(AccountDTO record) {
        BigDecimal balance = new BigDecimal(record.balance());
        return new AccountModel(
                record.accountId(),
                balance
        );
    }

    public String getAccountID(){
        return this.accountID;
    }
    public BigDecimal getBalance() {
        return this.balance;
    }

    public void setAccountID(String accountID) {
        this.accountID = accountID;
    }
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
