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

- Availability is not stored. Equipment is available when it is not removed and has no checkout row with a null `return_date`.
- Remove is a soft delete. It sets `removed`, so checkout history keeps its equipment. Removed equipment appears in no equipment list.
- The expected return date is the checkout date plus a fixed loan period (one constant). The customer does not enter a date.
- `DatabaseConnection` runs `PRAGMA foreign_keys = ON`.
- `Schema` inserts one default admin when `users` is empty. No other seed data.

## Structure

Source is in `src/`, in four packages. `Main` is at the root of `src/`. Tests are in `test/`.

- `Model`: `User`, `Equipment`, `Checkout`. Immutable data. No SQL, no Swing. `Checkout` carries `borrowerUsername` and `equipmentName` for display.
- `Database`: `DatabaseConnection` (the connection), `Schema` (creates tables), and `UserDatabase`, `EquipmentDatabase`, `CheckoutDatabase`. Each of the three owns all writes to one table. Reads may join other tables.
- `View`: `LoginView`, `SignUpView`, and `DashboardView` (a frame with tabs and a logout button). One panel per tab: `EquipmentPanel`, `BorrowersPanel`, `ActivityPanel` for admins, and `AvailablePanel`, `HistoryPanel` for customers.
- `Controller`: one controller per view or panel, with the same name stem (`EquipmentPanel` and `EquipmentController`). `DashboardController` picks the tabs for the user's role and handles logout.

## Style rules

- One responsibility per class and per method. If a method needs a comment to explain a section, split it.
- Views hold no logic. They expose getters, setters, and `addActionListenerX(ActionListener)` methods.
- Controllers register private inner `ActionListener` classes named `XListener`. They validate input and show every message with `JOptionPane`.
- Database methods are static. Every one except `authenticate` and `addUser` takes the logged-in `User`.
- Admin-only database methods start with `user.requireAdmin()`, which throws `SecurityException`. Customer methods filter by that `User`'s id, never by an id parameter.
- Expected failures are return values, not exceptions. A write returns `false` when it changes no row. `authenticate` returns an empty `Optional` on a wrong username or password.
- Checkout and return are each one conditional statement (`INSERT ... WHERE NOT EXISTS`, `UPDATE ... WHERE return_date IS NULL AND user_id = ?`), so no check can race the write.
- Exceptions are for bugs only. Wrap `SQLException` in `RuntimeException` with a short message.
- SQL goes in text blocks. Every parameter goes through `PreparedStatement`. Use try-with-resources for statements.
- Each database class maps a `ResultSet` row to its model in exactly one private method.
- Model fields are `private final`. Dates are `java.time.LocalDate`, stored as ISO text.
- No `System.out`, no commented-out code, no TODOs, no unused imports, fields, or methods.
- No feature that this file does not name.
- Comments explain why, never what. No em dashes anywhere.

## Build, run, and test

The three library jars are in `~/Downloads` (sqlite-jdbc, spring-security-crypto, spring-jcl). IntelliJ reads them from `FinalProject.iml`.

```bash
javac -cp "$HOME/Downloads/*" -d out $(find src -name '*.java')
```

```bash
java --enable-native-access=ALL-UNNAMED -cp "out:$HOME/Downloads/*" Main
```

Tests are JUnit 5 (version 5.14.0, as in the WaterBill project) and cover the three database classes. `DatabaseConnection` reads its URL from the `db.url` system property and defaults to `jdbc:sqlite:equipment.db`. Tests set it to `jdbc:sqlite::memory:` so they never touch the real file.

## Workflow

- Build in small slices. Each slice gets its own branch off `master` and its own pull request, and includes the tests for its database code.
- A reviewer agent that has not seen the author's reasoning checks each pull request diff against this file. Fix confirmed findings before the user reads the result.
- Only the user merges. Never merge, and never push to `master`.
- Commit messages follow the existing log ("Add simple user sign up").
- Slices: (1) schema, models, login, sign up, empty dashboard. (2) admin equipment tab. (3) customer available and history tabs. (4) admin borrowers and activity tabs. (5) cleanup pass over the whole codebase.
