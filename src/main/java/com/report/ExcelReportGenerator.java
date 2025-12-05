package com.report;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import com.model.Action;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ExcelReportGenerator is responsible for creating comprehensive Excel reports
 * from kitchen order system actions. It generates multiple sheets with detailed
 * analytics, performance metrics, and order timelines.
 *
 * <p>The report includes:
 * <ul>
 *   <li>Executive Dashboard with key performance indicators</li>
 *   <li>Order Timeline with chronological order processing</li>
 *   <li>Menu Performance analysis by item</li>
 *   <li>Kitchen Analytics with system-wide metrics</li>
 * </ul>
 *
 * @author Kitchen System
 * @version 1.0
 */
public class ExcelReportGenerator {

    /**
     * Generates a comprehensive Excel report from kitchen actions.
     * Creates a multi-sheet workbook with detailed analytics and timelines.
     * Report is automatically saved to the target/reports directory.
     *
     * @param actions  the list of Action objects to include in the report
     * @param filename the output filename for the Excel report
     * @throws RuntimeException if report generation fails due to I/O errors
     */
    public static void generateOrderReport(List<Action> actions, String filename) {
        ensureTargetReportsDirectory();

        // Ensure the filename includes target/reports path
        if (!filename.startsWith("target/reports/")) {
            String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            filename = "target/reports/kitchen_report_" + timestamp + ".xlsx";
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            createExecutiveDashboard(workbook, actions);
            createOrderTimelineSheet(workbook, actions);
            createMenuPerformanceSheet(workbook, actions);
            createKitchenAnalyticsSheet(workbook, actions);

            try (FileOutputStream fileOut = new FileOutputStream(filename)) {
                workbook.write(fileOut);
                System.out.println("Excel report generated: " + new File(filename).getAbsolutePath());
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel report: " + e.getMessage(), e);
        }
    }

    /**
     * Generates a beautifully formatted Excel report with enhanced styling.
     * This is a convenience method that uses a standardized filename format.
     *
     * @param actions the list of Action objects to include in the report
     */
    public static void generateBeautifulReport(List<Action> actions) {
        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "target/reports/Kitchen_Performance_Dashboard_" + timestamp + ".xlsx";
        generateOrderReport(actions, filename);
    }

    /**
     * Ensures that the target/reports directory exists for saving reports.
     * Creates the directory structure if it doesn't already exist.
     */
    private static void ensureTargetReportsDirectory() {
        File reportsDir = new File("target/reports");
        if (!reportsDir.exists()) {
            boolean created = reportsDir.mkdirs();
            if (created) {
                System.out.println("Created directory: " + reportsDir.getAbsolutePath());
            }
        }
    }

    /**
     * Creates the Executive Dashboard sheet with high-level performance metrics.
     * This sheet provides a quick overview of system performance and key KPIs.
     *
     * @param workbook the Excel workbook to add the sheet to
     * @param actions  the list of actions to analyze for metrics
     */
    private static void createExecutiveDashboard(Workbook workbook, List<Action> actions) {
        Sheet sheet = workbook.createSheet("Executive Dashboard");

        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("KITCHEN PERFORMANCE DASHBOARD");
        titleCell.setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

        // Calculate metrics
        long totalActions = actions.size();
        long totalOrders = actions.stream().map(Action::getOrderId).distinct().count();
        long placedOrders = actions.stream().filter(a -> "PLACED".equals(a.getAction())).count();
        long pickedUpOrders = actions.stream().filter(a -> "PICKED_UP".equals(a.getAction())).count();
        double successRate = placedOrders > 0 ? (double) pickedUpOrders / placedOrders * 100 : 0;

        // KPI Section
        int rowIndex = 2;
        Row kpiHeader = sheet.createRow(rowIndex++);
        kpiHeader.createCell(0).setCellValue("KEY PERFORMANCE INDICATORS");
        kpiHeader.getCell(0).setCellStyle(createSectionHeaderStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 4));

        // KPI Table
        String[][] kpis = {
                {"Total Actions", String.valueOf(totalActions)},
                {"Unique Orders", String.valueOf(totalOrders)},
                {"Orders Placed", String.valueOf(placedOrders)},
                {"Orders Picked Up", String.valueOf(pickedUpOrders)},
                {"Success Rate", String.format("%.1f%%", successRate)}
        };

        for (int i = 0; i < kpis.length; i++) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(kpis[i][0]);
            Cell valueCell = row.createCell(1);
            valueCell.setCellValue(kpis[i][1]);
            valueCell.setCellStyle(createValueStyle(workbook));
        }

