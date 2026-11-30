package bugreportingsystem.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Dispatch model representing shipment of an order, containing dispatch number and warranty details.
 */
public class Dispatch {
    private int dispatchId;
    private String dispatchNumber;
    private int orderId;
    private Timestamp dispatchDate;
    private int warrantyPeriodMonths;
    private Date warrantyStartDate;
    private Date warrantyEndDate;
    private String warrantyCardNo;
    private String carrierName;
    private String trackingNo;
    private String dispatchStatus;

    // Joined helper fields
    private String orderNumber;
    private String customerName;
    private String customerPhone;
    private String productName;

    public Dispatch() {}

    public int getDispatchId() { return dispatchId; }
    public void setDispatchId(int dispatchId) { this.dispatchId = dispatchId; }

    public String getDispatchNumber() { return dispatchNumber; }
    public void setDispatchNumber(String dispatchNumber) { this.dispatchNumber = dispatchNumber; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Timestamp getDispatchDate() { return dispatchDate; }
    public void setDispatchDate(Timestamp dispatchDate) { this.dispatchDate = dispatchDate; }

    public int getWarrantyPeriodMonths() { return warrantyPeriodMonths; }
    public void setWarrantyPeriodMonths(int warrantyPeriodMonths) { this.warrantyPeriodMonths = warrantyPeriodMonths; }

    public Date getWarrantyStartDate() { return warrantyStartDate; }
    public void setWarrantyStartDate(Date warrantyStartDate) { this.warrantyStartDate = warrantyStartDate; }

    public Date getWarrantyEndDate() { return warrantyEndDate; }
    public void setWarrantyEndDate(Date warrantyEndDate) { this.warrantyEndDate = warrantyEndDate; }

    public String getWarrantyCardNo() { return warrantyCardNo; }
    public void setWarrantyCardNo(String warrantyCardNo) { this.warrantyCardNo = warrantyCardNo; }

    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }

    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }

    public String getDispatchStatus() { return dispatchStatus; }
    public void setDispatchStatus(String dispatchStatus) { this.dispatchStatus = dispatchStatus; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public boolean isCurrentlyUnderWarranty() {
        if (warrantyEndDate == null) return false;
        long now = System.currentTimeMillis();
        return warrantyEndDate.getTime() >= now;
    }

    @Override
    public String toString() {
        return dispatchNumber + " (" + orderNumber + " - " + warrantyCardNo + ")";
    }
}
