# MABEL CODE SUBMISSION

---

James Laine-Wyllie

A java based application for the Mable code submission.


## Overview

A simple application to read in account and transaction information, apply transactions to the accounts and then output the state of the accounts.
This application is written in Java 25, below are instructions to run the application.

I've solved this as a simple data pipeline:
- Input (Accounts, Transactions) -> Process (Apply transactions) -> Output (Write to file)

While creating this code submission I wanted to highlight principals such as:
- Hexagonal architecture
- Solid principals 
- Strong testing: unit + integration testing

Additionally while there are many CSV libraries to read and manipulate data I opted to write the parsing manually to display the above principals.

---

## Getting Started

This section assumes no knowledge of Java. This might be too verbose but given it's not a language used at Mable, have assumed no Java knowledge.

### Prerequisites

This project is written in Java 25, so you'll need a couple of tools installed before you can build or run it.

1. **Java Development Kit (JDK) 25** — this is what compiles and runs Java code.
2. **Apache Maven** — this is the build tool that manages this project's dependencies and packages it into something runnable.


See Appendix section for detailed instructions on how to install the above on a Mac.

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
Along with a file of updated account status under `/output`.

---

# Design 

### Overview

This simple application reads in data, from CSV source, creates data models, apply transactions where the conditions
are met (not reducing an account balance below $0) and then outputs the updated state of accounts in a file `/output/accounts_post_processing.csv`

When creating this solution I was thinking about and guided by:
- Hexagonal architecture
- SOLID principals
- Testing, both unit and integration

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

```text
AccountDto:
- AccountId : String
- Balance : BigDecimal
```

```text
AccountModel:
- AccountId : String
- Balance : BigDecimal
```

```text
TransactionsDto
- AccountIdSource : String
- AccountIdTarget : String
- Amount:           BigDecimal
```

```text
TransactionsModel
- AccountIdSource : String
- AccountIdTarget : String
- Amount:           BigDecimal
```

Note: BigDecimal is a Java type for currency, doesn't have floating point arithmetic issues if using String constructor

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


## BigDecimal 

Using this type to represent amounts / balances as it does not suffer from floating point arithmetic errors, 
as long as the values are instantiated via the String constructor.

## Error handling

This application has minimal to no error handling and was an intentional choice. Given the assumption below about
correctness of input data, there is no validation layer. This is an area where error handling and choice about how to handle erros with input
data could be meaningful. 

I have some error checking around I/O, both the reading and writing wrap their checked exceptions into unchecked exceptions and will stop
the application if they occur, this was an intentional choice. If an I/O error occurs, the application can be rerun.

I prefer not to use error handling as control flow, if errors were to occur in the processing I would mark the failed transactions and continue processing
valid transactions, more details in the assumptions and extensibility sections below.

---
 
# Assumptions

### Account Identifiers in Accounts are unique. No duplicates presented in examples

Outcome of this assumption:
I haven't included a validation layer when reading in the data.
I haven't defined how the collecting objects into a Map will handle duplicates - current behaviour is to throw an
exception and the processing fails. 

If we needed to solve this problem:
1. Have a validation layer when the data is being read in
2. Define a merge function when adding Accounts to the Map so the behaviour is handled rather than an error occuring

### Transactions are ordered


Outcome of this assumption: Transactions will be applied in the order they occur in the file.
This seems reasonable seeing as there's no other information

Potential problem: If this is not the actual order of transactions, later transactions in the file could fail
if earlier ones have caused the balance to be too low. 

If we needed to solve this problem:
1. Transaction data could be enhanced with timestamp information
2. Order on timestamp (or any agreed upon field / order)

### Transaction amounts are all positive - more generally the input data is not malformed

We can solve this problem with a validation layer.
We can then define how our application will behave when there is bad input data
  - Continue processing and ignoring malformed input rows
  - Stopping processing and requiring data to be cleaned up
  - Alerting on bad input data

This allows us to be less defensive in other sections of code.

### CSV Data to be run on

I've assumed that the only CSV's this application will be run on are the ones provided.

Problem:
The actual test cases are run on a different set of inputs.

Solution

1. Replace the files under src/resources with the actual test files, either:
   - replace the resource files and use the same names: `mable_transactions.csv`, `mable_account_balance.csv`
   - add the new files under src/main/resources, change the resourcePath variables in the `CsvAccountTransactionLoader` to match the new file names
2. Recompile the Jar: $mvn clean package
3. run the program: $java -jar target/MabelCodeTest.jar

---

# Improvements / Future Extensibility

## Processing returns failed transactions along with details of accounts

Instead of just skipping transactions that fail for any reason, return an error signal. 
This could either be a:
  - List of the transactions that failed
  - Creating a Error object that includes transaction details and error details, returning a list of these
With the failure details these could be further processed
  - alerting
  - reprocessing with a back off strategy

## Transactions - adding timestamps to them

The data could be uplifted to include timestamps. Allowing for a clear, easy way to order transactions.
This would be less fragile than the implicit ordering in the transactions file.

## Validation layer

Adding a validation layer on inputs protects against malformed data and allows us to enforce our assumptions
(unique account Id's, amounts always being positive, etc). 

By validating the data at input, we then don't have to defensively program as much. 

We wouldn't need to:

1. Explicitly handle the case of non unique keys when building the Account Map.
2. Check if Data is malformed in the processing layer (or outside the validation layer)
3. Account for negative values in the processing logic - can simply the core logic (without making an assumption)

## Converting back to DTOs before writing

This would better follow the pattern established when reading in the data and gets the benefits of DTOs above.
However for this application I thought that it was overkill and the principal had already been demonstrated in the read direction.

In a real application, converting back to a DTO before writing would be appropriate, simply a shortcut here.

DTO -> Domain Model -> Processing -> Domain Model -> DTO

---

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