package com.skill.SkillTrade.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.ActivityService;
import com.skill.SkillTrade.services.BookingService;
import com.skill.SkillTrade.services.ConversationService;
import com.skill.SkillTrade.services.RecommendationService;
import com.skill.SkillTrade.services.ReviewService;
import com.skill.SkillTrade.services.UserPreferenceService;

@Controller
@RequestMapping("/client")
public class ClientController {

    private final BookingService bookingService;
    private final ReviewService reviewService;
    private final UserPreferenceService userPreferenceService;
    private final ConversationService conversationService;
    private final RecommendationService recommendationService;
    private final ActivityService activityService;
    private final UtilisateurRepository utilisateurRepository;

    public ClientController(BookingService bookingService,
                           ReviewService reviewService,
                           UserPreferenceService userPreferenceService,
                           ConversationService conversationService,
                           RecommendationService recommendationService,
                           ActivityService activityService,
                           UtilisateurRepository utilisateurRepository) {
        this.bookingService = bookingService;
        this.reviewService = reviewService;
        this.userPreferenceService = userPreferenceService;
        this.conversationService = conversationService;
        this.recommendationService = recommendationService;
        this.activityService = activityService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("myBookings", bookingService.getBookingsByClient(user));
        model.addAttribute("myReviews", reviewService.getReviewsByClientId(user.getId()));
        model.addAttribute("savedServices", userPreferenceService.getSavedServices(user));
        model.addAttribute("servicesRecommandes", recommendationService.getRecommendedServices(user));
        model.addAttribute("recentActivities", activityService.getRecentActivities(user, 5));
        model.addAttribute("messagesNonLus", conversationService.getUnreadMessagesCount(user));

        return "client/dashboard";
    }

    @GetMapping("/reservations")
    public String reservations(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("reservations", bookingService.getBookingsByClient(user));

        return "client/reservations";
    }

    @GetMapping("/favoris")
    public String favoris(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("favoris", userPreferenceService.getSavedServices(user));

        return "client/favoris";
    }

    @GetMapping("/messages")
    public String messages(Model model, @RequestParam(required = false) Long prestataireId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        // Add conversations logic here
        model.addAttribute("conversations", conversationService.getConversationsByUser(user));

        if (prestataireId != null) {
            // Add messages for specific prestataire
            model.addAttribute("messages", conversationService.getMessagesBetweenUsers(user.getId(), prestataireId));
        }

        return "client/messages";
    }

    @GetMapping("/avis")
    public String avis(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("avis", reviewService.getReviewsByClientId(user.getId()));

        return "client/avis";
    }

    @GetMapping("/profil")
    public String profil(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "client/profil";
    }
}
