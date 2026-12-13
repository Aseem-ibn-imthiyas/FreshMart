
package freshmart.model;

import freshmart.enums.DeliveryTimeSlot;

import java.time.LocalDate;
import java.util.Objects;

public class Delivery {

    private final LocalDate deliveryDate;
    private final DeliveryTimeSlot timeSlot;
    private final String deliveryAddress;

    /**
     * Constructor for creating a new delivery.
     * New deliveries must be scheduled after today.
     */
    public Delivery(
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot,
            String deliveryAddress) {
        this(deliveryDate, timeSlot, deliveryAddress, true);
    }

    /**
     * Private constructor shared by new and restored deliveries.
     */
    private Delivery(
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot,
            String deliveryAddress,
            boolean validateFutureDate) {

        this.deliveryDate = Objects.requireNonNull(
                deliveryDate, "Delivery date is required.");

        this.timeSlot = Objects.requireNonNull(
                timeSlot, "Delivery time slot is required.");

        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery address is required.");
        }

        if (validateFutureDate
                && !deliveryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Same-day and past deliveries are not allowed.");
        }

        this.deliveryAddress = deliveryAddress.trim();
    }

    /**
     * Restores an existing delivery from historical order data.
     * Allows past delivery dates.
     */
    public static Delivery restore(
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot,
            String deliveryAddress) {
        return new Delivery(
                deliveryDate,
                timeSlot,
                deliveryAddress,
                false);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public DeliveryTimeSlot getTimeSlot() {
        return timeSlot;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getDeliveryDetails() {

        return "Date: " + deliveryDate
                + "\nTime Slot: " + timeSlot.getDisplayName()
                + "\nAddress: " + deliveryAddress;
    }
}
