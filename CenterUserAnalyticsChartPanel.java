package bugreportingsystem.ui;

import bugreportingsystem.dao.ReportDAO.CenterUserTargetStat;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/**
 * Chart Panel for City Service Centers and Regional User Target Analytics.
 * Supports:
 * 1. ACTUAL_VS_TARGET: Grouped Bar Chart comparing Actual Users vs Annual Target.
 * 2. REGIONAL_DISTRIBUTION: Horizontal Bar Chart representing user distribution across regions.
 */
public class CenterUserAnalyticsChartPanel extends JPanel {

    public enum DisplayMode {
        ACTUAL_VS_TARGET,
        REGIONAL_DISTRIBUTION
    }

    private DisplayMode mode = DisplayMode.ACTUAL_VS_TARGET;
    private List<CenterUserTargetStat> data = new ArrayList<>();

    private final Color COLOR_ACTUAL = new Color(37, 99, 235);  // Royal Blue
    private final Color COLOR_TARGET = new Color(245, 158, 11); // Amber / Gold
    private final Color COLOR_REGION = new Color(13, 148, 136); // Teal

    public CenterUserAnalyticsChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(650, 320));
    }

    public void setData(List<CenterUserTargetStat> stats, DisplayMode displayMode) {
        this.data = (stats != null) ? new ArrayList<>(stats) : new ArrayList<>();
        this.mode = displayMode;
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

        if (mode == DisplayMode.ACTUAL_VS_TARGET) {
            drawActualVsTargetChart(g2, width, height);
        } else {
            drawRegionalDistributionChart(g2, width, height);
        }

        g2.dispose();
    }

    private void drawActualVsTargetChart(Graphics2D g2, int width, int height) {
        int maxVal = 10;
        for (CenterUserTargetStat s : data) {
            if (s.getActualUsers() > maxVal) maxVal = s.getActualUsers();
            if (s.getAnnualTarget() > maxVal) maxVal = s.getAnnualTarget();
        }
        int yAxisMax = ((maxVal + 19) / 20) * 20;
        if (yAxisMax < 20) yAxisMax = 20;

        int padLeft = 60;
        int padRight = 30;
        int padTop = 30;
        int padBottom = 80;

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

        int nItems = data.size();
        double itemSlotW = (double) chartW / nItems;
        double barWidth = Math.max(8, Math.min(32, (itemSlotW * 0.7) / 2.0));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fmVal = g2.getFontMetrics();

        for (int i = 0; i < nItems; i++) {
            CenterUserTargetStat s = data.get(i);
            double centerX = padLeft + (i + 0.5) * itemSlotW;
            double bar1X = centerX - barWidth;
            double bar2X = centerX;

            // X-Axis Labels: Center Name & City
            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String centerLbl = s.getCenterCode();
            String cityLbl = s.getCityName();
            if (cityLbl.length() > 10) cityLbl = cityLbl.substring(0, 9) + "..";

            int lblW = g2.getFontMetrics().stringWidth(centerLbl);
            g2.drawString(centerLbl, (int) (centerX - lblW / 2.0), padTop + chartH + 18);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString(cityLbl, (int) (centerX - g2.getFontMetrics().stringWidth(cityLbl) / 2.0), padTop + chartH + 32);

            // Bar 1: Actual Users
            int bar1H = (int) ((double) s.getActualUsers() / yAxisMax * chartH);
            int bar1Y = padTop + chartH - bar1H;
            g2.setColor(COLOR_ACTUAL);
            g2.fill(new RoundRectangle2D.Double(bar1X, bar1Y, barWidth - 2, Math.max(2, bar1H), 4, 4));

            if (s.getActualUsers() > 0) {
                g2.setColor(new Color(30, 41, 59));
                String v1 = String.valueOf(s.getActualUsers());
                g2.drawString(v1, (int) (bar1X + (barWidth - 2 - fmVal.stringWidth(v1)) / 2.0), Math.max(padTop - 2, bar1Y - 4));
            }

            // Bar 2: Annual Target
            int bar2H = (int) ((double) s.getAnnualTarget() / yAxisMax * chartH);
            int bar2Y = padTop + chartH - bar2H;
            g2.setColor(COLOR_TARGET);
            g2.fill(new RoundRectangle2D.Double(bar2X, bar2Y, barWidth - 2, Math.max(2, bar2H), 4, 4));

            if (s.getAnnualTarget() > 0) {
                g2.setColor(new Color(30, 41, 59));
                String v2 = String.valueOf(s.getAnnualTarget());
                g2.drawString(v2, (int) (bar2X + (barWidth - 2 - fmVal.stringWidth(v2)) / 2.0), Math.max(padTop - 2, bar2Y - 4));
            }
        }

        // Draw Legend
        int legY = height - 16;
        drawStatusPill(g2, padLeft + 20, legY, "Actual Active Users", COLOR_ACTUAL);
        drawStatusPill(g2, padLeft + 200, legY, "Annual Target Users", COLOR_TARGET);
    }

    private void drawRegionalDistributionChart(Graphics2D g2, int width, int height) {
        // Aggregate users by Region
        Map<String, Integer> regionTotals = new LinkedHashMap<>();
        int maxRegionUsers = 1;
        for (CenterUserTargetStat s : data) {
            String reg = s.getRegion();
            int curr = regionTotals.getOrDefault(reg, 0) + s.getActualUsers();
            regionTotals.put(reg, curr);
            if (curr > maxRegionUsers) maxRegionUsers = curr;
        }

        int padLeft = 140;
        int padRight = 50;
        int padTop = 35;
        int padBottom = 40;

        int chartW = width - padLeft - padRight;
        int chartH = height - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0 || regionTotals.isEmpty()) return;

        int xAxisMax = ((maxRegionUsers + 9) / 10) * 10;
        if (xAxisMax < 10) xAxisMax = 10;

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(regionTotals.entrySet());
        double rowH = (double) chartH / entries.size();
        double barH = Math.max(12, Math.min(26, rowH * 0.6));

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Integer> e = entries.get(i);
            String regName = e.getKey();
            int uCount = e.getValue();
            int y = (int) (padTop + (i + 0.5) * rowH - barH / 2.0);

            // Region label
            g2.setColor(new Color(51, 65, 85));
            int rW = fm.stringWidth(regName);
            g2.drawString(regName, padLeft - rW - 12, (int) (y + barH * 0.75));

            // Background slot
            g2.setColor(new Color(241, 245, 249));
            g2.fill(new RoundRectangle2D.Double(padLeft, y, chartW, barH, 4, 4));

            // Actual Bar
            int barW = (int) ((double) uCount / xAxisMax * chartW);
            g2.setColor(COLOR_REGION);
            g2.fill(new RoundRectangle2D.Double(padLeft, y, Math.max(4, barW), barH, 4, 4));

            // Value text
            g2.setColor(new Color(30, 41, 59));
            String tag = uCount + " users (" + String.format("%.1f%%", (double) uCount / Math.max(1, maxRegionUsers) * 100) + ")";
            g2.drawString(tag, Math.max(padLeft + barW + 8, padLeft + 8), (int) (y + barH * 0.75));
        }

        drawStatusPill(g2, padLeft, height - 16, "User Count by Regional Territory", COLOR_REGION);
    }

    private void drawStatusPill(Graphics2D g2, int x, int y, String label, Color c) {
        g2.setColor(c);
        g2.fillRoundRect(x, y - 9, 10, 10, 3, 3);
        g2.setColor(new Color(51, 65, 85));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.drawString(label, x + 14, y);
    }

    private void drawEmptyState(Graphics2D g2, int width, int height) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(148, 163, 184));
        String msg = "No center or regional target data available";
        FontMetrics fm = g2.getFontMetrics();
        int x = (width - fm.stringWidth(msg)) / 2;
        int y = height / 2;
        g2.drawString(msg, x, y);
    }
}
