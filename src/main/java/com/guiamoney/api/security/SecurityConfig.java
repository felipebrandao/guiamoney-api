package com.guiamoney.api.security;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:}") String allowedOrigins,
            @Value("${app.cors.allowed-methods:GET,POST,PUT,PATCH,DELETE,OPTIONS}") String allowedMethods,
            @Value("${app.cors.allowed-headers:Authorization,Content-Type,Accept,Origin}") String allowedHeaders,
            @Value("${app.cors.exposed-headers:}") String exposedHeaders,
            @Value("${app.cors.allow-credentials:false}") boolean allowCredentials,
            @Value("${app.cors.max-age:3600}") long maxAge
    ) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(csvToList(allowedOrigins));
        config.setAllowedMethods(csvToList(allowedMethods));
        config.setAllowedHeaders(csvToList(allowedHeaders));
        config.setExposedHeaders(csvToList(exposedHeaders));
        config.setAllowCredentials(allowCredentials);
        config.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean("jwtValidatorChain")
    org.springframework.security.oauth2.core.OAuth2TokenValidator<org.springframework.security.oauth2.jwt.Jwt>
    jwtValidatorChain(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
            @Value("${app.security.supabase.audience:}") String audience
    ) {
        log.info("[SecurityConfig] Configuring JWT Validators with issuer: {}", issuerUri);
        log.info("[SecurityConfig] Audience validation: {} (empty = disabled)",
                StringUtils.hasText(audience) ? audience : "disabled");

        // Use normal issuer validator
        OAuth2TokenValidator<Jwt> withIssuer = new org.springframework.security.oauth2.jwt.JwtIssuerValidator(issuerUri);
        OAuth2TokenValidator<Jwt> withAudience = new JwtAudienceValidator(audience);
        OAuth2TokenValidator<Jwt> withRequiredClaims = new JwtRequiredClaimsValidator("sub", "role");

        if (StringUtils.hasText(audience)) {
            log.info("[SecurityConfig] Setting up validators: issuer + audience + required claims");
            return new DelegatingOAuth2TokenValidator<>(withIssuer, withAudience, withRequiredClaims);
        } else {
            log.info("[SecurityConfig] Setting up validators: issuer + required claims (audience validation disabled)");
            return new DelegatingOAuth2TokenValidator<>(withIssuer, withRequiredClaims);
        }
    }

    private List<String> csvToList(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }
}
