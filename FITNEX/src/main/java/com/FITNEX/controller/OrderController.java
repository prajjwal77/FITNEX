package com.FITNEX.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.FITNEX.model.Cart;
import com.FITNEX.model.Order;
import com.FITNEX.model.User;
import com.FITNEX.service.CartService;
import com.FITNEX.service.OrderService;
import com.FITNEX.service.UserService;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserService userService;

    private User getUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername());
    }

    @GetMapping
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        model.addAttribute("orders", orderService.getUserOrders(user));
        return "orders";
    }

    @GetMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        Cart cart = cartService.getCartByUser(user);
        if (cart.getItems().isEmpty()) return "redirect:/cart";
        model.addAttribute("cart", cart);
        model.addAttribute("user", user);
        return "checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam String address,
                             @RequestParam String city,
                             @RequestParam String state,
                             @RequestParam String pincode,
                             @RequestParam String paymentMethod,
                             RedirectAttributes redirectAttributes) {
        User user = getUser(userDetails);
        Cart cart = cartService.getCartByUser(user);
        Order order = orderService.placeOrder(user, cart, address, city, state, pincode, paymentMethod);
        redirectAttributes.addFlashAttribute("success",
            "Order #" + order.getId() + " placed successfully!");
        return "redirect:/orders";
    }
}