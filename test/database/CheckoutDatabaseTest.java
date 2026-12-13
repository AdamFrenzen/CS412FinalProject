package database;

import model.Checkout;
import model.InvalidOperationException;
import model.User;
import model.User.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckoutDatabaseTest {
    private static final User ADMIN = new User(0, "admin", Role.ADMIN, "Administrator", "admin@example.edu");

    private EquipmentDatabase equipment;
    private CheckoutDatabase checkouts;
    private User john;
    private User sarah;
    private int cameraId;

    @BeforeEach
    void createDatabaseWithTwoCustomersAndOneCamera() throws InvalidOperationException {
        Connection connection = DatabaseConnection.open("jdbc:sqlite::memory:");
        Schema.create(connection);
        UserDatabase users = new UserDatabase(connection);
        users.addUser("john", "secret", "John Smith", "john@example.edu");
        users.addUser("sarah", "secret", "Sarah Jones", "sarah@example.edu");
        john = users.authenticate("john", "secret").orElseThrow();
        sarah = users.authenticate("sarah", "secret").orElseThrow();
        equipment = new EquipmentDatabase(connection);
        equipment.add(ADMIN, "Camera", "Canon EOS R6");
        cameraId = equipment.getAvailable().getFirst().equipmentId();
        checkouts = new CheckoutDatabase(connection);
    }

    @Test
    void checkoutRecordsEquipmentAndDates() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        Checkout checkout = johnsLatestCheckout();

        LocalDate today = LocalDate.now();
        assertEquals(
                new Checkout(checkout.checkoutId(), "john", "Camera", "Canon EOS R6", today, today.plusDays(14), null),
                checkout);
    }

    @Test
    void checkedOutEquipmentIsNotAvailable() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        assertTrue(equipment.getAvailable().isEmpty());
    }

    @Test
    void checkedOutEquipmentCannotBeCheckedOutAgain() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        assertThrows(InvalidOperationException.class, () -> checkouts.checkOut(sarah, cameraId));
    }

    @Test
    void removedEquipmentCannotBeCheckedOut() throws InvalidOperationException {
        equipment.remove(ADMIN, cameraId);

        assertThrows(InvalidOperationException.class, () -> checkouts.checkOut(john, cameraId));
    }

    @Test
    void returnRecordsDateAndMakesEquipmentAvailable() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        checkouts.returnEquipment(john, johnsLatestCheckout().checkoutId());

        assertEquals(LocalDate.now(), johnsLatestCheckout().returnDate());
        assertEquals(1, equipment.getAvailable().size());
    }

    @Test
    void checkoutCannotBeReturnedTwice() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        int checkoutId = johnsLatestCheckout().checkoutId();
        checkouts.returnEquipment(john, checkoutId);

        assertThrows(InvalidOperationException.class, () -> checkouts.returnEquipment(john, checkoutId));
    }

    @Test
    void customerCannotReturnAnotherCustomersCheckout() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        int checkoutId = johnsLatestCheckout().checkoutId();

        assertThrows(InvalidOperationException.class, () -> checkouts.returnEquipment(sarah, checkoutId));
        assertTrue(johnsLatestCheckout().isOpen());
    }

    @Test
    void historyShowsOnlyOwnCheckouts() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        assertTrue(checkouts.getHistory(sarah).isEmpty());
    }

    @Test
    void checkedOutEquipmentCannotBeRemoved() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        assertThrows(InvalidOperationException.class, () -> equipment.remove(ADMIN, cameraId));
        assertEquals(1, equipment.getAll(ADMIN).size());
    }

    @Test
    void removedEquipmentStaysInHistory() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        checkouts.returnEquipment(john, johnsLatestCheckout().checkoutId());

        equipment.remove(ADMIN, cameraId);

        assertEquals("Camera", johnsLatestCheckout().equipmentName());
    }

    @Test
    void adminSeesEveryCheckoutWithItsBorrower() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        checkouts.returnEquipment(john, johnsLatestCheckout().checkoutId());
        checkouts.checkOut(sarah, cameraId);

        assertEquals(List.of("sarah", "john"), checkouts.getAll(ADMIN).stream().map(Checkout::borrowerUsername).toList());
    }

    @Test
    void customerCannotSeeEveryCheckout() {
        assertThrows(SecurityException.class, () -> checkouts.getAll(john));
    }

    private Checkout johnsLatestCheckout() {
        return checkouts.getHistory(john).getFirst();
    }
}
