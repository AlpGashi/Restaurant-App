package com.restaurant.repository;

import com.restaurant.model.TableAssignment;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TableAssignmentRepository extends JpaRepository<TableAssignment, Long> {
    
    // Find assignments by waiter
    List<TableAssignment> findByWaiter(User waiter);
    
    // Find assignment by table
    Optional<TableAssignment> findByTable(RestaurantTable table);
    
    // Check if table is already assigned
    boolean existsByTable(RestaurantTable table);
    
    // Delete assignments by waiter
    void deleteByWaiter(User waiter);
    
    // Find all assignments for a specific table
    Optional<TableAssignment> findByTableId(Long tableId);
}