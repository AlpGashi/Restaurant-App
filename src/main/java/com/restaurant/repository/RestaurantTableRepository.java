package com.restaurant.repository;

import com.restaurant.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    
    // Find table by table number (for uniqueness validation)
    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);
    
    // Find tables by status
    List<RestaurantTable> findByStatus(String status);
    
    // Find available tables ordered by table number
    List<RestaurantTable> findByStatusOrderByTableNumber(String status);
}