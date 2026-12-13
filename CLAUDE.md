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
- Sign up creates `CUSTOMER` accounts only.
- Invalid operations are blocked (checking out unavailable equipment, returning twice).

## Structure

Source is in `src/`, in four packages. `Main` is at the root of `src/`.

- `Model`: `User`, `Equipment`, `Checkout`. Immutable data. No SQL, no Swing.
- `Database`: `DatabaseConnection` (the connection), `Schema` (creates tables), and `UserDatabase`, `EquipmentDatabase`, `CheckoutDatabase` (queries for one table each).
- `View`: `LoginView`, `AdminView`, `CustomerView`. Swing components only.
- `Controller`: `LoginController`, `AdminController`, `CustomerController`.

Availability is not stored. Equipment is available when it has no checkout row with a null return date.

## Style rules

- One responsibility per class and per method. If a method needs a comment to explain a section, split it.
- Views hold no logic. They expose getters, setters, and `addActionListenerX(ActionListener)` methods.
- Controllers register private inner `ActionListener` classes named `XListener`. They validate input and show errors with `JOptionPane`.
- Database methods are static and take the logged-in `User` when the result depends on the role. They throw `SecurityException` on a role violation.
- SQL goes in text blocks. Every parameter goes through `PreparedStatement`.
- Each database class maps a `ResultSet` row to its model in exactly one private method.
- Use try-with-resources for statements. Wrap `SQLException` in `RuntimeException` with a short message.
- Model fields are `private final`. Dates are `java.time.LocalDate`, stored as ISO text.
- No `System.out`, no commented-out code, no TODOs, no unused imports, fields, or methods.
- No feature that the requirements do not name.
- Comments explain why, never what. No em dashes anywhere.

## Build and run

The three library jars are in `~/Downloads` (sqlite-jdbc, spring-security-crypto, spring-jcl). IntelliJ reads them from `FinalProject.iml`.

```bash
javac -cp "$HOME/Downloads/*" -d out $(find src -name '*.java')
```

```bash
java -cp "out:$HOME/Downloads/*" Main
```

## Workflow

- Build in small slices. Each slice gets its own branch off `master` and its own pull request.
- A reviewer agent that has not seen the author's reasoning checks each pull request diff against this file. Fix confirmed findings before the user reads the result.
- Only the user merges. Never merge, and never push to `master`.
- Commit messages follow the existing log ("Add simple user sign up").
- Slices: (1) schema, models, login fixes. (2) admin equipment CRUD. (3) customer checkout, return, history. (4) admin borrowers and activity. (5) JUnit 5 tests and a cleanup pass.
