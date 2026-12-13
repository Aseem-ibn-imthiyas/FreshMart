
package freshmart.model;

public class Admin extends User {

    private final String adminId;

    public Admin(
            String userId,
            String adminId,
            String username,
            String passwordHash) {
        super(userId, username, passwordHash);

        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("Admin ID is required.");
        }

        this.adminId = adminId;
    }

    public String getAdminId() {
        return adminId;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
