package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Review;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByService(SkillService service);
    List<Review> findByClient(Utilisateur client);
    List<Review> findByService_Provider(Utilisateur provider);
    List<Review> findByServiceId(Long serviceId);
    List<Review> findByClientId(Long clientId);

    @Query("SELECT r FROM Review r WHERE r.service.provider = :provider")
    List<Review> findByServiceProvider(@Param("provider") Utilisateur provider);
}
