package com.example.smartexpensetracker.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
 * Filter that intercepts each HTTP request once to handle JWT-based authentication.
 * Responsibilities:
 * 1. Extract JWT token from the Authorization header.
 * 2. Validate the JWT token.
 * 3. Authenticate the user by setting the SecurityContext if token is valid.
 * 4. Skip filtering for Swagger-related endpoints.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, CustomUserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /*
     * Determines whether the current request should skip this filter.
     * Typically used to ignore Swagger or other public endpoints.
     * @param request current HTTP request
     * @return true if the filter should not apply, false otherwise
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars");
    }

    /*
     * Main filtering logic executed for every request (except ignored paths).
     * Steps:
     * 1. Extract JWT from Authorization header (Bearer token).
     * 2. Retrieve username from the token.
     * 3. Validate token and load user details from DB.
     * 4. Set authenticated user in SecurityContext for Spring Security.
     * 5. Continue the filter chain.
     * @param request  HTTP request
     * @param response HTTP response
     * @param filterChain filter chain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        String token = null;
        String username = null;

        // Extract JWT token from Authorization header
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7); // Remove "Bearer " prefix
            try {
                username = tokenProvider.getUsernameFromJWT(token);
            } catch (Exception ex) {
                logger.warn("Invalid JWT token: {}", ex.getMessage());
            }
        }

        // Authenticate user if token is valid and no existing authentication exists
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (tokenProvider.validateToken(token)) {
                // Build authentication token and set it in the security context
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.info("JWT authentication successful for user: {}", username);
            }
        }

        // Continue the request processing
        filterChain.doFilter(request, response);
    }
}
