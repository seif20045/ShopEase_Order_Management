import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId.trim();
        this.customerName = customerName.trim();
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.paymentMethodName = "";
        this.paymentFee = 0.0;
        this.amountPaid = 0.0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    private void ensureCanMoveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Cannot move order " + orderId + " from " + status + " to " + next + "."
            );
        }
    }

    public OrderItem addItem(Product product, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status
            );
        }
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }

        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(product.getId())) {
                item.increaseQuantity(quantity);
                return item;
            }
        }

        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        return newItem;
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status
            );
        }
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }

        String targetId = productId.trim();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equalsIgnoreCase(targetId)) {
                items.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("Product " + targetId.toUpperCase() + " is not in order " + orderId + ".");
    }

    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        ensureCanMoveTo(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double amountToCharge = total + fee;

        boolean accepted = method.pay(amountToCharge);
        if (!accepted) {
            return false;
        }

        this.paymentMethodName = method.getName();
        this.paymentFee = fee;
        this.amountPaid = amountToCharge;
        this.status = OrderStatus.PAID;
        return true;
    }

    public void ship() {
        ensureCanMoveTo(OrderStatus.SHIPPED);
        this.status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        ensureCanMoveTo(OrderStatus.DELIVERED);
        this.status = OrderStatus.DELIVERED;
    }

    public double cancel() {
        ensureCanMoveTo(OrderStatus.CANCELLED);
        double refund = (this.status == OrderStatus.PAID) ? calculateTotal() : 0.00;
        this.status = OrderStatus.CANCELLED;
        return refund;
    }
}
