package com.FITNEX.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FITNEX.model.Cart;
import com.FITNEX.model.CartItem;
import com.FITNEX.model.Order;
import com.FITNEX.model.OrderItem;
import com.FITNEX.model.User;
import com.FITNEX.repository.OrderRepository;


@Service
public class OrderService {

    @Autowired private OrderRepository orderRepository;
    @Autowired private CartService cartService;

    @Transactional
    public Order placeOrder(User user, Cart cart, String address,
                            String city, String state, String pincode, String paymentMethod) {
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(address);
        order.setShippingCity(city);
        order.setShippingState(state);
        order.setShippingPincode(pincode);
        order.setPaymentMethod(paymentMethod);
        order.setTotalAmount(cart.getTotalPrice());
        order.setStatus(Order.OrderStatus.CONFIRMED);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(cartItem.getProduct());
            oi.setQuantity(cartItem.getQuantity());
            oi.setPrice(cartItem.getProduct().getPrice());
            oi.setSelectedSize(cartItem.getSelectedSize());
            oi.setSelectedColor(cartItem.getSelectedColor());
            orderItems.add(oi);
        }
        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        cartService.clearCart(user);
        return savedOrder;
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
        });
    }
}
