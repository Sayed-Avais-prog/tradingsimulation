package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

/** A bull and rising-market logo, with a split red and green circular ring. */
public final class BullRunLogo implements Icon {
    private static final int DESIGN_SIZE = 128;
    private static final Color BULL_RED = new Color(220, 54, 68);
    private static final Color CHART_GREEN = new Color(40, 166, 111);
    private static final Color DARK_RED = new Color(151, 34, 48);
    private final int size;

    public BullRunLogo(int size) {
        this.size = Math.max(16, size);
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        double scale = size / (double) DESIGN_SIZE;
        g.translate(x, y);
        g.scale(scale, scale);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(CHART_GREEN);
        g.drawArc(8, 8, 112, 112, 90, 180);
        g.setColor(BULL_RED);
        g.drawArc(8, 8, 112, 112, -90, 180);

        // Rising bars and a connected price line sit on the green, chart side.
        g.setColor(CHART_GREEN);
        g.fillRoundRect(25, 72, 10, 25, 4, 4);
        g.fillRoundRect(41, 62, 10, 35, 4, 4);
        g.fillRoundRect(57, 51, 10, 46, 4, 4);
        Path2D trend = new Path2D.Double();
        trend.moveTo(22, 70);
        trend.lineTo(38, 60);
        trend.lineTo(52, 53);
        trend.lineTo(68, 42);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(trend);

        // Broad curved horns, ears and a tapered face make the red mark read as a bull.
        g.setColor(BULL_RED);
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D horns = new Path2D.Double();
        horns.moveTo(83, 53);
        horns.curveTo(77, 45, 73, 35, 66, 34);
        horns.curveTo(67, 45, 72, 53, 82, 59);
        horns.moveTo(101, 53);
        horns.curveTo(107, 45, 111, 35, 118, 34);
        horns.curveTo(117, 45, 112, 53, 102, 59);
        g.draw(horns);

        Path2D ears = new Path2D.Double();
        ears.moveTo(81, 56);
        ears.lineTo(69, 54);
        ears.lineTo(78, 67);
        ears.closePath();
        ears.moveTo(103, 56);
        ears.lineTo(115, 54);
        ears.lineTo(106, 67);
        ears.closePath();
        g.fill(ears);

        Path2D head = new Path2D.Double();
        head.moveTo(82, 50);
        head.curveTo(88, 44, 96, 44, 102, 50);
        head.lineTo(108, 68);
        head.curveTo(106, 82, 100, 94, 92, 102);
        head.curveTo(84, 94, 78, 82, 76, 68);
        head.closePath();
        g.fill(head);

        g.setColor(Color.WHITE);
        g.fillOval(82, 66, 4, 3);
        g.fillOval(98, 66, 4, 3);
        g.setColor(DARK_RED);
        g.fillOval(80, 81, 24, 13);
        g.setColor(BULL_RED);
        g.fillOval(84, 84, 4, 3);
        g.fillOval(96, 84, 4, 3);
        g.dispose();
    }

    /** Returns a desktop-sized image of the same vector mark. */
    public static BufferedImage image(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        new BullRunLogo(size).paintIcon(null, graphics, 0, 0);
        graphics.dispose();
        return image;
    }
}
