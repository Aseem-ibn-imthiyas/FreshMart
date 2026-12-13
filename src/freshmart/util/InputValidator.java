
package freshmart.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:0\\d{9}|\\+94\\d{9})$");

    private static final Pattern NIC_PATTERN = Pattern.compile("^(?:\\d{9}[VvXx]|\\d{12})$");

    private InputValidator() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isValidEmail(String email) {
        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null
                && PHONE_PATTERN.matcher(phoneNumber.trim()).matches();
    }

    public static boolean isValidNIC(String nic) {
        return nic != null
                && NIC_PATTERN.matcher(nic.trim()).matches();
    }

    public static boolean isValidUsername(String username) {

        if (username == null) {
            return false;
        }

        String value = username.trim();

        return value.length() >= 4
                && value.length() <= 30
                && value.matches("[A-Za-z0-9_.]+");
    }

    public static boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 8
                && password.length() <= 128
                && !password.isBlank();
    }

    public static boolean isValidPrice(BigDecimal price) {
        return price != null
                && price.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidStockQuantity(int quantity) {
        return quantity >= 0;
    }

    public static boolean isValidOrderQuantity(int quantity) {
        return quantity > 0;
    }

    public static boolean meetsMinimumOrderValue(
            BigDecimal orderValue,
            BigDecimal minimumValue) {
        return orderValue != null
                && minimumValue != null
                && orderValue.compareTo(minimumValue) >= 0;
    }

    public static String normaliseEmail(String email) {

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                    "Invalid email address.");
        }

        return email.trim().toLowerCase();
    }

    public static String normaliseNIC(String nic) {

        if (!isValidNIC(nic)) {
            throw new IllegalArgumentException(
                    "Invalid NIC number.");
        }

        return nic.trim().toUpperCase();
    }

    public static String normalisePhoneNumber(String phoneNumber) {

        if (!isValidPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "Invalid contact number.");
        }

        return phoneNumber.trim();
    }
}
