package com.FITNEX.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.FITNEX.service.ProductService;

@Controller
public class ProductController {

    @Autowired private ProductService productService;

    @GetMapping("/shop")
    public String shop(@RequestParam(required = false) Long categoryId, Model model) {
        if (categoryId != null) {
            model.addAttribute("products", productService.getProductsByCategory(categoryId));
            model.addAttribute("selectedCategoryId", categoryId);
        } else {
            model.addAttribute("products", productService.getAllActiveProducts());
        }
        model.addAttribute("categories", productService.getAllCategories());
        return "shop";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        productService.getProductById(id).ifPresent(p -> {
            model.addAttribute("product", p);
            // Related products (same category)
            model.addAttribute("related",
                productService.getProductsByCategory(p.getCategory().getId())
                    .stream().filter(rp -> !rp.getId().equals(id)).limit(4).toList());
        });
        return "product-detail";
    }
}
