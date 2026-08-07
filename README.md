# MABEL CODE SUBMISSION

---

James Laine-Wyllie

A java based application for the Mable code submission.


You are a developer for a company that runs a very simple banking service. Each
day companies provide you with a CSV file with transfers they want to make
between accounts for customers they are doing business with. Accounts are
identified by a 16 digit number and money cannot be transferred from them if it
will put the account balance below $0. Your job is to implement a simple system
that can load account balances for a single company and then accept a day's
transfers in a CSV file. An example customer balance file is provided as well
as an example days transfers.



## Design 

### Data Models

Account:
    - AccountId : String
    - Balance : BigDecimal 


Note: BigDecimal is a Java type for currency, aware floating point arithmetic

Transactions
    - AccountIdSource : String
    - AccountIdTarget : String
    - Amount:           BigDecimal


### Input 

CSV file

CSV reader - read into Account objects, hold in memory

### Processing

Output

Simple log output
Could do a CSV write, not really necessary


Everything is in Memory, simple - no need for DB / long standing
Simple / small input, can do everything in memory at once -

Simplification - No ordering of the data - assume the order in CSV is order of transactions
    - Real life / further these could be timestampted and ordered on time 
    - If a transaction fails dues to ordering (account balance being below zero, we let it fail, rather than doing anything for the customer)
        - IE: it's end of day, we could do a "Smart ordering to make more transactions pass, etc"


## Trade-offs / Considerations 




## Prerequisites

## Build & run

## Tests


