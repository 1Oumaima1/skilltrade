package com.skill.SkillTrade.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.ContactMessage;
import com.skill.SkillTrade.repositories.ContactMessageRepository;

@Service
public class ContactService {
    
    private final ContactMessageRepository contactMessageRepository;
    
    public ContactService(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }
    
    public ContactMessage saveContactMessage(String name, String email, String subject, String message) {
        ContactMessage contactMessage = new ContactMessage(null, name, email, subject, message, LocalDateTime.now(), false);
        return contactMessageRepository.save(contactMessage);
    }
}









