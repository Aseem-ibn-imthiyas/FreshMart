
package freshmart.repository;

import freshmart.model.Customer;
import freshmart.util.CsvUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvCustomerRepository implements CustomerRepository {

    private static final String HEADER = "userId,username,passwordHash,nic,fullName,"
            + "contactNumber,deliveryAddress,email";

    private final Path filePath;

    private final Map<String, Customer> customersByNIC = new LinkedHashMap<>();

    private final Map<String, Customer> customersByEmail = new HashMap<>();

    public CsvCustomerRepository(Path filePath) throws IOException {

        this.filePath = filePath;

        initialiseFile();
        loadCustomers();
    }

    private void initialiseFile() throws IOException {

        if (!java.nio.file.Files.exists(filePath)
                || java.nio.file.Files.size(filePath) == 0) {

            CsvUtil.write(filePath, List.of(HEADER));
        }
    }

    private void loadCustomers() throws IOException {

        List<List<String>> records = CsvUtil.read(filePath);

        for (int i = 1; i < records.size(); i++) {

            List<String> row = records.get(i);

            if (row.size() != 8) {
                throw new IOException(
                        "Invalid customer CSV record at line " + (i + 1));
            }

            try {

                Customer customer = new Customer(
                        row.get(0),
                        row.get(1),
                        row.get(2),
                        row.get(3),
                        row.get(4),
                        row.get(5),
                        row.get(6),
                        row.get(7));

                String nicKey = normalise(customer.getNic());
                String emailKey = normalise(customer.getEmail());

                if (customersByNIC.containsKey(nicKey)
                        || customersByEmail.containsKey(emailKey)) {

                    throw new IOException(
                            "Duplicate customer NIC or email in CSV.");
                }

                customersByNIC.put(nicKey, customer);
                customersByEmail.put(emailKey, customer);

            } catch (IllegalArgumentException exception) {

                throw new IOException(
                        "Invalid customer data at line " + (i + 1),
                        exception);
            }
        }
    }

    @Override
    public boolean save(Customer customer) throws IOException {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null.");
        }

        String nicKey = normalise(customer.getNic());
        String emailKey = normalise(customer.getEmail());

        if (customersByNIC.containsKey(nicKey)
                || customersByEmail.containsKey(emailKey)) {

            return false;
        }

        customersByNIC.put(nicKey, customer);
        customersByEmail.put(emailKey, customer);

        try {
            persist();
            return true;

        } catch (IOException exception) {

            customersByNIC.remove(nicKey);
            customersByEmail.remove(emailKey);

            throw exception;
        }
    }

    @Override
    public Customer findByNIC(String nic) {

        if (nic == null) {
            return null;
        }

        return customersByNIC.get(normalise(nic));
    }

    @Override
    public Customer findByEmail(String email) {

        if (email == null) {
            return null;
        }

        return customersByEmail.get(normalise(email));
    }

    @Override
    public List<Customer> findAll() {

        return new ArrayList<>(customersByNIC.values());
    }

    private String normalise(String value) {
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private void persist() throws IOException {

        List<String> records = new ArrayList<>();

        records.add(HEADER);

        for (Customer customer : customersByNIC.values()) {

            List<String> fields = List.of(
                    customer.getUserId(),
                    customer.getUsername(),
                    customer.getPasswordHash(),
                    customer.getNic(),
                    customer.getFullName(),
                    customer.getContactNumber(),
                    customer.getDeliveryAddress(),
                    customer.getEmail());

            records.add(CsvUtil.toCsvRow(fields));
        }

        CsvUtil.write(filePath, records);
    }


    @Override
    public Customer findByUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            return null;
        }

        return findAll().stream()
                .filter(customer -> customer.getUserId().equalsIgnoreCase(userId.trim()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean update(Customer customer) throws IOException {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null.");
        }

        Customer existing = findByUserId(customer.getUserId());

        if (existing == null) {
            return false;
        }

        String nicKey = normalise(customer.getNic());
        String emailKey = normalise(customer.getEmail());

        // Prevent duplicate NIC or email belonging to another customer.
        for (Customer registered : customersByNIC.values()) {

            if (registered.getUserId().equalsIgnoreCase(customer.getUserId())) {
                continue;
            }

            if (normalise(registered.getNic()).equals(nicKey)
                    || normalise(registered.getEmail()).equals(emailKey)) {

                return false;
            }
        }

        // Preserve the existing customer if persistence fails.
        String existingNicKey = normalise(existing.getNic());

        customersByNIC.put(existingNicKey, customer);

        try {

            persist();

            // Rebuild the email index after successful persistence.
            customersByEmail.clear();

            for (Customer registered : customersByNIC.values()) {

                customersByEmail.put(
                        normalise(registered.getEmail()),
                        registered);
            }

            return true;

        } catch (IOException exception) {

            customersByNIC.put(existingNicKey, existing);

            throw exception;
        }
    }

}
