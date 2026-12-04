// ============================================
//            BOTTOMS (SUBCLASS)
// ============================================
// Jeans, shorts, chinos, etc. 
public class Bottoms extends Product {

    // extra detail: fit
    private String fit;

    // sets up a bottom
    public Bottoms(String id, String name, double unitPrice, int quantity, int reorderLevel, String fit)
            throws InvalidProductException {
        super(id, name, unitPrice, quantity, reorderLevel);
        setFit(fit);
    }

    // gives the fit
    public String getFit() {
        return fit;
    }

    // checks and sets the fit
    public void setFit(String fit) throws InvalidProductException {
        String clean = (fit == null) ? "" : fit.trim();
        if (clean.equalsIgnoreCase("Slim")) {
            this.fit = "Slim";
        } else if (clean.equalsIgnoreCase("Regular")) {
            this.fit = "Regular";
        } else if (clean.equalsIgnoreCase("Loose")) {
            this.fit = "Loose";
        } else {
            throw new InvalidProductException("Fit must be Slim, Regular, or Loose.");
        }
    }

    // ============================================
    //      OVERRIDDEN METHODS (POLYMORPHISM)
    // ============================================
    // category name
    @Override
    public String getCategory() {
        return "Bottoms";
    }

    // extra details for the table
    @Override
    public String getDetails() {
        return "Fit: " + fit;
    }

    // ideal stock level
    @Override
    public int getTargetStockLevel() {
        return getReorderLevel() * 2;
    }

    // label for the extra detail
    @Override
    public String getCategoryFieldLabel() {
        return "fit (Slim/Regular/Loose)";
    }

    // gives the fit
    @Override
    public String getCategoryValue() {
        return fit;
    }

    // sets the fit
    @Override
    public void setCategoryValue(String value) throws InvalidProductException {
        setFit(value);
    }
}
