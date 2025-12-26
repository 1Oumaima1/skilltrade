package com.skill.SkillTrade.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Conversation;
import com.skill.SkillTrade.entities.Message;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.ConversationRepository;
import com.skill.SkillTrade.repositories.MessageRepository;

@Service
public class ConversationService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    public List<Conversation> getUserConversations(Utilisateur user) {
        return conversationRepository.findByClientOrProvider(user);
    }

    public List<Conversation> getConversationsByUser(Utilisateur user) {
        return conversationRepository.findByClientOrProvider(user);
    }

    public Conversation getConversationById(Long id) {
        return conversationRepository.findById(id).orElse(null);
    }

    public Conversation getOrCreateConversation(Utilisateur client, Utilisateur provider, SkillService service) {
        Conversation existing = conversationRepository.findByClientAndProviderAndService(client, provider, service);
        if (existing != null) {
            return existing;
        }

        Conversation conversation = new Conversation();
        conversation.setClient(client);
        conversation.setProvider(provider);
        conversation.setService(service);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setLastMessageAt(LocalDateTime.now());

        return conversationRepository.save(conversation);
    }

    public Conversation save(Conversation conversation) {
        return conversationRepository.save(conversation);
    }

    public void updateLastMessageTime(Long conversationId) {
        Conversation conversation = getConversationById(conversationId);
        if (conversation != null) {
            conversation.setLastMessageAt(LocalDateTime.now());
            conversationRepository.save(conversation);
        }
    }

    public List<Message> getMessagesBetweenUsers(Long userId1, Long userId2) {
        // Find the conversation between the two users
        Conversation conversation = conversationRepository.findByUsers(userId1, userId2);
        if (conversation != null) {
            return messageRepository.findByConversationOrderByCreatedAtAsc(conversation);
        }
        return java.util.Collections.emptyList();
    }

    public int getUnreadMessagesCount(Utilisateur user) {
        List<Conversation> conversations = getConversationsByUser(user);
        int unreadCount = 0;
        for (Conversation conv : conversations) {
            List<Message> messages = messageRepository.findByConversationOrderByCreatedAtAsc(conv);
            for (Message message : messages) {
                if (!message.getSender().getId().equals(user.getId()) && !message.getIsRead()) {
                    unreadCount++;
                }
            }
        }
        return unreadCount;
    }
}
