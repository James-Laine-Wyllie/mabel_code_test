# MABEL CODE SUBMISSION

---

James Laine-Wyllie

A java based application for the Mable code submission.


## Overview

A simple application to read in account and transaction information, apply transactions to the accounts and then output the state of the accounts.
This application is written in Java 25, below are instructions to run the application.

I've solved this as a simple data pipeline:
- Input (Accounts, Transactions) -> Process (Apply transactions) -> Output (log to standard output)

While creating this code submission I wanted to highlight principals such as:
- Hexagonal architecture
- Solid principals 
- Use of the type system and generics 

Additionally while there are many CSV libraries to read and manipulate data I opted to write the parsing manually to display the above principals.
More in the trade-off's section below.


---
# Getting Started

This section assumes no knowledge of Java. This might be too verbose but given it's not a language used at Mable, have gone a bit overboard.
## Prerequisites


This project is written in Java 25, so you'll need a couple of tools installed before you can build or run it.

> Java 25+, A JDK (Java development kit version 25 or later)
> 
>Maven : Built tool

Verify both are installed by opening a terminal (Command Prompt/PowerShell on Windows, Terminal on macOS/Linux) and running:

`$java -version`

`$mvn -version``

###  Compiling the Project

From the project's root folder (the one containing pom.xml), run:


`$mvn clean package`

What this does:

Clean removes any previously built files, so you're always building fresh
Package compiles all the source code, runs the full test suite, and bundles everything into a single runnable file

On success, you'll find the built file at:

> target/MabelCodeTest.jar

A .jar file (Java ARchive) is Java's equivalent of a packaged, distributable program, similar in spirit to a .exe, except it runs on any machine with a JDK installed, regardless of operating system.


### Running the Application

From the same project root folder, run:


`$java -jar target/MabelCodeTest.jar`

This executes the packaged program. It will read the bundled transaction and account data, process it, and print the results (or any errors encountered) to the terminal.

--- 


# Design 

Overview

When creating this solution I was thinking about and guided by:
- Hexagonal architecture
- SOLID principals
- Strong testing

Data Models



Hexagonal Architecture 


Use of Generics / transformers



## Assumptions

### Account Identifiers in Accounts are unique. No duplicates presented in examples 
    - We could handle this and would have to make decisions about which account is valid
    - Current behaviour: Map Transformer would fail, I haven't specified how to handle duplicate keys
    - Failing as we don't expect duplicates seems resonable 
    - Could create a merge funciton to handle this behaviour 
    - Better question: What would be resonable behavour is we have two accounts with the same id
    - further solution: validation at the read in point
        - Discad duplicate
        - Flag and surface
        - Don't stop the procesing of valid accounts transactions 


### Transactions are ordered

    - There is no ordering information in the transactions CSV. I have assumed the order in the CSV is the order transactions
    should be applied. 

    Potential problem:
    Transactions could fail as without clear ordering / or assumption that file order is correct, later transactions could fail.

    Solutions:
        - Timestamp information in the transactions data
        - Order explicitly on any agreed upon field (Time ordering is clearest and most likely expected behaviour).

## CSV Data to be run on

That the only CSVs for this code submission will be the CSVs supplied in the test. 
Have not created a way to pass in new CSV's.
Focused on the processing of CSV data, transactions and updating balances and output rather than passing in
CSVs.

If we want to run against a different set of test data, explained below:

Solution if we needed to be able to pass in different CSV's:
  - Allow the passing in for CLI arguments that specify a path to both a balance and transactions file


## Callouts

Usage of
- Map to hold Accounts 
- List to hold transactions
- 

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

Why are there DTO and a Domain Model

 - Seperation of concerns, 
 - For this where it's very simple, it's massive overkill
 - In reality - the model to read in is decoupled from what is being manipulated
   - CSV can change with less impact
   

Why do the DTO just use strings and not say BigDecimal 
  - Seperation of Concerns 
  - CSV reader isn't responsible for converting types and any issues that could arise

Isolate the input from the processing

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




## Prerequisites

## Build & run

## Tests


## Improvements / Future Extensibility

Processing returns failed transactions along with details of accounts

    - Mark the failed transactions
    - Store them in a Data stucture
    - modify our return type to include erros, ie: <Success, Errors>
    - Further error processing -> notifcations, alerting, to be reprossed at a later time
        - ie a low bank balance, transaction could be retried on exponetial back off
        - failed transaction, notify the user


Transactions - adding timestamps to them

The data could be uplifted to include timestamps

Allows for ordering of transactions by time and a clear way to order them
If not all transactions could be processed due to low balance, we know which should process first


Validation layer
 - AccountIds are all 16 digits
 - Transactions have two 16 digit numbers, and are not the same, all amounts are positive
 - When failing validation either :
   - Don't read it in
   - Read it into a seperate map, conating errors / error object - can further process these
     - Fire events to an alerting system, etc
