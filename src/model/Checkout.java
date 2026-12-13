package model;

import java.time.LocalDate;

public record Checkout(int checkoutId, String equipmentName, LocalDate checkoutDate, LocalDate dueDate, LocalDate returnDate) {
    public boolean isOpen() {
        return returnDate == null;
    }
}
