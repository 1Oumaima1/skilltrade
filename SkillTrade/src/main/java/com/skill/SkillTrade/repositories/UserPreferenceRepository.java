package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.UserPreference;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
    
    List<UserPreference> findByUser(Utilisateur user);
    
    List<UserPreference> findByUserOrderByLastSearchedAtDesc(Utilisateur user);
    
    @Query("SELECT up FROM UserPreference up WHERE up.user = :user AND up.preferredCategory = :category")
    UserPreference findByUserAndCategory(@Param("user") Utilisateur user, @Param("category") Category category);
    
    @Query("SELECT up FROM UserPreference up WHERE up.user = :user AND up.interactionType = :interactionType ORDER BY up.lastSearchedAt DESC")
    List<UserPreference> findByUserAndInteractionType(@Param("user") Utilisateur user, @Param("interactionType") String interactionType);
    
    @Query("SELECT up.preferredCategory, SUM(up.searchCount) as total FROM UserPreference up WHERE up.user = :user AND up.preferredCategory IS NOT NULL GROUP BY up.preferredCategory ORDER BY total DESC")
    List<Object[]> findTopCategoriesByUser(@Param("user") Utilisateur user);

    @Query("SELECT up FROM UserPreference up WHERE up.user = :user AND up.interactedService = :service")
    List<UserPreference> findByUserAndService(@Param("user") Utilisateur user, @Param("service") SkillService service);
}









