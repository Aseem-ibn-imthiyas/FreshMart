package freshmart.enums;

public enum DeliveryTimeSlot {

    MORNING("Morning (8 AM - 12 PM)"),
    AFTERNOON("Afternoon (12 PM - 4 PM)"),
    EVENING("Evening (4 PM - 8 PM)");

    private final String displayName;

    DeliveryTimeSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}