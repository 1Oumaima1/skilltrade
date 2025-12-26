package com.skill.SkillTrade.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.ServiceStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.UserPreference;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.ServiceRepository;

@Service
public class RecommendationService {
    
    private final ServiceRepository serviceRepository;
    private final UserPreferenceService userPreferenceService;
    
    public RecommendationService(ServiceRepository serviceRepository, 
                                 UserPreferenceService userPreferenceService) {
        this.serviceRepository = serviceRepository;
        this.userPreferenceService = userPreferenceService;
    }
    
    /**
     * Système de recommandation intelligent basé sur :
     * 1. Préférences utilisateur (catégories recherchées, localisation)
     * 2. Historique d'interactions (services vus, réservés, évalués)
     * 3. Services similaires aux services avec lesquels l'utilisateur a interagi
     * 4. Services populaires et bien notés dans la région
     * 
     * @param user L'utilisateur pour lequel générer les recommandations
     * @return Liste des services recommandés (maximum 10)
     */
    public List<SkillService> getRecommendedServices(Utilisateur user) {
        List<SkillService> allServices = serviceRepository.findByStatus(ServiceStatus.ACTIVE);
        
        if (allServices.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Si l'utilisateur n'a pas de préférences, retourner les services populaires
        List<UserPreference> preferences = userPreferenceService.getUserPreferences(user);
        if (preferences == null || preferences.isEmpty()) {
            return getPopularServices(user, allServices);
        }
        
        // Calculer un score pour chaque service
        Map<SkillService, Double> serviceScores = new HashMap<>();

        for (SkillService service : allServices) {
            double score = calculateRecommendationScore(service, user, preferences);
            serviceScores.put(service, score);
        }
        
        // Trier par score décroissant et retourner les meilleurs
        return serviceScores.entrySet().stream()
            .sorted(Map.Entry.<SkillService, Double>comparingByValue().reversed())
            .limit(10)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * Calcule un score de recommandation pour un service
     * 
     * @param service Le service à évaluer
     * @param user L'utilisateur pour lequel calculer le score
     * @param preferences Les préférences de l'utilisateur
     * @return Le score de recommandation (0-100)
     */
    private double calculateRecommendationScore(SkillService service, Utilisateur user,
                                                List<UserPreference> preferences) {
        double score = 0.0;
        
        // 1. Score basé sur la localisation (40% du poids)
        if (user.getVille() != null && !user.getVille().isEmpty()) {
            if (service.getLocation() != null && 
                service.getLocation().equalsIgnoreCase(user.getVille())) {
                score += 40.0;
            } else if (service.getLocation() != null && 
                      service.getLocation().toLowerCase().contains(user.getVille().toLowerCase())) {
                score += 20.0;
            }
        }
        
        // 2. Score basé sur les catégories préférées (30% du poids)
        List<Object[]> topCategories = userPreferenceService.getTopCategories(user);
        if (topCategories != null && !topCategories.isEmpty() && service.getCategory() != null) {
            for (Object[] categoryData : topCategories) {
                Category preferredCategory = (Category) categoryData[0];
                Long searchCount = (Long) categoryData[1];
                
                if (service.getCategory().getId().equals(preferredCategory.getId())) {
                    score += 30.0 * Math.min(searchCount.doubleValue() / 10.0, 1.0);
                    break;
                }
            }
        }
        
        // 3. Score basé sur les interactions précédentes (20% du poids)
        List<UserPreference> interactions = userPreferenceService.getUserInteractions(user, "VIEW");
        if (interactions != null && !interactions.isEmpty()) {
            for (UserPreference interaction : interactions) {
                if (interaction.getInteractedService() != null && 
                    interaction.getInteractedService().getCategory() != null &&
                    service.getCategory() != null &&
                    interaction.getInteractedService().getCategory().getId()
                        .equals(service.getCategory().getId())) {
                    score += 20.0;
                    break;
                }
            }
        }
        
        // 4. Score basé sur la popularité et les notes (10% du poids)
        double ratingScore = service.getAverageRating() != null ? service.getAverageRating() * 2.0 : 0.0;
        double viewsScore = Math.min(service.getViews() != null ? service.getViews() / 100.0 : 0.0, 1.0) * 5.0;
        score += ratingScore + viewsScore;
        
        return score;
    }
    
    /**
     * Retourne les services populaires (fallback si pas de préférences)
     * 
     * @param user L'utilisateur
     * @param allServices Tous les services actifs
     * @return Liste des services populaires (maximum 10)
     */
    private List<SkillService> getPopularServices(Utilisateur user, List<SkillService> allServices) {
        return allServices.stream()
            .filter(s -> {
                // Prioriser les services dans la même ville
                if (user.getVille() != null && !user.getVille().isEmpty() &&
                    s.getLocation() != null && 
                    s.getLocation().equalsIgnoreCase(user.getVille())) {
                    return true;
                }
                return true; // Inclure tous les services mais les trier
            })
            .sorted((s1, s2) -> {
                // Trier par note moyenne puis par nombre de vues
                int ratingCompare = Double.compare(
                    s2.getAverageRating() != null ? s2.getAverageRating() : 0.0,
                    s1.getAverageRating() != null ? s1.getAverageRating() : 0.0
                );
                if (ratingCompare != 0) return ratingCompare;
                return Integer.compare(
                    s2.getViews() != null ? s2.getViews() : 0,
                    s1.getViews() != null ? s1.getViews() : 0
                );
            })
            .limit(10)
            .collect(Collectors.toList());
    }
    
    /**
     * Recommandations basées sur une catégorie spécifique
     * 
     * @param categoryName Le nom de la catégorie
     * @return Liste des services recommandés pour cette catégorie (maximum 10)
     */
    public List<SkillService> getRecommendedServicesByCategory(String categoryName) {
        return serviceRepository.findByStatus(ServiceStatus.ACTIVE).stream()
            .filter(s -> s.getCategory() != null && s.getCategory().getName().equalsIgnoreCase(categoryName))
            .sorted(Comparator
                .comparing((SkillService s) -> s.getAverageRating() != null ? s.getAverageRating() : 0.0)
                .reversed()
                .thenComparing((SkillService s) -> s.getViews() != null ? s.getViews() : 0, Comparator.reverseOrder()))
            .limit(10)
            .collect(Collectors.toList());
    }
    
    /**
     * Recommandations basées sur un service spécifique (services similaires)
     * 
     * @param service Le service de référence
     * @return Liste des services similaires (maximum 5)
     */
    public List<SkillService> getSimilarServices(SkillService service) {
        if (service == null || service.getCategory() == null) {
            return new ArrayList<>();
        }
        
        return serviceRepository.findByStatus(ServiceStatus.ACTIVE).stream()
            .filter(s -> !s.getId().equals(service.getId()) &&
                        s.getCategory() != null &&
                        s.getCategory().getId().equals(service.getCategory().getId()))
            .sorted((SkillService s1, SkillService s2) -> {
                // Trier par note moyenne
                int ratingCompare = Double.compare(
                    s2.getAverageRating() != null ? s2.getAverageRating() : 0.0,
                    s1.getAverageRating() != null ? s1.getAverageRating() : 0.0
                );
                if (ratingCompare != 0) return ratingCompare;

                // Puis par localisation similaire
                if (service.getLocation() != null) {
                    boolean s1SameLocation = s1.getLocation() != null &&
                                           s1.getLocation().equalsIgnoreCase(service.getLocation());
                    boolean s2SameLocation = s2.getLocation() != null &&
                                           s2.getLocation().equalsIgnoreCase(service.getLocation());
                    if (s1SameLocation != s2SameLocation) {
                        return s1SameLocation ? -1 : 1;
                    }
                }

                return Integer.compare(
                    s2.getViews() != null ? s2.getViews() : 0,
                    s1.getViews() != null ? s1.getViews() : 0
                );
            })
            .limit(5)
            .collect(Collectors.toList());
    }
}

