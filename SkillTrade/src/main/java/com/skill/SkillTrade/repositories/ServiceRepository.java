package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Category;
import com.skill.SkillTrade.entities.ServiceStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface ServiceRepository extends JpaRepository<SkillService, Long> {
    List<SkillService> findByProvider(Utilisateur provider);
    List<SkillService> findByCategory(Category category);
    List<SkillService> findByLocation(String location);
    List<SkillService> findByStatus(ServiceStatus status);

    @Query("SELECT s FROM SkillService s WHERE s.status = :status AND " +
           "(:category IS NULL OR s.category = :category) AND " +
           "(:location IS NULL OR s.location LIKE %:location%) AND " +
           "(:minPrice IS NULL OR s.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR s.price <= :maxPrice) AND " +
           "(:minRating IS NULL OR s.averageRating >= :minRating)")
    List<SkillService> searchServices(
        @Param("status") ServiceStatus status,
        @Param("category") Category category,
        @Param("location") String location,
        @Param("minPrice") Double minPrice,
        @Param("maxPrice") Double maxPrice,
        @Param("minRating") Double minRating
    );

    @Query("SELECT s FROM SkillService s WHERE s.status = :status ORDER BY s.averageRating DESC, s.views DESC")
    List<SkillService> findRecommendedServices(@Param("status") ServiceStatus status);
}

