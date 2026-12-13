package model;

import java.time.LocalDate;

public record Checkout(
        int checkoutId,
        String borrowerUsername,
        String equipmentName,
        String equipmentDescription,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate) {

    public boolean isOpen() {
        return returnDate == null;
    }
}
