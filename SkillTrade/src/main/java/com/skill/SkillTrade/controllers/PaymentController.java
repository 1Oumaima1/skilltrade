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

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.BookingService;
import com.skill.SkillTrade.services.PaymentService;

@Controller
@RequestMapping("/payment")
public class PaymentController {
    
    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final UtilisateurRepository utilisateurRepository;
    
    public PaymentController(PaymentService paymentService, BookingService bookingService,
                           UtilisateurRepository utilisateurRepository) {
        this.paymentService = paymentService;
        this.bookingService = bookingService;
        this.utilisateurRepository = utilisateurRepository;
    }
    
    @GetMapping("/booking/{bookingId}")
    public String paymentPage(@PathVariable Long bookingId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            return "redirect:/bookings/my";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        if (!booking.getClient().getId().equals(user.getId())) {
            return "redirect:/bookings/my";
        }
        
        model.addAttribute("booking", booking);
        model.addAttribute("paymentLink", paymentService.generatePaymentLink(booking));
        
        return "payment/process";
    }
    
    @PostMapping("/process/{bookingId}")
    public String processPayment(@PathVariable Long bookingId, 
                                @RequestParam(required = false) String paymentMethod,
                                @RequestParam(required = false) String paymentToken) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            return "redirect:/bookings/my";
        }
        
        PaymentService.PaymentResult result = paymentService.processPayment(
            booking, 
            paymentMethod != null ? paymentMethod : "card", 
            paymentToken
        );
        
        if (result.isSuccess()) {
            // Le paiement est traité, la réservation peut être confirmée
            return "redirect:/bookings/my?payment=success&transactionId=" + result.getTransactionId();
        }
        
        return "redirect:/payment/booking/" + bookingId + "?error=" + result.getMessage();
    }
}

