package shop;

import java.util.List;

public abstract class SalesReportGenerator {
    private final String format;
    private final String rowPrefix;

    protected SalesReportGenerator(String format, String rowPrefix) {
        this.format = format;
        this.rowPrefix = rowPrefix;
    }

    public String generate(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("[" + format + "] Sales Report\n");
        double total = 0;
        int count = 0;
        for (Order o : orders) {
            if (o.isCancelled()) {
                continue;
            }
            double orderTotal = netTotal(o);
            sb.append(formatRow(o, orderTotal));
            total += orderTotal;
            count++;
        }
        sb.append("[" + format + "] Orders: " + count + ", Total: " + total + "\n");
        Logger.log(format + " report generated");
        return sb.toString();
    }

    private static double netTotal(Order o) {
        return o.getSubtotal() - o.getDiscount();
    }

    private String formatRow(Order o, double orderTotal) {
        return rowPrefix + o.getId() + " | " + o.getCustomer().getName() + " | " + orderTotal + "\n";
    }
}
