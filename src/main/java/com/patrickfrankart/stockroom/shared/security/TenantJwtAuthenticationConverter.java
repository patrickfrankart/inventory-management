package com.patrickfrankart.stockroom.shared.security;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Rejects a JWT that does not carry the claims required to establish a tenant
 * boundary, and maps membership roles to Spring Security authorities.
 */
@Component
public class TenantJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String ORGANIZATION_ID_CLAIM = "organization_id";
    private static final String ROLES_CLAIM = "roles";

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String userId = requiredUuid(jwt.getSubject(), "sub");
        requiredUuid(jwt.getClaimAsString(ORGANIZATION_ID_CLAIM), ORGANIZATION_ID_CLAIM);

        return new JwtAuthenticationToken(jwt, authoritiesFor(jwt), userId);
    }

    private Collection<GrantedAuthority> authoritiesFor(Jwt jwt) {
        List<String> roleNames = jwt.getClaimAsStringList(ROLES_CLAIM);
        if (roleNames == null || roleNames.isEmpty()) {
            throw new BadJwtException("JWT must contain at least one membership role");
        }

        return roleNames.stream()
                .map(this::organizationRole)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .map(GrantedAuthority.class::cast)
                .toList();
    }

    private OrganizationRole organizationRole(String value) {
        try {
            return OrganizationRole.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadJwtException("JWT contains an unsupported membership role");
        }
    }

    private String requiredUuid(String value, String claimName) {
        try {
            UUID.fromString(value);
            return value;
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadJwtException("JWT claim '" + claimName + "' must be a UUID");
        }
    }
}
