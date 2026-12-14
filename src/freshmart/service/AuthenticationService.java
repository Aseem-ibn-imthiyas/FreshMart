
package freshmart.service;

import freshmart.model.Admin;
import freshmart.model.Customer;
import freshmart.repository.CustomerRepository;
import freshmart.util.InputValidator;
import freshmart.util.PasswordUtil;

import java.io.IOException;
import java.util.Objects;

public class AuthenticationService {

    private final CustomerRepository customerRepository;

    public AuthenticationService(
            CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(
                customerRepository,
                "Customer repository is required.");
    }

    /**
     * Registers a new customer with a securely hashed password.
     */
    public Customer registerCustomer(
            String userId,
            String username,
            String password,
            String nic,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email) throws IOException {

        // Validate required information.
        if (!InputValidator.isNotBlank(userId)) {
            throw new IllegalArgumentException(
                    "User ID is required.");
        }

        if (!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException(
                    "Username must contain 4-30 valid characters.");
        }

        if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (!InputValidator.isValidNIC(nic)) {
            throw new IllegalArgumentException(
                    "Invalid NIC number.");
        }

        if (!InputValidator.isNotBlank(fullName)) {
            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (!InputValidator.isValidPhoneNumber(contactNumber)) {
            throw new IllegalArgumentException(
                    "Invalid contact number.");
        }

        if (!InputValidator.isNotBlank(deliveryAddress)) {
            throw new IllegalArgumentException(
                    "Delivery address is required.");
        }

        if (!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException(
                    "Invalid email address.");
        }

        String normalisedNIC = InputValidator.normaliseNIC(nic);

        String normalisedEmail = InputValidator.normaliseEmail(email);

        String normalisedPhone = InputValidator.normalisePhoneNumber(contactNumber);

        // Prevent duplicate NIC registration.
        if (customerRepository.findByNIC(normalisedNIC) != null) {
            throw new IllegalArgumentException(
                    "An account with this NIC already exists.");
        }

        // Prevent duplicate email registration.
        if (customerRepository.findByEmail(normalisedEmail) != null) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        // Prevent duplicate usernames.
        boolean usernameExists = customerRepository.findAll()
                .stream()
                .anyMatch(customer -> customer.getUsername().equalsIgnoreCase(
                        username.trim()));

        if (usernameExists) {
            throw new IllegalArgumentException(
                    "This username is already taken.");
        }

        // Hash the password before storing it.
        String passwordHash = PasswordUtil.hashPassword(password);

        Customer customer = new Customer(
                userId.trim(),
                username.trim(),
                passwordHash,
                normalisedNIC,
                fullName.trim(),
                normalisedPhone,
                deliveryAddress.trim(),
                normalisedEmail);

        boolean saved = customerRepository.save(customer);

        if (!saved) {
            throw new IllegalStateException(
                    "Unable to register customer. Account may already exist.");
        }

        return customer;
    }

    /**
     * Authenticates a customer using username and password.
     * Returns null when credentials are invalid.
     */
    public Customer authenticateCustomer(
            String username,
            String password) {

        if (!InputValidator.isNotBlank(username)
                || password == null) {
            return null;
        }

        return customerRepository.findAll()
                .stream()
                .filter(customer -> customer.getUsername().equalsIgnoreCase(
                        username.trim()))
                .filter(customer -> PasswordUtil.verifyPassword(
                        password,
                        customer.getPasswordHash()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Authenticates an administrator.
     * The administrator account is supplied by the application.
     */
    public Admin authenticateAdmin(
            Admin admin,
            String username,
            String password) {

        if (admin == null
                || !InputValidator.isNotBlank(username)
                || password == null) {
            return null;
        }

        boolean usernameMatches = admin.getUsername().equalsIgnoreCase(username.trim());

        boolean passwordMatches = PasswordUtil.verifyPassword(
                password,
                admin.getPasswordHash());

        return usernameMatches && passwordMatches
                ? admin
                : null;
    }


        /**
         * Updates a customer's personal profile.
         */
        public void updateCustomerProfile(
                        String userId,
                        String fullName,
                        String contactNumber,
                        String deliveryAddress,
                        String email) throws IOException {

                Customer customer = requireCustomer(userId);

                // Validate updated information.
                if (!InputValidator.isNotBlank(fullName)) {
                        throw new IllegalArgumentException(
                                        "Full name is required.");
                }

                if (!InputValidator.isValidPhoneNumber(contactNumber)) {
                        throw new IllegalArgumentException(
                                        "Invalid contact number.");
                }

                if (!InputValidator.isNotBlank(deliveryAddress)) {
                        throw new IllegalArgumentException(
                                        "Delivery address is required.");
                }

                if (!InputValidator.isValidEmail(email)) {
                        throw new IllegalArgumentException(
                                        "Invalid email address.");
                }

                String normalisedEmail = InputValidator.normaliseEmail(email);

                // Check whether another customer already uses this email.
                Customer existingEmailOwner = customerRepository.findByEmail(normalisedEmail);

                if (existingEmailOwner != null
                                && !existingEmailOwner.getUserId().equalsIgnoreCase(userId.trim())) {

                        throw new IllegalArgumentException(
                                        "This email address is already registered.");
                }

                // Preserve previous information for rollback.
                String oldFullName = customer.getFullName();
                String oldContactNumber = customer.getContactNumber();
                String oldDeliveryAddress = customer.getDeliveryAddress();
                String oldEmail = customer.getEmail();

                customer.updateProfile(
                                fullName.trim(),
                                InputValidator.normalisePhoneNumber(contactNumber),
                                deliveryAddress.trim(),
                                normalisedEmail);

                try {

                        if (!customerRepository.update(customer)) {
                                throw new IllegalStateException(
                                                "Unable to save customer profile.");
                        }

                } catch (IOException | RuntimeException exception) {

                        customer.updateProfile(
                                        oldFullName,
                                        oldContactNumber,
                                        oldDeliveryAddress,
                                        oldEmail);

                        throw exception;
                }
        }

        /**
         * Changes a customer's username.
         */
        public void updateCustomerUsername(
                        String userId,
                        String newUsername) throws IOException {

                Customer customer = requireCustomer(userId);

                if (!InputValidator.isValidUsername(newUsername)) {
                        throw new IllegalArgumentException(
                                        "Username must contain 4-30 valid characters.");
                }

                String normalisedUsername = newUsername.trim();

                boolean usernameExists = customerRepository.findAll()
                                .stream()
                                .anyMatch(existing -> !existing.getUserId().equalsIgnoreCase(userId.trim())
                                                && existing.getUsername().equalsIgnoreCase(
                                                                normalisedUsername));

                if (usernameExists) {
                        throw new IllegalArgumentException(
                                        "This username is already taken.");
                }

                String oldUsername = customer.getUsername();

                customer.setUsername(normalisedUsername);

                try {

                        if (!customerRepository.update(customer)) {
                                throw new IllegalStateException(
                                                "Unable to save the new username.");
                        }

                } catch (IOException | RuntimeException exception) {

                        customer.setUsername(oldUsername);

                        throw exception;
                }
        }

        /**
         * Changes a customer's password after verifying the current password.
         */
        public void changeCustomerPassword(
                        String userId,
                        String currentPassword,
                        String newPassword) throws IOException {

                Customer customer = requireCustomer(userId);

                if (currentPassword == null || currentPassword.isBlank()) {
                        throw new IllegalArgumentException(
                                        "Current password is required.");
                }

                if (!InputValidator.isValidPassword(newPassword)) {
                        throw new IllegalArgumentException(
                                        "New password must contain at least 8 characters.");
                }

                // Verify the current password before allowing a change.
                if (!PasswordUtil.verifyPassword(
                                currentPassword,
                                customer.getPasswordHash())) {

                        throw new IllegalArgumentException(
                                        "Current password is incorrect.");
                }

                if (PasswordUtil.verifyPassword(
                                newPassword,
                                customer.getPasswordHash())) {

                        throw new IllegalArgumentException(
                                        "New password must be different from the current password.");
                }

                String oldPasswordHash = customer.getPasswordHash();

                customer.changePassword(
                                PasswordUtil.hashPassword(newPassword));

                try {

                        if (!customerRepository.update(customer)) {
                                throw new IllegalStateException(
                                                "Unable to save the new password.");
                        }

                } catch (IOException | RuntimeException exception) {

                        customer.changePassword(oldPasswordHash);

                        throw exception;
                }
        }

        /**
         * Retrieves a registered customer or reports that the account does not exist.
         */
        private Customer requireCustomer(String userId) {

                if (userId == null || userId.isBlank()) {
                        throw new IllegalArgumentException(
                                        "Customer ID is required.");
                }

                Customer customer = customerRepository.findByUserId(userId.trim());

                if (customer == null) {
                        throw new IllegalArgumentException(
                                        "Customer account not found.");
                }

                return customer;
        }

}
