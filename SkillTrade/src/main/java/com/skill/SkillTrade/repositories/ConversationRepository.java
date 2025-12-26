package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Conversation;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c WHERE c.client = :user OR c.provider = :user ORDER BY c.lastMessageAt DESC")
    List<Conversation> findByClientOrProvider(@Param("user") Utilisateur user);

    Conversation findByClientAndProviderAndService(Utilisateur client, Utilisateur provider, SkillService service);

    @Query("SELECT c FROM Conversation c WHERE (c.client.id = :userId1 AND c.provider.id = :userId2) OR (c.client.id = :userId2 AND c.provider.id = :userId1)")
    Conversation findByUsers(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}
