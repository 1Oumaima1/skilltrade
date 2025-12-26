package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Notification;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.NotificationRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> getUnreadNotifications(Utilisateur user) {
        return notificationRepository.findByRecipientAndIsReadFalse(user);
    }

    public List<Notification> getAllNotifications(Utilisateur user) {
        return notificationRepository.findByRecipient(user);
    }

    public Notification createNotification(Utilisateur recipient, String title, String message, String type, String actionUrl) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        notification.setRecipient(recipient);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setActionUrl(actionUrl);
        return notificationRepository.save(notification);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }

    public void markAllAsRead(Utilisateur user) {
        List<Notification> unread = getUnreadNotifications(user);
        unread.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unread);
    }

    public int getUnreadCount(Utilisateur user) {
        return getUnreadNotifications(user).size();
    }
}