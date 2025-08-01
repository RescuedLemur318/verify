package com.example.JobApplication.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;

public class CustomSessionAuthenticationStrategy implements SessionAuthenticationStrategy {
    
    private final SessionRegistry sessionRegistry;
    
    public CustomSessionAuthenticationStrategy(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }
    
    @Override
    public void onAuthentication(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        String username = authentication.getName();
        HttpSession session = request.getSession();
        
        // Get all sessions for this specific user
        List<String> userSessions = sessionRegistry.getAllPrincipals().stream()
            .filter(principal -> principal.toString().equals(username))
            .flatMap(principal -> sessionRegistry.getAllSessions(principal, false).stream())
            .map(sessionInformation -> sessionInformation.getSessionId())
            .toList();
        
        // If user already has an active session, invalidate it
        if (!userSessions.isEmpty()) {
            for (String sessionId : userSessions) {
                sessionRegistry.removeSessionInformation(sessionId);
            }
        }
        
        // Register the new session
        sessionRegistry.registerNewSession(session.getId(), authentication.getPrincipal());
    }
} 