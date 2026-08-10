package com.mabel.app.domain.models;

import com.mabel.app.adapter.out.csv.AccountDTO;

import java.math.BigDecimal;
import java.util.Objects;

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

    // NOTE: This is boilerplate and looks like quite overkill - needed to simplify Map type equality checks
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccountModel that = (AccountModel) o;

        // Use compareTo for BigDecimal to ignore scale differences (2.0 vs 2.00)
        return Objects.equals(accountID, that.accountID) &&
                (balance == null ? that.balance == null : balance.compareTo(that.balance) == 0);
    }

    @Override
    public int hashCode() {
        // Strip trailing zeros so different scales produce the same hash code
        Object balanceKey = (balance == null) ? null : balance.stripTrailingZeros();
        return Objects.hash(accountID, balanceKey);
    }
}
