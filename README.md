# E-Banking System

A simulated e-banking backend in Java supporting multi-user account
management, card operations, multi-currency transactions, and financial
reporting. Built with a modular, pattern-driven architecture.

## Features

### Account & Card Management
- Create classic and savings accounts with auto-generated IBANs
- Create standard cards and one-time-use cards per account
- Set minimum balance thresholds with automatic card freezing
- Delete cards and accounts with full validation

### Transactions
- `addFunds` — deposit into any account
- `sendMoney` — bank transfer between any two accounts with
  automatic currency conversion
- `payOnline` — card payment to a merchant with fraud checks
- `splitPayment` — divide a bill equally across multiple accounts
- `addInterest` / `changeInterestRate` — savings account interest

### Multi-Currency Support
Exchange rates are modelled as a weighted directed graph. Any
conversion between currencies — even indirect ones — is resolved
via **Dijkstra's shortest path** over the exchange rate graph,
automatically computing chained conversion rates.

### Reporting
- `printTransactions` — full chronological transaction history
- `report` — account statement filtered by time interval
- `spendingsReport` — spending breakdown by merchant category

## Design Patterns

### Singleton — `DataManager`
A single `DataManager` instance acts as the central data store for
all users, accounts, exchange rates, and IBAN aliases throughout
the application's lifecycle. Instantiation is controlled via a
private constructor and a `getInstance()` method.

### Command — `Command` interface + `CommandManager`
Every banking operation is encapsulated as a class implementing
the `Command` interface with a single `execute` method. The
`CommandManager` factory maps command name strings to their
corresponding implementations, fully decoupling the dispatcher
from the business logic. Adding a new command requires no changes
to existing code.

## Project Structure
```
src/main/java/org/poo/
├── commands/       # One class per command (AddFundsCommand, PayOnlineCommand, ...)
│   ├── Command.java          # Interface
│   └── CommandManager.java   # Factory
├── data/           # Domain model
│   ├── DataManager.java      # Singleton central store
│   ├── ExchangeRateGraph.java # Dijkstra-based currency converter
│   ├── User.java
│   ├── Account.java
│   ├── SavingsAccount.java
│   ├── Card.java
│   └── Transaction.java
├── fileio/         # Input deserialization (Jackson)
├── utils/          # Transaction processing utilities
└── main/           # Entry point
```

## Building
```bash
mvn compile
```

## Technologies

Java · OOP Design Patterns · JGraphT · Dijkstra's Algorithm ·
Jackson · Maven