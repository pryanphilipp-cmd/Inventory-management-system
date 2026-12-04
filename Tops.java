// ============================================
//                    TOPS (SUBCLASS)
// ============================================
// Shirts, hoodies, polos, etc. Extra field: size.
public class Tops extends Product {

    // extra detail: size
    private String size;

    // sets up a top
    public Tops(String id, String name, double unitPrice, int quantity, int reorderLevel, String size)
            throws InvalidProductException {
        super(id, name, unitPrice, quantity, reorderLevel);
        setSize(size);
    }

    // gives the size
    public String getSize() {
        return size;
    }

    // checks and sets the size
    public void setSize(String size) throws InvalidProductException {
        String clean = (size == null) ? "" : size.trim().toUpperCase();
        if (!clean.equals("S") && !clean.equals("M") && !clean.equals("L") && !clean.equals("XL")) {
            throw new InvalidProductException("Size must be S, M, L, or XL.");
        }
        this.size = clean;
    }

    // ============================================
    //      OVERRIDDEN METHODS (POLYMORPHISM)
    // ============================================
    // category name
    @Override
    public String getCategory() {
        return "Tops";
    }

    // extra details for the table
    @Override
    public String getDetails() {
        return "Size: " + size;
    }

    // ideal stock level
    @Override
    public int getTargetStockLevel() {
        return getReorderLevel() * 3; // tops sell fast, so stock up more
    }

    // label for the extra detail
    @Override
    public String getCategoryFieldLabel() {
        return "size (S/M/L/XL)";
    }

    // gives the size
    @Override
    public String getCategoryValue() {
        return size;
    }

    // sets the size
    @Override
    public void setCategoryValue(String value) throws InvalidProductException {
        setSize(value);
    }
}


