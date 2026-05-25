# Restaurant Management System

A full-featured restaurant management system with admin and waiter panels, built with Spring Boot, MySQL, Thymeleaf, and Tailwind CSS.

## Features

### Admin Panel
- Dashboard with revenue statistics and trending products graph
- CRUD operations for Restaurant Tables
- CRUD operations for Products/Menu Items
- CRUD operations for Staff (Waiters)
- Table assignment to waiters (no overlapping)
- View all orders with status management
- Order details page with item management
- Dark mode toggle

### Waiter Panel
- View assigned tables only
- Create new orders for assigned tables
- Add/remove items from orders
- Update order status (if not completed)
- Download receipts as PDF

## Tech Stack

- **Backend:** Spring Boot 3.1.0, Spring Security, Spring Data JPA
- **Database:** MySQL 8.0
- **Frontend:** Thymeleaf, Tailwind CSS, Chart.js, html2pdf.js
- **Build Tool:** Maven

## Prerequisites

- Java 17 or higher
- MySQL 8.0
- Maven
## Database Setup

1. **Install MySQL** if you haven't already
   - Download from: https://dev.mysql.com/downloads/
   - Or use XAMPP (includes MySQL)

2. **Create the database** by running the SQL script:
   ```bash
   mysql -u root -p < database.sql
## Setup Instructions

### 1. Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/restaurant-management-system.git
cd restaurant-management-system