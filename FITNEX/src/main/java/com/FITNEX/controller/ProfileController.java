package com.FITNEX.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.FITNEX.model.User;
import com.FITNEX.service.UserService;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String profile(
            Model model,
            Authentication authentication) {

        if (authentication == null) {

            return "redirect:/auth/login";
        }

        String email;

        Object principal =
                authentication.getPrincipal();

        /* =========================
           GOOGLE LOGIN
        ========================= */

        if (principal instanceof OAuth2User oauthUser) {

            email =
                    oauthUser.getAttribute("email");
        }

        /* =========================
           NORMAL LOGIN
        ========================= */

        else {

            email =
                    authentication.getName();
        }

        User user =
                userService.findByEmail(email);

        if (user == null) {

            return "redirect:/auth/login";
        }

        model.addAttribute("user", user);

        model.addAttribute(
                "orders",

                user.getOrders() != null
                        ? user.getOrders()
                        : Collections.emptyList());

        model.addAttribute(
                "wishlist",

                user.getWishlistItems() != null
                        ? user.getWishlistItems()
                        : Collections.emptyList());

        model.addAttribute(
                "addresses",

                user.getAddresses() != null
                        ? user.getAddresses()
                        : Collections.emptyList());

        return "profile";
    }
}