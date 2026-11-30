package bugreportingsystem.ui;

import bugreportingsystem.dao.ReportDAO.RepairFrequencyStat;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * Custom Swing component to display product repair frequency charts.
 * Supports Bar Chart and Trend/Line Chart representations with animations,
 * legends, value tags, and a modern clean enterprise look.
 */
public class RepairFrequencyChartPanel extends JPanel {

    public enum ChartType {
        BAR, LINE
    }

    private List<RepairFrequencyStat> data = new ArrayList<>();
    private ChartType chartType = ChartType.BAR;
    private final Color[] PALETTE = {
        new Color(37, 99, 235),   // Royal Blue
        new Color(13, 148, 136),  // Teal
        new Color(234, 88, 12),   // Orange
        new Color(124, 58, 237),  // Purple
        new Color(225, 29, 72),   // Rose
        new Color(5, 150, 105),   // Emerald
        new Color(202, 138, 4),   // Amber
        new Color(8, 145, 178),   // Cyan
        new Color(192, 38, 211)   // Fuchsia
    };

    public RepairFrequencyChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 320));
    }

    public void setChartData(List<RepairFrequencyStat> stats, ChartType type) {
        this.data = (stats != null) ? new ArrayList<>(stats) : new ArrayList<>();
        this.chartType = type;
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

        if (data == null || data.isEmpty()) {
            drawEmptyState(g2, width, height);
            g2.dispose();
            return;
        }

        // Distinct periods & distinct products
        LinkedHashSet<String> periods = new LinkedHashSet<>();
        LinkedHashSet<String> products = new LinkedHashSet<>();
        int maxVal = 1;

        for (RepairFrequencyStat s : data) {
            periods.add(s.getPeriodLabel());
            products.add(s.getProductCode());
            if (s.getRepairCount() > maxVal) {
                maxVal = s.getRepairCount();
            }
        }

        // Round maxVal up to pleasant interval
        int yAxisMax = ((maxVal + 4) / 5) * 5;
        if (yAxisMax < 5) yAxisMax = 5;

        int padLeft = 60;
        int padRight = 30;
        int padTop = 30;
        int padBottom = 80; // room for x labels & legend

        int chartW = width - padLeft - padRight;
        int chartH = height - padTop - padBottom;

        if (chartW <= 0 || chartH <= 0) {
            g2.dispose();
            return;
        }

        // Draw horizontal grid lines & Y-axis labels
        int gridSteps = 5;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        for (int i = 0; i <= gridSteps; i++) {
            int val = (yAxisMax * i) / gridSteps;
            int y = padTop + chartH - (int) ((double) val / yAxisMax * chartH);

            g2.setColor(new Color(241, 245, 249)); // Slate-100
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            g2.setColor(new Color(100, 116, 139)); // Slate-500
            String lbl = String.valueOf(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(lbl, padLeft - fm.stringWidth(lbl) - 8, y + fm.getAscent() / 2 - 1);
        }

        // Product Color Map
        Map<String, Color> colorMap = new HashMap<>();
        int cIdx = 0;
        for (String pCode : products) {
            colorMap.put(pCode, PALETTE[cIdx % PALETTE.length]);
            cIdx++;
        }

        // Lookup: (Period + "|" + ProductCode) -> count
        Map<String, Integer> valueLookup = new HashMap<>();
        for (RepairFrequencyStat s : data) {
            valueLookup.put(s.getPeriodLabel() + "|" + s.getProductCode(), s.getRepairCount());
        }

        List<String> periodList = new ArrayList<>(periods);
        List<String> productList = new ArrayList<>(products);

        if (chartType == ChartType.BAR) {
            drawBarChart(g2, periodList, productList, valueLookup, padLeft, padTop, chartW, chartH, yAxisMax, colorMap);
        } else {
            drawLineChart(g2, periodList, productList, valueLookup, padLeft, padTop, chartW, chartH, yAxisMax, colorMap);
        }

        // Draw Legend at the bottom
        drawLegend(g2, productList, colorMap, padLeft, height - 35, chartW);

        g2.dispose();
    }

    private void drawBarChart(Graphics2D g2, List<String> periods, List<String> products,
                              Map<String, Integer> lookup, int padLeft, int padTop,
                              int chartW, int chartH, int yAxisMax, Map<String, Color> colorMap) {
        int nPeriods = periods.size();
        if (nPeriods == 0) return;

        double groupWidth = (double) chartW / nPeriods;
        int nProds = products.size();
        double barWidth = Math.max(6, Math.min(36, (groupWidth * 0.75) / Math.max(1, nProds)));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();

        for (int pIdx = 0; pIdx < nPeriods; pIdx++) {
            String period = periods.get(pIdx);
            double groupCenterX = padLeft + (pIdx + 0.5) * groupWidth;
            double groupStartX = groupCenterX - (nProds * barWidth) / 2.0;

            // X-Axis Period Label
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fmLbl = g2.getFontMetrics();
            int strW = fmLbl.stringWidth(period);
            g2.drawString(period, (int) (groupCenterX - strW / 2.0), padTop + chartH + 18);

            // Draw bars
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            for (int bIdx = 0; bIdx < nProds; bIdx++) {
                String prodCode = products.get(bIdx);
                int count = lookup.getOrDefault(period + "|" + prodCode, 0);

                int barH = (int) ((double) count / yAxisMax * chartH);
                int bx = (int) (groupStartX + bIdx * barWidth);
                int by = padTop + chartH - barH;

                Color c = colorMap.getOrDefault(prodCode, PALETTE[0]);
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Double(bx + 1, by, Math.max(1, barWidth - 2), Math.max(2, barH), 4, 4));

                // Value label on top of bar
                if (count > 0) {
                    g2.setColor(new Color(30, 41, 59));
                    String valStr = String.valueOf(count);
                    int valW = fm.stringWidth(valStr);
                    g2.drawString(valStr, (int) (bx + (barWidth - valW) / 2.0), Math.max(padTop - 2, by - 4));
                }
            }
        }
    }

    private void drawLineChart(Graphics2D g2, List<String> periods, List<String> products,
                               Map<String, Integer> lookup, int padLeft, int padTop,
                               int chartW, int chartH, int yAxisMax, Map<String, Color> colorMap) {
        int nPeriods = periods.size();
        if (nPeriods == 0) return;

        double stepX = (nPeriods > 1) ? ((double) chartW / (nPeriods - 1)) : (chartW / 2.0);

        // Period Labels
        g2.setColor(new Color(51, 65, 85));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fmLbl = g2.getFontMetrics();
        for (int pIdx = 0; pIdx < nPeriods; pIdx++) {
            String period = periods.get(pIdx);
            int x = (nPeriods > 1) ? (int) (padLeft + pIdx * stepX) : (padLeft + chartW / 2);
            int strW = fmLbl.stringWidth(period);
            g2.drawString(period, x - strW / 2, padTop + chartH + 18);
        }

        // Draw Lines per product
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();

        for (String prodCode : products) {
            Color c = colorMap.getOrDefault(prodCode, PALETTE[0]);
            g2.setColor(c);

            int prevX = -1, prevY = -1;
            for (int pIdx = 0; pIdx < nPeriods; pIdx++) {
                String period = periods.get(pIdx);
                int count = lookup.getOrDefault(period + "|" + prodCode, 0);

                int x = (nPeriods > 1) ? (int) (padLeft + pIdx * stepX) : (padLeft + chartW / 2);
                int y = padTop + chartH - (int) ((double) count / yAxisMax * chartH);

                if (prevX != -1) {
                    g2.setColor(c);
                    g2.drawLine(prevX, prevY, x, y);
                }
                prevX = x;
                prevY = y;
            }

            // Draw Dots and Values
            for (int pIdx = 0; pIdx < nPeriods; pIdx++) {
                String period = periods.get(pIdx);
                int count = lookup.getOrDefault(period + "|" + prodCode, 0);

                int x = (nPeriods > 1) ? (int) (padLeft + pIdx * stepX) : (padLeft + chartW / 2);
                int y = padTop + chartH - (int) ((double) count / yAxisMax * chartH);

                g2.setColor(Color.WHITE);
                g2.fillOval(x - 5, y - 5, 10, 10);
                g2.setColor(c);
                g2.drawOval(x - 5, y - 5, 10, 10);

                if (count > 0) {
                    g2.setColor(new Color(30, 41, 59));
                    String valStr = String.valueOf(count);
                    int valW = fm.stringWidth(valStr);
                    g2.drawString(valStr, x - valW / 2, y - 8);
                }
            }
        }
    }

    private void drawLegend(Graphics2D g2, List<String> products, Map<String, Color> colorMap,
                            int startX, int startY, int totalW) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();

        int curX = startX;
        int curY = startY;

        for (String prodCode : products) {
            Color c = colorMap.getOrDefault(prodCode, PALETTE[0]);
            String itemText = prodCode;
            int textW = fm.stringWidth(itemText);
            int itemW = 16 + textW + 18;

            if (curX + itemW > startX + totalW) {
                curX = startX;
                curY += 18;
            }

            g2.setColor(c);
            g2.fillRoundRect(curX, curY - 10, 12, 12, 3, 3);

            g2.setColor(new Color(51, 65, 85));
            g2.drawString(itemText, curX + 16, curY);

            curX += itemW;
        }
    }

    private void drawEmptyState(Graphics2D g2, int width, int height) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(148, 163, 184));
        String msg = "No repair data found for the selected time period & product filter";
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(msg)) / 2;
        int y = height / 2;
        g2.drawString(msg, x, y);
    }
}
