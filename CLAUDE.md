# Equipment Checkout (CS412 final project)

A Java Swing app for a university department. Administrators manage equipment. Customers borrow and return it. All data persists in SQLite.

Code style is the top priority: simple, minimal, easy to read, one responsibility per class. The grade covers design and maintainability, not only function.

## Requirements

- Users must log in before they see anything. Two roles: `ADMIN` and `CUSTOMER`.
- Authorization is enforced in the database layer, not only by hiding buttons.
- Admin: add, edit, view, and remove equipment. View borrowers. Monitor checkout activity.
- Customer: view available equipment, check out, return, view own checkout history.
- A customer must never see or change another customer's information or history.
- A checkout stores borrower, equipment, checkout date, and expected return date.
- A return stores the actual return date and makes the equipment available again.
- Sign up creates `CUSTOMER` accounts only. Every user can log out.
- Invalid operations are blocked: checking out unavailable equipment, returning twice, removing equipment that is checked out.

## Data

The database file is `equipment.db`. It is not tracked by git (`*.db` is in `.gitignore`).

- `users`: `user_id`, `username` (unique), `password_hash`, `role`, `name`, `email`. Borrower information is `username`, `name`, and `email`.
- `equipment`: `equipment_id`, `name`, `description`, `removed`.
- `checkout`: `checkout_id`, `user_id`, `equipment_id`, `checkout_date`, `due_date`, `return_date`.

Rules:

- Availability is not stored. Equipment is available when it is not removed and has no checkout row with a null `return_date`. The SQL view `available_equipment` is the one definition of that rule, and every query that needs it reads the view.
- Remove is a soft delete. It sets `removed`, so checkout history keeps its equipment. Removed equipment appears in no equipment list.
- The expected return date is the checkout date plus a fixed loan period (one constant). The customer does not enter a date.
- `DatabaseConnection.open(url)` returns a connection with `PRAGMA foreign_keys = ON`.
- Seed data makes a fresh database usable. `UserDatabase.addDefaultUsers()` inserts one admin and two customers unless they exist. `EquipmentDatabase.addDefaultEquipment()` fills the equipment table only while it has no rows. `Main` calls both at startup.

## Structure

Source is in `src/`, in four lowercase packages. `Main` is at the root of `src/`. Tests are in `test/`.

- `model`: `User`, `Equipment`, `Checkout`. Records. No SQL, no Swing. `Checkout` carries `borrowerUsername`, `equipmentName`, and `equipmentDescription` for display. Also `InvalidOperationException`.
- `database`: `DatabaseConnection`, `Schema`, and `UserDatabase`, `EquipmentDatabase`, `CheckoutDatabase`. Each of the three owns all writes to one table. Reads may join other tables. `SqlRunner` (package-private) prepares, runs, and closes every statement. `Databases` is a record that carries the three database objects to the controllers.
- `view`: `LoginView`, `SignUpView` (a dialog over the login frame), and `HomeView` (a frame with tabs and a logout button). One panel per tab: `EquipmentPanel`, `BorrowersPanel`, `ActivityPanel` for admins, and `AvailablePanel`, `CheckedOutPanel`, `HistoryPanel` for customers. `CheckedOutPanel` lists the customer's open checkouts and holds the Return button. `HistoryPanel` lists the returned ones. Every panel extends `TabPanel<T>`, which holds the panel's `RecordTable<T>` and reports when its tab is shown. `RecordTable` shows a list of records and returns the selected one. A panel class adds only its columns and its own buttons.
- `controller`: one controller per view or panel, with the same name stem (`EquipmentPanel` and `EquipmentController`). `HomeController` picks the tabs for the user's role and handles logout.
- `Main` opens the connection, runs `Schema`, creates the three database objects, adds the seed data, and starts `LoginController`.

## Style rules

- One responsibility per class and per method. If a method needs a comment to explain a section, split it.
- Views hold no logic. They expose getters, setters, and `addXListener` methods (`addLoginListener(ActionListener)`, `addSelectionListener(ListSelectionListener)`).
- Controllers register each listener as a one-statement lambda or method reference: `view.addLoginListener(e -> login())`. They validate input and show every message with `JOptionPane`.
- No static state. Each database class takes the `Connection` in its constructor, and each controller takes the database objects it needs in its constructor.
- Admin-only database methods take the logged-in `User` and start with `user.requireAdmin()`, which throws `SecurityException`. Customer methods take the `User` and filter by its id, never by an id parameter. `getAvailable` is open to every role and takes no user.
- A write that a rule blocks throws `InvalidOperationException`, a checked exception whose message says which rule (equipment unavailable, username taken). The controller shows that message.
- `authenticate` returns an empty `Optional` on a wrong username or password.
- Checkout and return are each one conditional statement (`INSERT ... SELECT ... FROM available_equipment`, `UPDATE ... WHERE return_date IS NULL AND user_id = ?`), so no check can race the write. They throw when no row changes.
- Unchecked exceptions are for bugs only. `SqlRunner` wraps `SQLException` in `RuntimeException`.
- Database classes run all SQL through `SqlRunner`: `sql.update(...)` and `sql.query(...)`. SQL goes in text blocks. Every value is a parameter, never concatenated.
- Each database class maps a `ResultSet` row to its model in exactly one private method (`toEquipment`).
- Buttons that act on a selected row are disabled while no row is selected.
- A panel controller loads its data in a listener registered with `view.addShownListener`, so every tab is current when the user opens it.
- Models are records. Dates are `java.time.LocalDate`, stored as ISO text.
- No `System.out`, no commented-out code, no TODOs, no unused imports, fields, or methods.
- No feature that this file does not name.
- Comments explain why, never what. No em dashes anywhere.

## Build, run, and test

Every library jar is in the repository. `lib` holds the three that the app needs (sqlite-jdbc, spring-security-crypto, spring-jcl), and `lib/junit` holds JUnit 5.14.0. `Equipment-Checkout.iml` points IntelliJ at both folders.

```bash
javac -cp "lib/*" -d out $(find src -name '*.java')
```

```bash
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" Main
```

Tests are JUnit 5 and cover the three database classes. Each test opens its own `jdbc:sqlite::memory:` connection, so tests never touch the real file. The one exception is `PersistenceTest`, which reopens a database file in a temporary folder.

## Workflow

- Each change gets its own branch off `master` and its own pull request, and includes the tests for its database code. A change adds only the tables, models, and methods that it uses.
- A reviewer agent that has not seen the author's reasoning checks each pull request. It reports only bugs with a concrete trigger, tests that cannot fail, and lines that can be deleted. It gives no naming opinions and no hardening for unlikely input. Zero findings is the expected result.
- Apply a finding only when it fixes a real fault or makes the code shorter. A finding that adds code goes to the user as a question, not into the pull request.
- Only the user merges. Never merge, and never push to `master`.
- Commit messages follow the existing log ("Add simple user sign up").
