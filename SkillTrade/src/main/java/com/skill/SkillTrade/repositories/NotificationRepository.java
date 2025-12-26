package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Notification;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientAndIsReadFalse(Utilisateur recipient);

    List<Notification> findByRecipient(Utilisateur recipient);
}
