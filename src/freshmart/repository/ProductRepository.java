
package freshmart.repository;

import java.io.IOException;
import java.util.List;

import freshmart.model.Product;

public interface ProductRepository {

    boolean save(Product product) throws IOException;

    boolean update(Product product) throws IOException;

    boolean delete(String productId) throws IOException;

    Product findById(String productId);

    List<Product> findAll();
}
