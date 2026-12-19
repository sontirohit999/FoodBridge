package com.sample.foodbridge.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.sample.foodbridge.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Allow CORS preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public APIs
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                // Dashboard APIs
                .requestMatchers("/api/dashboard/donor").hasRole("DONOR")
                .requestMatchers("/api/dashboard/recipient").hasRole("RECIPIENT")
                .requestMatchers("/api/dashboard/volunteer").hasRole("VOLUNTEER")
                .requestMatchers("/api/dashboard/admin").hasRole("ADMIN")

                // Food Listings
                .requestMatchers(HttpMethod.GET, "/api/listings/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "VOLUNTEER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/listings/**")
                    .hasAnyRole("DONOR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/listings/**")
                    .hasAnyRole("DONOR", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/listings/**")
                    .hasAnyRole("DONOR", "ADMIN")

                // Reservations
                .requestMatchers(HttpMethod.POST, "/api/reservations/**")
                    .hasAnyRole("RECIPIENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/reservations/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/reservations/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/reservations/**")
                    .hasAnyRole("RECIPIENT", "ADMIN")

                // Pickups
                .requestMatchers(HttpMethod.GET, "/api/pickups/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "VOLUNTEER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/pickups/*/notify-collected")
                    .hasAnyRole("DONOR", "VOLUNTEER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/pickups/**")
                    .hasAnyRole("DONOR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/pickups/**")
                    .hasAnyRole("DONOR", "VOLUNTEER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/pickups/**")
                    .hasAnyRole("DONOR", "ADMIN")

                // Donation Verification
                .requestMatchers("/api/verifications/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "ADMIN")

                // Notifications
                .requestMatchers("/api/notifications/**").authenticated()

                // Volunteer directory for pickup assignment
                .requestMatchers(HttpMethod.GET, "/api/users/volunteers")
                    .hasAnyRole("DONOR", "ADMIN")

                // Safety cases: bad food, poisoned food, diverted deliveries
                .requestMatchers("/api/moderation/**").hasRole("ADMIN")

                // User Management
                .requestMatchers("/api/users/**").hasRole("ADMIN")

                // Organizations
                .requestMatchers("/api/organizations/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "ADMIN")

                // Organization Members
                .requestMatchers("/api/organization-members/**")
                    .hasAnyRole("DONOR", "RECIPIENT", "ADMIN")

                // Remaining APIs
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}