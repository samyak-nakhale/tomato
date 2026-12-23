package com.tomato.restaurant.repository;

import com.tomato.restaurant.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    @Query(value = "SELECT * FROM menu_items WHERE restaurant_id = :restaurantId", nativeQuery = true)
    List<MenuItem> findAllMenuItemsByRestId(long restaurantId);
}
