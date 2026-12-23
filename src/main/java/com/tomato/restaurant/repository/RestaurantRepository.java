package com.tomato.restaurant.repository;

import com.tomato.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    @Query(value = "SELECT * FROM restaurants WHERE user_id = :userId", nativeQuery = true)
    Restaurant findByUserId(long userId);


}
