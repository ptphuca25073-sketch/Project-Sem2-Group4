package bugreportingsystem.ui;

import bugreportingsystem.dao.ReportDAO.ComponentStockAlert;
import bugreportingsystem.dao.ReportDAO.ComponentUsageStat;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * Chart component for Component Inventory:
 * 1. USAGE_BY_PERIOD: Grouped Bar Chart showing parts consumed over Month/Quarter.
 * 2. STOCK_LEVEL_ALERT: Horizontal Level Bar Chart showing remaining stock vs threshold.
 */
public class ComponentInventoryChartPanel extends JPanel {

    public enum Mode {
        USAGE_BY_PERIOD,
        STOCK_LEVEL_ALERT
    }

    private Mode mode = Mode.USAGE_BY_PERIOD;
    private List<ComponentUsageStat> usageData = new ArrayList<>();
    private List<ComponentStockAlert> alertData = new ArrayList<>();

    private final Color[] PALETTE = {
        new Color(37, 99, 235),   // Blue
        new Color(13, 148, 136),  // Teal
        new Color(234, 88, 12),   // Orange
        new Color(124, 58, 237),  // Purple
        new Color(225, 29, 72),   // Rose
        new Color(5, 150, 105),   // Emerald
        new Color(202, 138, 4)    // Amber
    };

