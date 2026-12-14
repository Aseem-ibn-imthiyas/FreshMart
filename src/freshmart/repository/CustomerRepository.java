
package freshmart.repository;

import freshmart.model.Customer;

import java.io.IOException;
import java.util.List;

public interface CustomerRepository {

    boolean save(Customer customer) throws IOException;

    boolean update(Customer customer) throws IOException;

    Customer findByNIC(String nic);

    Customer findByEmail(String email);

    Customer findByUserId(String userId);

    List<Customer> findAll();
}
