package com.restaurant.repository;

import com.restaurant.model.Order;
import com.restaurant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by time range
    List<Order> findByOrderTimeBetween(LocalDateTime start, LocalDateTime end);
    
    // Find orders by table ID
    List<Order> findByRestaurantTableId(Long tableId);
    
    // Find orders by waiter
    List<Order> findByWaiter(User waiter);
    
    // Find orders by status
    List<Order> findByStatus(String status);
    
    // Count orders by status (using derived query method)
    long countByStatus(String status);
    
    // Find top trending products
    @Query("SELECT oi.product.name, SUM(oi.quantity) FROM Order o JOIN o.items oi WHERE o.orderTime BETWEEN :start AND :end GROUP BY oi.product.name ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopProducts(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    // Get total revenue for completed orders in date range
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'COMPLETED' AND o.orderTime BETWEEN :start AND :end")
    Double getTotalRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    // Get daily sales summary
    @Query("SELECT FUNCTION('DATE', o.orderTime) as date, COUNT(o), SUM(o.totalAmount) FROM Order o WHERE o.status = 'COMPLETED' AND o.orderTime BETWEEN :start AND :end GROUP BY FUNCTION('DATE', o.orderTime) ORDER BY date DESC")
    List<Object[]> getDailySalesSummary(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}