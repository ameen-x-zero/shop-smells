package shop;

public class CustomerService {
    private static final int POINTS_PER_AMOUNT = 10;

    private final CustomerRepository customerRepo = new CustomerRepository();

    public void addCustomer(Customer c) {
        if (!validateEmail(c.getEmail())) {
            Logger.log("Invalid email for customer " + c.getName());
            return;
        }
        if (!validatePhone(c.getPhone())) {
            Logger.log("Invalid phone for customer " + c.getName());
            return;
        }
        customerRepo.save(c);
    }

    public Customer findCustomer(int id) { return customerRepo.find(id); }

    public void addLoyaltyPoints(Customer c, double amount) {
        c.addLoyaltyPoints((int) (amount / POINTS_PER_AMOUNT));
    }

    public boolean validateEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    public boolean validatePhone(String phone) {
        return phone != null && phone.length() >= 9 && phone.matches("[0-9+]+");
    }
}
