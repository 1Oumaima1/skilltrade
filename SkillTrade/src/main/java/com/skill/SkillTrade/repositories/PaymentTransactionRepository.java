package com.skill.SkillTrade.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Booking;
import com.skill.SkillTrade.entities.PaymentStatus;
import com.skill.SkillTrade.entities.PaymentTransaction;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    
    Optional<PaymentTransaction> findByTransactionId(String transactionId);
    
    List<PaymentTransaction> findByBooking(Booking booking);
    
    List<PaymentTransaction> findByStatus(PaymentStatus status);
    
    List<PaymentTransaction> findByBookingOrderByCreatedAtDesc(Booking booking);
}

