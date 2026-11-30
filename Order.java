package bugreportingsystem.model;

import java.sql.Timestamp;

/**
 * Order model representing telecom product orders placed by customers.
 */
public class Order {
    private int orderId;
    private String orderNumber;
    private int customerId;
    private int productId;
    private int quantity;
    private Timestamp orderDate;
    private String orderStatus; // Pending, Dispatched, Cancelled, Completed
    private String orderNotes;

    // Joined helper fields for easy UI binding
    private String customerName;
    private String customerPhone;
    private String productName;
    private String productCode;

    public Order() {}

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    @Override
    public String toString() {
        return orderNumber + " (" + (customerName != null ? customerName : "Cust #" + customerId) + ")";
    }
}
