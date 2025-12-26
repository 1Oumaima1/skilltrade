package com.skill.SkillTrade.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    private final AuthenticationSuccessHandler authenticationSuccessHandler;

    public SecurityConfig(AuthenticationSuccessHandler authenticationSuccessHandler) {
        this.authenticationSuccessHandler = authenticationSuccessHandler;
    }

    /**
     * Configuration de l'AuthenticationManager
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/register", "/error", "/css/**", "/js/**", "/images/**", "/", "/service/**",
                                "/categories/**", "/how-it-works", "/contact").permitAll()
                .requestMatchers("/services/services", "/services/search").permitAll()
                .requestMatchers("/admin/**").hasAnyAuthority("ROLE_ADMIN", "ADMIN")
                .requestMatchers("/services/ajout", "/services/save", "/services/edit/**").hasAnyAuthority("ROLE_PRESTATAIRE", "PRESTATAIRE", "ROLE_ADMIN", "ADMIN")
                .requestMatchers("/prestataire/**").hasAnyAuthority("ROLE_PRESTATAIRE", "PRESTATAIRE", "ROLE_ADMIN", "ADMIN")
                .requestMatchers("/client/**").hasAnyAuthority("ROLE_CLIENT", "CLIENT", "ROLE_ADMIN", "ADMIN")
                .requestMatchers("/payment/**").hasAnyAuthority("ROLE_CLIENT", "CLIENT", "ROLE_ADMIN", "ADMIN")
                .requestMatchers("/bookings/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .successHandler(authenticationSuccessHandler)
                .failureUrl("/login?error")
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
            );

        return http.build();
    }
}
