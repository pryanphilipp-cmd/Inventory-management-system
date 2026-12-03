// ============================================
//             ANALYTICS DASHBOARD
// ============================================
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AnalyticsDashboard {

    // sold this many or fewer = slow mover
    private static final int SLOW_MOVER_MAX_UNITS = 2;

    // the inventory to study
    private final Inventory inventory;

    public AnalyticsDashboard(Inventory inventory) {
        this.inventory = inventory;
    }

    // ============================================
    //              TOP-N BEST SELLERS
    // ============================================
    // finds the best sellers
    public List<Map.Entry<String, Integer>> getTopSellers(int n) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(inventory.getSoldUnitsByProduct().entrySet());
        entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return entries.subList(0, Math.min(n, entries.size()));
    }

    // ============================================
    //            MOST VALUABLE PRODUCTS
    // ============================================
    // finds the highest stock value
    public List<Product> getMostValuable(int n) {
        List<Product> sorted = inventory.getAllProducts();
        sorted.sort(Comparator.comparingDouble(Product::getInventoryValue).reversed());
        return sorted.subList(0, Math.min(n, sorted.size()));
    }

    // ============================================
    //                 SLOW MOVERS
    // ============================================
    // finds products that barely sell
    public List<Product> getSlowMovers() {
        Map<String, Integer> sold = inventory.getSoldUnitsByProduct();
        List<Product> slow = new ArrayList<>();
        for (Product p : inventory.getAllProducts()) {
            if (sold.getOrDefault(p.getId(), 0) <= SLOW_MOVER_MAX_UNITS) {
                slow.add(p);
            }
        }
        return slow;
    }

    // ============================================
    //                DASHBOARD TEXT
    // ============================================
    // builds the dashboard text
    public String buildDashboard(int topN) {
        StringBuilder sb = new StringBuilder();
        sb.append(Screen.header("Analytics dashboard as of " + Screen.timestamp())).append("\n");

        sb.append(Screen.divider()).append("\n");
        sb.append(Screen.centerRow("TOP " + topN + " BEST SELLERS (UNITS SOLD)")).append("\n");
        sb.append(Screen.divider()).append("\n");
        List<Map.Entry<String, Integer>> sellers = getTopSellers(topN);
        if (sellers.isEmpty()) {
            sb.append(Screen.row("    (no sales recorded yet)")).append("\n");
        }
        int rank = 1;
        for (Map.Entry<String, Integer> entry : sellers) {
            sb.append(Screen.row(String.format("    %d. %-45s %5d sold", rank++, describe(entry.getKey()),
                    entry.getValue()))).append("\n");
        }

        sb.append(Screen.divider()).append("\n");
        sb.append(Screen.centerRow("TOP " + topN + " MOST VALUABLE PRODUCTS (STOCK VALUE)")).append("\n");
        sb.append(Screen.divider()).append("\n");
        rank = 1;
        for (Product p : getMostValuable(topN)) {
            sb.append(Screen.row(String.format("    %d. %-45s PHP %,12.2f", rank++,
                    p.getId() + " - " + p.getName(), p.getInventoryValue()))).append("\n");
        }

        sb.append(Screen.divider()).append("\n");
        sb.append(Screen.centerRow("SLOW MOVERS (" + SLOW_MOVER_MAX_UNITS + " UNITS SOLD OR FEWER)")).append("\n");
        sb.append(Screen.divider()).append("\n");
        Map<String, Integer> sold = inventory.getSoldUnitsByProduct();
        List<Product> slow = getSlowMovers();
        if (slow.isEmpty()) {
            sb.append(Screen.row("    (none)")).append("\n");
        }
        for (Product p : slow) {
            sb.append(Screen.row(String.format("    - %-45s %5d sold", p.getId() + " - " + p.getName(),
                    sold.getOrDefault(p.getId(), 0)))).append("\n");
        }
        return sb.append(Screen.bottom()).toString();
    }

    // gives ID and name of a product
    private String describe(String productId) {
        try {
            return productId + " - " + inventory.findById(productId).getName();
        } catch (ProductNotFoundException e) {
            return productId + " (deleted)";
        }
    }
}




