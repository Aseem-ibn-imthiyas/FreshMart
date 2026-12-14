
package freshmart.repository;

import java.io.IOException;
import java.util.List;

import freshmart.model.Order;

public interface OrderRepository {

    boolean save(Order order) throws IOException;

    boolean update(Order order) throws IOException;

    Order findById(String orderId);

    List<Order> findByCustomer(String customerId);

    List<Order> findAll();
}
