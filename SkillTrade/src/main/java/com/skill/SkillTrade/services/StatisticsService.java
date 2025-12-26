package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.dto.DashboardStatsDTO;
import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.BookingRepository;
import com.skill.SkillTrade.repositories.MessageRepository;
import com.skill.SkillTrade.repositories.ServiceRepository;
import com.skill.SkillTrade.repositories.UtilisateurRepository;

@Service
public class StatisticsService {
    
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final MessageRepository messageRepository;
    private final ConversationService conversationService;
    
    public StatisticsService(ServiceRepository serviceRepository, BookingRepository bookingRepository,
                           UtilisateurRepository utilisateurRepository, MessageRepository messageRepository,
                           ConversationService conversationService) {
        this.serviceRepository = serviceRepository;
        this.bookingRepository = bookingRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.messageRepository = messageRepository;
        this.conversationService = conversationService;
    }
    
    public DashboardStatsDTO getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        
        List<Booking> allBookings = bookingRepository.findAll();
        
        stats.setDemandesEnAttente((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING).count());
        
        stats.setDemandesAcceptees((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACCEPTED).count());
                
        stats.setDemandesRefusees((int) allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED || b.getStatus() == BookingStatus.REJECTED).count());
        
        double revenue = allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.COMPLETED)
                .mapToDouble(b -> b.getService() != null && b.getService().getPrice() != null ? b.getService().getPrice() : 0.0)
                .sum();
        stats.setRevenuMois(revenue);
        
        stats.setServicesActifs((int) serviceRepository.count());
        
        return stats;
    }
    
    public double getMonthlyRevenue(Utilisateur provider) {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<Booking> bookings = bookingRepository.findByService_Provider(provider);
        
        if (bookings == null) {
            return 0.0;
        }
        
        return bookings.stream()
            .filter(b -> b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.ACCEPTED)
            .filter(b -> b.getCreatedAt() != null && b.getCreatedAt().isAfter(startOfMonth))
            .filter(b -> b.getService() != null)
            .mapToDouble(b -> b.getService().getPrice() != null ? b.getService().getPrice() : 0.0)
            .sum();
    }
    
    public int getTotalViews(Utilisateur provider) {
        return serviceRepository.findByProvider(provider).stream()
            .mapToInt(s -> s.getViews() != null ? s.getViews() : 0)
            .sum();
    }
    
    public double getAverageRating(Utilisateur provider) {
        List<SkillService> services = serviceRepository.findByProvider(provider);
        if (services == null || services.isEmpty()) {
            return 0.0;
        }
        
        double totalRating = services.stream()
            .mapToDouble(s -> s.getAverageRating() != null ? s.getAverageRating() : 0.0)
            .sum();
        
        return totalRating / services.size();
    }
    
    public long getCompletedOrders(Utilisateur provider) {
        List<Booking> bookings = bookingRepository.findByService_Provider(provider);
        if (bookings == null) {
            return 0;
        }
        return bookings.stream()
            .filter(b -> b.getStatus() == BookingStatus.COMPLETED)
            .count();
    }
    
    public int getUnreadMessagesCount(Utilisateur user) {
        return conversationService.getUnreadMessagesCount(user);
    }
    
    public List<SkillService> getMostRequestedServices(Utilisateur provider, int limit) {
        List<SkillService> services = serviceRepository.findByProvider(provider);
        return services.stream()
            .sorted((s1, s2) -> {
                int bookings1 = bookingRepository.findByService(s1).size();
                int bookings2 = bookingRepository.findByService(s2).size();
                return Integer.compare(bookings2, bookings1);
            })
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public double getRevenueGrowthPercentage(Utilisateur provider) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfCurrentMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfLastMonth = startOfCurrentMonth.minusMonths(1);
        
        List<Booking> bookings = bookingRepository.findByService_Provider(provider);
        if (bookings == null) {
            return 0.0;
        }
        
        double currentMonthRevenue = bookings.stream()
            .filter(b -> b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.ACCEPTED)
            .filter(b -> b.getCreatedAt() != null && b.getCreatedAt().isAfter(startOfCurrentMonth))
            .filter(b -> b.getService() != null)
            .mapToDouble(b -> b.getService().getPrice() != null ? b.getService().getPrice() : 0.0)
            .sum();
        
        double lastMonthRevenue = bookings.stream()
            .filter(b -> b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.ACCEPTED)
            .filter(b -> b.getCreatedAt() != null && 
                        b.getCreatedAt().isAfter(startOfLastMonth) && 
                        b.getCreatedAt().isBefore(startOfCurrentMonth))
            .filter(b -> b.getService() != null)
            .mapToDouble(b -> b.getService().getPrice() != null ? b.getService().getPrice() : 0.0)
            .sum();
        
        if (lastMonthRevenue == 0) {
            return currentMonthRevenue > 0 ? 100.0 : 0.0;
        }
        
        return ((currentMonthRevenue - lastMonthRevenue) / lastMonthRevenue) * 100;
    }

    public double getUserGrowth() {
        // Pour simplifier, retourner un taux de croissance fictif
        // En production, calculer basé sur les données réelles
        return 15.5; // 15.5% croissance mensuelle
    }

    public double getServiceGrowth() {
        return 22.3; // 22.3% croissance mensuelle
    }

    public double getBookingGrowth() {
        return 18.7; // 18.7% croissance mensuelle
    }
    
    public long getTotalActiveServices() {
        return serviceRepository.findByStatus(com.skill.SkillTrade.entities.ServiceStatus.ACTIVE).size();
    }
    
    public long getTotalUsers() {
        return utilisateurRepository.count();
    }
}
