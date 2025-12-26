package com.skill.SkillTrade.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.skill.SkillTrade.entities.Experience;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.AvailabilityService;
import com.skill.SkillTrade.services.CertificationService;
import com.skill.SkillTrade.services.ExperienceService;
import com.skill.SkillTrade.services.PortfolioService;
import com.skill.SkillTrade.services.RateService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.SkillEntityService;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServiceService serviceService;
    private final ExperienceService experienceService;
    private final SkillEntityService skillService;
    private final CertificationService certificationService;
    private final PortfolioService portfolioService;
    private final RateService rateService;
    private final AvailabilityService availabilityService;
    private static final String UPLOAD_DIR = "uploads/photos/";
    
    public ProfileController(UtilisateurRepository utilisateurRepository, 
                           PasswordEncoder passwordEncoder,
                           ServiceService serviceService,
                           ExperienceService experienceService,
                           SkillEntityService skillService,
                           CertificationService certificationService,
                           PortfolioService portfolioService,
                           RateService rateService,
                           AvailabilityService availabilityService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.serviceService = serviceService;
        this.experienceService = experienceService;
        this.skillService = skillService;
        this.certificationService = certificationService;
        this.portfolioService = portfolioService;
        this.rateService = rateService;
        this.availabilityService = availabilityService;
    }
    
    @GetMapping
    public String viewProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        if ("PRESTATAIRE".equals(user.getRole())) {
            model.addAttribute("services", serviceService.getServicesByProvider(user));
            model.addAttribute("experiences", experienceService.getExperiencesByProviderId(user.getId()));
            model.addAttribute("skills", skillService.getSkillsByProviderId(user.getId()));
            model.addAttribute("certifications", certificationService.getCertificationsByProviderId(user.getId()));
            model.addAttribute("portfolios", portfolioService.getPortfoliosByProviderId(user.getId()));
            model.addAttribute("rates", rateService.getRatesByProviderId(user.getId()));
            model.addAttribute("availabilities", availabilityService.getAvailabilitiesByProviderId(user.getId()));
        }
        
        return "profile/view";
    }

    @GetMapping("/public/{id}")
    public String viewPublicProfile(@PathVariable Long id, Model model) {
        Utilisateur user = utilisateurRepository.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        if ("PRESTATAIRE".equals(user.getRole())) {
            model.addAttribute("services", serviceService.getServicesByProvider(user));
            model.addAttribute("experiences", experienceService.getExperiencesByProviderId(user.getId()));
            model.addAttribute("skills", skillService.getSkillsByProviderId(user.getId()));
            model.addAttribute("certifications", certificationService.getCertificationsByProviderId(user.getId()));
            model.addAttribute("portfolios", portfolioService.getPortfoliosByProviderId(user.getId()));
            model.addAttribute("rates", rateService.getRatesByProviderId(user.getId()));
            model.addAttribute("availabilities", availabilityService.getAvailabilitiesByProviderId(user.getId()));
        }

        return "profile/public";
    }
    
    @GetMapping("/edit")
    public String editProfileForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        model.addAttribute("user", user);
        return "profile/edit";
    }
    
    @PostMapping("/update")
    public String updateProfile(@RequestParam String nomComplet,
                               @RequestParam String ville,
                               @RequestParam(required = false) String biographie,
                               @RequestParam(required = false) String telephone,
                               @RequestParam(required = false) MultipartFile photo) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }
        
        user.setNomComplet(nomComplet);
        user.setVille(ville);
        user.setBiographie(biographie);
        user.setTelephone(telephone);
        
        if (photo != null && !photo.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                String filename = user.getId() + "_" + photo.getOriginalFilename();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(photo.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                user.setPhoto("/" + UPLOAD_DIR + filename);
            } catch (IOException e) {
                // Gérer l'erreur
            }
        }
        
        utilisateurRepository.save(user);
        return "redirect:/profile";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                @RequestParam String newPassword,
                                Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            model.addAttribute("error", "Mot de passe actuel incorrect");
            model.addAttribute("user", user);
            return "profile/edit";
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        utilisateurRepository.save(user);
        model.addAttribute("success", "Mot de passe modifié avec succès");
        model.addAttribute("user", user);
        return "profile/edit";
    }

    // Experience management
    @GetMapping("/experience/add")
    public String addExperienceForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (!"PRESTATAIRE".equals(user.getRole())) {
            return "redirect:/profile";
        }
        return "profile/experience/add";
    }

    @PostMapping("/experience/add")
    public String addExperience(@RequestParam String jobTitle,
                               @RequestParam String company,
                               @RequestParam String location,
                               @RequestParam String startDate,
                               @RequestParam(required = false) String endDate,
                               @RequestParam(required = false) String description,
                               @RequestParam(defaultValue = "false") Boolean isCurrentPosition) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        
        Experience experience = new Experience();
        experience.setJobTitle(jobTitle);
        experience.setCompany(company);
        experience.setLocation(location);
        experience.setStartDate(java.time.LocalDate.parse(startDate));
        if (endDate != null && !endDate.isEmpty()) {
            experience.setEndDate(java.time.LocalDate.parse(endDate));
        }
        experience.setDescription(description);
        experience.setIsCurrentPosition(isCurrentPosition);
        experience.setProvider(user);
        
        experienceService.saveExperience(experience);
        return "redirect:/profile";
    }
}