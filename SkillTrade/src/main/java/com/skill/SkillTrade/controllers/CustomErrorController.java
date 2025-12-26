package com.skill.SkillTrade.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomErrorController.class);
    
    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object requestUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                model.addAttribute("errorCode", "404");
                model.addAttribute("errorMessage", "Page non trouvée");
                return "error/404";
            } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                model.addAttribute("errorCode", "500");
                model.addAttribute("errorMessage", "Erreur interne du serveur");
                
                // Logger l'erreur pour le diagnostic
                if (exception != null) {
                    Throwable throwable = (Throwable) exception;
                    logger.error("Error 500 - Request URI: {}", requestUri, throwable);
                    model.addAttribute("exception", throwable.getClass().getName());
                    model.addAttribute("exceptionMessage", throwable.getMessage());
                } else {
                    logger.error("Error 500 - Request URI: {}, Message: {}", requestUri, message);
                }
                
                return "error/500";
            } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                model.addAttribute("errorCode", "403");
                model.addAttribute("errorMessage", "Accès refusé");
                return "error/403";
            }
        }
        
        model.addAttribute("errorCode", status != null ? status.toString() : "Erreur");
        model.addAttribute("errorMessage", message != null ? message.toString() : "Une erreur est survenue");
        return "error/error";
    }
}