        // Auto-size columns
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    /**
     * Creates the Order Timeline sheet showing chronological order processing.
     * Combines PLACED and PICKED_UP actions into a single row per order
     * with color-coded status indicators.
     *
     * @param workbook the Excel workbook to add the sheet to
     * @param actions  the list of actions to display in timeline format
     */
    private static void createOrderTimelineSheet(Workbook workbook, List<Action> actions) {
        Sheet sheet = workbook.createSheet("Order Timeline");

        // Title
        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("ORDER TIMELINE");
        titleRow.getCell(0).setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

        // Headers
        Row headerRow = sheet.createRow(2);
        String[] headers = {"Order ID", "Item", "Temperature", "Price", "Shelf Life", "Shelf Type", "Placed Time", "Picked Up Time"};
        CellStyle headerStyle = createHeaderStyle(workbook);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Group actions by order to combine PLACED and PICKED_UP
        Map<String, List<Action>> actionsByOrder = actions.stream()
                .collect(Collectors.groupingBy(Action::getOrderId));

        // Sort orders numerically (order1, order2, order3, etc.)
        List<String> sortedOrderIds = actionsByOrder.keySet().stream()
                .sorted((id1, id2) -> {
                    // Extract numbers from order IDs (remove "order" prefix)
                    int num1 = Integer.parseInt(id1.replace("order", ""));
                    int num2 = Integer.parseInt(id2.replace("order", ""));
                    return Integer.compare(num1, num2);
                })
                .collect(Collectors.toList());

        int rowIndex = 3;
        for (String orderId : sortedOrderIds) {
            List<Action> orderActions = actionsByOrder.get(orderId);

            // Sort by timestamp to get PLACED first, then PICKED_UP
            orderActions.sort((a1, a2) -> a1.getTimestamp().compareTo(a2.getTimestamp()));

            Action placedAction = orderActions.stream()
                    .filter(a -> "PLACED".equals(a.getAction()))
                    .findFirst()
                    .orElse(null);

            Action pickedUpAction = orderActions.stream()
                    .filter(a -> "PICKED_UP".equals(a.getAction()))
                    .findFirst()
                    .orElse(null);

            if (placedAction != null) {
                Row row = sheet.createRow(rowIndex++);

                // Order ID
                row.createCell(0).setCellValue(orderId);

                // Parse item details from PLACED action
                parseItemDetailsForTimeline(row, placedAction.getTarget());

                // Placed Time
                if (placedAction.getTimestamp() != null) {
                    String placedTime = placedAction.getTimestamp().atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("MM/dd HH:mm:ss"));
                    row.createCell(6).setCellValue(placedTime);
                }

                // Picked Up Time
                if (pickedUpAction != null && pickedUpAction.getTimestamp() != null) {
                    String pickedUpTime = pickedUpAction.getTimestamp().atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("MM/dd HH:mm:ss"));
                    row.createCell(7).setCellValue(pickedUpTime);

                    // Color the row green if picked up successfully
                    applyRowStyle(workbook, row, IndexedColors.LIGHT_GREEN.getIndex());
                } else {
                    row.createCell(7).setCellValue("NOT PICKED UP");
                    // Color the row yellow if not picked up
                    applyRowStyle(workbook, row, IndexedColors.LIGHT_YELLOW.getIndex());
                }
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Parses item details from the target string and populates the row cells.
     * Extracts item name, temperature, price, shelf life, and shelf type
     * from the pipe-delimited target string.
     *
     * @param row    the Excel row to populate with item details
     * @param target the pipe-delimited string containing item information
     */
    private static void parseItemDetailsForTimeline(Row row, String target) {
        if (target == null || !target.contains("|")) {
            row.createCell(1).setCellValue(target != null ? target : "");
            row.createCell(2).setCellValue("");
            row.createCell(3).setCellValue("");
            row.createCell(4).setCellValue("");
            row.createCell(5).setCellValue("");
            return;
        }

        String[] parts = target.split("\\|");

        // Item Name
        if (parts.length > 0) row.createCell(1).setCellValue(parts[0].trim());

        // Temperature
        if (parts.length > 1) row.createCell(2).setCellValue(parts[1].trim());

        // Price
        if (parts.length > 2) row.createCell(3).setCellValue(parts[2].trim());

        // Shelf Life
        if (parts.length > 3) row.createCell(4).setCellValue(parts[3].trim() + "s");

        // Shelf Type
        if (parts.length > 4) row.createCell(5).setCellValue(parts[4].trim());
    }

    /**
     * Applies background color styling to an entire Excel row.
     * Used for visual status indicators (green for completed, yellow for pending).
     *
     * @param workbook   the Excel workbook containing the row
     * @param row        the row to apply styling to
     * @param colorIndex the color index to use for background fill
     */
    private static void applyRowStyle(Workbook workbook, Row row, short colorIndex) {
        for (int i = 0; i < 8; i++) { // Only style the first 8 columns
            Cell cell = row.getCell(i);
            if (cell == null) {
                cell = row.createCell(i);
            }
            CellStyle style = workbook.createCellStyle();
            if (cell.getCellStyle() != null) {
                style.cloneStyleFrom(cell.getCellStyle());
            }
            style.setFillForegroundColor(colorIndex);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cell.setCellStyle(style);
        }
    }

    /**
     * Creates the Menu Performance sheet analyzing item-level statistics.
     * Shows success rates, placement counts, and pickup rates for each menu item.
     *
     * @param workbook the Excel workbook to add the sheet to
     * @param actions  the list of actions to analyze for menu performance
     */
    private static void createMenuPerformanceSheet(Workbook workbook, List<Action> actions) {
        Sheet sheet = workbook.createSheet("Menu Performance");

        // Title
        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("MENU PERFORMANCE");
        titleRow.getCell(0).setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

        // Headers
        Row headerRow = sheet.createRow(2);
        String[] headers = {"Item", "Temperature", "Price", "Placed", "Picked Up", "Success Rate"};
        CellStyle headerStyle = createHeaderStyle(workbook);

        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
            headerRow.getCell(i).setCellStyle(headerStyle);
        }

        // Group by item name
        Map<String, List<Action>> actionsByItem = actions.stream()
                .filter(a -> a.getTarget() != null && a.getTarget().contains("|"))
                .collect(Collectors.groupingBy(a -> a.getTarget().split("\\|")[0].trim()));

        int rowIndex = 3;
        for (Map.Entry<String, List<Action>> entry : actionsByItem.entrySet()) {
            String itemName = entry.getKey();
            List<Action> itemActions = entry.getValue();

            Row row = sheet.createRow(rowIndex++);

            // Get item details from first action
            String target = itemActions.get(0).getTarget();
            String[] parts = target.split("\\|");

            // Item name
            row.createCell(0).setCellValue(itemName);

            // Temperature
            if (parts.length > 1) {
                String temp = parts[1].trim();
                row.createCell(1).setCellValue(temp);
            }

            // Price
            if (parts.length > 2) {
                row.createCell(2).setCellValue(parts[2].trim());
            }

            // Counts
            long placed = itemActions.stream().filter(a -> "PLACED".equals(a.getAction())).count();
            long pickedUp = itemActions.stream().filter(a -> "PICKED_UP".equals(a.getAction())).count();

            row.createCell(3).setCellValue(placed);
            row.createCell(4).setCellValue(pickedUp);

            // Success rate
            double successRate = placed > 0 ? (double) pickedUp / placed * 100 : 0;
            Cell successCell = row.createCell(5);
            successCell.setCellValue(String.format("%.1f%%", successRate));
            successCell.setCellStyle(createSuccessStyle(workbook, successRate));
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Creates the Kitchen Analytics sheet with system-wide performance metrics.
     * Provides insights into overall system efficiency and operational statistics.
     *
     * @param workbook the Excel workbook to add the sheet to
     * @param actions  the list of actions to analyze for system metrics
     */
    private static void createKitchenAnalyticsSheet(Workbook workbook, List<Action> actions) {
        Sheet sheet = workbook.createSheet("Kitchen Analytics");

        // Title
        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("KITCHEN ANALYTICS");
        titleRow.getCell(0).setCellStyle(createTitleStyle(workbook));
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

        // Headers
        Row headerRow = sheet.createRow(2);
        String[] headers = {"Metric", "Value", "Description"};
        CellStyle headerStyle = createHeaderStyle(workbook);

        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
            headerRow.getCell(i).setCellStyle(headerStyle);
        }

        // Calculate analytics
        long totalActions = actions.size();
        long totalOrders = actions.stream().map(Action::getOrderId).distinct().count();
        long placed = actions.stream().filter(a -> "PLACED".equals(a.getAction())).count();
        long pickedUp = actions.stream().filter(a -> "PICKED_UP".equals(a.getAction())).count();
        double successRate = placed > 0 ? (double) pickedUp / placed * 100 : 0;

        String[][] analytics = {
                {"Total System Actions", String.valueOf(totalActions), "All activities recorded"},
                {"Unique Orders Processed", String.valueOf(totalOrders), "Distinct orders handled"},
                {"Orders Successfully Placed", String.valueOf(placed), "Orders entered into system"},
                {"Orders Picked Up", String.valueOf(pickedUp), "Completed deliveries"},
                {"Overall Success Rate", String.format("%.1f%%", successRate), "Delivery efficiency"},
                {"System Utilization", "100%", "Resource usage"},
                {"Average Orders per Session", String.valueOf(totalOrders), "Throughput metric"}
        };

        int rowIndex = 3;
        for (String[] analytic : analytics) {
            Row row = sheet.createRow(rowIndex++);
            for (int i = 0; i < analytic.length; i++) {
                row.createCell(i).setCellValue(analytic[i]);
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    // ===============================
    // STYLE CREATION METHODS
    // ===============================

    /**
     * Creates a title cell style with large, bold, white text on dark blue background.
     *
     * @param workbook the workbook to create the style in
     * @return the created CellStyle for title cells
     */
    private static CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Creates a header cell style with bold, white text on dark blue background.
     *
     * @param workbook the workbook to create the style in
     * @return the created CellStyle for header cells
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Creates a section header style with bold text on light gray background.
     *
     * @param workbook the workbook to create the style in
     * @return the created CellStyle for section headers
     */
    private static CellStyle createSectionHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    /**
     * Creates a value cell style with bold, dark blue text.
     *
     * @param workbook the workbook to create the style in
     * @return the created CellStyle for value cells
     */
    private static CellStyle createValueStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Creates an action-specific cell style with color coding.
     * PLACED actions are light blue, PICKED_UP are light green,
     * DISCARDED are red, and others are light yellow.
     *
     * @param workbook the workbook to create the style in
     * @param action   the action type to determine color coding
     * @return the created CellStyle for action cells
     */
    private static CellStyle createActionStyle(Workbook workbook, String action) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);

        switch (action.toUpperCase()) {
            case "PLACED":
                style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                break;
            case "PICKED_UP":
                style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case "DISCARDED":
                style.setFillForegroundColor(IndexedColors.RED.getIndex());
                break;
            default:
                style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        }
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    /**
     * Creates a success rate cell style with color coding based on percentage.
     * Green for 90%+, yellow for 70-89%, and orange/red for below 70%.
     *
     * @param workbook   the workbook to create the style in
     * @param successRate the success rate percentage (0-100)
     * @return the created CellStyle for success rate cells
     */
    private static CellStyle createSuccessStyle(Workbook workbook, double successRate) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);

        if (successRate >= 90) {
            font.setColor(IndexedColors.GREEN.getIndex());
            style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        } else if (successRate >= 70) {
            font.setColor(IndexedColors.DARK_YELLOW.getIndex());
            style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        } else {
            font.setColor(IndexedColors.RED.getIndex());
            style.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
        }

        style.setFont(font);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Converts action types to display-friendly text.
     *
     * @param action the action type to convert
     * @return the display-friendly text representation
     */
    private static String getStatusText(String action) {
        switch (action.toUpperCase()) {
            case "PLACED": return "PLACED";
            case "PICKED_UP": return "PICKED UP";
            case "DISCARDED": return "DISCARDED";
            default: return "PENDING";
        }
    }
}