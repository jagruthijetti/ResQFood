package com.aoop.project.config;

import com.aoop.project.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import static com.aoop.project.model.User.*;

@Configuration
public class SecurityConfig {
    private final ObjectMapper mapper;

    public SecurityConfig(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${app.cors.origins}") List<String> origins) throws Exception {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);

        var authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("authorities");
        authorities.setAuthorityPrefix("");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);

        return http.cors(c -> c.configurationSource(source))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, FrontendConfig.ROUTES).permitAll()
                        .requestMatchers(HttpMethod.GET, "/index.html", "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, FrontendConfig.ROUTES).permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/index.html", "/assets/**").permitAll()
                        .requestMatchers("/api/users/register", "/api/auth/login", "/api/auth/admin/login").permitAll()
                        .requestMatchers("/api/admin/**").hasRole(ROLE_ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/ngos").hasRole(ROLE_NGO)
                        .requestMatchers(HttpMethod.POST, "/api/volunteers").hasRole(ROLE_VOLUNTEER)
                        .requestMatchers("/api/ngos", "/api/volunteers",
                                "/api/ngos/city/**", "/api/volunteers/city/**",
                                "/api/ngos/status/**", "/api/volunteers/status/**").hasRole(ROLE_ADMIN)
                        .requestMatchers("/api/ngos/**").hasRole(ROLE_NGO)
                        .requestMatchers("/api/volunteers/**").hasRole(ROLE_VOLUNTEER)
                        .requestMatchers(HttpMethod.GET, "/api/donations/available", "/api/donations/received").hasRole(ROLE_NGO)
                        .requestMatchers(HttpMethod.GET, "/api/donations/*").hasAnyRole(ROLE_DONOR, ROLE_NGO)
                        .requestMatchers("/api/donations/**").hasRole(ROLE_DONOR)
                        .requestMatchers(HttpMethod.POST, "/api/requests").hasRole(ROLE_NGO)
                        .requestMatchers("/api/requests/ngo/**").hasRole(ROLE_NGO)
                        .requestMatchers("/api/requests/donor/**", "/api/requests/donation/**").hasRole(ROLE_DONOR)
                        .requestMatchers(HttpMethod.PUT, "/api/requests/**").hasRole(ROLE_DONOR)
                        .requestMatchers("/api/requests/**").hasAnyRole(ROLE_DONOR, ROLE_NGO)
                        .requestMatchers("/api/deliveries/available", "/api/deliveries/volunteer/**").hasRole(ROLE_VOLUNTEER)
                        .requestMatchers("/api/deliveries/donor/**").hasRole(ROLE_DONOR)
                        .requestMatchers("/api/deliveries/ngo/**").hasRole(ROLE_NGO)
                        .requestMatchers(HttpMethod.PUT, "/api/deliveries/**").hasRole(ROLE_VOLUNTEER)
                        .requestMatchers("/api/deliveries/**").hasAnyRole(ROLE_DONOR, ROLE_NGO, ROLE_VOLUNTEER)
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> error(req, res, HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((req, res, ex) -> error(req, res, HttpStatus.FORBIDDEN)))
                .oauth2ResourceServer(o -> o
                        .authenticationEntryPoint((req, res, ex) -> error(req, res, HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((req, res, ex) -> error(req, res, HttpStatus.FORBIDDEN))
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }

    private void error(HttpServletRequest request, HttpServletResponse response, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }
        response.setContentType("application/json");
        mapper.writeValue(response.getOutputStream(), new ErrorResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), status == HttpStatus.UNAUTHORIZED
                ? "A valid bearer token is required" : "Access denied", request.getRequestURI()));
    }
}
