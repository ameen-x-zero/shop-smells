package shop;

public abstract class Notifier {
    private static final int MAX_MESSAGE_LENGTH = 160;

    private final String channel;
    private int sentCount = 0;

    protected Notifier(String channel) {
        this.channel = channel;
    }

    protected abstract String contactOf(Customer customer);

    public boolean send(Customer customer, String message) {
        if (customer == null) {
            return fail("customer is null");
        }
        if (isBlank(message)) {
            return fail("empty message");
        }
        String target = contactOf(customer);
        if (isBlank(target)) {
            return fail("no contact info");
        }
        System.out.println("[" + channel + "] to " + target + ": " + truncate(message.trim()));
        sentCount++;
        return true;
    }

    public int getSentCount() { return sentCount; }

    private boolean fail(String reason) {
        Logger.log(channel + " failed: " + reason);
        return false;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private static String truncate(String message) {
        return message.length() > MAX_MESSAGE_LENGTH ? message.substring(0, MAX_MESSAGE_LENGTH) : message;
    }
}
