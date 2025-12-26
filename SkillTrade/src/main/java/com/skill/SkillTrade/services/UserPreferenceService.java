package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.UserPreference;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UserPreferenceRepository;

@Service
public class UserPreferenceService {
    
    private final UserPreferenceRepository userPreferenceRepository;
    
    public UserPreferenceService(UserPreferenceRepository userPreferenceRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
    }
    
    /**
     * Enregistre une recherche effectuée par l'utilisateur
     */
    @Transactional
    public void recordSearch(Utilisateur user, Category category, String location, 
                            Double minPrice, Double maxPrice) {
        if (user == null) {
            return;
        }
        
        // Chercher une préférence existante similaire
        UserPreference preference = null;
        if (category != null) {
            preference = userPreferenceRepository.findByUserAndCategory(user, category);
        }
        
        if (preference == null) {
            // Créer une nouvelle préférence
            preference = new UserPreference();
            preference.setUser(user);
            preference.setPreferredCategory(category);
            preference.setPreferredLocation(location);
            preference.setPreferredMinPrice(minPrice);
            preference.setPreferredMaxPrice(maxPrice);
            preference.setSearchCount(1);
            preference.setCreatedAt(LocalDateTime.now());
        } else {
            // Mettre à jour la préférence existante
            preference.setSearchCount(preference.getSearchCount() + 1);
            if (location != null && !location.isEmpty()) {
                preference.setPreferredLocation(location);
            }
            if (minPrice != null) {
                preference.setPreferredMinPrice(minPrice);
            }
            if (maxPrice != null) {
                preference.setPreferredMaxPrice(maxPrice);
            }
        }
        
        preference.setLastSearchedAt(LocalDateTime.now());
        userPreferenceRepository.save(preference);
    }
    
    /**
     * Enregistre une interaction utilisateur avec un service
     */
    @Transactional
    public void recordInteraction(Utilisateur user, SkillService service, String interactionType) {
        if (user == null || service == null) {
            return;
        }
        
        UserPreference preference = new UserPreference();
        preference.setUser(user);
        preference.setInteractedService(service);
        preference.setInteractionType(interactionType);
        preference.setPreferredCategory(service.getCategory());
        preference.setPreferredLocation(service.getLocation());
        preference.setCreatedAt(LocalDateTime.now());
        preference.setLastSearchedAt(LocalDateTime.now());
        preference.setSearchCount(1);
        
        userPreferenceRepository.save(preference);
    }
    
    /**
     * Récupère les préférences d'un utilisateur
     */
    public List<UserPreference> getUserPreferences(Utilisateur user) {
        return userPreferenceRepository.findByUserOrderByLastSearchedAtDesc(user);
    }
    
    /**
     * Récupère les catégories préférées d'un utilisateur
     */
    public List<Object[]> getTopCategories(Utilisateur user) {
        return userPreferenceRepository.findTopCategoriesByUser(user);
    }
    
    /**
     * Récupère les interactions d'un utilisateur par type
     */
    public List<UserPreference> getUserInteractions(Utilisateur user, String interactionType) {
        return userPreferenceRepository.findByUserAndInteractionType(user, interactionType);
    }
    
    /**
     * Récupère les services sauvegardés par l'utilisateur
     */
    public List<SkillService> getSavedServices(Utilisateur user) {
        return userPreferenceRepository.findByUserAndInteractionType(user, "SAVE")
            .stream()
            .map(UserPreference::getInteractedService)
            .filter(service -> service != null)
            .distinct()
            .toList();
    }
}

