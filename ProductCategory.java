package bugreportingsystem.model;

import java.time.LocalDateTime;

/**
 * Product Category model representing device categories.
 * Purpose: Organizes devices into clear categories for streamlined order management and repair reporting.
 * Inputs: Category Code, Category Name, Description.
 * Outputs: Category record created or updated in the database.
 */
public class ProductCategory {
    private int categoryId;
    private String categoryCode;
    private String categoryName;
    private String description;
    private LocalDateTime createdDate;
    private String status;

    public ProductCategory() {
        this.status = "ACTIVE";
    }

    public ProductCategory(String categoryCode, String categoryName, String description) {
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.description = description;
        this.status = "ACTIVE";
    }

    public ProductCategory(int categoryId, String categoryCode, String categoryName, String description, String status) {
        this.categoryId = categoryId;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.description = description;
        this.status = status;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return categoryName + " (" + categoryCode + ")";
    }
}
