# Equipment Checkout

CS412 final project. A Java Swing application for a university department that lends equipment to students and faculty. Administrators manage the equipment. Customers borrow and return it. All data is stored in SQLite.

## Features

**Administrator**

- Add, edit, view, and remove equipment
- View borrower information
- Monitor all checkout activity

**Customer**

- View equipment that is available
- Check out and return equipment
- View their own checkout history

Every user logs in first. Each role sees only its own tabs, and the database layer refuses any request that the role does not allow.

## Sample accounts

A new database starts with three accounts and five equipment items.

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin` |
| Customer | `customer` | `customer` |
| Customer | `customer2` | `customer2` |

The Sign Up button on the login window creates more customer accounts.

## Requirements

Java 26. Every library is included in the `lib` folder, so nothing else needs to be installed.

- `lib`: the SQLite driver and the BCrypt library (`sqlite-jdbc`, `spring-security-crypto`, `spring-jcl`)
- `lib/junit`: JUnit 5.14.0, for the tests

## Run

**IntelliJ:** open the project folder and run `Main`.

**Command line**, from the project folder:

```bash
javac -cp "lib/*" -d out $(find src -name '*.java')
```

```bash
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" Main
```

The application creates `equipment.db` in the project folder on first run. Delete that file to return to the sample data.

## Tests

In IntelliJ, run the tests in the `test` folder.

The 27 tests cover the three database classes: login, sign up, equipment changes, checkout and return rules, and role restrictions. Each test uses its own in-memory database, so the tests never change `equipment.db`.

## Structure

The source is in `src/`, in four packages.

| Package | Contents |
|---|---|
| `model` | `User`, `Equipment`, `Checkout` (records) and `InvalidOperationException` |
| `view` | Swing windows and tab panels. No logic. |
| `controller` | One controller for each view. Handles clicks and shows messages. |
| `database` | SQL and authorization. One class for each table. |

Three design decisions:

- **Availability is not stored.** Equipment is available when it is not removed and has no open checkout. One SQL view, `available_equipment`, defines that rule.
- **Remove is a soft delete.** Removed equipment keeps its place in checkout history.
- **Checkout and return are each one SQL statement.** The statement changes a row only if the rule allows it, so equipment cannot be checked out twice.

## AI disclosure

This project was built with AI assistance (Claude Code). The initial class diagram and user stories were written in class without AI.
