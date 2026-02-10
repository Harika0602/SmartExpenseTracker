package com.example.smartexpensetracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/*
 * Configuration class for JPA Auditing.
 * JPA Auditing automatically populates auditing fields like:
 * - createdBy
 * - createdDate
 * - lastModifiedBy
 * - lastModifiedDate
 * This class provides the currently authenticated user for auditing purposes.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider") // Enable JPA auditing and reference the AuditorAware bean
public class AuditConfig {

    /*
     * Provides the current auditor (username) to JPA auditing fields.
     * Best practices followed:
     * 1. Uses SecurityContextHolder to get the current authenticated user.
     * 2. Returns a default "system" user if no authentication is available (e.g., during batch jobs or system tasks).
     * 3. Returns an Optional<String> as required by AuditorAware interface.
     * @return AuditorAware<String> instance that supplies the username for auditing
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // Retrieve current authentication object from SecurityContext
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // If no user is authenticated or authentication is invalid, return a default system user
            if (auth == null || !auth.isAuthenticated()) {
                return Optional.of("system"); // fallback username for auditing
            }

            // Return the username of the currently authenticated user
            return Optional.of(auth.getName());
        };
    }
}
