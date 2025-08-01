package com.example.JobApplication.config;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SessionListener implements HttpSessionListener {
    
    private static final Logger logger = LoggerFactory.getLogger(SessionListener.class);
    
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        se.getSession().setMaxInactiveInterval(60); // 1 minute
        logger.info("Session created: {} at {}", se.getSession().getId(), LocalDateTime.now());
        logger.info("Session timeout set to: {} seconds", se.getSession().getMaxInactiveInterval());
    }
    
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        logger.info("Session destroyed: {} at {}", se.getSession().getId(), LocalDateTime.now());
    }
} 