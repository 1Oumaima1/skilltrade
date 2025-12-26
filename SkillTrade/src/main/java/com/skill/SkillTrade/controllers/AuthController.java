package com.skill.SkillTrade.controllers;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.skill.SkillTrade.dto.RegisterRequest;
import com.skill.SkillTrade.services.UtilisateurService;

@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UtilisateurService utilisateurService, AuthenticationManager authenticationManager) {
        this.utilisateurService = utilisateurService;
        this.authenticationManager = authenticationManager;
    }

    // Afficher la page de login
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login"; // login.html
    }



    // Afficher la page d'inscription
    @GetMapping("/register")
    public String registerPage() {
        return "auth/register"; // register.html
    }

    @PostMapping("/register")
    public String register(RegisterRequest req, Model model) {

        String message = utilisateurService.register(req);

        if ("Compte créé avec succès".equals(message)) {
            // Auto-login after successful registration
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                // Rediriger selon le rôle
                String role = authentication.getAuthorities().iterator().next().getAuthority();
                if (role.equals("ADMIN") || role.equals("ROLE_ADMIN")) {
                    return "redirect:/admin/dashboard";
                } else if (role.equals("PRESTATAIRE") || role.equals("ROLE_PRESTATAIRE")) {
                    return "redirect:/prestataire/dashboard";
                } else if (role.equals("CLIENT") || role.equals("ROLE_CLIENT")) {
                    return "redirect:/client/dashboard";
                }
                return "redirect:/";
            } catch (Exception e) {
                // If auto-login fails, redirect to login
                return "redirect:/login";
            }
        }

        model.addAttribute("error", message);
        return "auth/register";
    }
    
    
   

}

    