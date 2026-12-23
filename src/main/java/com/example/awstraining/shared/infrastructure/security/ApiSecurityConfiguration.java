package com.example.awstraining.shared.infrastructure.security;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Keeps local training friction low while making the production profile a stateless
 * OAuth2 resource server. The identity provider signs tokens; this service validates
 * them and applies platform roles to HTTP operations.
 *
 * @author Mehmet Aksit
 * @since 2026-12-22
 */
@Configuration(proxyBeanMethods = false)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class ApiSecurityConfiguration {

    private static final String CUSTOMER = "CUSTOMER";
    private static final String PROFESSIONAL = "SERVICE_PROFESSIONAL";
    private static final String ADMIN = "OPERATIONS_ADMIN";

    /**
     * Preserves the self-contained Swagger and test workflow when security is not enabled.
     * Production overrides this through {@code app.security.enabled=true}.
     */
    @Bean
    @ConditionalOnProperty(name = "app.security.enabled", havingValue = "false", matchIfMissing = true)
    SecurityFilterChain localSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .build();
    }

    /**
     * Applies coarse endpoint authorization. Resource ownership is checked separately
     * because URL patterns alone cannot determine who owns a persisted request.
     */
    @Bean
    @ConditionalOnProperty(name = "app.security.enabled", havingValue = "true")
    SecurityFilterChain productionSecurityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/service-requests")
                                .hasAnyRole(PROFESSIONAL, ADMIN)
                        .requestMatchers(HttpMethod.POST, "/v1/service-requests/*/claim")
                                .hasAnyRole(PROFESSIONAL, ADMIN)
                        .requestMatchers("/v1/service-requests/**")
                                .hasAnyRole(CUSTOMER, ADMIN)
                        .requestMatchers("/actuator/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                                .hasRole(ADMIN)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .build();
    }

    /** Maps the token's roles claim to Spring Security's ROLE_* authority convention. */
    @Bean
    @ConditionalOnProperty(name = "app.security.enabled", havingValue = "true")
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter rolesConverter = new JwtGrantedAuthoritiesConverter();
        rolesConverter.setAuthoritiesClaimName("roles");
        rolesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);
        return converter;
    }
}
