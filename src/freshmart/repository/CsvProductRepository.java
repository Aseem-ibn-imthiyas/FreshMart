
package freshmart.repository;

import freshmart.enums.Category;
import freshmart.model.Product;
import freshmart.util.CsvUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CsvProductRepository implements ProductRepository {

    private static final String HEADER = "productId,productName,category,unitPrice,stockQuantity";

    private final Path filePath;

    private final Map<String, Product> products = new LinkedHashMap<>();

    public CsvProductRepository(Path filePath) throws IOException {

        this.filePath = filePath;

        initialiseFile();
        loadProducts();
    }

    private void initialiseFile() throws IOException {

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {

            CsvUtil.write(filePath, List.of(HEADER));
        }
    }

    private void loadProducts() throws IOException {

        List<List<String>> records = CsvUtil.read(filePath);

        for (int i = 1; i < records.size(); i++) {

            List<String> row = records.get(i);

            if (row.size() != 5) {
                throw new IOException(
                        "Invalid product CSV record at line " + (i + 1));
            }

            try {

                Product product = new Product(
                        row.get(0),
                        row.get(1),
                        Category.valueOf(row.get(2)),
                        new BigDecimal(row.get(3)),
                        Integer.parseInt(row.get(4)));

                if (products.containsKey(product.getProductId())) {
                    throw new IOException(
                            "Duplicate product ID: " + product.getProductId());
                }

                products.put(product.getProductId(), product);

            } catch (IllegalArgumentException exception) {

                throw new IOException(
                        "Invalid product data at line " + (i + 1),
                        exception);
            }
        }
    }

    @Override
    public boolean save(Product product) throws IOException {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null.");
        }

        String id = product.getProductId();

        if (products.containsKey(id)) {
            return false;
        }

        products.put(id, product);

        try {
            persist();
            return true;

        } catch (IOException exception) {

            products.remove(id);
            throw exception;
        }
    }

    @Override
    public boolean update(Product product) throws IOException {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null.");
        }

        String id = product.getProductId();

        if (!products.containsKey(id)) {
            return false;
        }

        Product previous = products.put(id, product);

        try {
            persist();
            return true;

        } catch (IOException exception) {

            products.put(id, previous);
            throw exception;
        }
    }

    @Override
    public boolean delete(String productId) throws IOException {

        if (productId == null) {
            return false;
        }

        Product removed = products.remove(productId);

        if (removed == null) {
            return false;
        }

        try {
            persist();
            return true;

        } catch (IOException exception) {

            products.put(productId, removed);
            throw exception;
        }
    }

    @Override
    public Product findById(String productId) {

        if (productId == null) {
            return null;
        }

        return products.get(productId);
    }

    @Override
    public List<Product> findAll() {

        return new ArrayList<>(products.values());
    }

    // Additional search operation for product names.
    public List<Product> findByName(String searchTerm) {

        List<Product> results = new ArrayList<>();

        if (searchTerm == null || searchTerm.isBlank()) {
            return results;
        }

        String keyword = searchTerm.trim().toLowerCase(Locale.ROOT);

        for (Product product : products.values()) {

            if (product.getProductName()
                    .toLowerCase(Locale.ROOT)
                    .contains(keyword)) {

                results.add(product);
            }
        }

        return results;
    }

    private void persist() throws IOException {

        List<String> records = new ArrayList<>();

        records.add(HEADER);

        for (Product product : products.values()) {

            List<String> fields = List.of(
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory().name(),
                    product.getUnitPrice().toPlainString(),
                    String.valueOf(product.getStockQuantity()));

            records.add(CsvUtil.toCsvRow(fields));
        }

        CsvUtil.write(filePath, records);
    }
}
