// ============================================
//         REPORT GENERATOR AND EXPORT
// ============================================
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

//Builds the text/CSV reports and exports them to files
public class ReportGenerator {

    // the inventory to report on
    private final Inventory inventory;

    public ReportGenerator(Inventory inventory) {
        this.inventory = inventory;
    }

    // ============================================
    //                SUMMARY REPORT
    // ============================================
    // builds the summary report
    public String buildSummaryReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(Screen.header("Inventory summary report as of " + Screen.timestamp())).append("\n");
        sb.append(Screen.divider()).append("\n");
        sb.append(Screen.row(String.format("    Total products        : %d", inventory.getTotalProducts()))).append("\n");
        sb.append(Screen.row(String.format("    Total units in stock  : %d", inventory.getTotalUnits()))).append("\n");
        sb.append(Screen.row(String.format("    Total inventory value : PHP %,.2f", inventory.getTotalValue()))).append("\n");
        sb.append(Screen.divider()).append("\n");

        sb.append(Screen.centerRow("BY CATEGORY")).append("\n");
        sb.append(Screen.divider()).append("\n");
        Map<String, Integer> counts = inventory.getCategoryCounts();
        Map<String, Double> values = inventory.getCategoryValues();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            sb.append(Screen.row(String.format("    %-12s %3d product(s)   PHP %,14.2f",
                    entry.getKey(), entry.getValue(), values.get(entry.getKey())))).append("\n");
        }
        sb.append(Screen.divider()).append("\n");

        sb.append(Screen.centerRow("LOW-STOCK PRODUCTS")).append("\n");
        sb.append(ProductTable.section(inventory.getLowStockProducts())).append("\n");
        sb.append(Screen.bottom());
        return sb.toString();
    }

    // ============================================
    //          TRANSACTION HISTORY REPORT
    // ============================================
    // builds the history report
    public String buildTransactionReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(Screen.header("Transaction history as of " + Screen.timestamp())).append("\n");
        List<StockTransaction> list = inventory.getTransactions();
        if (list.isEmpty()) {
            sb.append(Screen.divider()).append("\n");
            sb.append(Screen.centerRow("No transactions yet.")).append("\n");
            return sb.append(Screen.bottom()).toString();
        }

        // Cell widths: No., date & time, type, ID, product, qty (98 in total with the borders)
        int idContent = 6;
        for (StockTransaction t : list) {
            idContent = Math.max(idContent, t.getProductId().length());
        }
        idContent = Math.min(idContent, 12);
        int productContent = 35 - (idContent - 6);
        int[] w = {4, 21, 14, idContent + 2, productContent + 2, 7};
        String v = Screen.VERTICAL;
        String format = v + " %-3s" + v + " %-19s " + v + " %-12s " + v + " %-" + idContent + "s " + v
                + " %-" + productContent + "s " + v + " %5s " + v;

        sb.append(Screen.columns(Screen.JOIN_DOWN, w)).append("\n");
        sb.append(String.format(format, "No.", "Date & Time", "Type", "ID", "Product", "Qty")).append("\n");
        sb.append(Screen.columns(Screen.JOIN_CROSS, w)).append("\n");
        for (StockTransaction t : list) {
            sb.append(String.format(format, Screen.numberLabel(t.getSequence()), t.getTimestamp(), t.getType(),
                    Screen.shorten(t.getProductId(), idContent),
                    Screen.shorten(productName(t.getProductId()), productContent),
                    String.valueOf(t.getQuantity()))).append("\n");
        }
        sb.append(Screen.columns(Screen.JOIN_UP, w)).append("\n");
        sb.append(Screen.centerRow(list.size() + " transaction(s)")).append("\n");
        return sb.append(Screen.bottom()).toString();
    }

    // gives a product name from its ID
    private String productName(String productId) {
        try {
            return inventory.findById(productId).getName();
        } catch (ProductNotFoundException e) {
            return "(deleted product)";
        }
    }

    // ============================================
    //                  CSV BUILDERS
    // ============================================
    // converts the history to CSV
    public String buildTransactionCsv() {
        return buildCsv(StockTransaction.getCsvHeader(), inventory.getTransactions());
    }

    // converts the products to CSV
    public String buildProductCsv() {
        return buildCsv(Product.getCsvHeader(), inventory.getAllProducts());
    }

    // makes CSV text from a list
    /** Works for any list of Reportable items (products OR transactions). */
    private String buildCsv(String header, List<? extends Reportable> items) {
        StringBuilder sb = new StringBuilder(header).append("\n");
        for (Reportable item : items) {
            sb.append(item.toCsvLine()).append("\n");
        }
        return sb.toString();
    }

    // ============================================
    //                EXPORT TO FILE
    // ============================================
    // converts text to a file
    public void exportToFile(String fileName, String content) throws IOException {
        Files.write(Paths.get(fileName), content.getBytes(StandardCharsets.UTF_8));
    }
}





