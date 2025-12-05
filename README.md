# Kitchen Order Management System

A comprehensive Java-based simulation system for managing kitchen orders, tracking order lifecycle, and generating detailed reports. This system simulates real-world kitchen operations with concurrent order processing and intelligent shelf management.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
- [Installation](#installation)
- [Usage](#usage)
- [Configuration](#configuration)
- [Reports](#reports)
- [API Documentation](#api-documentation)
- [Troubleshooting](#troubleshooting)

## Overview

The Kitchen Order Management System simulates a commercial kitchen environment where:
- Orders are placed by customers
- Orders are stored on temperature-appropriate shelves
- Orders decay over time based on shelf life
- Customers pick up orders at random intervals
- Comprehensive reports track all kitchen activities

### Key Concepts

- **Orders**: Food items with specific temperature requirements (hot, cold, room)
- **Shelves**: Temperature-controlled storage areas
- **Order Decay**: Orders lose value over time based on shelf life
- **Action Ledger**: Complete audit trail of all kitchen activities

## Features

- **Concurrent Processing**: Multi-threaded order handling
- **Temperature Management**: Automatic shelf assignment based on order temperature
- **Real-time Reporting**: Live action tracking and Excel report generation
- **Order Lifecycle**: Complete order journey from placement to pickup
- **Automatic Decay**: Realistic order value degradation over time
- **Simulation Ready**: Built-in test data generation

## System Architecture

```
KitchenApp (Main)
    |
    +-- KitchenService (Core Logic)
    |   +-- Order Management
    |   +-- Shelf Management
    |   +-- Action Tracking
    |
    +-- Order Model
    |   +-- Temperature Types
    |   +-- Shelf Life
    |   +-- Value Decay
    |
    +-- Report Generator
        +-- Excel Reports
```

### Core Components

1. **KitchenApp**: Main application entry point
2. **KitchenService**: Business logic and order processing
3. **Order**: Data model representing food orders
4. **ExcelReportGenerator**: Reporting and analytics

## Installation

### Prerequisites

- Java JDK 11 or higher
- Maven 3.6+ or Gradle 6.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Step-by-Step Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/your-org/kitchen-order-system.git
   cd kitchen-order-system
   ```

2. **Build the Project**
   ```bash
   # Using Maven
   mvn clean compile
   
   # Using Gradle
   gradle build
   ```

3. **Run the Application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.kitchen.KitchenApp"
   ```

## Usage

### Basic Execution

Run the main class directly:

```java
// From your IDE: Run KitchenApp.main() method
// Or from command line:
java -cp target/classes com.kitchen.KitchenApp
```

### Sample Output

```
Starting Kitchen Order System...
Order order1 (Cheese Pizza) placed on hot shelf
Order order2 (Ice Cream) placed on cold shelf
Order order3 (Sandwich) placed on overflow shelf

==> Final Action Ledger ==
2024-01-15T10:30:00 - ORDER_PLACED: order1 (Cheese Pizza)
2024-01-15T10:30:01 - ORDER_PLACED: order2 (Ice Cream)
2024-01-15T10:30:05 - ORDER_PICKED_UP: order1 (Cheese Pizza)
2024-01-15T10:30:08 - ORDER_DISCARDED: order2 (Ice Cream) - Value decayed to 0

Excel report generated: kitchen_report_20240115_103015.xlsx
```

### Custom Order Creation

Modify test orders in `createTestOrders()` method:

```java
private static List<Order> createTestOrders() {
    List<Order> orders = new ArrayList<>();
    orders.add(new Order("order1", "Cheese Pizza", "hot", 10.0, 120));
    orders.add(new Order("order2", "Ice Cream", "cold", 5.0, 60));
    // Add more orders as needed
    return orders;
}
```

## Configuration

### Order Parameters

| Parameter | Type | Description | Example |
|-----------|------|-------------|---------|
| id | String | Unique order identifier | "order1" |
| name | String | Food item name | "Cheese Pizza" |
| temp | String | Temperature requirement | "hot", "cold", "room" |
| shelfLife | int | Maximum shelf life in seconds | 120 |
| decayRate | double | Value decay rate | 0.5 |

### Simulation Settings

| Setting | Default | Description |
|---------|---------|-------------|
| Order Placement Delay | 500ms | Time between order submissions |
| Pickup Delay Range | 4-8 seconds | Random customer arrival time |
| Executor Timeout | 30 seconds | Maximum simulation duration |

## Reports

### Generated Reports

The system automatically generates comprehensive reports:

1. **Excel Report** (`kitchen_report_YYYYMMDD_HHMMSS.xlsx`)
    - Complete action timeline
    - Order status changes
    - Value decay tracking
    - Shelf utilization statistics

2. **Console Output**
    - Real-time order processing
    - Final action ledger
    - System status messages

### Report Location

Reports are saved in: `target/reports/` directory

## API Documentation

### Main Classes

#### KitchenApp
Main application class coordinating the simulation.

**Key Methods:**
- `main(String[] args)` - Application entry point
- `createTestOrders()` - Generates sample order data
- `generateExcelReport(KitchenService)` - Creates Excel reports

#### KitchenService
Core service handling order management and business logic.

**Key Methods:**
- `placeOrder(Order order)` - Adds new order to kitchen
- `pickupOrder(String orderId)` - Processes order pickup
- `getActionLedger()` - Retrieves complete activity log

#### Order
Data model representing food orders.

**Properties:**
- `id`, `name`, `temperature`, `shelfLife`, `decayRate`

## Troubleshooting

### Common Issues

1. **"Cannot resolve symbol KitchenService"**
    - Ensure all dependencies are included
    - Check package imports in KitchenApp.java

2. **Executor not terminating**
    - Increase timeout in `performGracefulShutdown()`
    - Check for stuck threads in order processing

3. **Report generation failures**
    - Verify write permissions in target/reports/
    - Check Excel library dependencies

4. **Order not found during pickup**
    - Verify order IDs match between placement and pickup
    - Check order decay hasn't discarded the order

### Code Standards

- Follow Java naming conventions
- Include comprehensive JavaDocs 


**Happy Cooking!**