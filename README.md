# MABEL CODE SUBMISSION

---

James Laine-Wyllie

A java based application for the Mable code submission.


## Overview

A simple application to process transactions, calculating the balance of accounts as these have are applied.

This solution views the problem as three distinct areas,

- input
- processing
- output 

Where the data in a pipeline with procssesing applied to it

--- 
# Getting Started 


## Pre-requisites



## Running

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

## Processing Description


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
    Improvements,
        - Mark the failed transactions
        - Ordering: By timestamp in reality -> no timestamp data here, assumed it's already ordered
        - Set a non-void return, boolean, list of failures, or any other type


