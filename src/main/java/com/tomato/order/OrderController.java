package com.tomato.order;

import com.tomato.auth.entity.User;
import com.tomato.order.dto.CreateOrderRequest;
import com.tomato.order.dto.OrderResponse;
import com.tomato.order.dto.UpdateOrderStatusRequest;
import com.tomato.order.entity.OrderStatus;
import com.tomato.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication
    ){
        User user = (User)authentication.getPrincipal();
        return orderService.createOrder(request, user, idempotencyKey);
    }

    @PostMapping("/{orderId}/status")
    public OrderResponse changeOrderStatus(
            @PathVariable long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            Authentication authentication
    ){
        User user = (User) authentication.getPrincipal();
        return orderService.updateOrderStatus(orderId, request, user);
    }
}
