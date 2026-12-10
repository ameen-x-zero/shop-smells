package shop;

public abstract class DiscountCalculator {
    private static final double BULK_ORDER_LIMIT = 1000;

    private final String label;
    private final double rate;
    private final double bulkBonus;

    protected DiscountCalculator(String label, double rate, double bulkBonus) {
        this.label = label;
        this.rate = rate;
        this.bulkBonus = bulkBonus;
    }

    public static DiscountCalculator forCustomerType(String type) {
        if (type.equals("STUDENT")) {
            return new StudentDiscountCalculator();
        } else if (type.equals("EMPLOYEE")) {
            return new EmployeeDiscountCalculator();
        } else if (type.equals("SENIOR")) {
            return new SeniorDiscountCalculator();
        }
        return null;
    }

    public double calculate(Order order) {
        double discount = discountFor(order.getSubtotal());
        Logger.log(label + " discount for order " + order.getId() + " = " + discount);
        return discount;
    }

    public double discountFor(double subtotal) {
        double discount = subtotal * rate;
        if (subtotal > BULK_ORDER_LIMIT) {
            discount += bulkBonus;
        }
        return capAtSubtotal(discount, subtotal);
    }

    private static double capAtSubtotal(double discount, double subtotal) {
        return discount > subtotal ? subtotal : discount;
    }
}
