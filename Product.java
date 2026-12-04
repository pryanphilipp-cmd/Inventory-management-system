import java.util.Locale;

// ============================================ //
//                    PRODUCT                   //
// ============================================ //
public abstract class Product implements Reportable {

    // stock status words
    public static final String STATUS_OK = "OK";
    public static final String STATUS_LOW = "LOW";
    public static final String STATUS_OUT = "OUT";
    // product details
    private final String id;
    // each subclass fills these in
    public abstract String getCategory();
    public abstract String getDetails();
    public abstract int getTargetStockLevel();
    public abstract String getCategoryFieldLabel();
    public abstract String getCategoryValue();
    public abstract void setCategoryValue(String value) throws InvalidProductException;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    // sets up a product
    protected Product(String id, String name, double unitPrice, int quantity, int reorderLevel)
            throws InvalidProductException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidProductException("Product ID cannot be empty.");
        }
        this.id = id.trim().toUpperCase();
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
    }
 
    // ============================================ //
    //                   GETTERS                    //
    // ============================================ //
    // getters give the values
    public String getId() { 
        return id; 
    }
    public String getName() { 
        return name; 
    } 
    public double getUnitPrice() { 
        return unitPrice; 
    }
    public int getQuantity() { 
        return quantity; 
    }
    public int getReorderLevel() { 
        return reorderLevel; 
    }

    // ============================================ //
    //                   SETTERS                    //
    // ============================================ //
    // setters check the value first
    public final void setName(String name) throws InvalidProductException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidProductException("Product name cannot be empty.");
        }
        this.name = name.trim();
    }

    public final void setUnitPrice(double unitPrice) throws InvalidProductException {
        if (Double.isNaN(unitPrice) || Double.isInfinite(unitPrice) || unitPrice <= 0) {
            throw new InvalidProductException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    public final void setQuantity(int quantity) throws InvalidProductException {
        if (quantity < 0) {
            throw new InvalidProductException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public final void setReorderLevel(int reorderLevel) throws InvalidProductException {
        if (reorderLevel < 0) {
            throw new InvalidProductException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    // ============================================ //
    //                STOCK MOVEMENT                //
    // ============================================ //
    // adds stock
    public void increaseStock(int amount) throws InvalidProductException {
        if (amount <= 0) {
            throw new InvalidProductException("Quantity must be greater than zero.");
        }
        quantity += amount;
    }

    // removes stock
    public void decreaseStock(int amount) throws InvalidProductException, InsufficientStockException {
        if (amount <= 0) {
            throw new InvalidProductException("Quantity must be greater than zero.");
        }
        if (amount > quantity) {
            throw new InsufficientStockException(name, amount, quantity);
        }
        quantity -= amount;
    }

    // ============================================ //
    //                 SHARED LOGIC                 //
    // ============================================ //
    // price times quantity
    public double getInventoryValue() {
        return unitPrice * quantity;
    }

    // true if stock is low
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    // gives OK, LOW, or OUT
    public String getStockStatus() {
        if (quantity == 0) {
            return STATUS_OUT;
        }
        return isLowStock() ? STATUS_LOW : STATUS_OK;
    }

    // how many to restock
    public int getSuggestedRestockQuantity() {
        return Math.max(0, getTargetStockLevel() - quantity);
    }

    // ============================================ //
    //                  REPORTABLE                  //
    // ============================================ //
    // title row of the report
    public static String getReportHeader() {
        return String.format("%-6s %-24s %-10s %12s %5s %-6s %s",
                "ID", "Name", "Category", "Price (PHP)", "Qty", "Status", "Details")
                + "\n" + "-".repeat(90);
    }

    // title row of the CSV file
    public static String getCsvHeader() {
        return "ID,Name,Category,Price,Quantity,ReorderLevel,Details";
    }

    // converts to a report line
    @Override
    public String toReportLine() {
        return String.format("%-6s %-24s %-10s %,12.2f %5d %-6s %s",
                id, shorten(name, 24), getCategory(), unitPrice, quantity, getStockStatus(), getDetails());
    }

    // converts to a CSV line
    @Override
    public String toCsvLine() {
        return String.join(",", id, csv(name), csv(getCategory()),
                String.format(Locale.US, "%.2f", unitPrice),
                String.valueOf(quantity), String.valueOf(reorderLevel), csv(getDetails()));
    }

    // cuts long text
    private static String shorten(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 3) + "...";
    }

    // makes text safe for CSV
    private static String csv(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}









