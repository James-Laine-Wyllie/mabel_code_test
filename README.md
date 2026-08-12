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

## Getting Started

This section assumes no knowledge of Java. This might be too verbose but given it's not a language used at Mable, have gone a bit overboard.

### Prerequisites

This project is written in Java 25, so you'll need a couple of tools installed before you can build or run it.

1. **Java Development Kit (JDK) 25** — this is what compiles and runs Java code.
2. **Apache Maven** — this is the build tool that manages this project's dependencies and packages it into something runnable.


see Appendix section for detailed instructions on how to install the above on a Mac.

### Compiling the Project

From the project's root folder (the one containing pom.xml), run:

`$mvn clean package`

What this does:

Clean removes any previously built files, so you're always building fresh
Package compiles all the source code, runs the full test suite, and bundles everything into a single runnable file

On success, you'll find the built file at:

> target/MabelCodeTest.jar

A .jar file (Java Archive) is Java's equivalent of a packaged, distributable program, similar in spirit to a .exe, except it runs on any machine with a JDK installed, regardless of operating system.


### Running the Application

From the same project root folder, run:


`$java -jar target/MabelCodeTest.jar`

This executes the packaged program. It will read the bundled transaction and account data, process it, and print the results (or any errors encountered) to the terminal.

---

# Design 

### Overview

This simple application reads in data, from CSV source, creates data models, apply transactions where the conditions
are met (not reducing an account balance below $0) and then returning the updated state of accounts

When creating this solution I was thinking about and guided by:
- Hexagonal architecture
- SOLID principals
- Testing, both unit and integration
-

### Data Models

The application has two sets of Data models, immutable records that are use for data transfer (dto - data transfer objects)
and domain models. 

By using DTOs we can decouple the reading in of data from the processing of transactions. 

Some of the benefits include:

- Decoupling our input layer from our internal processing: Changes can be made to the domain layer without affecting our input layer
- Clear representation of what the data should look like as it enters our system / leaves our system
- Separation of concerns, helps structure our application into clear layers and what the responsibility is of those layer
  - An input layer only knows about a DTO, and it's responsibility is creating them
- Records provide value equality checking without extended boilerplate (Java)


### Hexagonal Architecture 

The core concept is to separate domain logic from non domain concerns, such as data input, HTTP calls, etc.
By having a Core that defines the ports (interfaces) we can write many adapters that suit the requirements and switch them as needed.

For our simple application we only need a CSV reader for data input, but if we ever needed a different source we can change the adapter
without affecting our core / domain logic, important as we build more complicated applications.

By using a hexagonal architecture we can get many benefits, these include but are not limited to:


- **Swappable Adapters** — Input and output implementations are adapters. Not dependent on concrete implementations. 
This allows us to write new adapters and swap what is being used without affecting domain logic.
- **Testability** — Domain logic can be tested against fakes/mocks of its ports, with no filesystem, database, or 
network involved. Clear unit tests that isolate logic easily.
- **Clear boundaries** — Dependencies point inward: adapters depend on domain ports. This is enforced by package structure
(`domain/` vs `adapter/`) and keeps the codebase resistant to accidental coupling as it grows. A clear pattern and signal to future developers.


### Use of Generics / transformers

I wanted to use generics to show the richness of a strongly typed system and how the type system can be leveraged
to enforce constrains and create a clear contract while providing callers flexibility.

This is shown in the Transformer class and the port: `AccountAndTransactionsLoader`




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



# Appendix

## Java 25 + Maven install guide


You'll need two things installed on your machine:

1. **Java Development Kit (JDK) 25** — this is what compiles and runs Java code.
2. **Apache Maven** — this is the build tool that manages this project's dependencies and packages it into something runnable.

### Installation (macOS)

**1. Install a JDK 25**

The easiest way on a Mac is via [Homebrew](https://brew.sh/) (a package manager for macOS). If you don't have Homebrew yet, install it first from that link, then run:

```bash
brew install openjdk@25
```

Alternatively, you can download an installer directly from one of these:
- [Eclipse Temurin (Adoptium) — recommended, free & open source](https://adoptium.net/temurin/releases/?version=25)
- [Oracle JDK 25](https://www.oracle.com/java/technologies/downloads/#java25)

Verify it installed correctly:

```bash
java -version
```

You should see something mentioning `25` in the output.

**2. Install Maven**

Again, the simplest route is Homebrew:

```bash
brew install maven
```

Or follow the manual instructions here: [Maven Installation Guide](https://maven.apache.org/install.html)

Verify it installed correctly:

```bash
mvn -version
```

This should print Maven's version info, and also confirm it's picking up Java 25.

### Building the Project

From the root of the project (the folder containing the `pom.xml` file), run:

```bash
mvn clean install
```

What this does:
- `clean` — removes any old build output
- `install` — compiles the code, runs tests, and packages it into a runnable file (usually a `.jar` in the `target/` folder)

If this command finishes with `BUILD SUCCESS`, you're good to go.

### Running the Project

```bash
java -jar target/MabelCodeTest.jar                                                                                                                                                            ✔ 
```