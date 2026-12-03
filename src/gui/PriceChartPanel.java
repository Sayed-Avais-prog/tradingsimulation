package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** A small dependency-free price chart for the currently selected stock. */
public class PriceChartPanel extends JPanel {
    private final JLabel titleLabel = new JLabel("Price history");
    private final JLabel valueLabel = new JLabel("Select a stock");
    private final JLabel sourceLabel = new JLabel("Updates with market data");
    private final ChartCanvas canvas = new ChartCanvas();
    private String symbol = "";
    private double currentPrice;
    private boolean liveSource;
    private List<Double> values = new ArrayList<>();

    public PriceChartPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.SURFACE);
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UITheme.BORDER),
                javax.swing.BorderFactory.createEmptyBorder(16, 18, 14, 18)));
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(UITheme.TEXT);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(UITheme.TEXT);
        sourceLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sourceLabel.setForeground(UITheme.MUTED);
        JPanel labels = new JPanel(new BorderLayout(0, 3));
        labels.setOpaque(false);
        labels.add(titleLabel, BorderLayout.NORTH);
        labels.add(sourceLabel, BorderLayout.CENTER);
        heading.add(labels, BorderLayout.WEST);
        heading.add(valueLabel, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);
        canvas.setOpaque(false);
        canvas.setPreferredSize(new Dimension(340, 210));
        add(canvas, BorderLayout.CENTER);
    }

    public void setSeries(String symbol, double currentPrice, List<Double> prices, boolean liveSource) {
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.liveSource = liveSource;
        this.values = new ArrayList<>(prices);
        titleLabel.setText(symbol + " price history");
        valueLabel.setText("$" + String.format("%,.2f", currentPrice));
        sourceLabel.setText(liveSource ? "Yahoo Finance · daily history" : "Simulation · updates every 2 seconds");
        canvas.repaint();
    }

    private final class ChartCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int left = 54;
            int right = 12;
            int top = 12;
            int bottom = 28;
            int width = getWidth() - left - right;
            int height = getHeight() - top - bottom;
            if (width <= 0 || height <= 0) {
                g.dispose();
                return;
            }
            if (values.size() < 2) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.setColor(UITheme.MUTED);
                String text = values.isEmpty() ? "Price history is not available yet" : "Chart builds as prices update";
                g.drawString(text, left + 8, top + height / 2);
                g.dispose();
                return;
            }

            double minimum = Double.MAX_VALUE;
            double maximum = -Double.MAX_VALUE;
            for (double value : values) {
                minimum = Math.min(minimum, value);
                maximum = Math.max(maximum, value);
            }
            if (maximum - minimum < 0.01) {
                minimum -= 0.5;
                maximum += 0.5;
            } else {
                double padding = (maximum - minimum) * 0.12;
                minimum -= padding;
                maximum += padding;
            }

            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int i = 0; i <= 4; i++) {
                int y = top + i * height / 4;
                double labelValue = maximum - (maximum - minimum) * i / 4.0;
                g.setColor(UITheme.BORDER);
                g.drawLine(left, y, left + width, y);
                g.setColor(UITheme.MUTED);
                g.drawString(String.format("$%.2f", labelValue), 0, y + 4);
            }

            Path2D line = new Path2D.Double();
            for (int i = 0; i < values.size(); i++) {
                double x = left + (double) i * width / (values.size() - 1);
                double y = top + (maximum - values.get(i)) * height / (maximum - minimum);
                if (i == 0) {
                    line.moveTo(x, y);
                } else {
                    line.lineTo(x, y);
                }
            }
            g.setColor(UITheme.ACCENT);
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(UITheme.MUTED);
            g.drawString(liveSource ? "1 month ago" : "Earlier", left, top + height + 20);
            String end = liveSource ? "Latest" : "Now";
            g.drawString(end, left + width - g.getFontMetrics().stringWidth(end), top + height + 20);
            g.dispose();
        }
    }
}