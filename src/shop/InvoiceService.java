package shop;

import java.text.SimpleDateFormat;
import java.util.Date;

public class InvoiceService {
    private final InvoiceRepository invoiceRepo = new InvoiceRepository();
    private final PricingService pricing;
    private int nextInvoiceId = 1;

    public InvoiceService(PricingService pricing) {
        this.pricing = pricing;
    }

    public Invoice generateInvoice(Order o) {
        Invoice inv = new Invoice(nextInvoiceId++, o, pricing.calculateTotal(o), today());
        invoiceRepo.save(inv);
        return inv;
    }

    public void printInvoice(Invoice inv) {
        Order order = inv.getOrder();
        System.out.println("=========== INVOICE #" + inv.getId() + " ===========");
        System.out.println("Date: " + inv.getDate());
        System.out.println("Customer: " + order.getCustomer().getName());
        for (OrderItem i : order.getItems()) {
            printLine(i);
        }
        System.out.println("Discount: " + order.getDiscount());
        System.out.println("TOTAL: " + inv.getTotal());
    }

    private static void printLine(OrderItem i) {
        System.out.println(" - " + i.getProduct().getName() + " x" + i.getQuantity() + " = " + i.getTotal());
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }
}
