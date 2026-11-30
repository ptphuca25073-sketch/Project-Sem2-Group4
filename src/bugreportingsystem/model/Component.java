package bugreportingsystem.model;

import java.math.BigDecimal;

/**
 * Model representing a spare part / hardware component.
 * Includes Supplier (e.g. Hong Phat Store) and Brand (e.g. Toshiba).
 */
public class Component {
    private int componentId;
    private String componentCode;
    private String componentName;
    private String category;
    private String brand;
    private String supplier;
    private int quantityInStock;
    private BigDecimal unitPrice;
    private int warrantyMonths;
    private String status;
    private String description;

    public Component() {}

    public Component(int componentId, String componentCode, String componentName, String category, 
                     String brand, String supplier, int quantityInStock, BigDecimal unitPrice, 
                     int warrantyMonths, String status, String description) {
        this.componentId = componentId;
        this.componentCode = componentCode;
        this.componentName = componentName;
        this.category = category;
        this.brand = brand;
        this.supplier = supplier;
        this.quantityInStock = quantityInStock;
        this.unitPrice = unitPrice;
        this.warrantyMonths = warrantyMonths;
        this.status = status;
        this.description = description;
    }

    public int getComponentId() { return componentId; }
    public void setComponentId(int componentId) { this.componentId = componentId; }

    public String getComponentCode() { return componentCode; }
    public void setComponentCode(String componentCode) { this.componentCode = componentCode; }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) { this.quantityInStock = quantityInStock; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return componentName + " (" + brand + " - " + supplier + ") [$" + unitPrice + "]";
    }
}

