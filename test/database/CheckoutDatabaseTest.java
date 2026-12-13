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

        Checkout checkout = johnsOpenCheckout();

        LocalDate today = LocalDate.now();
        assertEquals(
                new Checkout(checkout.checkoutId(), "john", "Camera", "Canon EOS R6", today, today.plusDays(14), null),
                checkout);
        assertTrue(checkouts.getHistory(john).isEmpty());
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

        checkouts.returnEquipment(john, johnsOpenCheckout().checkoutId());

        assertEquals(LocalDate.now(), checkouts.getHistory(john).getFirst().returnDate());
        assertTrue(checkouts.getCheckedOut(john).isEmpty());
        assertEquals(1, equipment.getAvailable().size());
    }

    @Test
    void checkoutCannotBeReturnedTwice() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        int checkoutId = johnsOpenCheckout().checkoutId();
        checkouts.returnEquipment(john, checkoutId);

        assertThrows(InvalidOperationException.class, () -> checkouts.returnEquipment(john, checkoutId));
    }

    @Test
    void customerCannotReturnAnotherCustomersCheckout() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        int checkoutId = johnsOpenCheckout().checkoutId();

        assertThrows(InvalidOperationException.class, () -> checkouts.returnEquipment(sarah, checkoutId));
        assertEquals(1, checkouts.getCheckedOut(john).size());
    }

    @Test
    void checkedOutShowsOnlyOwnCheckouts() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);

        assertTrue(checkouts.getCheckedOut(sarah).isEmpty());
    }

    @Test
    void historyShowsOnlyOwnCheckouts() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        checkouts.returnEquipment(john, johnsOpenCheckout().checkoutId());

        assertTrue(checkouts.getHistory(sarah).isEmpty());
    }

    @Test
    void customerListsShowNewestFirst() throws InvalidOperationException {
        equipment.add(ADMIN, "Laptop", "MacBook Pro 14 inch");
        checkouts.checkOut(john, cameraId);
        checkouts.checkOut(john, equipment.getAvailable().getFirst().equipmentId());
        assertEquals(List.of("Laptop", "Camera"), equipmentNames(checkouts.getCheckedOut(john)));

        for (Checkout checkout : checkouts.getCheckedOut(john)) {
            checkouts.returnEquipment(john, checkout.checkoutId());
        }
        assertEquals(List.of("Laptop", "Camera"), equipmentNames(checkouts.getHistory(john)));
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
        checkouts.returnEquipment(john, johnsOpenCheckout().checkoutId());

        equipment.remove(ADMIN, cameraId);

        assertEquals("Camera", checkouts.getHistory(john).getFirst().equipmentName());
    }

    @Test
    void adminSeesEveryCheckoutWithItsBorrower() throws InvalidOperationException {
        checkouts.checkOut(john, cameraId);
        checkouts.returnEquipment(john, johnsOpenCheckout().checkoutId());
        checkouts.checkOut(sarah, cameraId);

        assertEquals(List.of("sarah", "john"), checkouts.getAll(ADMIN).stream().map(Checkout::borrowerUsername).toList());
    }

    @Test
    void customerCannotSeeEveryCheckout() {
        assertThrows(SecurityException.class, () -> checkouts.getAll(john));
    }

    private List<String> equipmentNames(List<Checkout> list) {
        return list.stream().map(Checkout::equipmentName).toList();
    }

    private Checkout johnsOpenCheckout() {
        return checkouts.getCheckedOut(john).getFirst();
    }
}
