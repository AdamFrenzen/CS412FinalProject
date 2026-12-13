package database;

import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDatabaseTest {
    private UserDatabase users;

    @BeforeEach
    void createEmptyDatabase() {
        Connection connection = DatabaseConnection.open("jdbc:sqlite::memory:");
        Schema.create(connection);
        users = new UserDatabase(connection);
    }

    @Test
    void addedUserCanLogInAsCustomer() throws InvalidOperationException {
        users.addUser("john", "secret", "John Smith", "john@example.edu");

        User user = users.authenticate("john", "secret").orElseThrow();

        assertEquals(new User(user.userId(), "john", Role.CUSTOMER, "John Smith", "john@example.edu"), user);
    }

    @Test
    void wrongPasswordIsRejected() throws InvalidOperationException {
        users.addUser("john", "secret", "John Smith", "john@example.edu");

        assertTrue(users.authenticate("john", "wrong").isEmpty());
    }

    @Test
    void unknownUsernameIsRejected() throws InvalidOperationException {
        users.addUser("john", "secret", "John Smith", "john@example.edu");

        assertTrue(users.authenticate("nobody", "secret").isEmpty());
    }

    @Test
    void takenUsernameIsRejected() throws InvalidOperationException {
        users.addUser("john", "secret", "John Smith", "john@example.edu");

        assertThrows(InvalidOperationException.class,
                () -> users.addUser("john", "other", "John Jones", "jones@example.edu"));
    }

    @Test
    void passwordOver72CharactersIsRejected() {
        assertThrows(InvalidOperationException.class,
                () -> users.addUser("john", "x".repeat(73), "John Smith", "john@example.edu"));
    }

    @Test
    void passwordOf72CharactersIsAccepted() throws InvalidOperationException {
        users.addUser("john", "x".repeat(72), "John Smith", "john@example.edu");

        assertTrue(users.authenticate("john", "x".repeat(72)).isPresent());
    }

    @Test
    void borrowersAreTheCustomers() {
        users.addDefaultUsers();
        User admin = users.authenticate("admin", "admin").orElseThrow();

        assertEquals(List.of("customer", "customer2"), users.getBorrowers(admin).stream().map(User::username).toList());
    }

    @Test
    void customerCannotListBorrowers() {
        users.addDefaultUsers();
        User customer = users.authenticate("customer", "customer").orElseThrow();

        assertThrows(SecurityException.class, () -> users.getBorrowers(customer));
    }

    @Test
    void defaultUsersCanLogInWithTheirRoles() {
        users.addDefaultUsers();

        assertEquals(Role.ADMIN, users.authenticate("admin", "admin").orElseThrow().role());
        assertEquals(Role.CUSTOMER, users.authenticate("customer", "customer").orElseThrow().role());
        assertEquals(Role.CUSTOMER, users.authenticate("customer2", "customer2").orElseThrow().role());
    }

    @Test
    void addingDefaultUsersTwiceDoesNotFail() {
        users.addDefaultUsers();
        users.addDefaultUsers();

        assertTrue(users.authenticate("admin", "admin").isPresent());
    }
}
