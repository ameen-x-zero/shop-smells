package shop;

public class PricingService {
    private static final double TAX_RATE = 0.15;
    private static final double FREE_SHIPPING_LIMIT = 500;
    private static final double SHIPPING_COST = 25;

    public double calculateDiscount(Order o) {
        double subtotal = calculateSubtotal(o);
        DiscountCalculator calculator = DiscountCalculator.forCustomerType(o.getCustomer().getType());
        double discount = calculator == null ? 0 : calculator.discountFor(subtotal);
        o.setDiscount(discount);
        return discount;
    }

    public double calculateSubtotal(Order o) { return o.getSubtotal(); }

    public double calculateTax(Order o) {
        return (calculateSubtotal(o) - o.getDiscount()) * TAX_RATE;
    }

    public double calculateShipping(Order o) {
        return calculateSubtotal(o) >= FREE_SHIPPING_LIMIT ? 0 : SHIPPING_COST;
    }

    public double calculateTotal(Order o) {
        return calculateSubtotal(o) - o.getDiscount() + calculateTax(o) + calculateShipping(o);
    }
}
