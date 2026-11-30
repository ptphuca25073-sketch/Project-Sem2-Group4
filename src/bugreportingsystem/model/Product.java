package bugreportingsystem.model;

import java.math.BigDecimal;

/**
 * Telecom Product model with features (speaker phone, SMS, voice recording, answering m/c, etc.)
 */
public class Product {
    private int productId;
    private String productCode;
    private String productName;
    private String category;
    private String features;
    private int warrantyMonths;
    private BigDecimal unitPrice;

    public Product() {}

    public Product(int productId, String productCode, String productName, String category, String features, int warrantyMonths, BigDecimal unitPrice) {
        this.productId = productId;
        this.productCode = productCode;
        this.productName = productName;
        this.category = category;
        this.features = features;
        this.warrantyMonths = warrantyMonths;
        this.unitPrice = unitPrice;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }

    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return productName + " [" + productCode + "]";
    }
}
