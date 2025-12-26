package com.skill.SkillTrade.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.BookingRepository;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.CategoryService;
import com.skill.SkillTrade.services.RecommendationService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.StatisticsService;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    private final ServiceService serviceService;
    private final CategoryService categoryService;
    private final RecommendationService recommendationService;
    private final UtilisateurRepository utilisateurRepository;
    private final StatisticsService statisticsService;
    private final BookingRepository bookingRepository;

    public ApiController(ServiceService serviceService, CategoryService categoryService,
                        RecommendationService recommendationService,
                        UtilisateurRepository utilisateurRepository,
                        StatisticsService statisticsService,
                        BookingRepository bookingRepository) {
        this.serviceService = serviceService;
        this.categoryService = categoryService;
        this.recommendationService = recommendationService;
        this.utilisateurRepository = utilisateurRepository;
        this.statisticsService = statisticsService;
        this.bookingRepository = bookingRepository;
    }
    
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> getServices(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        
        List<SkillService> services;
        
        if (categoryId != null || location != null || minPrice != null || maxPrice != null || minRating != null) {
            services = serviceService.searchServices(categoryId, location, minPrice, maxPrice, minRating);
        } else {
            services = serviceService.getAllActiveServices();
        }
        
        // Pagination
        int start = page * size;
        int end = Math.min(start + size, services.size());
        List<SkillService> pagedServices = start < services.size() 
            ? services.subList(start, end) 
            : List.of();
        
        // Convertir en DTOs simplifiés
        List<Map<String, Object>> serviceDTOs = pagedServices.stream().map(service -> {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", service.getId());
            dto.put("title", service.getTitle());
            dto.put("description", service.getDescription());
            dto.put("price", service.getPrice());
            dto.put("priceType", service.getPriceType());
            dto.put("location", service.getLocation());
            dto.put("image", service.getImage());
            dto.put("averageRating", service.getAverageRating());
            dto.put("views", service.getViews());
            dto.put("createdAt", service.getCreatedAt() != null ? service.getCreatedAt().toString() : null);
            if (service.getCategory() != null) {
                Map<String, Object> category = new HashMap<>();
                category.put("id", service.getCategory().getId());
                category.put("name", service.getCategory().getName());
                dto.put("category", category);
            }
            if (service.getProvider() != null) {
                Map<String, Object> provider = new HashMap<>();
                provider.put("id", service.getProvider().getId());
                provider.put("nomComplet", service.getProvider().getNomComplet());
                dto.put("provider", provider);
            }
            return dto;
        }).collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("services", serviceDTOs);
        response.put("total", services.size());
        response.put("page", page);
        response.put("size", size);
        response.put("hasMore", end < services.size());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> getCategories() {
        List<Map<String, Object>> categories = categoryService.getAllCategories().stream().map(category -> {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", category.getId());
            dto.put("name", category.getName());
            // Description peut ne pas exister dans l'entité Category
            return dto;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalServices", statisticsService.getTotalActiveServices());
        stats.put("totalUsers", statisticsService.getTotalUsers());
        stats.put("totalCategories", categoryService.count());
        stats.put("popularCategories", categoryService.getAllCategories().stream()
            .limit(4)
            .map(cat -> {
                Map<String, Object> catDto = new HashMap<>();
                catDto.put("id", cat.getId());
                catDto.put("name", cat.getName());
                return catDto;
            })
            .collect(Collectors.toList()));
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/recommended")
    public ResponseEntity<List<Map<String, Object>>> getRecommendedServices() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return ResponseEntity.ok(List.of());
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return ResponseEntity.ok(List.of());
        }
        
        List<SkillService> recommended = recommendationService.getRecommendedServices(user);
        
        List<Map<String, Object>> serviceDTOs = recommended.stream().map(service -> {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", service.getId());
            dto.put("title", service.getTitle());
            dto.put("description", service.getDescription());
            dto.put("price", service.getPrice());
            dto.put("priceType", service.getPriceType());
            dto.put("location", service.getLocation());
            dto.put("image", service.getImage());
            dto.put("averageRating", service.getAverageRating());
            dto.put("views", service.getViews());
            if (service.getCategory() != null) {
                Map<String, Object> category = new HashMap<>();
                category.put("id", service.getCategory().getId());
                category.put("name", service.getCategory().getName());
                dto.put("category", category);
            }
            if (service.getProvider() != null) {
                Map<String, Object> provider = new HashMap<>();
                provider.put("id", service.getProvider().getId());
                provider.put("nomComplet", service.getProvider().getNomComplet());
                dto.put("provider", provider);
            }
            return dto;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(serviceDTOs);
    }

    @PostMapping("/prestataire/demandes/{id}/accepter")
    public ResponseEntity<Map<String, Object>> accepterDemande(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autorisé"));
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Utilisateur non trouvé"));
        }

        try {
            Booking booking = bookingRepository.findById(id).orElse(null);
            if (booking == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Demande non trouvée"));
            }

            if (!booking.getService().getProvider().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of("error", "Non autorisé à modifier cette demande"));
            }

            if (booking.getStatus() != BookingStatus.PENDING) {
                return ResponseEntity.status(400).body(Map.of("error", "Cette demande n'est pas en attente"));
            }

            booking.setStatus(BookingStatus.ACCEPTED);
            bookingRepository.save(booking);

            return ResponseEntity.ok(Map.of("success", true, "message", "Demande acceptée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors de l'acceptation de la demande"));
        }
    }

    @PostMapping("/prestataire/demandes/{id}/refuser")
    public ResponseEntity<Map<String, Object>> refuserDemande(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autorisé"));
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Utilisateur non trouvé"));
        }

        try {
            Booking booking = bookingRepository.findById(id).orElse(null);
            if (booking == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Demande non trouvée"));
            }

            if (!booking.getService().getProvider().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of("error", "Non autorisé à modifier cette demande"));
            }

            if (booking.getStatus() != BookingStatus.PENDING) {
                return ResponseEntity.status(400).body(Map.of("error", "Cette demande n'est pas en attente"));
            }

            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);

            return ResponseEntity.ok(Map.of("success", true, "message", "Demande refusée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lors du refus de la demande"));
        }
    }
}
