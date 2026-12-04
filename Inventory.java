// ============================================
//                 INVENTORY
// ============================================
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//holds the products and transactions and contains
public class Inventory {

    // sort choices
    public static final int SORT_BY_NAME = 1;
    public static final int SORT_BY_PRICE = 2;
    public static final int SORT_BY_QUANTITY = 3;

    private final List<Product> products = new ArrayList<>(); // list of products
    private final List<StockTransaction> transactions = new ArrayList<>(); // list of past changes
    private int nextSequence = 1; // number for the next record

    // ============================================
    //             ADD / FIND / SEARCH
    // ============================================
    // adds a product
    public void addProduct(Product product) throws DuplicateProductException {
        if (hasProduct(product.getId())) {
            throw new DuplicateProductException(product.getId());
        }
        products.add(product);
        recordTransaction(StockTransaction.ADD, product.getId(), product.getQuantity());
    }

    // checks if an ID exists
    public boolean hasProduct(String id) {
        return findIndexById(normalizeId(id), 0) != -1;
    }

    // finds a product by ID
    public Product findById(String id) throws ProductNotFoundException {
        int index = findIndexById(normalizeId(id), 0);
        if (index == -1) {
            throw new ProductNotFoundException(id.trim());
        }
        return products.get(index);
    }

    // finds products by name
    public List<Product> searchByName(String keyword) {
        String needle = keyword.trim().toLowerCase();
        List<Product> matches = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(needle)) {
                matches.add(p);
            }
        }
        return matches;
    }

    // ============================================
    //               UPDATE / DELETE
    // ============================================
    // changes a product/Updates a product. 
    public Product updateProduct(String id, String newName, Double newPrice,
                                 Integer newReorderLevel, String newCategoryValue)
            throws Exceptions {
        Product product = findById(id);
        String oldName = product.getName();
        double oldPrice = product.getUnitPrice();
        int oldReorder = product.getReorderLevel();
        String oldCategoryValue = product.getCategoryValue();
        try {
            if (newName != null) {
                product.setName(newName);
            }
            if (newPrice != null) {
                product.setUnitPrice(newPrice);
            }
            if (newReorderLevel != null) {
                product.setReorderLevel(newReorderLevel);
            }
            if (newCategoryValue != null) {
                product.setCategoryValue(newCategoryValue);
            }
        } catch (InvalidProductException e) {
            product.setName(oldName);
            product.setUnitPrice(oldPrice);
            product.setReorderLevel(oldReorder);
            product.setCategoryValue(oldCategoryValue);
            throw e;
        }
        recordTransaction(StockTransaction.UPDATE, product.getId(), 0);
        return product;
    }

    // removes a product
    public Product deleteProduct(String id) throws ProductNotFoundException {
        Product product = findById(id);
        products.remove(product); // ArrayList closes the gap automatically
        recordTransaction(StockTransaction.DELETE, product.getId(), product.getQuantity());
        return product;
    }

    // ============================================
    //                STOCK MOVEMENT
    // ============================================
    // adds stock
    public void stockIn(String id, int amount) throws Exceptions {
        Product product = findById(id);
        product.increaseStock(amount);
        recordTransaction(StockTransaction.STOCK_IN, product.getId(), amount);
    }

    // removes stock
    public boolean stockOut(String id, int amount) throws Exceptions {
        Product product = findById(id);
        product.decreaseStock(amount);
        recordTransaction(StockTransaction.STOCK_OUT, product.getId(), amount);
        return product.isLowStock();
    }

    // ============================================
    //          LISTS, SORTING, FILTERING
    // ============================================
    // gives all products
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    // gives the history
    public List<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    // gives low-stock products
    public List<Product> getLowStockProducts() {
        List<Product> low = new ArrayList<>();
        for (Product p : products) {
            if (p.isLowStock()) {
                low.add(p);
            }
        }
        return low;
    }

    // sorts the products
    public List<Product> getSortedProducts(int sortField, boolean ascending) {
        Comparator<Product> comparator;
        switch (sortField) {
            case SORT_BY_PRICE:
                comparator = Comparator.comparingDouble(Product::getUnitPrice);
                break;
            case SORT_BY_QUANTITY:
                comparator = Comparator.comparingInt(Product::getQuantity);
                break;
            default:
                comparator = Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        }
        if (!ascending) {
            comparator = comparator.reversed();
        }
        List<Product> sorted = new ArrayList<>(products);
        sorted.sort(comparator);
        return sorted;
    }

    // filters the products
    public List<Product> filterProducts(String category, Double minPrice, Double maxPrice, String stockStatus) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            boolean matchesCategory = category == null || p.getCategory().equalsIgnoreCase(category.trim());
            boolean matchesMin = minPrice == null || p.getUnitPrice() >= minPrice;
            boolean matchesMax = maxPrice == null || p.getUnitPrice() <= maxPrice;
            boolean matchesStatus = stockStatus == null || p.getStockStatus().equals(stockStatus);
            if (matchesCategory && matchesMin && matchesMax && matchesStatus) {
                result.add(p);
            }
        }
        return result;
    }

    // ============================================
    //                    TOTALS
    // ============================================
    // counts the products
    public int getTotalProducts() {
        return products.size();
    }

    // counts all units
    public int getTotalUnits() {
        return sumUnits(0);
    }

    // adds up the total value
    public double getTotalValue() {
        return sumValue(0);
    }

    // adds units one by one (recursion)
    private int sumUnits(int index) {
        if (index == products.size()) {                  // base case
            return 0;
        }
        return products.get(index).getQuantity() + sumUnits(index + 1); // recursive case
    }

    // adds values one by one (recursion)
    private double sumValue(int index) {
        if (index == products.size()) {
            return 0;
        }
        return products.get(index).getInventoryValue() + sumValue(index + 1);
    }

    // looks through the list (recursion)
    private int findIndexById(String id, int index) {
        if (index >= products.size()) {                  // base case 1: not found
            return -1;
        }
        if (products.get(index).getId().equals(id)) {    // base case 2: found
            return index;
        }
        return findIndexById(id, index + 1);             // recursive case
    }

    // ============================================
    //      PER-CATEGORY TOTALS AND SALES DATA
    // ============================================
    // counts products per category
    public Map<String, Integer> getCategoryCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Product p : products) {
            counts.put(p.getCategory(), counts.getOrDefault(p.getCategory(), 0) + 1);
        }
        return counts;
    }

    // adds up value per category
    public Map<String, Double> getCategoryValues() {
        Map<String, Double> values = new LinkedHashMap<>();
        for (Product p : products) {
            values.put(p.getCategory(), values.getOrDefault(p.getCategory(), 0.0) + p.getInventoryValue());
        }
        return values;
    }

    // counts units sold per product
    public Map<String, Integer> getSoldUnitsByProduct() {
        Map<String, Integer> sold = new HashMap<>();
        for (StockTransaction t : transactions) {
            if (t.getType().equals(StockTransaction.STOCK_OUT)) {
                sold.put(t.getProductId(), sold.getOrDefault(t.getProductId(), 0) + t.getQuantity());
            }
        }
        return sold;
    }

    // ============================================
    //             RESTORE SAVED ITEMS
    // ============================================
    // puts back a saved product
    public void restoreProduct(Product product) throws DuplicateProductException {
        if (hasProduct(product.getId())) {
            throw new DuplicateProductException(product.getId());
        }
        products.add(product);
    }

    // puts back a saved record
    /** Puts a saved transaction back and keeps new sequence numbers counting up from the highest one. */
    public void restoreTransaction(StockTransaction transaction) {
        transactions.add(transaction);
        nextSequence = Math.max(nextSequence, transaction.getSequence() + 1);
    }

    // ============================================
    //                   HELPERS
    // ============================================
    // saves a record in the history
    private void recordTransaction(String type, String productId, int quantity) {
        transactions.add(new StockTransaction(nextSequence++, type, productId, quantity));
    }

    // cleans up the ID text
    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }
}
