package freshmart.enums;

public enum StockStatus {

    IN_STOCK,
    LOW_STOCK,
    OUT_OF_STOCK;

    public static StockStatus fromQuantity(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative."
            );
        }

        if (quantity == 0) {
            return OUT_OF_STOCK;
        }

        if (quantity <= 5) {
            return LOW_STOCK;
        }

        return IN_STOCK;
    }
}