package com.FITNEX.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FITNEX.model.Cart;
import com.FITNEX.model.CartItem;
import com.FITNEX.model.Product;
import com.FITNEX.model.User;
import com.FITNEX.repository.CartItemRepository;
import com.FITNEX.repository.CartRepository;
import com.FITNEX.repository.ProductRepository;


@Service
public class CartService {

    @Autowired private CartRepository cartRepository;
    @Autowired private CartItemRepository cartItemRepository;
    @Autowired private ProductRepository productRepository;

    public Cart getCartByUser(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    @Transactional
    public void addToCart(User user, Long productId, int quantity, String size, String color) {
        Cart cart = getCartByUser(user);
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        Optional<CartItem> existing = cartItemRepository
            .findByCartAndProductAndSelectedSizeAndSelectedColor(cart, product, size, color);

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setSelectedSize(size);
            item.setSelectedColor(color);
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void removeFromCart(User user, Long itemId) {
        Cart cart = getCartByUser(user);
        cart.getItems().removeIf(item -> item.getId().equals(itemId));
        cartRepository.save(cart);
    }

    @Transactional
    public void updateQuantity(Long itemId, int quantity) {
        cartItemRepository.findById(itemId).ifPresent(item -> {
            if (quantity <= 0) {
                cartItemRepository.delete(item);
            } else {
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
        });
    }

    @Transactional
    public void clearCart(User user) {
        Cart cart = getCartByUser(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}
