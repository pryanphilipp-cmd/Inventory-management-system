// ============================================
//        DATA STORE (FILE PERSISTENCE)
// ============================================
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DataStore {

    // file names
    public static final String STARTER_FILE = "BeginningInventory.txt";
    public static final String PRODUCTS_FILE = "SavedProducts.txt";
    public static final String TRANSACTIONS_FILE = "SavedTransactions.txt";

    // title row of the product file
    private static final String PRODUCT_HEADER = "Category,ID,Name,Price,Quantity,ReorderLevel,CategoryValue";

    // the inventory to fill or save
    private final Inventory inventory;

    public DataStore(Inventory inventory) {
        this.inventory = inventory;
    }

    // ============================================
    //                CHECK FILES
    // ============================================
    // checks if a saved file exists
    public boolean hasSavedData() {
        return Files.exists(Paths.get(PRODUCTS_FILE));
    }

    // ============================================
    //                    LOAD
    // ============================================
    
    // loads the beginning inventory
    public String loadStarterProducts() {
        StringBuilder warnings = new StringBuilder();
        Path file = Paths.get(STARTER_FILE);
        if (!Files.exists(file)) {
            warnings.append("  ").append(STARTER_FILE).append(" not found. Starting with an empty inventory.\n");
            return warnings.toString();
        }
        try {
            readProducts(file, false, warnings);
        } catch (IOException e) {
            warnings.append("  Error: could not read ").append(STARTER_FILE).append(" (").append(e.getMessage()).append(").\n");
        }
        return warnings.toString();
    }

    // loads saved products and history
    /**
     * Loads the saved products and the saved transactions.
     * @return warnings to show the user (empty text if everything went well)
     * @throws IOException if the saved products file exists but cannot be read at all
     */
    public String loadSavedData() throws IOException {
        StringBuilder warnings = new StringBuilder();
        readProducts(Paths.get(PRODUCTS_FILE), true, warnings);

        Path transactionFile = Paths.get(TRANSACTIONS_FILE);
        if (!Files.exists(transactionFile)) {
            warnings.append("  ").append(TRANSACTIONS_FILE).append(" not found. Transaction history starts empty.\n");
            return warnings.toString();
        }
        try {
            readTransactions(transactionFile, warnings);
        } catch (IOException e) {
            warnings.append("  Error: could not read ").append(TRANSACTIONS_FILE).append(" (").append(e.getMessage()).append(").\n");
        }
        return warnings.toString();
    }

    // reads products from a file
    /** Reads one product per line. restore = true puts saved products back without recording new ADD transactions. */
    private void readProducts(Path file, boolean restore, StringBuilder warnings) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    Product product = parseProductLine(line);
                    if (restore) {
                        inventory.restoreProduct(product);
                    } else {
                        inventory.addProduct(product);
                    }
                } catch (Exceptions | RuntimeException e) {
                    warnings.append("  Skipped line ").append(lineNumber).append(" in ")
                            .append(file.getFileName()).append(": ").append(e.getMessage()).append("\n");
                }
            }
        }
    }

    // reads the history from a file
    /** Reads one transaction per line. Line format: Sequence,Timestamp,ProductID,Type,Quantity */
    private void readTransactions(Path file, StringBuilder warnings) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    inventory.restoreTransaction(parseTransactionLine(line));
                } catch (RuntimeException | InvalidProductException e) {
                    warnings.append("  Skipped line ").append(lineNumber).append(" in ")
                            .append(file.getFileName()).append(": ").append(e.getMessage()).append("\n");
                }
            }
        }
    }

    // ============================================
    //                LINE PARSING
    // ============================================
    // skips blank and title lines
    /** Blank lines, # comments and the header row are ignored. */
    private boolean isSkippable(String line) {
        return line.isEmpty() || line.startsWith("#") || line.startsWith("Category,") || line.startsWith("Sequence,");
    }

    // converts a line to a product
    /** Line format: Category,ID,Name,Price,Quantity,ReorderLevel,CategoryValue */
    private Product parseProductLine(String line) throws InvalidProductException {
        // Split on commas that are not inside "quotes", then remove the quotes.
        String[] f = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].trim().replaceAll("^\"|\"$", "");
        }
        if (f.length != 7) {
            throw new InvalidProductException("Expected 7 values but found " + f.length + ".");
        }
        String id = f[1];
        String name = f[2];
        double price = Double.parseDouble(f[3]);
        int quantity = Integer.parseInt(f[4]);
        int reorderLevel = Integer.parseInt(f[5]);
        switch (f[0]) {
            case "Tops":
                return new Tops(id, name, price, quantity, reorderLevel, f[6]);
            case "Bottoms":
                return new Bottoms(id, name, price, quantity, reorderLevel, f[6]);
            case "Footwear":
                return new Footwear(id, name, price, quantity, reorderLevel, Integer.parseInt(f[6]));
            default:
                throw new InvalidProductException("Unknown category '" + f[0] + "'.");
        }
    }

    // converts a line to a record
    private StockTransaction parseTransactionLine(String line) throws InvalidProductException {
        String[] f = line.split(",", -1);
        if (f.length != 5) {
            throw new InvalidProductException("Expected 5 values but found " + f.length + ".");
        }
        int sequence = Integer.parseInt(f[0].trim());
        String timestamp = f[1].trim();
        String productId = f[2].trim();
        String type = f[3].trim();
        int quantity = Integer.parseInt(f[4].trim());
        if (productId.isEmpty() || type.isEmpty() || timestamp.isEmpty()) {
            throw new InvalidProductException("A value is empty.");
        }
        return new StockTransaction(sequence, type, productId, quantity, timestamp);
    }

    // ============================================
    //                    SAVE
    // ============================================
    // saves everything to files
    /** Writes every product and transaction to the two saved files. */
    public void save() throws IOException {
        writeFile(PRODUCTS_FILE, productLines());
        writeFile(TRANSACTIONS_FILE, transactionLines());
        // updates the beginning inventory with the latest products (skipped if there are none)
        if (!inventory.getAllProducts().isEmpty()) {
            writeFile(STARTER_FILE, productLines());
        }
    }

    // converts products to lines
    private List<String> productLines() {
        List<String> lines = new ArrayList<>();
        lines.add(PRODUCT_HEADER);
        for (Product p : inventory.getAllProducts()) {
            // getCategory() and getCategoryValue() are polymorphic, so no type checks are needed here
            lines.add(String.join(",", p.getCategory(), p.getId(), "\"" + p.getName().replace("\"", "'") + "\"",
                    String.format(Locale.US, "%.2f", p.getUnitPrice()),
                    String.valueOf(p.getQuantity()), String.valueOf(p.getReorderLevel()), p.getCategoryValue()));
        }
        return lines;
    }

    // converts records to lines
    private List<String> transactionLines() {
        List<String> lines = new ArrayList<>();
        lines.add(StockTransaction.getCsvHeader());
        for (StockTransaction t : inventory.getTransactions()) {
            lines.add(t.toCsvLine());
        }
        return lines;
    }

    // writes lines to a file
    /** Writes to a temporary file first, so a crash while saving cannot damage the old file. */
    private void writeFile(String fileName, List<String> lines) throws IOException {
        Path target = Paths.get(fileName);
        Path temp = Paths.get(fileName + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }
}
