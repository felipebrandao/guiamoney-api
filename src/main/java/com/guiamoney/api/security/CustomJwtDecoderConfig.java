package com.guiamoney.api.security;

import java.net.URL;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

/**
 * Custom JwtDecoder configuration for Supabase.
 * Manually loads JWKS to ensure ES256 keys are properly loaded.
 *
 * Active in production only; tests use a mock/alternative configuration.
 */
@Configuration
@Profile("!test")
public class CustomJwtDecoderConfig {

    private static final Logger log = LoggerFactory.getLogger(CustomJwtDecoderConfig.class);

    @Bean
    public JwtDecoder customJwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
            OAuth2TokenValidator<Jwt> jwtValidatorChain
    ) throws Exception {
        String jwkSetUri = issuerUri.endsWith("/")
                ? issuerUri + ".well-known/jwks.json"
                : issuerUri + "/.well-known/jwks.json";

        log.info("[CustomJwtDecoder] Loading JWKS from: {}", jwkSetUri);

        // Fetch JWKS
        JWKSet jwkSet = JWKSet.load(new URL(jwkSetUri));
        log.info("[CustomJwtDecoder] Loaded {} keys from JWKS", jwkSet.getKeys().size());

        // Log each key
        for (int i = 0; i < jwkSet.getKeys().size(); i++) {
            var key = jwkSet.getKeys().get(i);
            log.info("[CustomJwtDecoder] Key [{}]: kid='{}', alg='{}', kty='{}'",
                    i, key.getKeyID(), key.getAlgorithm(), key.getKeyType());
        }

        // Create JWK Source from loaded keys
        JWKSource<com.nimbusds.jose.proc.SecurityContext> jwkSource =
                new ImmutableJWKSet<>(jwkSet);

        // Create default JWT processor
        DefaultJWTProcessor<com.nimbusds.jose.proc.SecurityContext> jwtProcessor =
                new DefaultJWTProcessor<>();

        // Set the JWS verification key selector to look for keys with matching algorithm
        jwtProcessor.setJWSKeySelector(
                new JWSVerificationKeySelector<>(
                        com.nimbusds.jose.JWSAlgorithm.ES256,
                        jwkSource
                )
        );

        // Create NimbusJwtDecoder with custom processor
        NimbusJwtDecoder decoder = new NimbusJwtDecoder(jwtProcessor);

        // Apply custom validators
        decoder.setJwtValidator(jwtValidatorChain);

        log.info("[CustomJwtDecoder] ✓ JWT Decoder configured with ES256");
        return decoder;
    }
}
