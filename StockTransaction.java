import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================ //
//              STOCK TRANSACTION               //
// ============================================ //
public class StockTransaction implements Reportable {

    // types of changes
    public static final String ADD = "ADD";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";
    public static final String STOCK_IN = "STOCK_IN";
    public static final String STOCK_OUT = "STOCK_OUT";
    // date and time format
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    // details of one change
    private final int sequence;
    private final String type;
    private final String productId;
    private final int quantity;
    private final String timestamp;

    // makes a new record with the time now
    public StockTransaction(int sequence, String type, String productId, int quantity) {
        this.sequence = sequence;
        this.type = type;
        this.productId = productId;
        this.quantity = quantity;
        this.timestamp = LocalDateTime.now().format(FORMAT);
    }

    // makes a record from a saved file
    public StockTransaction(int sequence, String type, String productId, int quantity, String timestamp) {
        this.sequence = sequence;
        this.type = type;
        this.productId = productId;
        this.quantity = quantity;
        this.timestamp = timestamp;
    }

    // ============================================ //
    //                   GETTERS                    //
    // ============================================ //
    // getters give the values
    public int getSequence() {
        return sequence;
    }

    public String getType() {
        return type;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // ============================================ //
    //              HEADER METHODS                  //
    // ============================================ //
    // title row of the report
    public static String getReportHeader() {
        return String.format("%-5s %-19s %-10s %-9s %5s", "No.", "Timestamp", "Product", "Type", "Qty")
                + "\n" + "-".repeat(54);
    }

    // title row of the CSV file
    public static String getCsvHeader() {
        return "Sequence,Timestamp,ProductID,Type,Quantity";
    }

    // converts to a report line
    @Override
    public String toReportLine() {
        return String.format("%-5d %-19s %-10s %-9s %5d", sequence, timestamp, productId, type, quantity);
    }

    // converts to a CSV line
    @Override
    public String toCsvLine() {
        return sequence + "," + timestamp + "," + productId + "," + type + "," + quantity;
    }
}




