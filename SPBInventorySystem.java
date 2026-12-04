// ============================================
//           SPB INVENTORY SYSTEM 
// ============================================
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SPBInventorySystem {

    // highest quantity allowed
    private static final int MAX_QUANTITY = 100000;

    // holds the products
    private final Inventory inventory = new Inventory();
    // reads what the user types
    private final InputHelper input = new InputHelper(new Scanner(System.in));
    // makes the reports
    private final ReportGenerator reports = new ReportGenerator(inventory);
    // makes the dashboard
    private final AnalyticsDashboard analytics = new AnalyticsDashboard(inventory);
    // saves and loads files
    private final DataStore dataStore = new DataStore(inventory);

    // start-up message
    private String notice = "";

    // true once the data has been saved
    private boolean saved = false;

    // starts the program
    public static void main(String[] args) {
        new SPBInventorySystem().run();
    }

    // ============================================
    //                  MENU
    // ============================================
    // repeats the menu until the user exits
    private void run() {
        loadData();
        // saves the data even if the program is closed without choosing Exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (!saved) {
                saveData();
            }
        }));
        int choice;
        do {
            Screen.clear();
            printMenu();
            choice = input.readInt("Enter choice: ", 0, 14);
            Screen.clear(); // every choice starts on a fresh screen
            try {
                handleChoice(choice);
            } catch (Exceptions e) {
                System.out.println("Error: " + e.getMessage());
            }
            if (choice != 0) {
                input.pause();
            }
        } while (choice != 0);
        saveData(); // file persistence: save everything on exit
    }

    // shows the main menu
    private void printMenu() {
        StringBuilder sb = new StringBuilder(Screen.header("MAIN DASHBOARD")).append("\n");
        if (!notice.isEmpty()) { // start-up messages (missing file, skipped lines) are put here
            sb.append(Screen.divider()).append("\n");
            for (String line : notice.split("\n")) {
                if (!line.trim().isEmpty()) {
                    sb.append(Screen.row("  " + line.trim())).append("\n");
                }
            }
            notice = "";
        }
        sb.append(Screen.divider()).append("\n");
        sb.append(menuRow("[1] Add product", "[8] Low-stock alerts")).append("\n");
        sb.append(menuRow("[2] View all products", "[9] Sort products")).append("\n");
        sb.append(menuRow("[3] Search product", "[10] Summary report")).append("\n");
        sb.append(menuRow("[4] Update product", "[11] Transaction history")).append("\n");
        sb.append(menuRow("[5] Delete product", "[12] Advanced filters")).append("\n");
        sb.append(menuRow("[6] Stock in", "[13] Analytics dashboard")).append("\n");
        sb.append(menuRow("[7] Stock out", "[14] Export reports")).append("\n");
        sb.append(menuRow("[0] Exit", "")).append("\n");
        sb.append(Screen.bottom());
        System.out.println(sb);
    }

    // makes one menu line
    private String menuRow(String left, String right) {
        return Screen.row(" ".repeat(9) + String.format("%-41s", left) + right);
    }

    // runs the feature the user picked
    private void handleChoice(int choice) throws Exceptions {
        switch (choice) {
            case 1:
                addProduct();
                break;
            case 2:
                printProducts("Updated inventory", inventory.getAllProducts());
                break;
            case 3:
                searchProduct();
                break;
            case 4:
                updateProduct();
                break;
            case 5:
                deleteProduct();
                break;
            case 6:
                stockIn();
                break;
            case 7:
                stockOut();
                break;
            case 8:
                showLowStock();
                break;
            case 9:
                sortProducts();
                break;
            case 10:
                System.out.println(reports.buildSummaryReport());
                break;
            case 11:
                System.out.println(reports.buildTransactionReport());
                break;
            case 12:
                filterProducts();
                break;
            case 13:
                showAnalytics();
                break;
            case 14:
                exportReports();
                break;
            case 0:
                System.out.println(Screen.header("GOODBYE") + "\n" + Screen.divider() + "\n"
                        + Screen.centerRow("Thank you for using the inventory system.") + "\n" + Screen.bottom());
                break;
            default:
                break;
        }
    }

    // ============================================
    //        FILE PERSISTENCE (LOAD AND SAVE)
    // ============================================
    // loads saved data or the beginning inventory
    private void loadData() {
        if (!dataStore.hasSavedData()) {
            notice += "  No saved data yet. Loading " + DataStore.STARTER_FILE + ".\n";
            notice += dataStore.loadStarterProducts();
            return;
        }
        try {
            notice += dataStore.loadSavedData();
        } catch (IOException e) {
            notice += "  Error: could not read " + DataStore.PRODUCTS_FILE + " (" + e.getMessage() + ").\n";
            notice += "  Loading " + DataStore.STARTER_FILE + " instead.\n";
            notice += dataStore.loadStarterProducts();
        }
    }

    // saves data to files
    private void saveData() {
        try {
            dataStore.save();
            saved = true;
            System.out.println("Saved to " + DataStore.PRODUCTS_FILE + ", " + DataStore.TRANSACTIONS_FILE
                    + ", and " + DataStore.STARTER_FILE + ".");
        } catch (IOException e) {
            System.out.println("Error: could not save your data (" + e.getMessage() + ").");
        }
    }

    // ============================================
    //                 ADD PRODUCT
    // ============================================
    // adds a new product
    private void addProduct() throws Exceptions {
        showHeader("ADD PRODUCT");
        System.out.println("Category: [1] Tops  [2] Bottoms  [3] Footwear");
        int category = input.readInt("Choose category: ", 1, 3);

        String id = input.readNonEmpty("Product ID: ");
        while (inventory.hasProduct(id)) {
            System.out.println("Error: ID '" + id + "' already exists. Try another.");
            id = input.readNonEmpty("Product ID: ");
        }
        String name = input.readNonEmpty("Name: ");
        double price = input.readDouble("Unit price: ", 0.01);
        int quantity = input.readInt("Initial quantity: ", 0, MAX_QUANTITY);
        int reorderLevel = input.readInt("Reorder level: ", 0, MAX_QUANTITY);

        Product product = promptForProduct(category, id, name, price, quantity, reorderLevel);
        inventory.addProduct(product);
        Screen.clear();
        printProducts("Product added", List.of(product));
    }

    // asks for size, fit, or shoe size
    /** Asks for the category-specific field and retries until the product can be created. */
    private Product promptForProduct(int category, String id, String name, double price,
                                     int quantity, int reorderLevel) {
        while (true) {
            try {
                switch (category) {
                    case 1:
                        return new Tops(id, name, price, quantity, reorderLevel,
                                input.readNonEmpty("Size (S/M/L/XL): "));
                    case 2:
                        return new Bottoms(id, name, price, quantity, reorderLevel,
                                input.readNonEmpty("Fit (Slim/Regular/Loose): "));
                    default:
                        return new Footwear(id, name, price, quantity, reorderLevel,
                                input.readInt("EU shoe size (35-47): ", 35, 47));
                }
            } catch (InvalidProductException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ============================================
    //                SEARCH PRODUCT
    // ============================================
    // finds a product by ID or name
    private void searchProduct() throws Exceptions {
        showHeader("SEARCH PRODUCT");
        System.out.println("Search by: [1] ID  [2] Name");
        int mode = input.readInt("Choose: ", 1, 2);
        if (mode == 1) {
            Product product = inventory.findById(input.readNonEmpty("Enter product ID: "));
            Screen.clear();
            printProducts("Search results", List.of(product));
        } else {
            List<Product> matches = inventory.searchByName(input.readNonEmpty("Enter name (or part of it): "));
            Screen.clear();
            printProducts("Search results", matches);
        }
    }

    // ============================================
    //                UPDATE PRODUCT
    // ============================================
    // changes a product
    private void updateProduct() throws Exceptions {
        showHeader("UPDATE PRODUCT");
        Product current = inventory.findById(input.readNonEmpty("Product ID to update: "));
        Screen.clear();
        printProducts("Current record", List.of(current));
        System.out.println("Press Enter to keep a value as it is.");

        String name = input.readOptional("New name: ");
        Double price = input.readOptionalDouble("New unit price: ", 0.01);
        Integer quantity = input.readOptionalInt("New quantity: ", 0, MAX_QUANTITY);
        Integer reorder = input.readOptionalInt("New reorder level: ", 0, MAX_QUANTITY);
        String categoryValue = input.readOptional("New " + current.getCategoryFieldLabel() + ": ");

        Product updated = inventory.updateProduct(current.getId(), blankToNull(name), price, quantity, reorder,
                blankToNull(categoryValue));
        Screen.clear();
        printProducts("Updated Product", List.of(updated));
    }

    // ============================================
    //                DELETE PRODUCT
    // ============================================
    // removes a product
    private void deleteProduct() throws Exceptions {
        showHeader("DELETE PRODUCT");
        Product product = inventory.findById(input.readNonEmpty("Product ID to delete: "));
        Screen.clear();
        printProducts("Delete product", List.of(product));
        if (input.readYesNo("Delete this product?")) {
            inventory.deleteProduct(product.getId());
            System.out.println("Product deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ============================================
    //                   STOCK IN
    // ============================================
    // adds stock
    private void stockIn() throws Exceptions {
        showHeader("STOCK IN");
        String id = input.readNonEmpty("Product ID: ");
        int amount = input.readInt("Quantity to add: ", 1, MAX_QUANTITY);
        Product product = inventory.findById(id);
        String before = ProductTable.groups(List.of(product), Screen.divider()); // captured before the change
        inventory.stockIn(id, amount);
        Screen.clear(); // clears the input screen before showing the result
        System.out.println("Stock added. New quantity: " + product.getQuantity());
        System.out.println(ProductTable.renderBeforeAfter("Stock In", before, List.of(product)));
    }

    // ============================================
    //                  STOCK OUT
    // ============================================
    // removes stock
    private void stockOut() throws Exceptions {
        showHeader("STOCK OUT");
        String id = input.readNonEmpty("Product ID: ");
        int amount = input.readInt("Quantity to remove: ", 1, MAX_QUANTITY);
        Product product = inventory.findById(id);
        String before = ProductTable.groups(List.of(product), Screen.divider()); // captured before the change
        boolean lowStock = inventory.stockOut(id, amount);
        Screen.clear(); // clears the input screen before showing the result
        System.out.println("Stock removed. New quantity: " + product.getQuantity());
        if (lowStock) {
            System.out.println("WARNING: '" + product.getName() + "' is at or below its reorder level ("
                    + product.getReorderLevel() + "). Suggested restock: +"
                    + product.getSuggestedRestockQuantity() + " units.");
        }
        System.out.println(ProductTable.renderBeforeAfter("Stock Out", before, List.of(product)));
    }

    // ============================================
    //               LOW-STOCK ALERTS
    // ============================================
    // shows low-stock products
    private void showLowStock() {
        List<Product> low = inventory.getLowStockProducts();
        if (low.isEmpty()) {
            printProducts("Low-Stock Products", low);
            return;
        }
        List<String> notes = new java.util.ArrayList<>();
        for (Product p : low) {
            notes.add(String.format("    %-6s %-28s +%d", p.getId(), p.getName(), p.getSuggestedRestockQuantity()));
        }
        System.out.println(ProductTable.renderWithNotes("Low-Stock Products", low,
                "SUGGESTED RESTOCK QUANTITIES", notes));
    }

    // ============================================
    //                SORT PRODUCTS
    // ============================================
    // sorts the products
    private void sortProducts() {
        showHeader("SORT PRODUCTS");
        System.out.println("Sort by: [1] Name  [2] Price  [3] Quantity");
        int field = input.readInt("Choose: ", 1, 3);
        System.out.println("Order: [1] Ascending  [2] Descending");
        boolean ascending = input.readInt("Choose: ", 1, 2) == 1;
        Screen.clear();
        printProducts("Sorted inventory", inventory.getSortedProducts(field, ascending));
    }

    // ============================================
    //         ADVANCED SEARCH AND FILTERS
    // ============================================
    // filters the products
    private void filterProducts() {
        showHeader("ADVANCED FILTERS");
        System.out.println("Press Enter to skip any filter.");
        Map<String, Integer> categories = inventory.getCategoryCounts();
        String category = blankToNull(input.readOptional("Category " + categories.keySet() + ": "));
        Double minPrice = input.readOptionalDouble("Minimum price: ", 0);
        Double maxPrice = input.readOptionalDouble("Maximum price: ", 0);
        System.out.println("Stock status: [1] Any  [2] OK  [3] LOW  [4] OUT");
        String status = null;
        int statusChoice = input.readInt("Choose: ", 1, 4);
        if (statusChoice == 2) {
            status = Product.STATUS_OK;
        } else if (statusChoice == 3) {
            status = Product.STATUS_LOW;
        } else if (statusChoice == 4) {
            status = Product.STATUS_OUT;
        }
        Screen.clear();
        printProducts("Filtered Products", inventory.filterProducts(category, minPrice, maxPrice, status));
    }

    // ============================================
    //             ANALYTICS DASHBOARD
    // ============================================
    // shows the dashboard
    private void showAnalytics() {
        showHeader("ANALYTICS DASHBOARD");
        int topN = input.readInt("How many top items to show (1-10): ", 1, 10);
        Screen.clear();
        System.out.println(analytics.buildDashboard(topN));
    }

    // ============================================
    //                REPORT EXPORT
    // ============================================
    // saves reports to files
    private void exportReports() {
        showHeader("EXPORT REPORTS");
        System.out.println("Export: [1] Summary report (.txt)  [2] Transaction history (.txt)");
        System.out.println("        [3] Transaction history (.csv)  [4] Product list (.csv)");
        int choice = input.readInt("Choose: ", 1, 4);
        String fileName;
        String content;
        switch (choice) {
            case 1:
                fileName = "summary_report.txt";
                content = reports.buildSummaryReport();
                break;
            case 2:
                fileName = "transaction_history.txt";
                content = reports.buildTransactionReport();
                break;
            case 3:
                fileName = "transaction_history.csv";
                content = reports.buildTransactionCsv();
                break;
            default:
                fileName = "products.csv";
                content = reports.buildProductCsv();
        }
        try {
            reports.exportToFile(fileName, content);
            System.out.println("Exported to " + fileName);
        } catch (IOException e) {
            System.out.println("Error: could not write file (" + e.getMessage() + ").");
        }
    }

    // ============================================
    //               DISPLAY HELPERS
    // ============================================
    // prints a screen title
    /** Banner shown at the top of screens that ask for input. */
    private void showHeader(String title) {
        System.out.println(Screen.closedHeader(title));
        System.out.println();
    }

    // prints the product table
    private void printProducts(String title, List<Product> list) {
        System.out.println(ProductTable.render(title, list));
    }

    // turns blank text into null
    private String blankToNull(String text) {
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }
}





