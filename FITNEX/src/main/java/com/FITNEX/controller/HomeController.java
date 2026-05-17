package com.FITNEX.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.FITNEX.service.ProductService;

@Controller
public class HomeController {

    @Autowired private ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("featuredProducts",
            productService.getAllActiveProducts().stream().limit(8).toList());
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam String keyword, Model model) {
        model.addAttribute("products", productService.searchProducts(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", productService.getAllCategories());
        return "shop";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/403";
    }
}