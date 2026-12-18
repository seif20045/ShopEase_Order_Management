public class RegularProduct extends Product {

    public RegularProduct(String id, String name, double basePrice) {
        super(id, name, basePrice);
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        return getBasePrice() * quantity;
    }

    @Override
    public String getPricingNote() {
        return "Standard price";
    }
}
