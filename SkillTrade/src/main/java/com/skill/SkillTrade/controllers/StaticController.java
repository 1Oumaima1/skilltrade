package com.skill.SkillTrade.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.services.ContactService;

@Controller
public class StaticController {
    
    private final ContactService contactService;
    
    public StaticController(ContactService contactService) {
        this.contactService = contactService;
    }
    
    @GetMapping("/how-it-works")
    public String howItWorks() {
        return "static/how-it-works";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "static/contact";
    }
    
    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String subject,
                               @RequestParam String message,
                               Model model) {
        try {
            contactService.saveContactMessage(name, email, subject, message);
            model.addAttribute("success", true);
            model.addAttribute("message", "Votre message a été envoyé avec succès ! Nous vous répondrons dans les plus brefs délais.");
        } catch (Exception e) {
            model.addAttribute("error", true);
            model.addAttribute("message", "Une erreur est survenue lors de l'envoi de votre message. Veuillez réessayer.");
        }
        return "static/contact";
    }
}

