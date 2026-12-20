
public class Customer {

    // Private fields (Encapsulation)
    private int customerId;
    private String name;
    private String phone;

    // Constructor
    public Customer(int customerId, String name, String phone) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
    }

    // Getter methods
    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    // Setter methods
    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Display customer information
    @Override
    public String toString() {
        return customerId + " - " + name + " - " + phone;
    }
}
