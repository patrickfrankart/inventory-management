package com.patrickfrankart.stockroom.identity.api;

import java.util.Set;
import java.util.UUID;

import com.patrickfrankart.stockroom.shared.security.OrganizationRole;
import com.patrickfrankart.stockroom.shared.security.TenantContext;
import com.patrickfrankart.stockroom.shared.security.TenantPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A small authenticated endpoint that makes the tenant context observable while
 * the identity module is still being built.
 */
@RestController
@RequestMapping("/api/v1")
public class CurrentTenantController {

    private final TenantContext tenantContext;

    public CurrentTenantController(TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ORG_ADMIN', 'INVENTORY_MANAGER', 'INVENTORY_VIEWER')")
    public CurrentTenantResponse currentTenant() {
        TenantPrincipal principal = tenantContext.requireCurrentTenant();
        return new CurrentTenantResponse(
                principal.userId(),
                principal.organizationId(),
                principal.roles());
    }

    public record CurrentTenantResponse(
            UUID userId,
            UUID organizationId,
            Set<OrganizationRole> roles) {
    }
}
