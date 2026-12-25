package com.example.lab3.service;

import com.example.lab3.dto.OrderDto;
import com.example.lab3.dto.OrderItemDto;
import com.example.lab3.model.Order;
import com.example.lab3.model.OrderItem;
import com.example.lab3.model.Product;
import com.example.lab3.repository.OrderRepository;
import com.example.lab3.repository.ProductRepository;
import com.example.lab3.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    /**
     * Crée la commande et ses articles dans une seule transaction :
     * si un produit est introuvable, rien n'est enregistré.
     */
    @Transactional
    public OrderDto create(OrderDto dto, String username) {
        Order order = new Order();
        order.setUser(userRepo.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username)));
        for (OrderItemDto itemDto : dto.items()) {
            Product product = productRepo.findById(itemDto.productId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Product not found with id: " + itemDto.productId()));
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemDto.quantity());
            item.setOrder(order);
            order.getItems().add(item);
        }
        return toDto(orderRepo.save(order));
    }

    @Transactional(readOnly = true)
    public OrderDto getById(Long id, String username, boolean admin) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
        if (!admin && (order.getUser() == null || !order.getUser().getUsername().equals(username))) {
            throw new AccessDeniedException("Cette commande ne vous appartient pas");
        }
        return toDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findByUsername(String username) {
        return orderRepo.findByUserUsername(username).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> findAll() {
        return orderRepo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public void delete(Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
        orderRepo.delete(order);
    }

    private OrderDto toDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProduct().getId(), i.getQuantity()))
                .toList();
        return new OrderDto(order.getId(), order.getOrderDate(), items);
    }
}
