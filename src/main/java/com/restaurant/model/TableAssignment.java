package com.restaurant.model;

import jakarta.persistence.*;

@Entity
@Table(name = "table_assignments", uniqueConstraints = @UniqueConstraint(columnNames = "table_id"))
public class TableAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "waiter_id", nullable = false)
    private User waiter;
    
    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false, unique = true)
    private RestaurantTable table;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getWaiter() { return waiter; }
    public void setWaiter(User waiter) { this.waiter = waiter; }
    public RestaurantTable getTable() { return table; }
    public void setTable(RestaurantTable table) { this.table = table; }
}