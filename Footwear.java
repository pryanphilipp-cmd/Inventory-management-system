// ============================================
//             FOOTWEAR (SUBCLASS)
// ============================================
// Sneakers, slippers, loafers, etc. Extra field: EU shoe size. 
public class Footwear extends Product {

    // smallest and largest shoe size
    private static final int MIN_SIZE = 35;
    private static final int MAX_SIZE = 47;

    // extra detail: shoe size
    private int shoeSize;

    // sets up footwear
    public Footwear(String id, String name, double unitPrice, int quantity, int reorderLevel, int shoeSize)
            throws InvalidProductException {
        super(id, name, unitPrice, quantity, reorderLevel);
        setShoeSize(shoeSize);
    }

    // gives the shoe size
    public int getShoeSize() {
        return shoeSize;
    }

    // checks and sets the shoe size
    public void setShoeSize(int shoeSize) throws InvalidProductException {
        if (shoeSize < MIN_SIZE || shoeSize > MAX_SIZE) {
            throw new InvalidProductException("Shoe size must be between " + MIN_SIZE + " and " + MAX_SIZE + ".");
        }
        this.shoeSize = shoeSize;
    }

    // ============================================
    //      OVERRIDDEN METHODS (POLYMORPHISM)
    // ============================================
    // category name
    @Override
    public String getCategory() {
        return "Footwear";
    }

    // extra details for the table
    @Override
    public String getDetails() {
        return "EU Size: " + shoeSize;
    }

    // ideal stock level
    @Override
    public int getTargetStockLevel() {
        return getReorderLevel() + 5; // shoes are pricier, so only a small buffer
    }

    // label for the extra detail
    @Override
    public String getCategoryFieldLabel() {
        return "EU shoe size (" + MIN_SIZE + "-" + MAX_SIZE + ")";
    }

    // gives the shoe size
    @Override
    public String getCategoryValue() {
        return String.valueOf(shoeSize);
    }

    // sets the shoe size
    @Override
    public void setCategoryValue(String value) throws InvalidProductException {
        try {
            setShoeSize(Integer.parseInt(value.trim()));
        } catch (NumberFormatException e) {
            throw new InvalidProductException("Shoe size must be a whole number.");
        }
    }
}
