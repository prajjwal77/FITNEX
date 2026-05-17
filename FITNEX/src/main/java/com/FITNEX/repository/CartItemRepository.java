package com.FITNEX.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.FITNEX.model.Cart;
import com.FITNEX.model.CartItem;
import com.FITNEX.model.Product;
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProductAndSelectedSizeAndSelectedColor(
        Cart cart, Product product, String size, String color);
}
