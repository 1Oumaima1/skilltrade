package com.skill.SkillTrade.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.services.CategoryService;
import com.skill.SkillTrade.services.ServiceService;

@Controller
@RequestMapping("/categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    private final ServiceService serviceService;
    
    public CategoryController(CategoryService categoryService, ServiceService serviceService) {
        this.categoryService = categoryService;
        this.serviceService = serviceService;
    }
    
    @GetMapping
    public String allCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "categories/list";
    }

    @GetMapping("/list")
    public String listCategories(Model model) {
        return allCategories(model);
    }
    
    @GetMapping("/{id}")
    public String categoryServices(@PathVariable Long id,
                                   @RequestParam(required = false) String keyword,
                                   Model model) {
        var category = categoryService.getCategoryById(id);
        if (category == null) {
            return "redirect:/categories";
        }
        model.addAttribute("category", category);
        
        var services = serviceService.getAllActiveServices().stream()
            .filter(s -> s.getCategory() != null && s.getCategory().getId().equals(id))
            .filter(s -> keyword == null || keyword.isEmpty() || 
                       s.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                       s.getDescription().toLowerCase().contains(keyword.toLowerCase()))
            .toList();
        
        model.addAttribute("services", services);
        model.addAttribute("keyword", keyword);
        return "categories/services";
    }
}

