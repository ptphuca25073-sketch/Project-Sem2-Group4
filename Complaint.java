package bugreportingsystem.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Complaint / Bug Report model representing issues lodged by Call Center or Help Desk Email.
 */
public class Complaint {
    private int complaintId;
    private String complaintNumber; // Sequentially generated, e.g. CMP-1001
    private int orderId;
    private Integer dispatchId;
    private int customerId;
    private String source; // CALL_CENTER, EMAIL_HELPDESK
    private String faultType;
    private String description;
    private boolean hasWarrantyCard;
    private boolean isUnderWarranty;
    private BigDecimal estimatedCost;
    private String status; // Open, In Progress, Resolved, Closed
    private Integer assignedTechId;
    private Timestamp lodgeDate;
    private Timestamp resolvedDate;
    private String resolutionNotes;

    // Joined helper fields
    private String customerName;
    private String customerPhone;
    private String orderNumber;
    private String dispatchNumber;
    private String productName;
    private String techName;

    public Complaint() {}

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public String getComplaintNumber() { return complaintNumber; }
    public void setComplaintNumber(String complaintNumber) { this.complaintNumber = complaintNumber; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Integer getDispatchId() { return dispatchId; }
    public void setDispatchId(Integer dispatchId) { this.dispatchId = dispatchId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getFaultType() { return faultType; }
    public void setFaultType(String faultType) { this.faultType = faultType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isHasWarrantyCard() { return hasWarrantyCard; }
    public void setHasWarrantyCard(boolean hasWarrantyCard) { this.hasWarrantyCard = hasWarrantyCard; }

    public boolean isUnderWarranty() { return isUnderWarranty; }
    public void setUnderWarranty(boolean isUnderWarranty) { this.isUnderWarranty = isUnderWarranty; }

    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getAssignedTechId() { return assignedTechId; }
    public void setAssignedTechId(Integer assignedTechId) { this.assignedTechId = assignedTechId; }

    public Timestamp getLodgeDate() { return lodgeDate; }
    public void setLodgeDate(Timestamp lodgeDate) { this.lodgeDate = lodgeDate; }

    public Timestamp getResolvedDate() { return resolvedDate; }
    public void setResolvedDate(Timestamp resolvedDate) { this.resolvedDate = resolvedDate; }

    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getDispatchNumber() { return dispatchNumber; }
    public void setDispatchNumber(String dispatchNumber) { this.dispatchNumber = dispatchNumber; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getTechName() { return techName; }
    public void setTechName(String techName) { this.techName = techName; }

    @Override
    public String toString() {
        return complaintNumber + " [" + status + "] - " + faultType;
    }
}
