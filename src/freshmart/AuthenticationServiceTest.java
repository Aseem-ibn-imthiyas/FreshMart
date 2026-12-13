
package freshmart;

import freshmart.model.Customer;
import freshmart.repository.CustomerRepository;
import freshmart.repository.CsvCustomerRepository;
import freshmart.service.AuthenticationService;

import java.nio.file.Files;
import java.nio.file.Path;

public class AuthenticationServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("====================================");
        System.out.println("    FRESHMART AUTHENTICATION TEST");
        System.out.println("====================================");

        Path testDirectory = Files.createTempDirectory("freshmart-auth-test");

        CustomerRepository repository = new CsvCustomerRepository(
                testDirectory.resolve("customers.csv"));

        AuthenticationService authenticationService = new AuthenticationService(repository);

        // Register a customer.
        Customer customer = authenticationService.registerCustomer(
                "USR001",
                "freshmartuser",
                "FreshMart123",
                "199912345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "test@example.com");

        check(
                "Customer registration successful",
                customer != null);

        check(
                "Password stored as hash",
                !customer.getPasswordHash().equals("FreshMart123"));

        check(
                "Customer saved in repository",
                repository.findByUserId("USR001") != null);

        check(
                "Duplicate NIC rejected",
                registrationRejected(authenticationService,
                        "USR002", "anotheruser", "Another123",
                        "199912345678", "another@example.com"));

        check(
                "Duplicate email rejected",
                registrationRejected(authenticationService,
                        "USR002", "anotheruser", "Another123",
                        "200012345678", "test@example.com"));

        check(
                "Duplicate username rejected",
                registrationRejected(authenticationService,
                        "USR002", "freshmartuser", "Another123",
                        "200012345678", "another@example.com"));

        check(
                "Correct customer login accepted",
                authenticationService.authenticateCustomer(
                        "freshmartuser",
                        "FreshMart123") != null);

        check(
                "Incorrect password rejected",
                authenticationService.authenticateCustomer(
                        "freshmartuser",
                        "WrongPassword123") == null);

        check(
                "Unknown username rejected",
                authenticationService.authenticateCustomer(
                        "unknownuser",
                        "FreshMart123") == null);

        check(
                "Null login rejected",
                authenticationService.authenticateCustomer(
                        null,
                        "FreshMart123") == null);

        // Register a second customer for duplicate account tests.
        Customer secondCustomer = authenticationService.registerCustomer(
                        "USR002",
                        "seconduser",
                        "AnotherPass123",
                        "200012345678",
                        "Second Customer",
                        "0711234567",
                        "Galle, Sri Lanka",
                        "second@example.com");

        check(
                        "Second customer registration successful",
                        secondCustomer != null);

        // Test profile updates.
        boolean profileUpdated = false;

        try {

                authenticationService.updateCustomerProfile(
                                "USR001",
                                "Updated Customer",
                                "0777654321",
                                "Kandy, Sri Lanka",
                                "updated@example.com");

                profileUpdated = true;

        } catch (Exception ignored) {
        }

        check(
                        "Customer profile updated successfully",
                        profileUpdated);

        check(
                        "Updated profile information stored correctly",
                        customer.getFullName().equals("Updated Customer")
                                        && customer.getContactNumber().equals("0777654321")
                                        && customer.getDeliveryAddress().equals("Kandy, Sri Lanka")
                                        && customer.getEmail().equals("updated@example.com"));

        // Test duplicate email prevention.
        boolean duplicateEmailRejected = false;

        try {

                authenticationService.updateCustomerProfile(
                                "USR001",
                                "Updated Customer",
                                "0777654321",
                                "Kandy, Sri Lanka",
                                "second@example.com");

        } catch (IllegalArgumentException exception) {

                duplicateEmailRejected = true;
        }

        check(
                        "Duplicate email rejected during profile update",
                        duplicateEmailRejected);

        // Test username updates.
        boolean usernameUpdated = false;

        try {

                authenticationService.updateCustomerUsername(
                                "USR001",
                                "updateduser");

                usernameUpdated = true;

        } catch (Exception ignored) {
        }

        check(
                        "Customer username updated successfully",
                        usernameUpdated);

        check(
                        "Updated username stored correctly",
                        customer.getUsername().equals("updateduser"));

        // Test duplicate username prevention.
        boolean duplicateUsernameRejected = false;

        try {

                authenticationService.updateCustomerUsername(
                                "USR001",
                                "seconduser");

        } catch (IllegalArgumentException exception) {

                duplicateUsernameRejected = true;
        }

        check(
                        "Duplicate username rejected",
                        duplicateUsernameRejected);

        // Test password changes.
        boolean incorrectCurrentPasswordRejected = false;

        try {

                authenticationService.changeCustomerPassword(
                                "USR001",
                                "WrongPassword123",
                                "FreshMart456");

        } catch (IllegalArgumentException exception) {

                incorrectCurrentPasswordRejected = true;
        }

        check(
                        "Incorrect current password rejected",
                        incorrectCurrentPasswordRejected);

        boolean passwordChanged = false;

        try {

                authenticationService.changeCustomerPassword(
                                "USR001",
                                "FreshMart123",
                                "FreshMart456");

                passwordChanged = true;

        } catch (Exception ignored) {
        }

        check(
                        "Customer password changed successfully",
                        passwordChanged);

        check(
                        "New password stored as a secure hash",
                        !customer.getPasswordHash().equals("FreshMart456"));

        // Prevent reusing the current password.
        boolean samePasswordRejected = false;

        try {

                authenticationService.changeCustomerPassword(
                                "USR001",
                                "FreshMart456",
                                "FreshMart456");

        } catch (IllegalArgumentException exception) {

                samePasswordRejected = true;
        }

        check(
                        "Reusing the current password rejected",
                        samePasswordRejected);

        // Verify authentication after reloading persistent data.
        CustomerRepository reloadedRepository = new CsvCustomerRepository(
                testDirectory.resolve("customers.csv"));

        AuthenticationService reloadedService = new AuthenticationService(reloadedRepository);

        check(
                        "Login works after repository reload with updated username",
                        reloadedService.authenticateCustomer(
                                        "updateduser",
                                        "FreshMart456") != null);

        check(
                        "Old username cannot authenticate after update",
                        reloadedService.authenticateCustomer(
                                        "freshmartuser",
                                        "FreshMart456") == null);

        check(
                        "Old password cannot authenticate after password change",
                        reloadedService.authenticateCustomer(
                                        "updateduser",
                                        "FreshMart123") == null);

        Customer reloadedCustomer = reloadedRepository.findByUserId("USR001");

        check(
                        "Updated profile persists after repository reload",
                        reloadedCustomer != null
                                        && reloadedCustomer.getFullName().equals("Updated Customer")
                                        && reloadedCustomer.getEmail().equals("updated@example.com")
                                        && reloadedCustomer.getDeliveryAddress().equals("Kandy, Sri Lanka"));

        check(
                        "Updated username persists after repository reload",
                        reloadedCustomer != null
                                        && reloadedCustomer.getUsername().equals("updateduser"));

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL AUTHENTICATION TESTS PASSED"
                        : "SOME AUTHENTICATION TESTS FAILED");

        System.out.println("====================================");
    }

    private static boolean registrationRejected(
            AuthenticationService service,
            String userId,
            String username,
            String password,
            String nic,
            String email) {

        try {

            service.registerCustomer(
                    userId,
                    username,
                    password,
                    nic,
                    "Another Customer",
                    "0779876543",
                    "Colombo, Sri Lanka",
                    email);

            return false;

        } catch (IllegalArgumentException exception) {
            return true;

        } catch (Exception exception) {
            return false;
        }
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
