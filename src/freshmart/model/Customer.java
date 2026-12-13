
package freshmart.model;

public class Customer extends User {

    private final String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    public Customer(
            String userId,
            String username,
            String passwordHash,
            String nic,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email) {
        super(userId, username, passwordHash);

        this.nic = requireValue(nic, "NIC");
        this.fullName = requireValue(fullName, "Full name");
        this.contactNumber = requireValue(contactNumber, "Contact number");
        this.deliveryAddress = requireValue(deliveryAddress, "Delivery address");
        this.email = requireValue(email, "Email");
    }

    private String requireValue(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required.");
        }

        return value.trim();
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    public void updateProfile(
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email) {
        this.fullName = requireValue(fullName, "Full name");
        this.contactNumber = requireValue(contactNumber, "Contact number");
        this.deliveryAddress = requireValue(deliveryAddress, "Delivery address");
        this.email = requireValue(email, "Email");
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
