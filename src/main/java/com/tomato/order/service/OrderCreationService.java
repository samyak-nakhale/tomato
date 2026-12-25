package com.tomato.order.service;

import com.tomato.auth.entity.User;
import com.tomato.order.dto.CreateOrderRequest;
import com.tomato.order.dto.OrderItemRequest;
import com.tomato.order.dto.OrderItemResponse;
import com.tomato.order.dto.OrderResponse;
import com.tomato.order.entity.IdempotencyRecord;
import com.tomato.order.entity.Order;
import com.tomato.order.entity.OrderItem;
import com.tomato.order.entity.OrderStatus;
import com.tomato.order.repository.IdempotencyRecordRepository;
import com.tomato.order.repository.OrderRepository;
import com.tomato.restaurant.entity.MenuItem;
import com.tomato.restaurant.entity.Restaurant;
import com.tomato.restaurant.repository.MenuItemRepository;
import com.tomato.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class OrderCreationService {
    private final OrderRepository orderRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderCreationService(OrderRepository orderRepository, IdempotencyRecordRepository idempotencyRecordRepository, RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository){
        this.orderRepository = orderRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, User user, String idempotencyKey, String requestHash){
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId()).orElse(null);
        if(restaurant == null) throw new RuntimeException("Restaurant doesn't exist");

        Order order = new Order();
        order.setUser(user);
        order.setRestaurant(restaurant);
        order.setRider(null);
        order.setStatus(OrderStatus.PLACED);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for(OrderItemRequest orderItemRequest: request.getItems()){
            MenuItem menuItem = menuItemRepository.findById(orderItemRequest.getMenuItemId()).orElseThrow(()-> new RuntimeException("Menu item_id doesn't exist"));

            if(!Objects.equals(menuItem.getRestaurant().getId(), request.getRestaurantId())){
                throw new RuntimeException("Menu Item doesn't belong to this restaurant");
            }

            if(!menuItem.isAvailable()) throw new RuntimeException("Menu Item isn't available");

            OrderItem orderItem = new OrderItem();
            orderItem.setItemName(menuItem.getName());
            orderItem.setQuantity(orderItemRequest.getQuantity());
            orderItem.setUnitPrice(menuItem.getPrice());
            orderItem.setSubtotal(orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItemRequest.getQuantity())));
            orderItem.setMenuItem(menuItem);
            orderItem.setOrder(order);

            totalAmount = totalAmount.add(menuItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));

            order.getItems().add(orderItem);


        }
        order.setTotalAmount(totalAmount);
        orderRepository.save(order);

        IdempotencyRecord record = new IdempotencyRecord();
        record.setUser(user);
        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);
        record.setOrder(order);

        idempotencyRecordRepository.save(record);

        return mapToOrderResponse(order);
    }

    private OrderResponse mapToOrderResponse(Order order){
        List<OrderItemResponse> orderItemResponseList = order.getItems().stream().map(orderItem -> {
            return new OrderItemResponse(orderItem.getItemName(), orderItem.getUnitPrice(), orderItem.getQuantity(), orderItem.getSubtotal());
        }).toList();

        return new OrderResponse(
                order.getStatus(), order.getTotalAmount(), order.getCreatedAt(), orderItemResponseList
        );
    }
}
