package com.patrickfrankart.stockroom.shared.security;

import java.util.Set;
import java.util.UUID;

/**
 * The authenticated identity and organization scope available to a use case.
 */
public record TenantPrincipal(UUID userId, UUID organizationId, Set<OrganizationRole> roles) {

    public TenantPrincipal {
        roles = Set.copyOf(roles);
    }
}
