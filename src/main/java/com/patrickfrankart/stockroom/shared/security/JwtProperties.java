package com.patrickfrankart.stockroom.shared.security;

import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "stockroom.security.jwt")
public record JwtProperties(@NotBlank String hmacSecret) {
}
