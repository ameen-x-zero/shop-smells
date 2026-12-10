package shop;

import java.util.List;

public class Main {
    private static final String GREETING = "Hello from the shop";

    public static void main(String[] args) {
        StoreManager store = new StoreManager();
        addProducts(store);
        addCustomers(store);

        Order o1 = placeStudentOrder(store);
        Order o2 = placeEmployeeOrder(store);

        printStoreReports(store, o1);
        demoDiscountCalculators(o1, o2);
        demoReportGenerators(store.allOrders());
        demoNotifiers(o1.getCustomer());
    }

    private static void addProducts(StoreManager store) {
        Category electronics = new Category(1, "Electronics");
        Category books = new Category(2, "Books");
        store.addProduct(new Product(1, "Laptop", 3500, 10, electronics));
        store.addProduct(new Product(2, "Phone", 2000, 20, electronics));
        store.addProduct(new Product(3, "Java Book", 120, 50, books));
    }

    private static void addCustomers(StoreManager store) {
        Address addr = new Address("King Rd", "Jeddah", "KSA");
        store.addCustomer(new Customer(1, "Ahmed", "ahmed@mail.com", "0501234567", "STUDENT", addr));
        store.addCustomer(new Customer(2, "Sara", "sara@mail.com", "0507654321", "EMPLOYEE", addr));
    }

    private static Order placeStudentOrder(StoreManager store) {
        Order order = store.createOrder(1);
        store.addItemToOrder(order, 1, 1);
        store.addItemToOrder(order, 3, 2);
        store.processPayment(order, PaymentMethod.CARD);
        return order;
    }

    private static Order placeEmployeeOrder(StoreManager store) {
        Order order = store.createOrder(2);
        store.addItemToOrder(order, 2, 2);
        store.processPayment(order, PaymentMethod.CASH);
        store.shipOrder(order);
        return order;
    }

    private static void printStoreReports(StoreManager store, Order invoicedOrder) {
        store.printInvoice(store.generateInvoice(invoicedOrder));
        System.out.println(store.generateSalesReport());
        System.out.println(store.generateStatistics());
    }

    private static void demoDiscountCalculators(Order o1, Order o2) {
        System.out.println("\n--- Discount clones ---");
        System.out.println(new StudentDiscountCalculator().calculate(o1));
        System.out.println(new EmployeeDiscountCalculator().calculate(o2));
        System.out.println(new SeniorDiscountCalculator().calculate(o2));
    }

    private static void demoReportGenerators(List<Order> orders) {
        System.out.println("\n--- Report clones ---");
        System.out.println(new PdfReportGenerator().generate(orders));
        System.out.println(new ExcelReportGenerator().generate(orders));
        System.out.println(new HtmlReportGenerator().generate(orders));
    }

    private static void demoNotifiers(Customer customer) {
        System.out.println("--- Notifier clones ---");
        new EmailNotifier().send(customer, GREETING);
        new SmsNotifier().send(customer, GREETING);
        new WhatsAppNotifier().send(customer, GREETING);
    }
}
