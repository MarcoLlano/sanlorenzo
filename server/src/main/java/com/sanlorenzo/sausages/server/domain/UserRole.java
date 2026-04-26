package com.sanlorenzo.sausages.server.domain;

public enum UserRole {
    /** Full system access, user management, configuration */
    ADMIN,
    /** Inventory adjustments, products, stock reports */
    INVENTORY_MANAGER,
    /** Register sales, view own shift-friendly sales lists */
    SALES_CLERK,
    /** Read-only dashboards and exports */
    REPORT_VIEWER
}
