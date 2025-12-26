package com.skill.SkillTrade.controllers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.BookingService;
import com.skill.SkillTrade.services.ServiceService;
import com.skill.SkillTrade.services.UserPreferenceService;

@Controller
@RequestMapping("/bookings")
public class BookingController {
    
    private final BookingService bookingService;
    private final ServiceService serviceService;
    private final UtilisateurRepository utilisateurRepository;
    private final UserPreferenceService userPreferenceService;
    
    public BookingController(BookingService bookingService, ServiceService serviceService,
                            UtilisateurRepository utilisateurRepository,
                            UserPreferenceService userPreferenceService) {
        this.bookingService = bookingService;
        this.serviceService = serviceService;
        this.utilisateurRepository = utilisateurRepository;
        this.userPreferenceService = userPreferenceService;
    }
    
    @PostMapping("/create")
    public String createBooking(@RequestParam Long serviceId,
                               @RequestParam String message,
                               @RequestParam String bookingDate) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName());
        com.skill.SkillTrade.entities.SkillService service = serviceService.getServiceById(serviceId);
        
        if (client == null || service == null) {
            return "redirect:/";
        }
        
        LocalDateTime dateTime = LocalDateTime.parse(bookingDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        Booking booking = bookingService.createBooking(service, client, message, dateTime);
        
        // Enregistrer l'interaction de réservation
        if (booking != null) {
            userPreferenceService.recordInteraction(client, service, "BOOKING");
        }
        
        return "redirect:/bookings/my";
    }
    
    @GetMapping("/my")
    public String myBookings(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        model.addAttribute("bookings", bookingService.getBookingsByClient(user));
        return "bookings/my";
    }
    
    @GetMapping("/requests")
    public String bookingRequests(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur provider = utilisateurRepository.findByEmail(auth.getName());
        model.addAttribute("bookings", bookingService.getPendingBookingsByProvider(provider));
        return "bookings/requests";
    }
    
    @PostMapping("/{id}/accept")
    public String acceptBooking(@PathVariable Long id) {
        bookingService.acceptBooking(id);
        return "redirect:/bookings/requests";
    }
    
    @PostMapping("/{id}/reject")
    public String rejectBooking(@PathVariable Long id) {
        bookingService.rejectBooking(id);
        return "redirect:/bookings/requests";
    }
}

