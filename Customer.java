package bugreportingsystem.model;

import java.sql.Timestamp;

/**
 * Customer model class representing clients ordering telecom products.
 */
public class Customer {
    private int customerId;
    private String customerName;
    private String phone;
    private String email;
    private String address;
    private Timestamp createdDate;

    public Customer() {}

    public Customer(int customerId, String customerName, String phone, String email, String address, Timestamp createdDate) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.createdDate = createdDate;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(Timestamp createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return customerName + " (" + phone + ")";
    }
}
