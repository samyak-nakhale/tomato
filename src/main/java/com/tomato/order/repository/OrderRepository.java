package com.tomato.order.repository;

import com.tomato.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

//    @Query(value = "UPDATE orders SET status = :status WHERE id = :orderId", nativeQuery = true)
//    public Order updateOrderStatusByOrderId(long orderId, String status);
}
