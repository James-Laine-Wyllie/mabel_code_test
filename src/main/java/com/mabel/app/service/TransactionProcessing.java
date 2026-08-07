package com.mabel.app.service;

import com.mabel.app.input.CsvReader;
import com.mabel.app.models.domain.AccountModel;
import com.mabel.app.models.domain.TransactionModel;
import com.mabel.app.models.dto.AccountDTO;
import com.mabel.app.models.dto.TransactionDTO;
import com.mabel.app.transformer.Transformer;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

public class TransactionProcessing {

    private final CsvReader csvReader = new CsvReader();
    private final Transformer transformer = new Transformer();
    // Read in DATA - DONE
    // TRANSFORM to mutable forms - DONE
    // TRANSFORM - APPLY Balance changes
    // OUTPUT

    public void readData() throws IOException {

        List<AccountDTO> accountDTOS = csvReader.parse(
                getClass().getResourceAsStream("/mable_account_balances.csv"),
                fields -> new AccountDTO(fields[0], fields[1])
        );

       List<TransactionDTO> transactionDTOS = csvReader.parse(
               getClass().getResourceAsStream("/mable_transactions.csv"),
               fields -> new TransactionDTO(fields[0], fields[1], fields[2])
       );

       System.out.println(accountDTOS);
       System.out.println(transactionDTOS);


       Map<String, AccountModel> accountModels = transformer.transformDtoToDomainModel(accountDTOS, AccountDTO::accountId, AccountModel::fromRecord);
       List<TransactionModel> transactionModels = transformer.transformDtoToDomainModel(transactionDTOS, TransactionModel::fromRecord);

        System.out.println("----------");
        System.out.println(transactionModels.getFirst().getClass());
        System.out.println("----------");
        System.out.println(accountModels.get("1111234522226789").getClass());

        System.out.println("----------");
        System.out.println("APPLYING TRANSACTIONS");

        applyTransactions(accountModels, transactionModels);

        System.out.println("POST TRANSACTIONS");

        System.out.println(accountModels);

        for (Map.Entry<String, AccountModel> entry : accountModels.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue().getBalance());
        }


        System.out.println("----------");
    }

    // Improvements,
    //      - Mark the failed transactions
    //      - ordering: By timestamp in reality -> no timestamp data here, assumed it's already ordered
    //      - Set a non-void return, boolean, list of failures, or any other type
    public void applyTransactions(Map<String, AccountModel> accounts, List<TransactionModel> transactions) {
        // There is a list of accounts, This should be a map, for better retrieval, don't need to iterate over this
        // Transactions, iterate over this in order
        // For each transaction
        //      - Retreive the source account
        //      - Check if balance - amount would be negative
        //          -if so, skip
        //      - Deduct the amount from the source, add the amount to target
        //      - next

        for(TransactionModel transaction : transactions) {

            // look up the account in the accounts, using source

            AccountModel sourceAccount = accounts.get(transaction.getSourceAccountId());
            AccountModel targetAccount = accounts.get(transaction.getTargetAccountId());

            // TODO - DONT LIKE THIS
            if (sourceAccount == null || targetAccount == null) {
                continue;
            }

            BigDecimal newBalance = sourceAccount.getBalance().subtract(transaction.getAmount()).setScale(2, RoundingMode.HALF_DOWN);
            // if - balance - amount > 0 we can continue - do a negative check and bail if so
            //      Throw a custom exception

            // TODO - THIS IS SILLY, DO IT BETTER
            if( newBalance.compareTo(BigDecimal.ZERO) < 0) {
                continue;
            }

            // Deduct + Add : new amounts
            sourceAccount.setBalance(newBalance);
            targetAccount.setBalance(targetAccount.getBalance().add(transaction.getAmount()).setScale(2, RoundingMode.HALF_DOWN)); // TODO - do we really need to set the scale?
        }

    }

}
