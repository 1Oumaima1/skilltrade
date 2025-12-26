package com.skill.SkillTrade.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gestionnaire personnalisé pour la redirection après authentification réussie
 * Redirige l'utilisateur vers le dashboard approprié selon son rôle
 */
@Component
public class CustomAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_PRESTATAIRE = "ROLE_PRESTATAIRE";
    private static final String ROLE_CLIENT = "ROLE_CLIENT";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        String redirectUrl = determineRedirectUrl(authentication);
        setDefaultTargetUrl(redirectUrl);
        super.onAuthenticationSuccess(request, response, authentication);
    }

    /**
     * Détermine l'URL de redirection selon le rôle de l'utilisateur
     *
     * @param authentication L'objet d'authentification contenant les autorités
     * @return L'URL de redirection appropriée
     */
    private String determineRedirectUrl(Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if (ROLE_ADMIN.equals(role) || "ADMIN".equals(role)) {
                return "/admin/dashboard";
            } else if (ROLE_PRESTATAIRE.equals(role) || "PRESTATAIRE".equals(role)) {
                return "/prestataire/dashboard";
            } else if (ROLE_CLIENT.equals(role) || "CLIENT".equals(role)) {
                return "/client/dashboard";
            }
        }
        return "/";
    }
}
