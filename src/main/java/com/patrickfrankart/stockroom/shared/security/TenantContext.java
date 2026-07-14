package com.patrickfrankart.stockroom.shared.security;

import java.util.Optional;

public interface TenantContext {

    Optional<TenantPrincipal> currentTenant();

    TenantPrincipal requireCurrentTenant();
}
