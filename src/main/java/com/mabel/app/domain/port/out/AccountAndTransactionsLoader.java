package com.mabel.app.domain.port.out;

import com.mabel.app.domain.models.AccountModel;
import com.mabel.app.domain.models.TransactionModel;

import java.util.List;
import java.util.Map;

public interface AccountAndTransactionsLoader {

    List<TransactionModel> loadAllTransactions();

    Map<String, AccountModel> loadAllAccounts();
}
