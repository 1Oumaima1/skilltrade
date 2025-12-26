package com.skill.SkillTrade.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.skill.SkillTrade.dto.DashboardStatsDTO;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.ActivityService;
import com.skill.SkillTrade.services.BookingService;
import com.skill.SkillTrade.services.CategoryService;
import com.skill.SkillTrade.services.ConversationService;
import com.skill.SkillTrade.services.ReviewService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.StatisticsService;

@Controller
@RequestMapping("/prestataire")
public class PrestataireController {

    private static final Logger logger = LoggerFactory.getLogger(PrestataireController.class);

    private final ServiceService serviceService;
    private final BookingService bookingService;
    private final StatisticsService statisticsService;
    private final ActivityService activityService;
    private final CategoryService categoryService;
    private final ConversationService conversationService;
    private final ReviewService reviewService;
    private final UtilisateurRepository utilisateurRepository;

    public PrestataireController(ServiceService serviceService, BookingService bookingService,
                                 StatisticsService statisticsService, ActivityService activityService,
                                 CategoryService categoryService, ConversationService conversationService,
                                 ReviewService reviewService, UtilisateurRepository utilisateurRepository) {
        this.serviceService = serviceService;
        this.bookingService = bookingService;
        this.statisticsService = statisticsService;
        this.activityService = activityService;
        this.categoryService = categoryService;
        this.conversationService = conversationService;
        this.reviewService = reviewService;
        this.utilisateurRepository = utilisateurRepository;
    }

