package com.skill.SkillTrade.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.repositories.ReviewRepository;

@Controller
@RequestMapping("/prestataire")
public class ReviewController {
    
    private final ReviewRepository reviewRepository;
    private final UtilisateurRepository utilisateurRepository;
    
    public ReviewController(ReviewRepository reviewRepository, UtilisateurRepository utilisateurRepository) {
        this.reviewRepository = reviewRepository;
        this.utilisateurRepository = utilisateurRepository;
    }
    
    @GetMapping("/reviews")
    public String reviews(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur provider = utilisateurRepository.findByEmail(auth.getName());
        if (provider == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("reviews", reviewRepository.findByService_Provider(provider));
        model.addAttribute("user", provider);
        
        return "prestataire/reviews";
    }
}

