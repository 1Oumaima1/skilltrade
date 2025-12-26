package com.skill.SkillTrade.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.services.CategoryService;
import com.skill.SkillTrade.services.ServiceService;

@Controller
@RequestMapping("/services")
public class ServController {
	
	private static final Logger logger = LoggerFactory.getLogger(ServController.class);
	
	private final ServiceService serviceService;
	private final CategoryService categoryService;
	
	public ServController(ServiceService serviceService, CategoryService categoryService) {
		this.serviceService = serviceService;
		this.categoryService = categoryService;
	}
	
	@GetMapping("/services")
	public String listServices(@RequestParam(required = false) Long categoryId,
	                          @RequestParam(required = false) String location,
	                          @RequestParam(required = false) Double minPrice,
	                          @RequestParam(required = false) Double maxPrice,
	                          @RequestParam(required = false) Double minRating,
	                          Model model) {
		List<SkillService> services;
		
		if (categoryId != null || location != null || minPrice != null || maxPrice != null || minRating != null) {
			services = serviceService.searchServices(categoryId, location, minPrice, maxPrice, minRating);
		} else {
			services = serviceService.getAllActiveServices();
		}
		
		model.addAttribute("services", services);
		model.addAttribute("categories", categoryService.getAllCategories());
		model.addAttribute("selectedCategory", categoryId);
		model.addAttribute("selectedLocation", location);
		model.addAttribute("selectedMinPrice", minPrice);
		model.addAttribute("selectedMaxPrice", maxPrice);
		model.addAttribute("selectedMinRating", minRating);
		return "services/list";
	}
}
