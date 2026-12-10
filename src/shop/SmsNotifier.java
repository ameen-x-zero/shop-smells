package shop;

public class SmsNotifier extends Notifier {
    public SmsNotifier() {
        super("SMS");
    }

    @Override
    protected String contactOf(Customer customer) {
        return customer.getPhone();
    }
}
