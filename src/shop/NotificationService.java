package shop;

public class NotificationService {
    private int emailsSent = 0;
    private int smsSent = 0;

    public void sendEmail(Customer c, String msg) {
        if (!canSend(c, msg)) return;
        System.out.println("[EMAIL] to " + c.getEmail() + ": " + msg);
        emailsSent++;
    }

    public void sendSms(Customer c, String msg) {
        if (!canSend(c, msg)) return;
        System.out.println("[SMS] to " + c.getPhone() + ": " + msg);
        smsSent++;
    }

    public int getEmailsSent() { return emailsSent; }
    public int getSmsSent() { return smsSent; }

    private static boolean canSend(Customer c, String msg) {
        return c != null && msg != null && !msg.trim().isEmpty();
    }
}
