package com.tomato.order.service;

import com.tomato.auth.entity.Role;
import com.tomato.auth.entity.User;
import com.tomato.exceptions.AccessDeniedException;
import com.tomato.order.dto.CreateOrderRequest;
import com.tomato.order.dto.OrderItemResponse;
import com.tomato.order.dto.OrderResponse;
import com.tomato.order.dto.UpdateOrderStatusRequest;
import com.tomato.order.entity.IdempotencyRecord;
import com.tomato.order.entity.Order;
import com.tomato.order.entity.OrderStatus;
import com.tomato.order.repository.IdempotencyRecordRepository;
import com.tomato.order.repository.OrderRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {
    private final OrderCreationService orderCreationService;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final IdempotencyLookupService idempotencyLookupService;
    private final OrderRepository orderRepository;
    private final RequestHashService requestHashService;

    public OrderService(
            OrderCreationService orderCreationService,
            IdempotencyRecordRepository idempotencyRecordRepository,
            IdempotencyLookupService idempotencyLookupService,
            OrderRepository orderRepository,
            RequestHashService requestHashService
    ){
        this.orderCreationService = orderCreationService;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.idempotencyLookupService = idempotencyLookupService;
        this.orderRepository = orderRepository;
        this.requestHashService = requestHashService;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, User user, String idempotencyKey){
        String requestHash = requestHashService.generateHash(request);

        IdempotencyRecord existingRecord = idempotencyRecordRepository.findByUserIdAndIdempotencyKey(user.getId(), idempotencyKey);
        if(existingRecord != null){
            if(!existingRecord.getRequestHash().equals(requestHash)){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key used with different request"
                );
            }
            return mapToOrderResponse(existingRecord.getOrder());
        }

        try{
            return orderCreationService.createOrder(request, user, idempotencyKey, requestHash);
        } catch (DataIntegrityViolationException ex){
            IdempotencyRecord record = idempotencyLookupService.findRecord(user.getId(), idempotencyKey);
            if(record != null){
                if(!record.getRequestHash().equals(requestHash)){
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Idempotency key used with different request"
                    );
                }
                return mapToOrderResponse(record.getOrder());
            }
            throw ex;
        }

    }

    @Transactional
    public OrderResponse updateOrderStatus(long orderId, UpdateOrderStatusRequest request, User user){
        Order order = orderRepository.findById(orderId).orElse(null);
        if(order == null) throw new RuntimeException("Order not found");

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if(newStatus == OrderStatus.CANCELLED){
            validateCancellation(order, user);
        }
        else {
            validateStatusTransition(currentStatus, newStatus);
            if (currentStatus == OrderStatus.PLACED || currentStatus == OrderStatus.ACCEPTED) {
                // Only the restaurant owner can update these statuses.
                if (user.getRole() != Role.RESTAURANT) {
                    throw new AccessDeniedException("Only restaurants can update this order");
                }

                if (!order.getRestaurant().getUser().getId().equals(user.getId())) {
                    throw new AccessDeniedException("You do not own this restaurant");
                }
            } else if (currentStatus == OrderStatus.READY || currentStatus == OrderStatus.PICKED_UP) {
                if (user.getRole() != Role.RIDER) {
                    throw new AccessDeniedException("Only riders can update this order");
                }
                if (order.getRider() == null || !order.getRider().getUser().getId().equals(user.getId())) {
                    throw new AccessDeniedException("You are not assigned to this order");
                }
            } else {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This order cannot be updated from its current status"
                );
            }
        }
        order.setStatus(newStatus);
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

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus){
        boolean validTransition = switch (currentStatus){
            case PLACED -> newStatus == OrderStatus.ACCEPTED;
            case ACCEPTED -> newStatus == OrderStatus.READY;
            case READY -> newStatus == OrderStatus.PICKED_UP;
            case PICKED_UP -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };

        if(!validTransition && newStatus != OrderStatus.CANCELLED){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order transition from: " + currentStatus + " -> " + newStatus
            );
        }
    }

    private void validateCancellation(Order order, User user){
        if(order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.PLACED){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order cannot be cancelled at this stage"
            );
        }

        boolean isCustomer = order.getUser().getId().equals(user.getId());
        boolean isRestaurant = order.getRestaurant().getUser().getId().equals(user.getId());

        if(!isCustomer && !isRestaurant){
            throw new AccessDeniedException("You are not authorized to cancel this order");
        }
    }
}
