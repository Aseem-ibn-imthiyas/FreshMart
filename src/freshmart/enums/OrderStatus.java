
package freshmart.enums;

public enum OrderStatus {

    PLACED,
    CONFIRMED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    public boolean canBeCancelled() {

        return this != OUT_FOR_DELIVERY
                && this != DELIVERED
                && this != CANCELLED;
    }
}
