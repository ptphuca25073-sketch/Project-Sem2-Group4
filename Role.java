package bugreportingsystem.model;

/**
 * Role model representing roles and their permission matrix.
 * Implements Activity Diagram 14 (UC 14): Manage Roles.
 */
public class Role {
    private int roleId;
    private String roleCode;
    private String roleName;
    private String description;
    private boolean canManageUsers;
    private boolean canLodgeComplaints;
    private boolean canUpdateComplaints;
    private boolean canManageDispatches;
    private boolean canManageOrders;
    private boolean canManageProducts;
    private boolean canApproveRequisitions;
    private boolean canViewReports;
    private String status;

    public Role() {}

    public Role(String roleCode, String roleName, String description) {
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.description = description;
        this.status = "ACTIVE";
    }

    public int getRoleId() { return roleId; }
    public void setRoleId(int roleId) { this.roleId = roleId; }

    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCanManageUsers() { return canManageUsers; }
    public void setCanManageUsers(boolean canManageUsers) { this.canManageUsers = canManageUsers; }

    public boolean isCanLodgeComplaints() { return canLodgeComplaints; }
    public void setCanLodgeComplaints(boolean canLodgeComplaints) { this.canLodgeComplaints = canLodgeComplaints; }

    public boolean isCanUpdateComplaints() { return canUpdateComplaints; }
    public void setCanUpdateComplaints(boolean canUpdateComplaints) { this.canUpdateComplaints = canUpdateComplaints; }

    public boolean isCanManageDispatches() { return canManageDispatches; }
    public void setCanManageDispatches(boolean canManageDispatches) { this.canManageDispatches = canManageDispatches; }

    public boolean isCanManageOrders() { return canManageOrders; }
    public void setCanManageOrders(boolean canManageOrders) { this.canManageOrders = canManageOrders; }

    public boolean isCanManageProducts() { return canManageProducts; }
    public void setCanManageProducts(boolean canManageProducts) { this.canManageProducts = canManageProducts; }

    public boolean isCanApproveRequisitions() { return canApproveRequisitions; }
    public void setCanApproveRequisitions(boolean canApproveRequisitions) { this.canApproveRequisitions = canApproveRequisitions; }

    public boolean isCanViewReports() { return canViewReports; }
    public void setCanViewReports(boolean canViewReports) { this.canViewReports = canViewReports; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return roleName + " (" + roleCode + ")";
    }
}
