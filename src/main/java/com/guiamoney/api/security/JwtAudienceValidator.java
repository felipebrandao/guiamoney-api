package com.guiamoney.api.security;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;

public class JwtAudienceValidator implements OAuth2TokenValidator<Jwt> {

    private static final Logger log = LoggerFactory.getLogger(JwtAudienceValidator.class);

    private static final OAuth2Error INVALID_TOKEN = new OAuth2Error(
            "invalid_token",
            "The required audience is missing",
            null
    );

    private final String requiredAudience;

    public JwtAudienceValidator(String requiredAudience) {
        this.requiredAudience = requiredAudience;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        if (!StringUtils.hasText(requiredAudience)) {
            log.debug("[AUDIENCE VALIDATOR] Audience validation disabled (empty)");
            return OAuth2TokenValidatorResult.success();
        }

        List<String> audience = jwt.getAudience();
        log.info("[AUDIENCE VALIDATOR] Required: '{}' | Token aud: {}", requiredAudience, audience);

        if (audience != null && audience.contains(requiredAudience)) {
            log.info("[AUDIENCE VALIDATOR] ✓ Audience validation SUCCESS");
            return OAuth2TokenValidatorResult.success();
        }

        log.error("[AUDIENCE VALIDATOR] ✗ Audience validation FAILED");
        return OAuth2TokenValidatorResult.failure(INVALID_TOKEN);
    }
}

