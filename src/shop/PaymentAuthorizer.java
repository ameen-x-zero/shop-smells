package shop;

public class PaymentAuthorizer {
    private static final double CARD_LIMIT = 10000;
    private static final double WALLET_LIMIT = 3000;

    public boolean authorize(PaymentMethod method, double total) {
        switch (method) {
            case CASH:
                return true;
            case CARD:
                return total < CARD_LIMIT;
            default:
                return total < WALLET_LIMIT;
        }
    }
}
