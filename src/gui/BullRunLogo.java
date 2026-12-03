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

/** A compact, scalable BullRun bull mark used by the app and its windows. */
public final class BullRunLogo implements Icon {
    private static final int DESIGN_SIZE = 64;
    private static final Color NAVY = new Color(20, 31, 51);
    private static final Color GOLD = new Color(247, 184, 61);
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
        g.setColor(NAVY);
        g.fillRoundRect(1, 1, 62, 62, 18, 18);

        g.setColor(GOLD);
        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D horns = new Path2D.Double();
        horns.moveTo(21, 23);
        horns.curveTo(15, 19, 12, 12, 6, 10);
        horns.curveTo(8, 18, 12, 25, 20, 29);
        horns.moveTo(43, 23);
        horns.curveTo(49, 19, 52, 12, 58, 10);
        horns.curveTo(56, 18, 52, 25, 44, 29);
        g.draw(horns);

        Path2D ears = new Path2D.Double();
        ears.moveTo(20, 25);
        ears.lineTo(8, 23);
        ears.lineTo(16, 35);
        ears.closePath();
        ears.moveTo(44, 25);
        ears.lineTo(56, 23);
        ears.lineTo(48, 35);
        ears.closePath();
        g.fill(ears);

        Path2D head = new Path2D.Double();
        head.moveTo(21, 22);
        head.curveTo(25, 18, 39, 18, 43, 22);
        head.curveTo(47, 29, 44, 40, 40, 47);
        head.lineTo(36, 54);
        head.curveTo(34, 58, 30, 58, 28, 54);
        head.lineTo(24, 47);
        head.curveTo(20, 40, 17, 29, 21, 22);
        head.closePath();
        g.fill(head);

        g.setColor(NAVY);
        g.fillOval(23, 33, 5, 3);
        g.fillOval(36, 33, 5, 3);
        g.fillOval(27, 45, 10, 7);
        g.setColor(GOLD);
        g.fillOval(29, 47, 2, 2);
        g.fillOval(33, 47, 2, 2);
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
