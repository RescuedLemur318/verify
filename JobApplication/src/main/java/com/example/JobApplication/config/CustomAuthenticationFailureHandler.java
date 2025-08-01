package com.example.JobApplication.config;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {
    
    @Autowired
    private SessionRegistry sessionRegistry;
    
    public CustomAuthenticationFailureHandler(String defaultFailureUrl) {
        super(defaultFailureUrl);
    }
    
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, 
                                      HttpServletResponse response, 
                                      AuthenticationException exception) throws IOException, ServletException {
        
        String username = request.getParameter("username");
        String exceptionMessage = exception.getMessage();
        
        // Log the exception for debugging
        System.out.println("Authentication failure - Exception: " + exception.getClass().getSimpleName());
        System.out.println("Authentication failure - Message: " + exceptionMessage);

        
        
        // Check if user is already logged in by counting active sessions
        if (username != null) {
            int activeSessions = 0;
            for (Object principal : sessionRegistry.getAllPrincipals()) {
                if (principal.toString().equals(username)) {
                    activeSessions = sessionRegistry.getAllSessions(principal, false).size();
                    break;
                }
            }
            
            // Check if this is a concurrent session exception
            if (activeSessions > 0 || 
                exceptionMessage.contains("Maximum sessions") ||
                exceptionMessage.contains("concurrent") ||
                exceptionMessage.contains("already logged in")) {
                // User is already logged in, redirect with specific error
                setDefaultFailureUrl("/login.html?error=2");
            } else {
                // Regular authentication failure
                setDefaultFailureUrl("/login.html?error=1");
            }
        } else {
            // No username provided
            setDefaultFailureUrl("/login.html?error=1");
        }
        
        super.onAuthenticationFailure(request, response, exception);
    }
} 