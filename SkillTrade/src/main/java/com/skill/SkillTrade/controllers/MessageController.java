package com.skill.SkillTrade.controllers;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.entities.Conversation;
import com.skill.SkillTrade.entities.Message;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.ConversationService;
import com.skill.SkillTrade.services.MessageService;
import com.skill.SkillTrade.services.ServiceService;

@Controller
@RequestMapping("/messages")
public class MessageController {
    
    private final MessageService messageService;
    private final ConversationService conversationService;
    private final ServiceService serviceService;
    private final UtilisateurRepository utilisateurRepository;
    
    public MessageController(MessageService messageService, ConversationService conversationService,
                            ServiceService serviceService, UtilisateurRepository utilisateurRepository) {
        this.messageService = messageService;
        this.conversationService = conversationService;
        this.serviceService = serviceService;
        this.utilisateurRepository = utilisateurRepository;
    }
    
    @GetMapping
    public String conversations(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        List<Conversation> conversations = conversationService.getUserConversations(user);
        model.addAttribute("conversations", conversations);
        model.addAttribute("currentUser", user);
        return "messages/list";
    }
    
    @GetMapping("/{id}")
    public String viewConversation(@PathVariable Long id, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        Conversation conversation = conversationService.getConversationById(id);
        
        if (conversation == null || 
            (!conversation.getClient().getId().equals(user.getId()) && 
             !conversation.getProvider().getId().equals(user.getId()))) {
            return "redirect:/messages";
        }
        
        List<Message> messages = messageService.getMessagesByConversation(id);
        messageService.markMessagesAsRead(id, user);
        
        model.addAttribute("conversation", conversation);
        model.addAttribute("messages", messages);
        model.addAttribute("currentUser", user);
        return "messages/chat";
    }
    
    @PostMapping("/{id}/send")
    public String sendMessage(@PathVariable Long id, @RequestParam String content) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        messageService.sendMessage(id, user, content);
        
        return "redirect:/messages/" + id;
    }
    
    @GetMapping("/{id}/new")
    public org.springframework.http.ResponseEntity<?> getNewMessages(
            @PathVariable Long id,
            @RequestParam(required = false) Long lastMessageId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).build();
        }
        
        Utilisateur user = utilisateurRepository.findByEmail(auth.getName());
        Conversation conversation = conversationService.getConversationById(id);
        
        if (conversation == null || 
            (!conversation.getClient().getId().equals(user.getId()) && 
             !conversation.getProvider().getId().equals(user.getId()))) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }
        
        java.util.List<Message> messages = messageService.getMessagesByConversation(id);
        
        // Filtrer les nouveaux messages si lastMessageId est fourni
        if (lastMessageId != null) {
            messages = messages.stream()
                .filter(msg -> msg.getId() > lastMessageId)
                .collect(java.util.stream.Collectors.toList());
        }
        
        return org.springframework.http.ResponseEntity.ok(messages);
    }
    
    @PostMapping("/create")
    public String createConversation(@RequestParam Long serviceId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }
        
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName());
        SkillService service = serviceService.getServiceById(serviceId);
        
        if (client == null || service == null) {
            return "redirect:/";
        }
        
        Conversation conversation = conversationService.getOrCreateConversation(
            client, service.getProvider(), service);
        
        return "redirect:/messages/" + conversation.getId();
    }
}
