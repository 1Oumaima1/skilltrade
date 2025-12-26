package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.BookingStatus;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByClient(Utilisateur client);
    List<Booking> findByService_Provider(Utilisateur provider);
    List<Booking> findByClientAndStatus(Utilisateur client, BookingStatus status);
    List<Booking> findByService_ProviderAndStatus(Utilisateur provider, BookingStatus status);
    List<Booking> findByService(SkillService service);
}
