package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.Review;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.BookingRepository;
import com.skill.SkillTrade.repositories.MessageRepository;
import com.skill.SkillTrade.repositories.ReviewRepository;

@Service
public class ActivityService {

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final MessageRepository messageRepository;
    private final ConversationService conversationService;

    public ActivityService(BookingRepository bookingRepository, ReviewRepository reviewRepository,
                          MessageRepository messageRepository,
                          ConversationService conversationService) {
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.messageRepository = messageRepository;
        this.conversationService = conversationService;
    }

    public static class Activity {
        private String type; // "message", "review", "booking"
        private String title;
        private String description;
        private LocalDateTime timestamp;
        private String icon; // "chat", "star", "people"

        public Activity(String type, String title, String description, LocalDateTime timestamp, String icon) {
            this.type = type;
            this.title = title;
            this.description = description;
            this.timestamp = timestamp;
            this.icon = icon;
        }

        public String getType() { return type; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public String getIcon() { return icon; }
    }

    public List<Activity> getRecentActivities(Utilisateur provider, int limit) {
        List<Activity> activities = new ArrayList<>();

        // Récupérer les messages récents
        List<com.skill.SkillTrade.entities.Conversation> conversations = conversationService.getConversationsByUser(provider);
        for (com.skill.SkillTrade.entities.Conversation conv : conversations) {
            List<com.skill.SkillTrade.entities.Message> messages = messageRepository.findByConversationOrderByCreatedAtAsc(conv);
            if (!messages.isEmpty()) {
                com.skill.SkillTrade.entities.Message lastMessage = messages.get(messages.size() - 1);
                if (!lastMessage.getSender().getId().equals(provider.getId()) &&
                    lastMessage.getCreatedAt() != null) {
                    String senderName = lastMessage.getSender().getNomComplet();
                    activities.add(new Activity("message",
                        "Nouveau message de " + senderName,
                        "",
                        lastMessage.getCreatedAt(),
                        "chat"));
                }
            }
        }

        // Récupérer les avis récents
        List<Review> reviews = reviewRepository.findByService_Provider(provider);
        for (Review review : reviews) {
            if (review.getCreatedAt() != null) {
                activities.add(new Activity("review",
                    "Nouvel avis " + review.getRating() + " étoiles",
                    review.getComment() != null ? review.getComment() : "",
                    review.getCreatedAt(),
                    "star"));
            }
        }

        // Récupérer les demandes récentes
        List<Booking> bookings = bookingRepository.findByService_Provider(provider);
        for (Booking booking : bookings) {
            if (booking.getCreatedAt() != null && booking.getStatus().name().equals("PENDING")) {
                activities.add(new Activity("booking",
                    "Nouvelle demande reçue",
                    booking.getService().getTitle(),
                    booking.getCreatedAt(),
                    "people"));
            }
        }

        // Trier par date et limiter
        return activities.stream()
            .sorted((a1, a2) -> a2.getTimestamp().compareTo(a1.getTimestamp()))
            .limit(limit)
            .collect(Collectors.toList());
    }
}
