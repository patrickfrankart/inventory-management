package com.patrickfrankart.stockroom.shared.security;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Adapts Spring Security's verified JWT authentication into the small tenant
 * abstraction used by application services. The organization is intentionally
 * never sourced from an HTTP header, request parameter, or URL segment.
 */
@Component
public class SecurityContextTenantContext implements TenantContext {

    private static final String ORGANIZATION_ID_CLAIM = "organization_id";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public Optional<TenantPrincipal> currentTenant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
                || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        try {
            UUID userId = UUID.fromString(jwtAuthentication.getToken().getSubject());
            UUID organizationId = UUID.fromString(
                    jwtAuthentication.getToken().getClaimAsString(ORGANIZATION_ID_CLAIM));
            Set<OrganizationRole> roles = organizationRoles(jwtAuthentication.getAuthorities());
            return Optional.of(new TenantPrincipal(userId, organizationId, roles));
        } catch (IllegalArgumentException | NullPointerException exception) {
            // A valid authentication is always produced by TenantJwtAuthenticationConverter.
            // Returning empty here keeps this defensive adapter fail-closed if another
            // authentication mechanism is added incorrectly in the future.
            return Optional.empty();
        }
    }

    @Override
    public TenantPrincipal requireCurrentTenant() {
        return currentTenant().orElseThrow(
                () -> new AccessDeniedException("An authenticated organization context is required"));
    }

    private Set<OrganizationRole> organizationRoles(
            java.util.Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(ROLE_PREFIX))
                .map(authority -> authority.substring(ROLE_PREFIX.length()))
                .map(OrganizationRole::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}
