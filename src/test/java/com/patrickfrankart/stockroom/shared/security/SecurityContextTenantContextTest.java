package com.patrickfrankart.stockroom.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class SecurityContextTenantContextTest {

    private static final UUID USER_ID = UUID.fromString("1e2514d8-6c46-4ba4-b7df-8133d5d7de87");
    private static final UUID ORGANIZATION_ID = UUID.fromString("e63700c4-355b-4e02-8104-77f7e465d7a9");

    private final TenantContext tenantContext = new SecurityContextTenantContext();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void exposesTheOrganizationOnlyFromJwtClaims() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject(USER_ID.toString())
                .claim("organization_id", ORGANIZATION_ID.toString())
                .issuedAt(Instant.parse("2026-07-14T12:00:00Z"))
                .expiresAt(Instant.parse("2026-07-14T13:00:00Z"))
                .build();
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(
                jwt,
                Set.of(new SimpleGrantedAuthority("ROLE_INVENTORY_MANAGER")),
                USER_ID.toString());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertThat(tenantContext.currentTenant())
                .contains(new TenantPrincipal(
                        USER_ID,
                        ORGANIZATION_ID,
                        Set.of(OrganizationRole.INVENTORY_MANAGER)));
    }

    @Test
    void returnsEmptyWhenNoJwtAuthenticationIsPresent() {
        assertThat(tenantContext.currentTenant()).isEmpty();
    }
}
