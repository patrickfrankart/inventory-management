package com.patrickfrankart.stockroom.shared.security;

/**
 * Roles are assigned to a user's membership, not to the user globally.
 */
public enum OrganizationRole {
    ORG_ADMIN,
    INVENTORY_MANAGER,
    INVENTORY_VIEWER
}