    public ComponentInventoryChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 320));
    }

    public void setUsageData(List<ComponentUsageStat> data) {
        this.mode = Mode.USAGE_BY_PERIOD;
        this.usageData = (data != null) ? new ArrayList<>(data) : new ArrayList<>();
        repaint();
    }

    public void setStockAlertData(List<ComponentStockAlert> data) {
        this.mode = Mode.STOCK_LEVEL_ALERT;
        this.alertData = (data != null) ? new ArrayList<>(data) : new ArrayList<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int width = getWidth();
        int height = getHeight();

        if (mode == Mode.USAGE_BY_PERIOD) {
            if (usageData.isEmpty()) {
                drawEmptyState(g2, width, height, "No component usage records found for this period");
            } else {
                drawUsageChart(g2, width, height);
            }
        } else {
            if (alertData.isEmpty()) {
                drawEmptyState(g2, width, height, "No inventory components found");
            } else {
                drawStockAlertChart(g2, width, height);
            }
        }

        g2.dispose();
    }

    private void drawUsageChart(Graphics2D g2, int width, int height) {
        LinkedHashSet<String> periods = new LinkedHashSet<>();
        LinkedHashSet<String> components = new LinkedHashSet<>();
        int maxVal = 1;

        for (ComponentUsageStat s : usageData) {
            periods.add(s.getPeriodLabel());
            components.add(s.getComponentName());
            if (s.getTotalQuantityUsed() > maxVal) maxVal = s.getTotalQuantityUsed();
        }

        int yAxisMax = ((maxVal + 4) / 5) * 5;
        if (yAxisMax < 5) yAxisMax = 5;

        int padLeft = 60;
        int padRight = 30;
        int padTop = 30;
        int padBottom = 75;

        int chartW = width - padLeft - padRight;
        int chartH = height - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0) return;

        // Draw Y Grid
        int gridSteps = 5;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= gridSteps; i++) {
            int val = (yAxisMax * i) / gridSteps;
            int y = padTop + chartH - (int) ((double) val / yAxisMax * chartH);

            g2.setColor(new Color(241, 245, 249));
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            g2.setColor(new Color(100, 116, 139));
            String lbl = String.valueOf(val);
            g2.drawString(lbl, padLeft - fm.stringWidth(lbl) - 8, y + fm.getAscent() / 2 - 1);
        }

        Map<String, Color> colorMap = new HashMap<>();
        int cIdx = 0;
        for (String cName : components) {
            colorMap.put(cName, PALETTE[cIdx % PALETTE.length]);
            cIdx++;
        }

        Map<String, Integer> valMap = new HashMap<>();
        for (ComponentUsageStat s : usageData) {
            valMap.put(s.getPeriodLabel() + "|" + s.getComponentName(), s.getTotalQuantityUsed());
        }

        List<String> periodList = new ArrayList<>(periods);
        List<String> compList = new ArrayList<>(components);

        int nPeriods = periodList.size();
        double groupWidth = (double) chartW / nPeriods;
        int nComps = compList.size();
        double barWidth = Math.max(8, Math.min(32, (groupWidth * 0.75) / Math.max(1, nComps)));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fmVal = g2.getFontMetrics();

        for (int pIdx = 0; pIdx < nPeriods; pIdx++) {
            String pStr = periodList.get(pIdx);
            double groupCenter = padLeft + (pIdx + 0.5) * groupWidth;
            double startX = groupCenter - (nComps * barWidth) / 2.0;

            // X Period
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            int strW = g2.getFontMetrics().stringWidth(pStr);
            g2.drawString(pStr, (int) (groupCenter - strW / 2.0), padTop + chartH + 18);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            for (int bIdx = 0; bIdx < nComps; bIdx++) {
                String cName = compList.get(bIdx);
                int qty = valMap.getOrDefault(pStr + "|" + cName, 0);

                int barH = (int) ((double) qty / yAxisMax * chartH);
                int bx = (int) (startX + bIdx * barWidth);
                int by = padTop + chartH - barH;

                Color col = colorMap.getOrDefault(cName, PALETTE[0]);
                g2.setColor(col);
                g2.fill(new RoundRectangle2D.Double(bx + 1, by, Math.max(1, barWidth - 2), Math.max(2, barH), 4, 4));

                if (qty > 0) {
                    g2.setColor(new Color(30, 41, 59));
                    String qStr = String.valueOf(qty);
                    int qW = fmVal.stringWidth(qStr);
                    g2.drawString(qStr, (int) (bx + (barWidth - qW) / 2.0), Math.max(padTop - 2, by - 4));
                }
            }
        }

        // Draw Legend at bottom
        drawUsageLegend(g2, compList, colorMap, padLeft, height - 35, chartW);
    }

    private void drawStockAlertChart(Graphics2D g2, int width, int height) {
        int maxItems = Math.min(10, alertData.size()); // show top 10 for clean layout
        int padLeft = 140;
        int padRight = 50;
        int padTop = 30;
        int padBottom = 40;

        int chartW = width - padLeft - padRight;
        int chartH = height - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0 || maxItems == 0) return;

        int maxStock = 10;
        for (int i = 0; i < maxItems; i++) {
            ComponentStockAlert a = alertData.get(i);
            if (a.getQuantityInStock() > maxStock) maxStock = a.getQuantityInStock();
            if (a.getThreshold() > maxStock) maxStock = a.getThreshold();
        }
        int xAxisMax = ((maxStock + 9) / 10) * 10;
        if (xAxisMax < 10) xAxisMax = 10;

        double rowH = (double) chartH / maxItems;
        double barH = Math.max(10, Math.min(22, rowH * 0.65));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();

        // Threshold indicator line
        int threshold = alertData.get(0).getThreshold();
        int threshX = padLeft + (int) ((double) threshold / xAxisMax * chartW);
        g2.setColor(new Color(239, 68, 68, 120)); // Soft red dashed
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{4, 4}, 0.0f));
        g2.drawLine(threshX, padTop - 10, threshX, padTop + chartH);
        g2.drawString("Alert Limit: " + threshold, threshX - 25, padTop - 12);
        g2.setStroke(new BasicStroke(1.0f));

        for (int i = 0; i < maxItems; i++) {
            ComponentStockAlert a = alertData.get(i);
            int y = (int) (padTop + (i + 0.5) * rowH - barH / 2.0);

            // Label
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String name = a.getComponentName();
            if (name.length() > 16) name = name.substring(0, 15) + "..";
            int nW = g2.getFontMetrics().stringWidth(name);
            g2.drawString(name, padLeft - nW - 10, (int) (y + barH * 0.75));

            // Bar background slot
            g2.setColor(new Color(241, 245, 249));
            g2.fill(new RoundRectangle2D.Double(padLeft, y, chartW, barH, 4, 4));

            // Actual Stock Bar
            int barW = (int) ((double) a.getQuantityInStock() / xAxisMax * chartW);
            Color barCol;
            if ("OUT OF STOCK".equals(a.getAlertLevel())) {
                barCol = new Color(220, 38, 38); // Red
            } else if ("LOW STOCK".equals(a.getAlertLevel())) {
                barCol = new Color(245, 158, 11); // Amber
            } else {
                barCol = new Color(16, 185, 129); // Emerald
            }

            g2.setColor(barCol);
            g2.fill(new RoundRectangle2D.Double(padLeft, y, Math.max(3, barW), barH, 4, 4));

            // Quantity & Status Text
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String tag = a.getQuantityInStock() + " in stock (" + a.getAlertLevel() + ")";
            g2.setColor(new Color(30, 41, 59));
            g2.drawString(tag, Math.max(padLeft + barW + 8, padLeft + 8), (int) (y + barH * 0.75));
        }

        // Legend at bottom
        int legY = height - 15;
        drawStatusPill(g2, padLeft, legY, "Out of Stock (0)", new Color(220, 38, 38));
        drawStatusPill(g2, padLeft + 140, legY, "Low Stock Alert (<= " + threshold + ")", new Color(245, 158, 11));
        drawStatusPill(g2, padLeft + 320, legY, "Healthy Stock (> " + threshold + ")", new Color(16, 185, 129));
    }

    private void drawStatusPill(Graphics2D g2, int x, int y, String label, Color c) {
        g2.setColor(c);
        g2.fillRoundRect(x, y - 9, 10, 10, 3, 3);
        g2.setColor(new Color(51, 65, 85));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.drawString(label, x + 14, y);
    }

    private void drawUsageLegend(Graphics2D g2, List<String> components, Map<String, Color> colorMap,
                                 int startX, int startY, int totalW) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        int curX = startX;
        int curY = startY;

        for (String cName : components) {
            Color c = colorMap.getOrDefault(cName, PALETTE[0]);
            int itemW = 16 + fm.stringWidth(cName) + 18;
            if (curX + itemW > startX + totalW) {
                curX = startX;
                curY += 18;
            }
            g2.setColor(c);
            g2.fillRoundRect(curX, curY - 10, 12, 12, 3, 3);
            g2.setColor(new Color(51, 65, 85));
            g2.drawString(cName, curX + 16, curY);
            curX += itemW;
        }
    }

    private void drawEmptyState(Graphics2D g2, int width, int height, String msg) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(148, 163, 184));
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(msg)) / 2;
        int y = height / 2;
        g2.drawString(msg, x, y);
    }
}
