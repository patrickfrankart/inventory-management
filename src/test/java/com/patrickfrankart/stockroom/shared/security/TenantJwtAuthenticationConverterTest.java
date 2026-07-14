package com.patrickfrankart.stockroom.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

class TenantJwtAuthenticationConverterTest {

    private static final UUID USER_ID = UUID.fromString("1e2514d8-6c46-4ba4-b7df-8133d5d7de87");
    private static final UUID ORGANIZATION_ID = UUID.fromString("e63700c4-355b-4e02-8104-77f7e465d7a9");

    private final TenantJwtAuthenticationConverter converter = new TenantJwtAuthenticationConverter();

    @Test
    void convertsMembershipRolesToAuthorities() {
        AbstractAuthenticationToken authentication = converter.convert(jwtWithRoles(
                List.of("ORG_ADMIN", "INVENTORY_MANAGER")));

        assertThat(authentication.getName()).isEqualTo(USER_ID.toString());
        assertThat(authentication.getAuthorities())
                .extracting(authority -> authority.getAuthority())
                .containsExactlyInAnyOrder("ROLE_ORG_ADMIN", "ROLE_INVENTORY_MANAGER");
    }

    @Test
    void rejectsUnsupportedMembershipRole() {
        assertThatThrownBy(() -> converter.convert(jwtWithRoles(List.of("SUPERUSER"))))
                .isInstanceOf(JwtException.class)
                .hasMessageContaining("unsupported membership role");
    }

    private Jwt jwtWithRoles(List<String> roles) {
        Instant issuedAt = Instant.parse("2026-07-14T12:00:00Z");
        return Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject(USER_ID.toString())
                .claim("organization_id", ORGANIZATION_ID.toString())
                .claim("roles", roles)
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(3_600))
                .build();
    }
}
