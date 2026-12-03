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
        g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D horns = new Path2D.Double();
        horns.moveTo(23, 27);
        horns.curveTo(16, 22, 12, 14, 8, 7);
        horns.curveTo(7, 17, 12, 25, 22, 31);
        horns.moveTo(41, 27);
        horns.curveTo(48, 22, 52, 14, 56, 7);
        horns.curveTo(57, 17, 52, 25, 42, 31);
        g.draw(horns);

        Path2D ears = new Path2D.Double();
        ears.moveTo(20, 29);
        ears.lineTo(8, 27);
        ears.lineTo(17, 39);
        ears.closePath();
        ears.moveTo(44, 29);
        ears.lineTo(56, 27);
        ears.lineTo(47, 39);
        ears.closePath();
        g.fill(ears);

        Path2D head = new Path2D.Double();
        head.moveTo(22, 24);
        head.curveTo(27, 19, 37, 19, 42, 24);
        head.lineTo(46, 34);
        head.curveTo(45, 44, 40, 52, 32, 58);
        head.curveTo(24, 52, 19, 44, 18, 34);
        head.closePath();
        g.fill(head);

        g.setColor(NAVY);
        g.fillOval(23, 36, 4, 3);
        g.fillOval(37, 36, 4, 3);
        g.setColor(new Color(225, 151, 48));
        g.fillOval(22, 44, 20, 10);
        g.setColor(NAVY);
        g.fillOval(27, 47, 3, 2);
        g.fillOval(34, 47, 3, 2);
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
