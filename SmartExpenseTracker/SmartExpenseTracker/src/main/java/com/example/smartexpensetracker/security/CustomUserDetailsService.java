package com.example.smartexpensetracker.security;

import com.example.smartexpensetracker.entity.User;
import com.example.smartexpensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/*
 * Custom implementation of Spring Security's UserDetailsService.
 * Responsible for loading user-specific data during authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /*
     * Loads a user by username and converts it to a Spring Security UserDetails object.
     * @param username The username of the user to load
     * @return UserDetails object containing username, password, and granted authorities
     * @throws UsernameNotFoundException if the user is not found in the database
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch user from the database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Convert roles (String) into SimpleGrantedAuthority objects for Spring Security
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), // username
                user.getPassword(), // hashed password
                user.getRoles().stream()  // convert roles to authorities
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList())
        );
    }
}
