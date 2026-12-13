
package freshmart;

import freshmart.enums.Category;
import freshmart.model.Customer;
import freshmart.model.Product;
import freshmart.repository.CsvCustomerRepository;
import freshmart.repository.CsvProductRepository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class RepositoryTest {

    public static void main(String[] args) throws Exception {

        Path testDirectory = Files.createTempDirectory(
                "freshmart-repository-test");

        Path customerFile = testDirectory.resolve("customers.csv");
        Path productFile = testDirectory.resolve("products.csv");

        System.out.println("====================================");
        System.out.println("    FRESHMART REPOSITORY TEST");
        System.out.println("====================================");

        // CUSTOMER REPOSITORY TEST

        CsvCustomerRepository customerRepository = new CsvCustomerRepository(customerFile);

        Customer customer = new Customer(
                "CUS001",
                "aseem",
                "hashedPassword",
                "200012345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "customer@example.com");

        boolean customerSaved = customerRepository.save(customer);

        System.out.println(
                "\nCustomer saved: " + customerSaved);

        System.out.println(
                "NIC lookup: "
                        + (customerRepository.findByNIC("200012345678") != null));

        System.out.println(
                "Email lookup: "
                        + (customerRepository.findByEmail(
                                "CUSTOMER@example.com") != null));

        System.out.println(
                "Duplicate customer rejected: "
                        + !customerRepository.save(customer));

        // PRODUCT REPOSITORY TEST

        CsvProductRepository productRepository = new CsvProductRepository(productFile);

        Product product = new Product(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                new BigDecimal("500.00"),
                20);

        boolean productSaved = productRepository.save(product);

        System.out.println(
                "\nProduct saved: " + productSaved);

        System.out.println(
                "Product ID lookup: "
                        + (productRepository.findById("PRD001") != null));

        // UPDATE STOCK

        product.updateStock(3);

        productRepository.update(product);

        System.out.println(
                "Updated stock status: "
                        + productRepository.findById("PRD001").getStockStatus());

        // RELOAD FROM CSV

        CsvCustomerRepository reloadedCustomers = new CsvCustomerRepository(customerFile);

        CsvProductRepository reloadedProducts = new CsvProductRepository(productFile);

        System.out.println("\nPERSISTENCE TEST:");

        System.out.println(
                "Customer recovered: "
                        + (reloadedCustomers.findByNIC("200012345678") != null));

        System.out.println(
                "Product recovered: "
                        + (reloadedProducts.findById("PRD001") != null));

        System.out.println(
                "Recovered product quantity: "
                        + reloadedProducts.findById("PRD001").getStockQuantity());

        System.out.println("\n====================================");
        System.out.println("  REPOSITORY TEST COMPLETED");
        System.out.println("====================================");
    }
}
