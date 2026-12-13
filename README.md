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

## Run

Requires Java 21 or later. Every library is included in the `lib` folder.

Compile, from the project folder:

```bash
javac -cp "lib/*" -d out -sourcepath src src/Main.java
```

Run on macOS or Linux:

```bash
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" Main
```

Run on Windows:

```bat
java --enable-native-access=ALL-UNNAMED -cp "out;lib/*" Main
```

The application creates `equipment.db` in the project folder on first run. Delete that file to return to the sample data.

## Tests

The 31 JUnit tests in `test` cover the database layer: login, sign up, equipment changes, checkout and return rules, role restrictions, and persistence across a restart. The tests use in-memory databases and one temporary file, so they never change `equipment.db`.

## Structure

The source is in `src/`, in four packages.

| Package | Contents |
|---|---|
| `model` | `User`, `Equipment`, `Checkout` (records) and `InvalidOperationException` |
| `view` | Swing windows and tab panels. No logic. |
| `controller` | One controller for each view. Handles clicks and shows messages. |
| `database` | SQL and authorization. One class for each table. |

## AI disclosure

This project was built with AI assistance (Claude Code). The initial class diagram and user stories were written in class without AI.