    private Utilisateur getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) return null;
        return utilisateurRepository.findByEmail(auth.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Utilisateur user = getAuthenticatedUser();
        if (user == null) return "redirect:/login";

        model.addAttribute("prestataire", user);

        List<com.skill.SkillTrade.entities.Booking> allBookings;
        List<com.skill.SkillTrade.entities.Booking> pendingBookings;

        try {
            allBookings = bookingService.getBookingsByProvider(user);
            if (allBookings == null) allBookings = Collections.emptyList();
        } catch (Exception e) {
            logger.error("Erreur récupération toutes les réservations", e);
            allBookings = Collections.emptyList();
        }

        try {
            pendingBookings = bookingService.getPendingBookingsByProvider(user);
            if (pendingBookings == null) pendingBookings = Collections.emptyList();
        } catch (Exception e) {
            logger.error("Erreur récupération réservations en attente", e);
            pendingBookings = Collections.emptyList();
        }

        allBookings = allBookings.stream()
                .filter(b -> b.getService() != null && b.getClient() != null)
                .collect(Collectors.toList());
        pendingBookings = pendingBookings.stream()
                .filter(b -> b.getService() != null && b.getClient() != null)
                .collect(Collectors.toList());

        DashboardStatsDTO dashboardStats = new DashboardStatsDTO();
        dashboardStats.setDemandesEnAttente(pendingBookings.size());
        dashboardStats.setDemandesAcceptees((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACCEPTED).count());
        dashboardStats.setDemandesRefusees((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED).count());

        try {
            dashboardStats.setRevenuMois(statisticsService.getMonthlyRevenue(user));
        } catch (Exception e) {
            logger.error("Erreur calcul revenu mensuel", e);
            dashboardStats.setRevenuMois(0.0);
        }

        dashboardStats.setObjectifMois(3200.0);
        dashboardStats.setPourcentageObjectif(dashboardStats.getObjectifMois() > 0 ?
                (dashboardStats.getRevenuMois() / dashboardStats.getObjectifMois()) * 100 : 0);

        try {
            List<SkillService> services = serviceService.getServicesByProvider(user);
            dashboardStats.setServicesActifs(services != null ? services.size() : 0);
        } catch (Exception e) {
            logger.error("Erreur récupération services actifs", e);
            dashboardStats.setServicesActifs(0);
        }

        dashboardStats.setServicesEnCours((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACCEPTED).count());

        try {
            List<com.skill.SkillTrade.entities.Review> reviews = reviewService.getReviewsByProvider(user);
            dashboardStats.setNouveauxAvis(reviews != null ? reviews.size() : 0);
        } catch (Exception e) {
            logger.error("Erreur récupération avis", e);
            dashboardStats.setNouveauxAvis(0);
        }

        try {
            dashboardStats.setNoteMoyenne(statisticsService.getAverageRating(user));
        } catch (Exception e) {
            logger.error("Erreur calcul note moyenne", e);
            dashboardStats.setNoteMoyenne(0.0);
        }

        dashboardStats.setNoteMoyenneEntiere((int) dashboardStats.getNoteMoyenne());
        dashboardStats.setNoteMoyenneDecimale(dashboardStats.getNoteMoyenne() - dashboardStats.getNoteMoyenneEntiere());
        dashboardStats.setTauxAcceptation(85.0);
        dashboardStats.setTempsReponseMoyen(2.3);

        try {
            dashboardStats.setMessagesNonLus(statisticsService.getUnreadMessagesCount(user));
        } catch (Exception e) {
            logger.error("Erreur messages non lus", e);
            dashboardStats.setMessagesNonLus(0);
        }

        dashboardStats.setNouvellesDemandesAujourdhui(3);

        model.addAttribute("dashboardStats", dashboardStats);
        model.addAttribute("dernieresDemandes", pendingBookings.stream().limit(5).collect(Collectors.toList()));
        model.addAttribute("rendezVousAVenir", allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACCEPTED &&
                        b.getBookingDate() != null && b.getBookingDate().isAfter(java.time.LocalDateTime.now()))
                .limit(5)
                .collect(Collectors.toList()));

        try {
            List<com.skill.SkillTrade.entities.Review> tempReviews = reviewService.getReviewsByProvider(user);
            model.addAttribute("derniersAvis", tempReviews != null ? tempReviews.stream().limit(5).collect(Collectors.toList()) : Collections.emptyList());
        } catch (Exception e) {
            logger.error("Erreur récupération derniers avis", e);
            model.addAttribute("derniersAvis", Collections.emptyList());
        }

        try {
            model.addAttribute("recentActivity", activityService.getRecentActivities(user, 5));
        } catch (Exception e) {
            logger.error("Erreur récupération activité récente", e);
            model.addAttribute("recentActivity", Collections.emptyList());
        }

        return "prestataire/dashboard";
    }

    @GetMapping("/revenue")
    public String revenue(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("monthlyRevenue", statisticsService.getMonthlyRevenue(user));
        model.addAttribute("revenueGrowth", statisticsService.getRevenueGrowthPercentage(user));
        // Pour le revenu total, on peut calculer toutes les commandes complétées
        double totalRevenue = bookingService.getBookingsByProvider(user).stream()
            .filter(b -> b.getStatus() == com.skill.SkillTrade.entities.BookingStatus.COMPLETED ||
                        b.getStatus() == com.skill.SkillTrade.entities.BookingStatus.CONFIRMED)
            .mapToDouble(b -> b.getService().getPrice() != null ? b.getService().getPrice() : 0.0)
            .sum();
        model.addAttribute("totalRevenue", totalRevenue);

        return "prestataire/revenue";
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
        if ("PRESTATAIRE".equals(user.getRole())) {
            model.addAttribute("services", serviceService.getServicesByProvider(user));
            // Add other attributes as needed for the template
        }

        return "prestataire/profil";
    }

    @GetMapping("/demandes")
    public String demandes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("demandes", bookingService.getPendingBookingsByProvider(user));

        return "prestataire/demandes";
    }

    @GetMapping("/calendrier")
    public String calendrier(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookingService.getBookingsByProvider(user));

        return "prestataire/calendrier";
    }

    @GetMapping("/messages")
    public String messages(Model model, @RequestParam(required = false) Long clientId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        // Add conversations and messages logic here
        model.addAttribute("conversations", conversationService.getConversationsByUser(user));

        if (clientId != null) {
            // Add messages for specific client
            model.addAttribute("messages", conversationService.getMessagesBetweenUsers(user.getId(), clientId));
        }

        return "prestataire/messages";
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

        // Get reviews for the provider
        List<com.skill.SkillTrade.entities.Review> reviews = reviewService.getReviewsByProvider(user);
        if (reviews == null) reviews = Collections.emptyList();

        model.addAttribute("reviews", reviews);

        // Calculate statistics
        double moyenneGlobale = reviews.stream()
            .mapToInt(r -> r.getRating() != null ? r.getRating() : 0)
            .average()
            .orElse(0.0);

        int totalReviews = reviews.size();
        int reviewsPositifs = (int) reviews.stream()
            .filter(r -> r.getRating() != null && r.getRating() >= 4)
            .count();

        // Calculate moyenneEntiere and moyenneDecimale
        int moyenneEntiere = (int) moyenneGlobale;
        double moyenneDecimale = moyenneGlobale - moyenneEntiere;

        model.addAttribute("moyenneGlobale", moyenneGlobale);
        model.addAttribute("totalReviews", totalReviews);
        model.addAttribute("reviewsPositifs", reviewsPositifs);
        model.addAttribute("recommandations", totalReviews > 0 ? (reviewsPositifs * 100) / totalReviews : 0);
        model.addAttribute("moyenneEntiere", moyenneEntiere);
        model.addAttribute("moyenneDecimale", moyenneDecimale > 0 ? 1 : 0);

        // Add services for filtering
        model.addAttribute("services", serviceService.getServicesByProvider(user));

        return "prestataire/avis";
    }

    @GetMapping("/paiements")
    public String paiements(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        // Add payments logic here
        model.addAttribute("payments", bookingService.getCompletedBookingsByProvider(user));

        return "prestataire/paiements";
    }

    @GetMapping("/services")
    public String services(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("services", serviceService.getServicesByProvider(user));

        return "prestataire/services";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookingService.getBookingsByProvider(user));

        return "prestataire/bookings";
    }

    @GetMapping("/add-service")
    public String addServiceForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("categories", categoryService.getAllCategories());

        return "prestataire/ajout";
    }

    @PostMapping("/add-service")
    public String addService(@RequestParam("serviceTitle") String title,
                             @RequestParam("serviceDescription") String description,
                             @RequestParam("serviceCategory") Long categoryId,
                             @RequestParam("serviceCity") String location,
                             @RequestParam("servicePrice") Double price,
                             @RequestParam("priceType") String priceType,
                             @RequestParam(value = "images", required = false) MultipartFile[] images,
                             RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (user == null) {
            return "redirect:/login";
        }

        try {
            SkillService service = new SkillService();
            service.setTitle(title);
            service.setDescription(description);
            Category category = categoryService.getCategoryById(categoryId);
            if (category == null) {
                redirectAttributes.addFlashAttribute("error", "Catégorie invalide");
                return "redirect:/prestataire/add-service";
            }
            service.setCategory(category);
            service.setLocation(location);
            service.setPrice(price);
            service.setPriceType(priceType.toUpperCase());

            // Handle images (basic implementation, save paths)
            if (images != null && images.length > 0) {
                for (int i = 0; i < images.length; i++) {
                    MultipartFile file = images[i];
                    if (file != null && !file.isEmpty()) {
                        String filename = saveUploadedFile(file);
                        if (i == 0) service.setImage(filename);
                        else if (i == 1) service.setImage2(filename);
                        else if (i == 2) service.setImage3(filename);
                        else if (i == 3) service.setImage4(filename);
                    }
                }
            }

            serviceService.createService(service, user);

            redirectAttributes.addFlashAttribute("success", "Service ajouté avec succès!");
            return "redirect:/prestataire/services";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'ajout du service: " + e.getMessage());
            return "redirect:/prestataire/add-service";
        }
    }

    private String saveUploadedFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String uploadDir = "uploads/services/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            extension = ".jpg";
        }

        String filename = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }
}
