package shop;

public class EmailNotifier extends Notifier {
    public EmailNotifier() {
        super("EMAIL");
    }

    @Override
    protected String contactOf(Customer customer) {
        return customer.getEmail();
    }
}
