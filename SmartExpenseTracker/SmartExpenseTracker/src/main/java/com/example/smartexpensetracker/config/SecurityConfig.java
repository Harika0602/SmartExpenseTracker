package com.example.smartexpensetracker.config;

import com.example.smartexpensetracker.security.CustomUserDetailsService;
import com.example.smartexpensetracker.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.Customizer;

import java.util.List;

/*
 * Spring Security configuration class.
 * Responsibilities:
 * - Define authentication and authorization rules
 * - Configure JWT filter for stateless authentication
 * - Enable CORS for frontend integration
 * - Provide beans for password encoding and authentication provider
 * Best practices:
 * - Use BCryptPasswordEncoder for strong password hashing
 * - Separate JwtAuthenticationFilter to handle JWT token validation
 * - Permit only specific endpoints (like /api/auth) to bypass authentication
 * - Enable method-level security with @EnableMethodSecurity
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService; // Custom service to load user details from DB
    private final JwtAuthenticationFilter jwtFilter; // JWT filter to validate tokens for requests

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          JwtAuthenticationFilter jwtFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
    }

    /*
     * Bean for password encoding.
     * BCrypt is recommended for strong one-way password hashing.
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*
     * Configures the DaoAuthenticationProvider to use our custom user details service
     * and password encoder.
     * This allows Spring Security to authenticate users from database credentials.
     * @return DaoAuthenticationProvider instance
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService); // use custom user service
        authProvider.setPasswordEncoder(passwordEncoder());     // use BCrypt for password check
        return authProvider;
    }

    /*
     * Exposes the AuthenticationManager bean.
     * Used by the authentication endpoint to perform login authentication.
     * @param config AuthenticationConfiguration injected by Spring
     * @return AuthenticationManager instance
     * @throws Exception if authentication configuration fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /*
     * Configures the HTTP security rules.
     * - CSRF is disabled because we are using JWT for stateless auth.
     * - HTTP Basic is enabled for simplicity (can be removed in production).
     * - Specific endpoints (like /api/auth) are permitted without authentication.
     * - All other requests require authentication.
     * - JWT filter is added before the UsernamePasswordAuthenticationFilter.
     * - CORS is configured separately.
     * @param http HttpSecurity object
     * @return SecurityFilterChain instance
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable()) // disable CSRF for REST APIs
                .httpBasic(Customizer.withDefaults()) // enable HTTP Basic auth (optional)
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers("/api/auth/**").permitAll()
                                .requestMatchers("/actuator/**").hasRole("ADMIN")
                                .anyRequest().authenticated() // all other endpoints require authentication
                )
                .authenticationProvider(authenticationProvider()) // set custom authentication provider
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class) // add JWT filter
                .sessionManagement(session -> session
                        .maximumSessions(100)
                        .sessionRegistry(sessionRegistry())
                )

                .cors(cors -> {}); // enable CORS (configured in separate bean)

        return http.build();
    }

    /*
     * Configures CORS (Cross-Origin Resource Sharing).
     * - Allows frontend at http://localhost:5173 to access backend
     * - Permits standard HTTP methods and all headers
     * - Credentials (cookies, auth headers) are allowed
     * @return CorsConfigurationSource instance
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173")); // frontend URL
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new org.springframework.security.core.session.SessionRegistryImpl();
    }

}
