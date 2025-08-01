package com.example.JobApplication.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.slf4j.*;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
           .authorizeHttpRequests(auth -> auth
           .requestMatchers("/","/images/**","/index","/h2-console/","/login","/login.html").permitAll()
           .requestMatchers("/api/is-admin").authenticated()
           .requestMatchers("/dashboard.html","/api/**","/index.html").authenticated()
           .anyRequest().authenticated()
           )
           .formLogin(form -> form
           .loginPage("/login.html")
           .loginProcessingUrl("/login")
           .successHandler(authenticationSuccessHandler())
           .failureHandler(authenticationFailureHandler())
           .permitAll()
           )
           .logout(logout -> logout
           .logoutUrl("/logout")
           .logoutSuccessUrl("/login.html?logout")
           .invalidateHttpSession(true)
           .deleteCookies("JSESSIONID")
           .permitAll()
           )
           .sessionManagement(session -> session
           .maximumSessions(1)
           .maxSessionsPreventsLogin(true)
           .expiredUrl("/login.html?expired")
           .sessionRegistry(sessionRegistry()))
           .csrf(csrf -> csrf.disable())
           .headers(headers -> headers
           .frameOptions(frame -> frame.disable()));

           return http.build();
    }

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        logger.info("Creating in-memory users: Nikhil and admin");
        
        UserDetails user = User.builder()
            .username("Nikhil")
            .password(passwordEncoder().encode("qwerty"))
            .roles("USER")
            .build();
            
        UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder().encode("admin123"))
            .roles("ADMIN", "USER")
            .build();
            
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
    


    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return new CustomAuthenticationFailureHandler("/login.html?error=1");
    }
    
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler("/dashboard.html");
    }
    


}