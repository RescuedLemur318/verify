package com.example.JobApplication.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private SessionRegistry sessionRegistry;
    
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();
        
        // Check if user is already logged in
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal.toString().equals(username)) {
                int activeSessions = sessionRegistry.getAllSessions(principal, false).size();
                if (activeSessions > 0) {
                    throw new BadCredentialsException("User is already logged in from another session");
                }
            }
        }
        
        // Proceed with normal authentication
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        if (userDetails != null && passwordEncoder().matches(password, userDetails.getPassword())) {
            return new UsernamePasswordAuthenticationToken(userDetails, password, userDetails.getAuthorities());
        } else {
            throw new BadCredentialsException("Invalid username or password");
        }
    }
    
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
    
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return passwordEncoder;
    }
} 