package com.sanlorenzo.sausages.client;

import com.sanlorenzo.sausages.client.dto.UserRole;

public final class RolePolicies {

    private RolePolicies() {}

    public static boolean canManageProducts(UserRole role) {
        return role == UserRole.ADMIN || role == UserRole.INVENTORY_MANAGER;
    }

    public static boolean canRegisterSales(UserRole role) {
        return role == UserRole.ADMIN || role == UserRole.SALES_CLERK;
    }

    public static boolean canViewInventoryReports(UserRole role) {
        return role == UserRole.ADMIN || role == UserRole.INVENTORY_MANAGER || role == UserRole.REPORT_VIEWER;
    }

    public static boolean isAdmin(UserRole role) {
        return role == UserRole.ADMIN;
    }
}
