
// ============================================ //
//              INVENTORY EXCEPTION             //
// ============================================ //
public class Exceptions extends Exception {
    public Exceptions(String message) {
        super(message);
    }
}

// ============================================ //
//              INVALID PRODUCT                 //
// ============================================ //
// Thrown when a product field has an invalid value.
// error: wrong product value
class InvalidProductException extends Exceptions {
    public InvalidProductException(String message) {
        super(message);
    }
}

// ============================================ //
//              DUPLICATE PRODUCT               //
// ============================================ //
// Thrown when adding a product whose ID is already in use.
// error: ID already exists
class DuplicateProductException extends Exceptions {
    public DuplicateProductException(String id) {
        super("A product with ID '" + id + "' already exists.");
    }
}

// ============================================ //
//              PRODUCT NOT FOUND               //
// ============================================ //
// Thrown when no product matches the given ID.
// error: product not found
class ProductNotFoundException extends Exceptions {
    public ProductNotFoundException(String id) {
        super("No product found with ID '" + id + "'.");
    }
}

// ============================================ //
//              INSUFFICIENT STOCK              //
// ============================================ //
// Thrown when a stock-out request is larger than the available quantity.
// error: not enough stock
class InsufficientStockException extends Exceptions {
    private final int requested;
    private final int available;

    public InsufficientStockException(String productName, int requested, int available) {
        super("Cannot remove " + requested + " unit(s) of '" + productName
                + "'. Only " + available + " in stock.");
        this.requested = requested;
        this.available = available;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}






