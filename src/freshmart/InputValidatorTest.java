
package freshmart;

import freshmart.util.InputValidator;

import java.math.BigDecimal;

public class InputValidatorTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("      FRESHMART VALIDATION TEST");
        System.out.println("====================================");

        check("Valid email",
                InputValidator.isValidEmail("user@example.com"));

        check("Invalid email",
                !InputValidator.isValidEmail("invalid-email"));

        check("Valid Sri Lankan phone",
                InputValidator.isValidPhoneNumber("0771234567"));

        check("Valid international phone",
                InputValidator.isValidPhoneNumber("+94771234567"));

        check("Invalid phone",
                !InputValidator.isValidPhoneNumber("12345"));

        check("Valid old-format NIC",
                InputValidator.isValidNIC("123456789V"));

        check("Valid new-format NIC",
                InputValidator.isValidNIC("199912345678"));

        check("Invalid NIC",
                !InputValidator.isValidNIC("12345"));

        check("Valid username",
                InputValidator.isValidUsername("freshmart_user"));

        check("Invalid short username",
                !InputValidator.isValidUsername("abc"));

        check("Valid password",
                InputValidator.isValidPassword("FreshMart123"));

        check("Invalid short password",
                !InputValidator.isValidPassword("12345"));

        check("Valid product price",
                InputValidator.isValidPrice(
                        new BigDecimal("250.00")));

        check("Invalid zero price",
                !InputValidator.isValidPrice(BigDecimal.ZERO));

        check("Valid stock quantity",
                InputValidator.isValidStockQuantity(10));

        check("Invalid negative stock",
                !InputValidator.isValidStockQuantity(-1));

        check("Valid order quantity",
                InputValidator.isValidOrderQuantity(2));

        check("Invalid order quantity",
                !InputValidator.isValidOrderQuantity(0));

        check("Minimum order requirement",
                InputValidator.meetsMinimumOrderValue(
                        new BigDecimal("2500"),
                        new BigDecimal("2000")));

        check("Email normalisation",
                InputValidator.normaliseEmail(" TEST@EXAMPLE.COM ")
                        .equals("test@example.com"));

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL VALIDATION TESTS PASSED"
                        : "SOME VALIDATION TESTS FAILED");

        System.out.println("====================================");
    }

    private static void check(
            String description,
            boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}
