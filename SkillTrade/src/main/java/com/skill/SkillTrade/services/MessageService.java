package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Conversation;
import com.skill.SkillTrade.entities.Message;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.MessageRepository;

@Service
public class MessageService {
    
    private final MessageRepository messageRepository;
    private final ConversationService conversationService;
    
    public MessageService(MessageRepository messageRepository, ConversationService conversationService) {
        this.messageRepository = messageRepository;
        this.conversationService = conversationService;
    }
    
    public Message sendMessage(Long conversationId, Utilisateur sender, String content) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            return null;
        }
        
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        message.setIsRead(false);
        
        Message savedMessage = messageRepository.save(message);
        conversationService.updateLastMessageTime(conversationId);
        
        return savedMessage;
    }
    
    public List<Message> getMessagesByConversation(Long conversationId) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            return List.of();
        }
        return messageRepository.findByConversationOrderByCreatedAtAsc(conversation);
    }
    
    public void markMessagesAsRead(Long conversationId, Utilisateur user) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            return;
        }
        
        List<Message> unreadMessages = messageRepository.findByConversationAndIsReadFalse(conversation);
        for (Message message : unreadMessages) {
            if (!message.getSender().getId().equals(user.getId())) {
                message.setIsRead(true);
                messageRepository.save(message);
            }
        }
    }
    
    public Long getUnreadMessageCount(Long conversationId, Utilisateur user) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            return 0L;
        }
        
        return messageRepository.findByConversationAndIsReadFalse(conversation)
            .stream()
            .filter(msg -> !msg.getSender().getId().equals(user.getId()))
            .count();
    }
}
