package com.expensetracker.view.components;

import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.StandardChartTheme;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.TextTitle;

/**
 * Applies dark fintech styling to JFreeChart instances to seamlessly match
 * the Helios Investments aesthetic.
 */
public final class ChartThemeHelper {

    private ChartThemeHelper() {}

    public static void applyDarkTheme(JFreeChart chart) {
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.setBackgroundPaint(new Color(0, 0, 0, 0)); // Transparent to show CardPanel surface

        // Title styling
        TextTitle title = chart.getTitle();
        if (title != null) {
            title.setPaint(ThemeColors.TEXT_PRIMARY);
            title.setFont(ThemeFonts.BODY_BOLD);
        }

        // Legend styling
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(new Color(0, 0, 0, 0));
            chart.getLegend().setItemPaint(ThemeColors.TEXT_MUTED);
            chart.getLegend().setItemFont(ThemeFonts.CAPTION);
            chart.getLegend().setBorder(0, 0, 0, 0);
        }

        Plot plot = chart.getPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 0));
        plot.setOutlinePaint(new Color(0, 0, 0, 0));

        // 1. XYPlot (Line charts)
        if (plot instanceof XYPlot) {
            XYPlot xyPlot = (XYPlot) plot;
            xyPlot.setDomainGridlinePaint(new Color(0x28, 0x22, 0x36));
            xyPlot.setRangeGridlinePaint(new Color(0x28, 0x22, 0x36));
            xyPlot.setDomainGridlinesVisible(false);
            xyPlot.setRangeGridlinesVisible(true);
            xyPlot.setRangeGridlineStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0));

            if (xyPlot.getDomainAxis() != null) {
                xyPlot.getDomainAxis().setTickLabelPaint(ThemeColors.TEXT_MUTED);
                xyPlot.getDomainAxis().setTickLabelFont(ThemeFonts.CAPTION);
                xyPlot.getDomainAxis().setAxisLinePaint(ThemeColors.CARD_BORDER);
                xyPlot.getDomainAxis().setTickMarksVisible(false);
            }
            if (xyPlot.getRangeAxis() != null) {
                xyPlot.getRangeAxis().setTickLabelPaint(ThemeColors.TEXT_MUTED);
                xyPlot.getRangeAxis().setTickLabelFont(ThemeFonts.CAPTION);
                xyPlot.getRangeAxis().setAxisLinePaint(new Color(0, 0, 0, 0));
                xyPlot.getRangeAxis().setTickMarksVisible(false);
            }
        }

        // 2. CategoryPlot (Bar charts)
        if (plot instanceof CategoryPlot) {
            CategoryPlot catPlot = (CategoryPlot) plot;
            catPlot.setDomainGridlinesVisible(false);
            catPlot.setRangeGridlinePaint(new Color(0x28, 0x22, 0x36));
            catPlot.setRangeGridlinesVisible(true);
            catPlot.setRangeGridlineStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0));

            CategoryAxis domainAxis = catPlot.getDomainAxis();
            if (domainAxis != null) {
                domainAxis.setTickLabelPaint(ThemeColors.TEXT_MUTED);
                domainAxis.setTickLabelFont(ThemeFonts.CAPTION);
                domainAxis.setAxisLinePaint(ThemeColors.CARD_BORDER);
                domainAxis.setTickMarksVisible(false);
            }

            NumberAxis rangeAxis = (NumberAxis) catPlot.getRangeAxis();
            if (rangeAxis != null) {
                rangeAxis.setTickLabelPaint(ThemeColors.TEXT_MUTED);
                rangeAxis.setTickLabelFont(ThemeFonts.CAPTION);
                rangeAxis.setAxisLinePaint(new Color(0, 0, 0, 0));
                rangeAxis.setTickMarksVisible(false);
            }

            if (catPlot.getRenderer() instanceof BarRenderer) {
                BarRenderer renderer = (BarRenderer) catPlot.getRenderer();
                renderer.setBarPainter(new StandardBarPainter());
                renderer.setShadowVisible(false);
                renderer.setItemMargin(0.05);
            }
        }

        // 3. PiePlot / RingPlot (Donut charts)
        if (plot instanceof PiePlot) {
            PiePlot piePlot = (PiePlot) plot;
            piePlot.setBackgroundPaint(new Color(0, 0, 0, 0));
            piePlot.setOutlinePaint(new Color(0, 0, 0, 0));
            piePlot.setShadowPaint(new Color(0, 0, 0, 0));
            piePlot.setLabelBackgroundPaint(new Color(0, 0, 0, 0));
            piePlot.setLabelOutlinePaint(new Color(0, 0, 0, 0));
            piePlot.setLabelShadowPaint(new Color(0, 0, 0, 0));
            piePlot.setLabelFont(ThemeFonts.CAPTION_BOLD);
            piePlot.setLabelPaint(ThemeColors.TEXT_PRIMARY);
            piePlot.setSimpleLabels(true);

            if (piePlot instanceof RingPlot) {
                RingPlot ringPlot = (RingPlot) piePlot;
                ringPlot.setSectionDepth(0.35); // Sleek modern ring thickness
                ringPlot.setSeparatorsVisible(false);
            }
        }
    }

    public static ChartPanel createTransparentChartPanel(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setOpaque(false);
        panel.setBackground(new Color(0, 0, 0, 0));
        panel.setDisplayToolTips(true);
        panel.setDomainZoomable(false);
        panel.setRangeZoomable(false);
        return panel;
    }
}
