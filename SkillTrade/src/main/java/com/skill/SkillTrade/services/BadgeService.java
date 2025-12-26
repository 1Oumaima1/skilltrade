package com.skill.SkillTrade.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Badge;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.BadgeRepository;

@Service
public class BadgeService {

    @Autowired
    private BadgeRepository badgeRepository;

    public List<Badge> getUserBadges(Utilisateur user) {
        return badgeRepository.findByUser(user);
    }

    public Badge awardBadge(Utilisateur user, String name, String description, String icon, String color) {
        Badge badge = new Badge(null, name, description, icon, color, user);
        return badgeRepository.save(badge);
    }

    public void checkAndAwardBadges(Utilisateur user) {
        // Logic to check conditions and award badges
        // For example:
        // if (user.getCompletedServices() >= 10) awardBadge(user, "Super Prestataire", "...", "bi-star-fill", "warning");
        // if (user.getRating() >= 4.5) awardBadge(user, "Excellent", "...", "bi-trophy", "gold");
    }
}