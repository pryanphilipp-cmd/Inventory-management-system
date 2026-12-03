// ============================================
//              PRODUCT TABLE  
// ============================================
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ProductTable {

    private ProductTable() {
    }

    // ============================================
    //          FULL SCREENS (HEADER + TABLE)
    // ============================================
    // builds a full product screen
    public static String render(String title, List<Product> products) {
        return Screen.header(title + " as of " + Screen.timestamp()) + "\n"
                + section(products) + "\n" + Screen.bottom();
    }

    //Same as render, plus an extra titled list of lines inside the same box. 
    public static String renderWithNotes(String title, List<Product> products, String notesTitle, List<String> notes) {
        StringBuilder sb = new StringBuilder(Screen.header(title + " as of " + Screen.timestamp()));
        sb.append("\n").append(section(products));
        sb.append("\n").append(Screen.divider());
        sb.append("\n").append(Screen.centerRow(notesTitle));
        sb.append("\n").append(Screen.divider());
        for (String note : notes) {
            sb.append("\n").append(Screen.row(note));
        }
        return sb.append("\n").append(Screen.bottom()).toString();
    }

    // shows a product before and after a change
    public static String renderBeforeAfter(String title, String beforeGroups, List<Product> after) {
        int[] w = widths(after);
        StringBuilder sb = new StringBuilder(Screen.header(title + " as of " + Screen.timestamp()));
        sb.append("\n").append(Screen.columns(Screen.JOIN_DOWN, w));
        sb.append("\n").append(headerRow(w));
        sb.append("\n").append(Screen.columns(Screen.JOIN_UP, w));
        sb.append("\n").append(Screen.centerRow("PREVIOUS STOCK"));
        sb.append("\n").append(beforeGroups);
        sb.append("\n").append(Screen.divider());
        sb.append("\n").append(Screen.centerRow("UPDATED STOCK"));
        sb.append("\n").append(groups(after, Screen.divider()));
        return sb.append("\n").append(Screen.bottom()).toString();
    }

    // ============================================
    //                 TABLE PARTS
    // ============================================
    // builds the table part only
    public static String section(List<Product> products) {
        if (products.isEmpty()) {
            return Screen.divider() + "\n" + Screen.centerRow("No products found.");
        }
        int[] w = widths(products);
        return Screen.columns(Screen.JOIN_DOWN, w) + "\n" + headerRow(w) + "\n"
                + groups(products, Screen.columns(Screen.JOIN_UP, w));
    }

    // groups products by category
    public static String groups(List<Product> products, String firstDivider) {
        int[] w = widths(products);
        String format = rowFormat(w);
        String open = Screen.columns(Screen.JOIN_DOWN, w);
        String close = Screen.columns(Screen.JOIN_UP, w);

        // Group by category, keeping the incoming order 
        Map<String, List<Product>> groups = new LinkedHashMap<>();
        for (Product p : products) {
            groups.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
        }

        StringBuilder sb = new StringBuilder();
        double grandValue = 0;
        int grandUnits = 0;
        String divider = firstDivider;
        for (Map.Entry<String, List<Product>> group : groups.entrySet()) {
            double groupValue = 0;
            for (Product p : group.getValue()) {
                groupValue += p.getInventoryValue();
                grandUnits += p.getQuantity();
            }
            grandValue += groupValue;

            sb.append(divider).append("\n");
            sb.append(Screen.centerRow(group.getKey().toUpperCase() + " - TOTAL VALUE: PHP "
                    + String.format("%,.2f", groupValue))).append("\n");
            sb.append(open).append("\n");
            int number = 1;
            for (Product p : group.getValue()) {
                sb.append(String.format(format, Screen.numberLabel(number++),
                        Screen.shorten(p.getId(), w[1] - 2), Screen.shorten(p.getName(), w[2] - 2),
                        Screen.shorten(p.getCategory(), 11), String.format("%,.2f", p.getUnitPrice()),
                        String.valueOf(p.getQuantity()), Screen.shorten(p.getDetails(), 12))).append("\n");
            }
            divider = close;
        }
        sb.append(close).append("\n");
        sb.append(Screen.centerRow("GRAND TOTAL VALUE: PHP " + String.format("%,.2f", grandValue)
                + "  (" + products.size() + " product" + (products.size() == 1 ? "" : "s")
                + ", " + grandUnits + " unit" + (grandUnits == 1 ? "" : "s") + ")"));
        return sb.toString();
    }

    // ============================================
    //              COLUMN LAYOUT
    // ============================================
    // works out the column sizes
    private static int[] widths(List<Product> products) {
        int idContent = 5;
        for (Product p : products) {
            idContent = Math.max(idContent, p.getId().length());
        }
        idContent = Math.min(idContent, 12);          // very long IDs are shortened
        int productContent = 28 - (idContent - 5);     // the product column gives up the space
        return new int[]{4, idContent + 2, productContent + 2, 13, 13, 9, 14};
    }

    // format of one row
    private static String rowFormat(int[] w) {
        String v = Screen.VERTICAL;
        return v + " %-3s" + v + " %-" + (w[1] - 2) + "s " + v + " %-" + (w[2] - 2) + "s " + v
                + " %-11s " + v + " %11s " + v + " %7s " + v + " %-12s " + v;
    }

    // title row of the table
    private static String headerRow(int[] w) {
        return String.format(rowFormat(w), "", "ID", "Product", "Category", "Price", "Qty", "Details");
    }
}





