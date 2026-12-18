public class FragileProduct extends Product {
    private final double packagingFee;

    public FragileProduct(String id, String name, double basePrice, double packagingFee) {
        super(id, name, basePrice);
        if (packagingFee < 0) {
            throw new IllegalArgumentException("Packaging fee must be 0 or more.");
        }
        this.packagingFee = packagingFee;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        return (getBasePrice() + packagingFee) * quantity;
    }

    @Override
    public String getPricingNote() {
        return String.format("+ %.2f packaging fee per unit", packagingFee);
    }
}
