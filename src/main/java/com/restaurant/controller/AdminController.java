package com.restaurant.controller;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import com.restaurant.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RestaurantTableRepository tableRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private TableAssignmentRepository assignmentRepository;
    
    @Autowired
    private ReportService reportService;
    
    // Redirect based on role
    @GetMapping("/")
    public String home() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            User user = userRepository.findByUsername(auth.getName()).orElse(null);
            if (user != null && user.getRole().equals("ADMIN")) {
                return "redirect:/admin/dashboard";
            } else if (user != null && user.getRole().equals("WAITER")) {
                return "redirect:/waiter/dashboard";
            }
        }
        return "redirect:/login";
    }
    
    // ==================== ADMIN DASHBOARD ====================
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        Map<String, Long> trendingProducts = reportService.getTrendingProducts(LocalDateTime.now().minusDays(30), LocalDateTime.now());
        model.addAttribute("trendingProducts", trendingProducts);
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalTables", tableRepository.count());
        model.addAttribute("totalStaff", userRepository.findAll().stream().filter(u -> u.getRole().equals("WAITER")).count());
        
        BigDecimal totalRevenue = orderRepository.findAll().stream()
            .filter(o -> o.getStatus() != null && o.getStatus().equals("COMPLETED"))
            .map(Order::getTotalAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalRevenue", totalRevenue);
        
        model.addAttribute("view", "admin/dashboard");
        return "admin/layout";
    }
    
    // ==================== TABLE CRUD ====================
    @GetMapping("/admin/tables")
    public String manageTables(Model model) {
        model.addAttribute("tables", tableRepository.findAll());
        model.addAttribute("table", new RestaurantTable());
        model.addAttribute("view", "admin/tables");
        return "admin/layout";
    }
    
    @PostMapping("/admin/tables/save")
    public String saveTable(@ModelAttribute RestaurantTable table, RedirectAttributes redirectAttributes) {
        try {
            if (tableRepository.findByTableNumber(table.getTableNumber()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Table number " + table.getTableNumber() + " already exists!");
                return "redirect:/admin/tables";
            }
            tableRepository.save(table);
            redirectAttributes.addFlashAttribute("success", "Table saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving table: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }
    
    @GetMapping("/admin/tables/edit/{id}")
    @ResponseBody
    public RestaurantTable editTable(@PathVariable Long id) {
        return tableRepository.findById(id).orElse(null);
    }
    
    @PostMapping("/admin/tables/update/{id}")
    public String updateTable(@PathVariable Long id, @ModelAttribute RestaurantTable table, RedirectAttributes redirectAttributes) {
        try {
            Optional<RestaurantTable> existing = tableRepository.findByTableNumber(table.getTableNumber());
            if (existing.isPresent() && existing.get().getId() != id) {
                redirectAttributes.addFlashAttribute("error", "Table number " + table.getTableNumber() + " already exists!");
                return "redirect:/admin/tables";
            }
            table.setId(id);
            tableRepository.save(table);
            redirectAttributes.addFlashAttribute("success", "Table updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating table: " + e.getMessage());
        }
        return "redirect:/admin/tables";
    }
    
    @GetMapping("/admin/tables/delete/{id}")
    public String deleteTable(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tableRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Table deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete table that has existing orders!");
        }
        return "redirect:/admin/tables";
    }
    
    // ==================== TABLE DETAILS PAGE ====================
    @GetMapping("/admin/tables/{id}")
    public String tableDetails(@PathVariable Long id, Model model) {
        RestaurantTable table = tableRepository.findById(id).orElse(null);
        model.addAttribute("table", table);
        List<Order> orders = orderRepository.findByRestaurantTableId(id);
        model.addAttribute("orders", orders);
        model.addAttribute("view", "admin/table-details");
        return "admin/layout";
    }
    
    // ==================== ORDER DETAILS PAGE ====================
    @GetMapping("/admin/orders/{id}")
    public String orderDetails(@PathVariable Long id, Model model) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/admin/orders";
        }
        model.addAttribute("order", order);
        model.addAttribute("view", "admin/order-details");
        return "admin/layout";
    }
    
    // ==================== PRODUCT CRUD ====================
    @GetMapping("/admin/products")
    public String manageProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("product", new Product());
        model.addAttribute("view", "admin/products");
        return "admin/layout";
    }
    
    @PostMapping("/admin/products/save")
    public String saveProduct(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "Product saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
    
    @GetMapping("/admin/products/edit/{id}")
    @ResponseBody
    public Product editProduct(@PathVariable Long id) {
        return productRepository.findById(id).orElse(null);
    }
    
    @PostMapping("/admin/products/update/{id}")
    public String updateProduct(@PathVariable Long id, @ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            product.setId(id);
            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
    
    @GetMapping("/admin/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete product that has existing orders!");
        }
        return "redirect:/admin/products";
    }
    
    // ==================== STAFF CRUD WITH TABLE ASSIGNMENT ====================
    @GetMapping("/admin/staff")
    public String manageStaff(Model model) {
        model.addAttribute("staff", userRepository.findAll());
        model.addAttribute("user", new User());
        model.addAttribute("tables", tableRepository.findAll());
        model.addAttribute("assignments", assignmentRepository.findAll());
        model.addAttribute("view", "admin/staff");
        return "admin/layout";
    }
    
    @PostMapping("/admin/staff/save")
    public String saveStaff(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            System.out.println("Saving staff: " + user.getUsername());
            
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Username already exists!");
                return "redirect:/admin/staff";
            }
            
            user.setRole("WAITER");
            user.setPassword(user.getPassword());
            userRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "Staff saved successfully! Username: " + user.getUsername() + " | Password: " + user.getPassword());
        } catch (Exception e) {
            System.err.println("Error saving staff: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error saving staff: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
    
    @PostMapping("/admin/staff/assign-tables")
    public String assignTables(@RequestParam Long waiterId, @RequestParam List<Long> tableIds, RedirectAttributes redirectAttributes) {
        try {
            User waiter = userRepository.findById(waiterId).orElse(null);
            if (waiter != null) {
                List<TableAssignment> existing = assignmentRepository.findByWaiter(waiter);
                assignmentRepository.deleteAll(existing);
                
                for (Long tableId : tableIds) {
                    RestaurantTable table = tableRepository.findById(tableId).orElse(null);
                    if (table != null) {
                        if (assignmentRepository.existsByTable(table)) {
                            redirectAttributes.addFlashAttribute("error", "Table " + table.getTableNumber() + " is already assigned to another waiter!");
                            return "redirect:/admin/staff";
                        }
                        TableAssignment assignment = new TableAssignment();
                        assignment.setWaiter(waiter);
                        assignment.setTable(table);
                        assignmentRepository.save(assignment);
                    }
                }
                redirectAttributes.addFlashAttribute("success", "Tables assigned successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error assigning tables: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
    
    @GetMapping("/admin/staff/unassign/{id}")
    public String unassignTable(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            assignmentRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Table unassigned successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error unassigning table: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
    
    @GetMapping("/admin/staff/edit/{id}")
    @ResponseBody
    public User editStaff(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    @PostMapping("/admin/staff/update/{id}")
    public String updateStaff(@PathVariable Long id, @ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            User existingUser = userRepository.findById(id).orElse(null);
            if (existingUser != null) {
                existingUser.setFullName(user.getFullName());
                existingUser.setEmail(user.getEmail());
                if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                    existingUser.setPassword(user.getPassword());
                }
                userRepository.save(existingUser);
                redirectAttributes.addFlashAttribute("success", "Staff updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating staff: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
    
    @GetMapping("/admin/staff/delete/{id}")
    public String deleteStaff(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findById(id).orElse(null);
            if (user != null && user.getRole().equals("ADMIN")) {
                redirectAttributes.addFlashAttribute("error", "Cannot delete admin user!");
                return "redirect:/admin/staff";
            }
            userRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Staff deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting staff: " + e.getMessage());
        }
        return "redirect:/admin/staff";
    }
    
    // ==================== ORDER MANAGEMENT ====================
    @GetMapping("/admin/orders")
    public String viewOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        model.addAttribute("view", "admin/orders");
        return "admin/layout";
    }
    
    @PostMapping("/admin/orders/update-status/{id}")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(id).orElse(null);
            if (order != null) {
                order.setStatus(status);
                orderRepository.save(order);
                redirectAttributes.addFlashAttribute("success", "Order status updated!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating order: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }
    
    @GetMapping("/admin/orders/receipt/{id}")
    @ResponseBody
    public Map<String, Object> generateReceipt(@PathVariable Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            return Map.of(
                "order", order,
                "items", order.getItems(),
                "date", order.getOrderTime() != null ? order.getOrderTime().toString() : LocalDateTime.now().toString()
            );
        }
        return Map.of("error", "Order not found");
    }
    
    // ==================== WAITER ORDER UPDATE ENDPOINT ====================
    @PostMapping("/waiter/orders/update/{id}")
    @ResponseBody
    public Map<String, Object> updateOrder(@PathVariable Long id, @RequestBody Map<String, Object> updateData) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderRepository.findById(id).orElse(null);
            if (order == null) {
                response.put("success", false);
                response.put("error", "Order not found");
                return response;
            }
            
            // Update basic info
            order.setStatus((String) updateData.get("status"));
            order.setCustomerName((String) updateData.get("customerName"));
            order.setSpecialInstructions((String) updateData.get("specialInstructions"));
            
            // Handle items
            List<Map<String, Object>> items = (List<Map<String, Object>>) updateData.get("items");
            
            // Remove items that are not in the new list
            List<Long> keepItemIds = new ArrayList<>();
            for (Map<String, Object> itemData : items) {
                if (itemData.get("id") != null && !itemData.get("id").toString().startsWith("temp_")) {
                    keepItemIds.add(Long.parseLong(itemData.get("id").toString()));
                }
            }
            
            // Delete items not in keep list
            order.getItems().removeIf(item -> !keepItemIds.contains(item.getId()));
            
            // Update existing items and add new ones
            for (Map<String, Object> itemData : items) {
                Long productId = Long.parseLong(itemData.get("productId").toString());
                Integer quantity = (Integer) itemData.get("quantity");
                Product product = productRepository.findById(productId).orElse(null);
                
                if (product == null) continue;
                
                if (itemData.get("id") == null || itemData.get("id").toString().startsWith("temp_")) {
                    // New item
                    OrderItem newItem = new OrderItem();
                    newItem.setOrder(order);
                    newItem.setProduct(product);
                    newItem.setQuantity(quantity);
                    order.getItems().add(newItem);
                } else {
                    // Existing item - update quantity
                    Long itemId = Long.parseLong(itemData.get("id").toString());
                    OrderItem existingItem = order.getItems().stream()
                        .filter(i -> i.getId().equals(itemId))
                        .findFirst()
                        .orElse(null);
                    if (existingItem != null) {
                        existingItem.setQuantity(quantity);
                    }
                }
            }
            
            order.calculateTotal();
            orderRepository.save(order);
            
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            e.printStackTrace();
        }
        return response;
    }
    
    // ==================== WAITER CONTROLLER ====================
    @GetMapping("/waiter/dashboard")
    public String waiterDashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User waiter = userRepository.findByUsername(auth.getName()).orElse(null);
        
        if (waiter == null) {
            return "redirect:/login";
        }
        
        List<TableAssignment> assignments = assignmentRepository.findByWaiter(waiter);
        List<RestaurantTable> assignedTables = assignments.stream()
            .map(TableAssignment::getTable)
            .collect(Collectors.toList());
        
        List<Order> orders = orderRepository.findByWaiter(waiter);
        
        model.addAttribute("assignedTables", assignedTables);
        model.addAttribute("orders", orders);
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("view", "waiter/dashboard");
        return "waiter/layout";
    }
    
    @GetMapping("/waiter/tables/{id}")
    public String waiterTableDetails(@PathVariable Long id, Model model) {
        RestaurantTable table = tableRepository.findById(id).orElse(null);
        List<Order> orders = orderRepository.findByRestaurantTableId(id);
        
        model.addAttribute("table", table);
        model.addAttribute("orders", orders);
        model.addAttribute("view", "waiter/table-details");
        return "waiter/layout";
    }
    
    @GetMapping("/waiter/orders/{id}")
    public String waiterOrderDetails(@PathVariable Long id, Model model) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/waiter/dashboard";
        }
        model.addAttribute("order", order);
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("view", "waiter/order-details");
        return "waiter/layout";
    }
    
    @PostMapping("/waiter/orders/create")
    public String createOrder(@RequestParam Long tableId, 
                              @RequestParam String customerName, 
                              @RequestParam(required = false) String specialInstructions,
                              @RequestParam List<Long> productIds, 
                              @RequestParam List<Integer> quantities,
                              RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User waiter = userRepository.findByUsername(auth.getName()).orElse(null);
            
            if (waiter == null) {
                redirectAttributes.addFlashAttribute("error", "Waiter not found!");
                return "redirect:/waiter/dashboard";
            }
            
            Order order = new Order();
            order.setRestaurantTable(tableRepository.findById(tableId).orElse(null));
            order.setWaiter(waiter);
            order.setCustomerName(customerName);
            order.setSpecialInstructions(specialInstructions);
            order.setOrderTime(LocalDateTime.now());
            order.setStatus("PENDING");
            order.setTotalAmount(BigDecimal.ZERO);
            
            orderRepository.save(order);
            
            // Add items
            for (int i = 0; i < productIds.size(); i++) {
                Product product = productRepository.findById(productIds.get(i)).orElse(null);
                if (product != null && quantities.get(i) > 0) {
                    OrderItem item = new OrderItem();
                    item.setOrder(order);
                    item.setProduct(product);
                    item.setQuantity(quantities.get(i));
                    order.getItems().add(item);
                }
            }
            order.calculateTotal();
            orderRepository.save(order);
            
            redirectAttributes.addFlashAttribute("success", "Order created successfully!");
        } catch (Exception e) {
            System.err.println("Error creating order: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error creating order: " + e.getMessage());
        }
        return "redirect:/waiter/dashboard";
    }
    
    @GetMapping("/waiter/orders/receipt/{id}")
    @ResponseBody
    public Map<String, Object> waiterGenerateReceipt(@PathVariable Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            return Map.of(
                "order", order,
                "items", order.getItems(),
                "date", order.getOrderTime() != null ? order.getOrderTime().toString() : LocalDateTime.now().toString()
            );
        }
        return Map.of("error", "Order not found");
    }
}