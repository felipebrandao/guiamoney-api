package com.guiamoney.api.security;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;

public class JwtRequiredClaimsValidator implements OAuth2TokenValidator<Jwt> {

    private static final Logger log = LoggerFactory.getLogger(JwtRequiredClaimsValidator.class);

    private static final OAuth2Error INVALID_TOKEN = new OAuth2Error(
            "invalid_token",
            "Missing required JWT claim",
            null
    );

    private final List<String> requiredClaims;

    public JwtRequiredClaimsValidator(String... requiredClaims) {
        this.requiredClaims = Arrays.asList(requiredClaims);
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        for (String claim : requiredClaims) {
            String value = jwt.getClaimAsString(claim);
            log.debug("[REQUIRED CLAIMS VALIDATOR] Checking '{}': '{}'", claim, value);

            if (!StringUtils.hasText(value)) {
                log.error("[REQUIRED CLAIMS VALIDATOR] ✗ Missing required claim: {}", claim);
                return OAuth2TokenValidatorResult.failure(INVALID_TOKEN);
            }
        }
        log.info("[REQUIRED CLAIMS VALIDATOR] ✓ All required claims present: {}", requiredClaims);
        return OAuth2TokenValidatorResult.success();
    }
}

