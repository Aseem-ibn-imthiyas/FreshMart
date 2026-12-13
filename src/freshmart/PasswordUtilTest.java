
package freshmart;

import freshmart.util.PasswordUtil;

public class PasswordUtilTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("       FRESHMART PASSWORD TEST");
        System.out.println("====================================");

        String password = "FreshMart123";

        String firstHash = PasswordUtil.hashPassword(password);

        check(
                "Password hash generated",
                firstHash != null && !firstHash.isBlank());

        check(
                "Password is not stored as plain text",
                !firstHash.equals(password));

        check(
                "Correct password accepted",
                PasswordUtil.verifyPassword(password, firstHash));

        check(
                "Incorrect password rejected",
                !PasswordUtil.verifyPassword("WrongPassword123", firstHash));

        String secondHash = PasswordUtil.hashPassword(password);

        check(
                "Random salt generates different hashes",
                !firstHash.equals(secondHash));

        check(
                "Same password verifies against second hash",
                PasswordUtil.verifyPassword(password, secondHash));

        check(
                "Null password rejected",
                !PasswordUtil.verifyPassword(null, firstHash));

        check(
                "Null stored hash rejected",
                !PasswordUtil.verifyPassword(password, null));

        check(
                "Malformed hash rejected",
                !PasswordUtil.verifyPassword(password, "invalid-hash"));

        boolean shortPasswordRejected = false;

        try {
            PasswordUtil.hashPassword("12345");
        } catch (IllegalArgumentException exception) {
            shortPasswordRejected = true;
        }

        check(
                "Short password rejected",
                shortPasswordRejected);

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL PASSWORD TESTS PASSED"
                        : "SOME PASSWORD TESTS FAILED");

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
