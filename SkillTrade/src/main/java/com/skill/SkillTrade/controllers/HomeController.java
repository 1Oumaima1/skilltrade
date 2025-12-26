package com.skill.SkillTrade.controllers;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.CategoryService;
import com.skill.SkillTrade.services.RecommendationService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.StatisticsService;
import com.skill.SkillTrade.services.UserPreferenceService;

@Controller
public class HomeController {
    
    private final ServiceService serviceService;
    private final CategoryService categoryService;
    private final RecommendationService recommendationService;
    private final UtilisateurRepository utilisateurRepository;
    private final UserPreferenceService userPreferenceService;
    private final StatisticsService statisticsService;
    
    public HomeController(ServiceService serviceService, CategoryService categoryService,
                         RecommendationService recommendationService,
                         UtilisateurRepository utilisateurRepository,
                         UserPreferenceService userPreferenceService,
                         StatisticsService statisticsService) {
        this.serviceService = serviceService;
        this.categoryService = categoryService;
        this.recommendationService = recommendationService;
        this.utilisateurRepository = utilisateurRepository;
        this.userPreferenceService = userPreferenceService;
        this.statisticsService = statisticsService;
    }
    
    @GetMapping("/")
    public String home(@RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String location,
                       @RequestParam(required = false) Double minPrice,
                       @RequestParam(required = false) Double maxPrice,
                       @RequestParam(required = false) Double minRating,
                       @RequestParam(required = false) String searchQuery,
                       Model model) {
        
        List<SkillService> services;
        
        // Enregistrer la recherche si l'utilisateur est connecté
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Utilisateur user = null;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            user = utilisateurRepository.findByEmail(auth.getName());
            if (user != null && (categoryId != null || location != null || minPrice != null || maxPrice != null || minRating != null || (searchQuery != null && !searchQuery.trim().isEmpty()))) {
                // Enregistrer les préférences de recherche
                Category category = categoryId != null ? categoryService.getCategoryById(categoryId) : null;
                userPreferenceService.recordSearch(user, category, location, minPrice, maxPrice);
            }
        }
        
        // Recherche avec filtres
        if (categoryId != null || location != null || minPrice != null || maxPrice != null || minRating != null || (searchQuery != null && !searchQuery.trim().isEmpty())) {
            services = serviceService.searchServices(categoryId, location, minPrice, maxPrice, minRating);
            
            // Filtrer par recherche textuelle si fournie
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                final String query = searchQuery.toLowerCase().trim();
                services = services.stream()
                    .filter(s -> 
                        (s.getTitle() != null && s.getTitle().toLowerCase().contains(query)) ||
                        (s.getDescription() != null && s.getDescription().toLowerCase().contains(query)) ||
                        (s.getLocation() != null && s.getLocation().toLowerCase().contains(query))
                    )
                    .collect(java.util.stream.Collectors.toList());
            }
        } else {
            services = serviceService.getAllActiveServices();
        }
        
        // Limiter les services affichés sur la page d'accueil
        List<SkillService> displayedServices = services;
        if (services.size() > 12) {
            displayedServices = services.subList(0, 12);
        }
        
        model.addAttribute("services", displayedServices);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedLocation", location);
        model.addAttribute("selectedMinPrice", minPrice);
        model.addAttribute("selectedMaxPrice", maxPrice);
        model.addAttribute("selectedMinRating", minRating);
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("totalResults", services.size());
        
        // Statistiques dynamiques
        model.addAttribute("totalServices", statisticsService.getTotalActiveServices());
        model.addAttribute("totalUsers", statisticsService.getTotalUsers());
        model.addAttribute("totalCategories", categoryService.count());
        model.addAttribute("popularCategories", categoryService.getAllCategories().stream()
            .limit(4)
            .toList());
        
        // Ajouter les services recommandés si l'utilisateur est connecté
        if (user != null) {
            model.addAttribute("recommendedServices", recommendationService.getRecommendedServices(user));
        }
        
        return "index";
    }
}
