package com.kitchen;

import com.model.Order;
import com.model.Action;
import com.service.KitchenService;
import com.report.ExcelReportGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Main application class for the Kitchen Order System.
 * This class demonstrates the functionality of the kitchen service
 * by creating test orders, processing them, and generating reports.
 *
 * @author Kitchen System
 * @version 1.0
 */
public class KitchenApp {

    /**
     * Main entry point for the Kitchen Order System application.
     * Creates test orders, processes them through the kitchen service,
     * and generates an Excel report of all actions.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("Starting Kitchen Order System...");
        System.out.println("==========================================");

        KitchenService kitchen = new KitchenService();

        try {
            // Create test orders
            List<Order> testOrders = createTestOrders();
            System.out.printf("Created %d test orders%n", testOrders.size());

            // Process orders sequentially for reliable reporting
            System.out.println("\n--- PLACING ORDERS ---");
            for (Order order : testOrders) {
                kitchen.placeOrder(order);
                Thread.sleep(300);
            }

            // Small delay between placing and picking up orders
            Thread.sleep(1000);

            System.out.println("\n--- PICKING UP ORDERS ---");
            for (Order order : testOrders) {
                boolean success = kitchen.pickupOrder(order.getId());
                System.out.printf("Pickup %s for %s%n",
                        success ? "SUCCESS" : "FAILED", order.getName());
            }

            // Debug output
            System.out.println("\n=== DEBUG: ACTIONS ===");
            System.out.println("Total actions: " + kitchen.getActionLedger().size());
            kitchen.getActionLedger().forEach(action ->
                    System.out.printf("  %s: %s - %s%n",
                            action.getTimestamp(), action.getAction(), action.getTarget())
            );

            // Generate Excel Report with ALL data
            generateExcelReport(kitchen);

            System.out.println("\n==========================================");
            System.out.println("System finished successfully");

        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a list of test orders with different temperature requirements
     * and shelf lives. Orders are sorted by name for consistent display.
     *
     * @return List of test Order objects sorted by order ID
     */
    private static List<Order> createTestOrders() {
        List<Order> orders = new ArrayList<>();

        // Hot foods
        orders.add(new Order("order1", "Cheese Pizza", "hot", 12.99, 600L));
        orders.add(new Order("order2", "Chicken Soup", "hot", 8.50, 500L));

        // Cold foods
        orders.add(new Order("order3", "Ice Cream", "cold", 5.99, 300L));
        orders.add(new Order("order4", "Greek Salad", "cold", 9.75, 400L));

        // Room temperature foods
        orders.add(new Order("order5", "Club Sandwich", "room", 7.25, 450L));
        orders.add(new Order("order6", "Garlic Bread", "room", 4.50, 350L));

        // Sort orders by ID for consistent processing order
        orders.sort(Comparator.comparing(Order::getId));

        System.out.println("Test orders:");
        orders.forEach(order -> System.out.printf("  - %s: $%.2f, %ds%n",
                order.getName(), order.getPrice(), order.getShelfLife()));

        return orders;
    }

    /**
     * Generates an Excel report containing all kitchen actions.
     * The report includes order placements, pickups, and system metrics.
     * Report is saved with a timestamp in the filename.
     *
     * @param kitchen the KitchenService instance containing action data
     * @throws RuntimeException if report generation fails
     */
    private static void generateExcelReport(KitchenService kitchen) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String excelFilename = "target/reports/kitchen_report_" + timestamp + ".xlsx";

            System.out.println("\n=== GENERATING EXCEL REPORT ===");

            // Get the action ledger and create a modifiable copy for sorting
            List<Action> actions = new ArrayList<>(kitchen.getActionLedger());

            // Sort by timestamp for consistent ordering in the report
            actions.sort(Comparator.comparing(Action::getTimestamp));

            System.out.println("Sending " + actions.size() + " actions to Excel:");
            for (Action action : actions) {
                System.out.printf("  %s | %s | %s%n",
                        action.getAction(), action.getOrderId(), action.getTarget());
            }

            // Generate the Excel report
            ExcelReportGenerator.generateOrderReport(actions, excelFilename);

            System.out.println("Excel report generated: " + excelFilename);

        } catch (Exception e) {
            System.err.println("Failed to generate report: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Excel report generation failed", e);
        }
    }
}