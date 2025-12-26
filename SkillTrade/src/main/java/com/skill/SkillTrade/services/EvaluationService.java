package com.skill.SkillTrade.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Evaluation;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.EvaluationRepository;
import com.skill.SkillTrade.repositories.ServiceRepository;

@Service
public class EvaluationService {
    
    private final EvaluationRepository evaluationRepository;
    private final ServiceRepository serviceRepository;
    
    public EvaluationService(EvaluationRepository evaluationRepository, ServiceRepository serviceRepository) {
        this.evaluationRepository = evaluationRepository;
        this.serviceRepository = serviceRepository;
    }
    
    public Evaluation createEvaluation(Evaluation evaluation) {
        Evaluation saved = evaluationRepository.save(evaluation);
        updateServiceRating(evaluation.getService().getId());
        return saved;
    }
    
    public List<Evaluation> getEvaluationsByService(Long serviceId) {
        SkillService service = serviceRepository.findById(serviceId).orElse(null);
        if (service == null) {
            return List.of();
        }
        return evaluationRepository.findByService(service);
    }
    
    public List<Evaluation> getEvaluationsByUser(Utilisateur user) {
        return evaluationRepository.findByClient(user);
    }
    
    private void updateServiceRating(Long serviceId) {
        SkillService service = serviceRepository.findById(serviceId).orElse(null);
        if (service == null) {
            return;
        }
        
        List<Evaluation> evaluations = evaluationRepository.findByService(service);
        if (evaluations.isEmpty()) {
            service.setAverageRating(0.0);
        } else {
            double average = evaluations.stream()
                .mapToInt(Evaluation::getRating)
                .average()
                .orElse(0.0);
            service.setAverageRating(average);
        }
        
        serviceRepository.save(service);
    }
}
