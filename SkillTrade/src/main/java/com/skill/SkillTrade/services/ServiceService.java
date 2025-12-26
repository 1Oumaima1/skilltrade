                   package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.ServiceStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.ServiceRepository;

@Service
public class ServiceService {
    
    private final ServiceRepository serviceRepository;
    private final CategoryService categoryService;
    
    public ServiceService(ServiceRepository serviceRepository, CategoryService categoryService) {
        this.serviceRepository = serviceRepository;
        this.categoryService = categoryService;
    }
    
    public SkillService createService(SkillService service, Utilisateur provider) {
        service.setProvider(provider);
        service.setStatus(ServiceStatus.PENDING);
        service.setCreatedAt(LocalDateTime.now());
        service.setViews(0);
        service.setAverageRating(0.0);
        return serviceRepository.save(service);
    }

    public List<SkillService> getAllActiveServices() {
        return serviceRepository.findByStatus(ServiceStatus.ACTIVE);
    }

    public List<SkillService> getServicesByProvider(Utilisateur provider) {
        return serviceRepository.findByProvider(provider);
    }

    public SkillService getServiceById(Long id) {
        return serviceRepository.findById(id).orElse(null);
    }

    public void incrementViews(Long serviceId) {
        SkillService service = getServiceById(serviceId);
        if (service != null) {
            service.setViews(service.getViews() + 1);
            serviceRepository.save(service);
        }
    }

    public List<SkillService> searchServices(Long categoryId, String location, Double minPrice, Double maxPrice, Double minRating) {
        Category category = categoryId != null ? categoryService.getCategoryById(categoryId) : null;
        return serviceRepository.searchServices(ServiceStatus.ACTIVE, category, location, minPrice, maxPrice, minRating);
    }

    public List<SkillService> getRecommendedServices(Utilisateur user) {
        // Pour l'instant, retourne les services les mieux notés
        // Peut être amélioré avec un algorithme de recommandation basé sur l'historique
        return serviceRepository.findRecommendedServices(ServiceStatus.ACTIVE)
            .stream()
            .limit(10)
            .collect(Collectors.toList());
    }

    public SkillService updateService(SkillService service) {
        return serviceRepository.save(service);
    }

    public void deleteService(Long id) {
        SkillService service = getServiceById(id);
        if (service != null) {
            service.setStatus(ServiceStatus.INACTIVE);
            serviceRepository.save(service);
        }
    }

    public List<SkillService> getRecommendedServicesForClient(Long clientId) {
        // Pour l'instant, retourne les services les mieux notés
        // Peut être amélioré avec un algorithme de recommandation basé sur l'historique
        return serviceRepository.findRecommendedServices(ServiceStatus.ACTIVE)
            .stream()
            .limit(10)
            .collect(Collectors.toList());
    }
}

