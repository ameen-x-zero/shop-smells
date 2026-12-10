package shop;

import java.util.ArrayList;
import java.util.List;

public class StoreManager {

    private final CustomerService customers = new CustomerService();
    private final InventoryService inventory = new InventoryService();
    private final PricingService pricing = new PricingService();
    private final PaymentAuthorizer paymentAuthorizer = new PaymentAuthorizer();
    private final InvoiceService invoices = new InvoiceService(pricing);
    private final NotificationService notifications = new NotificationService();
    private final OrderRepository orderRepo = new OrderRepository();
    private final List<Payment> payments = new ArrayList<>();

    private double totalRevenue = 0;
    private int ordersCreated = 0;
    private int ordersCancelled = 0;
    private int nextOrderId = 1;

    // ---- customers ----
    public void addCustomer(Customer c) { customers.addCustomer(c); }
    public Customer findCustomer(int id) { return customers.findCustomer(id); }

    // ---- inventory ----
    public void addProduct(Product p) { inventory.addProduct(p); }
    public void restock(int productId, int qty) { inventory.restock(productId, qty); }
    public List<Product> lowStockProducts(int threshold) { return inventory.lowStockProducts(threshold); }

    // ---- orders ----
    public Order createOrder(int customerId) {
        Customer c = customers.findCustomer(customerId);
        if (c == null) return null;
        Order o = new Order(nextOrderId++, c);
        orderRepo.save(o);
        ordersCreated++;
        return o;
    }

    public boolean addItemToOrder(Order o, int productId, int qty) {
        Product p = inventory.findProduct(productId);
        if (p == null || !inventory.checkStock(p, qty)) {
            Logger.log("Cannot add product " + productId);
            return false;
        }
        o.addItem(new OrderItem(p, qty));
        inventory.reduceStock(p, qty);
        return true;
    }

    public void cancelOrder(Order o) {
        if (o.getStatus() == OrderStatus.SHIPPED) {
            Logger.log("Cannot cancel shipped order");
            return;
        }
        inventory.returnItemsToStock(o);
        o.setStatus(OrderStatus.CANCELLED);
        ordersCancelled++;
        notifications.sendEmail(o.getCustomer(), "Your order " + o.getId() + " was cancelled");
    }

    public void shipOrder(Order o) {
        if (o.getStatus() != OrderStatus.PAID) {
            Logger.log("Order must be paid first");
            return;
        }
        o.setStatus(OrderStatus.SHIPPED);
        notifications.sendSms(o.getCustomer(), "Order " + o.getId() + " is on its way!");
    }

    // ---- pricing ----
    public double calculateDiscount(Order o) { return pricing.calculateDiscount(o); }
    public double calculateTotal(Order o) { return pricing.calculateTotal(o); }

    // ---- payment ----
    public boolean processPayment(Order o, PaymentMethod method) {
        pricing.calculateDiscount(o);
        double total = pricing.calculateTotal(o);
        boolean ok = paymentAuthorizer.authorize(method, total);
        payments.add(new Payment(o.getId(), total, method, ok));
        if (ok) {
            completePayment(o, method, total);
        }
        return ok;
    }

    private void completePayment(Order o, PaymentMethod method, double total) {
        o.setPaymentMethod(method);
        o.setStatus(OrderStatus.PAID);
        totalRevenue += total;
        customers.addLoyaltyPoints(o.getCustomer(), total);
        invoices.generateInvoice(o);
        notifications.sendEmail(o.getCustomer(), "Payment received for order " + o.getId() + ": " + total);
    }

    // ---- invoices ----
    public Invoice generateInvoice(Order o) { return invoices.generateInvoice(o); }
    public void printInvoice(Invoice inv) { invoices.printInvoice(inv); }

    // ---- reports ----
    public String generateSalesReport() {
        StringBuilder sb = new StringBuilder("=== SALES REPORT ===\n");
        for (Order o : orderRepo.all()) {
            if (o.isCancelled()) continue;
            appendOrderLine(sb, o);
        }
        sb.append("Revenue: ").append(totalRevenue);
        return sb.toString();
    }

    private void appendOrderLine(StringBuilder sb, Order o) {
        sb.append("Order ").append(o.getId()).append(" | ")
          .append(o.getCustomer().getName()).append(" | ").append(pricing.calculateTotal(o)).append("\n");
    }

    public String generateStatistics() {
        return "Orders created: " + ordersCreated + ", cancelled: " + ordersCancelled
             + ", emails: " + notifications.getEmailsSent() + ", sms: " + notifications.getSmsSent()
             + ", revenue: " + totalRevenue;
    }

    public List<Order> allOrders() { return orderRepo.all(); }
}
