package com.skill.SkillTrade.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.dto.EvaluationRequest;
import com.skill.SkillTrade.entities.Evaluation;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.ServiceRepository;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.EvaluationService;

@Controller
@RequestMapping("/evaluations")
public class EvaluationController {
    
    private final EvaluationService evaluationService;
    private final ServiceRepository serviceRepository;
    private final UtilisateurRepository utilisateurRepository;
    
    public EvaluationController(EvaluationService evaluationService, ServiceRepository serviceRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.evaluationService = evaluationService;
        this.serviceRepository = serviceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }
    
    @GetMapping("/service/{serviceId}")
    public String getEvaluationsByService(@PathVariable Long serviceId, Model model) {
        model.addAttribute("evaluations", evaluationService.getEvaluationsByService(serviceId));
        model.addAttribute("serviceId", serviceId);
        return "evaluations/list";
    }
    
    @GetMapping("/create/{serviceId}")
    public String createEvaluationForm(@PathVariable Long serviceId, Model model) {
        SkillService service = serviceRepository.findById(serviceId).orElse(null);
        if (service == null) {
            return "redirect:/";
        }
        model.addAttribute("service", service);
        model.addAttribute("evaluation", new EvaluationRequest());
        return "evaluations/create";
    }
    
    @PostMapping("/create")
    public String createEvaluation(@RequestParam Long serviceId,
                                   @RequestParam int etoile,
                                   @RequestParam String commentaire) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        SkillService service = serviceRepository.findById(serviceId).orElse(null);
        
        if (user == null || service == null) {
            return "redirect:/";
        }
        
        Evaluation evaluation = new Evaluation();
        evaluation.setService(service);
        evaluation.setClient(user);
        evaluation.setRating(etoile);
        evaluation.setComment(commentaire);
        
        evaluationService.createEvaluation(evaluation);
        
        return "redirect:/service/" + serviceId;
    }
}
