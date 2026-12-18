import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Store store = new Store();
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            Integer choice = readIntOrNull();
            if (choice == null) {
                System.out.println("Error: Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> viewProducts(store);
                    case 2 -> createNewOrder(store);
                    case 3 -> addProductToOrder(store);
                    case 4 -> removeProductFromOrder(store);
                    case 5 -> viewOrderDetails(store);
                    case 6 -> payForOrder(store);
                    case 7 -> shipOrder(store);
                    case 8 -> deliverOrder(store);
                    case 9 -> cancelOrder(store);
                    case 10 -> viewAllOrders(store);
                    case 0 -> {
                        System.out.println("Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    private static Integer readIntOrNull() {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double readDoubleOrNull() {
        String input = scanner.nextLine().trim();
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void viewProducts(Store store) {
        System.out.println("Product Catalog");
        System.out.printf("%-4s %-18s %8s  %s%n", "ID", "Name", "Price", "Pricing");
        for (Product product : store.getCatalog()) {
            System.out.printf("%-4s %-18s %8.2f  %s%n",
                    product.getId(),
                    product.getName(),
                    product.getBasePrice(),
                    product.getPricingNote());
        }
    }

    private static void createNewOrder(Store store) {
        System.out.print("Customer name: ");
        String customerName = scanner.nextLine();
        Order order = store.createOrder(customerName);
        System.out.println("Order " + order.getOrderId() + " created for "
                + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProductToOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.print("Product ID: ");
        Product product = store.findProduct(scanner.nextLine());

        System.out.print("Quantity: ");
        Integer quantity = readIntOrNull();
        if (quantity == null) {
            System.out.println("Error: Please enter a valid number.");
            return;
        }

        OrderItem item = order.addItem(product, quantity);
        System.out.printf("Added %d x %s to %s. Now: quantity %d, line total %.2f%n",
                quantity,
                product.getName(),
                order.getOrderId(),
                item.getQuantity(),
                item.getTotal());
    }

    private static void removeProductFromOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.print("Product ID: ");
        String productId = scanner.nextLine().trim();

        order.removeItem(productId);
        System.out.printf("Removed %s from %s. New total: %.2f%n",
                productId.toUpperCase(),
                order.getOrderId(),
                order.calculateTotal());
    }

    private static void viewOrderDetails(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.println("Order: " + order.getOrderId());
        System.out.println("Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-18s %4s %11s%n", "#", "Product", "Qty", "Line Total");
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                System.out.printf("%-3d %-18s %4d %11.2f%n",
                        i + 1,
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotal());
            }
        }
        System.out.printf("Order Total: %.2f%n", order.calculateTotal());

        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.printf("Fee: %.2f%n", order.getPaymentFee());
            System.out.printf("Amount charged: %.2f%n", order.getAmountPaid());
        }
    }

    private static void payForOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        double total = order.calculateTotal();
        System.out.printf("Order total: %.2f%n", total);
        System.out.println("Payment method: 1. Cash on Delivery  2. Card  3. Wallet");
        System.out.print("Choose method: ");
        Integer methodChoice = readIntOrNull();
        if (methodChoice == null) {
            System.out.println("Error: Please enter a valid number.");
            return;
        }

        PaymentMethod method = switch (methodChoice) {
            case 1 -> new CashOnDelivery();
            case 2 -> createCardPayment();
            case 3 -> createWalletPayment();
            default -> throw new IllegalArgumentException("Invalid payment method choice.");
        };

        if (method == null) {
            return;
        }

        boolean success = order.pay(method);
        if (success) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.printf("Order total: %.2f | Fee: %.2f | Amount charged: %.2f%n",
                    total, order.getPaymentFee(), order.getAmountPaid());
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName()
                    + ". Order " + order.getOrderId() + " is still " + order.getStatus() + ".");
        }
    }

    private static PaymentMethod createCardPayment() {
        System.out.print("Card holder name: ");
        String holderName = scanner.nextLine();
        System.out.print("Card number: ");
        String cardNumber = scanner.nextLine().trim();
        System.out.print("Available limit: ");
        Double limit = readDoubleOrNull();
        if (limit == null) {
            System.out.println("Error: Please enter a valid number.");
            return null;
        }
        return new CardPayment(holderName, cardNumber, limit);
    }

    private static PaymentMethod createWalletPayment() {
        System.out.print("Phone number: ");
        String phoneNumber = scanner.nextLine().trim();
        System.out.print("Balance: ");
        Double balance = readDoubleOrNull();
        if (balance == null) {
            System.out.println("Error: Please enter a valid number.");
            return null;
        }
        return new WalletPayment(phoneNumber, balance);
    }

    private static void shipOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void deliverOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void cancelOrder(Store store) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.printf("Refund: %.2f (the payment fee of %.2f is not refunded)%n",
                    refund, order.getPaymentFee());
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void viewAllOrders(Store store) {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("All Orders");
        System.out.printf("%-10s %-18s %5s %10s  %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (Order order : orders) {
            System.out.printf("%-10s %-18s %5d %10.2f  %s%n",
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getItems().size(),
                    order.calculateTotal(),
                    order.getStatus());
        }
    }
}
