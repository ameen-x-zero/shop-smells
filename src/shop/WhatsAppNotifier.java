package shop;

public class WhatsAppNotifier extends Notifier {
    public WhatsAppNotifier() {
        super("WHATSAPP");
    }

    @Override
    protected String contactOf(Customer customer) {
        return customer.getPhone();
    }
}
