package com.skill.SkillTrade.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.RecommendationService;
import com.skill.SkillTrade.services.ReviewService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.UserPreferenceService;

@Controller
@RequestMapping("/service")
public class ServiceController {
    
    private final ServiceService serviceService;
    private final UtilisateurRepository utilisateurRepository;
    private final UserPreferenceService userPreferenceService;
    private final RecommendationService recommendationService;
    private final ReviewService reviewService;
    
    public ServiceController(ServiceService serviceService, 
                            UtilisateurRepository utilisateurRepository,
                            UserPreferenceService userPreferenceService,
                            RecommendationService recommendationService,
                            ReviewService reviewService) {
        this.serviceService = serviceService;
        this.utilisateurRepository = utilisateurRepository;
        this.userPreferenceService = userPreferenceService;
        this.recommendationService = recommendationService;
        this.reviewService = reviewService;
    }
    
    @GetMapping("/{id}")
    public String viewService(@PathVariable Long id, Model model) {
        com.skill.SkillTrade.entities.SkillService service = serviceService.getServiceById(id);
        if (service == null) {
            return "redirect:/";
        }
        
        serviceService.incrementViews(id);
        
        // Enregistrer l'interaction si l'utilisateur est connecté
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Utilisateur user = null;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            user = utilisateurRepository.findByEmail(auth.getName());
            if (user != null && service.getProvider() != null && !user.getId().equals(service.getProvider().getId())) {
                // Enregistrer la vue du service
                userPreferenceService.recordInteraction(user, service, "VIEW");
            }
        }
        
        model.addAttribute("service", service);
        model.addAttribute("currentUser", user);
        
        // Ajouter les avis
        model.addAttribute("reviews", reviewService.getReviewsByServiceId(service.getId()));
        
        // Ajouter des services similaires
        model.addAttribute("similarServices", recommendationService.getSimilarServices(service));
        
        return "service/detail";
    }
}

