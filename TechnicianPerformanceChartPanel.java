package bugreportingsystem.ui;

import bugreportingsystem.dao.ReportDAO.TechPerformanceStat;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * Custom Swing component to display Technician Performance analytics charts.
 * Supports Grouped Bar Chart (Assigned vs Resolved) and Line Chart (Resolution Trend / Hours).
 */
public class TechnicianPerformanceChartPanel extends JPanel {

    public enum ChartMetric {
        ASSIGNED_VS_RESOLVED, // Grouped Bar Chart showing Assigned vs Resolved complaints
        RESOLUTION_HOURS      // Line/Bar Chart showing Average Resolution Hours
    }

    private List<TechPerformanceStat> data = new ArrayList<>();
    private ChartMetric metricType = ChartMetric.ASSIGNED_VS_RESOLVED;

    private final Color COLOR_ASSIGNED = new Color(59, 130, 246);  // Blue
    private final Color COLOR_RESOLVED = new Color(16, 185, 129);  // Emerald Green
    private final Color COLOR_AVG_HOURS = new Color(245, 158, 11); // Amber / Orange

    public TechnicianPerformanceChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 320));
    }

    public void setChartData(List<TechPerformanceStat> stats, ChartMetric metric) {
        this.data = (stats != null) ? new ArrayList<>(stats) : new ArrayList<>();
        this.metricType = metric;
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

        int padLeft = 60;
        int padRight = 30;
        int padTop = 30;
        int padBottom = 70;

        int chartW = width - padLeft - padRight;
        int chartH = height - padTop - padBottom;

        if (chartW <= 0 || chartH <= 0) {
            g2.dispose();
            return;
        }

        if (metricType == ChartMetric.ASSIGNED_VS_RESOLVED) {
            drawAssignedVsResolvedChart(g2, padLeft, padTop, chartW, chartH, height);
        } else {
            drawAvgHoursChart(g2, padLeft, padTop, chartW, chartH, height);
        }

        g2.dispose();
    }

    private void drawAssignedVsResolvedChart(Graphics2D g2, int padLeft, int padTop, int chartW, int chartH, int totalH) {
        int maxVal = 1;
        for (TechPerformanceStat s : data) {
            if (s.getAssignedCount() > maxVal) maxVal = s.getAssignedCount();
            if (s.getResolvedCount() > maxVal) maxVal = s.getResolvedCount();
        }
        int yAxisMax = ((maxVal + 4) / 5) * 5;
        if (yAxisMax < 5) yAxisMax = 5;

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

        // Draw bars per stat entry
        int nItems = data.size();
        double itemSlotW = (double) chartW / nItems;
        double barWidth = Math.max(6, Math.min(28, (itemSlotW * 0.7) / 2.0));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fmVal = g2.getFontMetrics();

        for (int i = 0; i < nItems; i++) {
            TechPerformanceStat s = data.get(i);
            double centerX = padLeft + (i + 0.5) * itemSlotW;
            double bar1X = centerX - barWidth;
            double bar2X = centerX;

            // X-Axis Label: "TechName\nPeriod"
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String periodTxt = s.getPeriodLabel();
            String nameTxt = s.getTechnicianName();
            if (nameTxt.length() > 10) nameTxt = nameTxt.substring(0, 9) + "..";

            FontMetrics fmLbl = g2.getFontMetrics();
            g2.drawString(periodTxt, (int) (centerX - fmLbl.stringWidth(periodTxt) / 2.0), padTop + chartH + 18);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString(nameTxt, (int) (centerX - g2.getFontMetrics().stringWidth(nameTxt) / 2.0), padTop + chartH + 32);

            // Bar 1: Assigned
            int bar1H = (int) ((double) s.getAssignedCount() / yAxisMax * chartH);
            int bar1Y = padTop + chartH - bar1H;
            g2.setColor(COLOR_ASSIGNED);
            g2.fill(new RoundRectangle2D.Double(bar1X, bar1Y, barWidth - 2, Math.max(2, bar1H), 4, 4));

            if (s.getAssignedCount() > 0) {
                g2.setColor(new Color(30, 41, 59));
                String v1 = String.valueOf(s.getAssignedCount());
                g2.drawString(v1, (int) (bar1X + (barWidth - 2 - fmVal.stringWidth(v1)) / 2.0), Math.max(padTop - 2, bar1Y - 4));
            }

            // Bar 2: Resolved
            int bar2H = (int) ((double) s.getResolvedCount() / yAxisMax * chartH);
            int bar2Y = padTop + chartH - bar2H;
            g2.setColor(COLOR_RESOLVED);
            g2.fill(new RoundRectangle2D.Double(bar2X, bar2Y, barWidth - 2, Math.max(2, bar2H), 4, 4));

            if (s.getResolvedCount() > 0) {
                g2.setColor(new Color(30, 41, 59));
                String v2 = String.valueOf(s.getResolvedCount());
                g2.drawString(v2, (int) (bar2X + (barWidth - 2 - fmVal.stringWidth(v2)) / 2.0), Math.max(padTop - 2, bar2Y - 4));
            }
        }

        // Legend at bottom
        drawLegend(g2, padLeft, totalH - 18, new String[]{"Complaints Assigned", "Complaints Resolved"}, new Color[]{COLOR_ASSIGNED, COLOR_RESOLVED});
    }

    private void drawAvgHoursChart(Graphics2D g2, int padLeft, int padTop, int chartW, int chartH, int totalH) {
        double maxHours = 1.0;
        for (TechPerformanceStat s : data) {
            if (s.getAvgHours() > maxHours) maxHours = s.getAvgHours();
        }
        double yAxisMax = Math.ceil(maxHours * 1.2);
        if (yAxisMax < 2.0) yAxisMax = 2.0;

        // Draw Y Grid
        int gridSteps = 5;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= gridSteps; i++) {
            double val = (yAxisMax * i) / gridSteps;
            int y = padTop + chartH - (int) (val / yAxisMax * chartH);

            g2.setColor(new Color(241, 245, 249));
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            g2.setColor(new Color(100, 116, 139));
            String lbl = String.format("%.1fh", val);
            g2.drawString(lbl, padLeft - fm.stringWidth(lbl) - 8, y + fm.getAscent() / 2 - 1);
        }

        int nItems = data.size();
        double stepX = (nItems > 1) ? ((double) chartW / (nItems - 1)) : (chartW / 2.0);

        // Draw Line & Dots
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fmVal = g2.getFontMetrics();

        int prevX = -1, prevY = -1;
        for (int i = 0; i < nItems; i++) {
            TechPerformanceStat s = data.get(i);
            int x = (nItems > 1) ? (int) (padLeft + i * stepX) : (padLeft + chartW / 2);
            int y = padTop + chartH - (int) (s.getAvgHours() / yAxisMax * chartH);

            if (prevX != -1) {
                g2.setColor(COLOR_AVG_HOURS);
                g2.drawLine(prevX, prevY, x, y);
            }
            prevX = x;
            prevY = y;
        }

        for (int i = 0; i < nItems; i++) {
            TechPerformanceStat s = data.get(i);
            int x = (nItems > 1) ? (int) (padLeft + i * stepX) : (padLeft + chartW / 2);
            int y = padTop + chartH - (int) (s.getAvgHours() / yAxisMax * chartH);

            // Labels on X
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String periodTxt = s.getPeriodLabel();
            String nameTxt = s.getTechnicianName();
            if (nameTxt.length() > 10) nameTxt = nameTxt.substring(0, 9) + "..";

            FontMetrics fmLbl = g2.getFontMetrics();
            g2.drawString(periodTxt, x - fmLbl.stringWidth(periodTxt) / 2, padTop + chartH + 18);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString(nameTxt, x - g2.getFontMetrics().stringWidth(nameTxt) / 2, padTop + chartH + 32);

            // Dot
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(COLOR_AVG_HOURS);
            g2.drawOval(x - 5, y - 5, 10, 10);

            // Value text
            g2.setColor(new Color(30, 41, 59));
            String valStr = String.format("%.1fh", s.getAvgHours());
            g2.drawString(valStr, x - fmVal.stringWidth(valStr) / 2, y - 8);
        }

        drawLegend(g2, padLeft, totalH - 18, new String[]{"Avg Resolution Turnaround (Hours)"}, new Color[]{COLOR_AVG_HOURS});
    }

    private void drawLegend(Graphics2D g2, int startX, int startY, String[] labels, Color[] colors) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        int curX = startX;

        for (int i = 0; i < labels.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRoundRect(curX, startY - 10, 12, 12, 3, 3);

            g2.setColor(new Color(51, 65, 85));
            g2.drawString(labels[i], curX + 16, startY);

            curX += 16 + fm.stringWidth(labels[i]) + 24;
        }
    }

    private void drawEmptyState(Graphics2D g2, int width, int height) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(148, 163, 184));
        String msg = "No technician performance data found for the selected time period & filter";
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(msg)) / 2;
        int y = height / 2;
        g2.drawString(msg, x, y);
    }
}
