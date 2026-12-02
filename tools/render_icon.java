import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Renders the Chashika store icon (512x512) and mirrors the geometry used by the
 * adaptive launcher icon vectors. Run: java tools/render_icon.java
 *
 * Design: vivid saffron -> pomegranate sunset, cream bowl of saffron rice topped
 * with barberries and herbs, glossy terracotta rim, rising steam.
 */
public class render_icon {

    static final int SIZE = 512;

    public static void main(String[] args) throws Exception {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(SIZE / 108.0, SIZE / 108.0);

        background(g);
        bowlShadow(g);
        steam(g);
        riceMound(g);
        bowl(g);
        sprig(g);

        g.dispose();
        File out = new File("store/chashika-icon-512.png");
        out.getParentFile().mkdirs();
        ImageIO.write(image, "png", out);
        System.out.println("wrote " + out.getPath() + " (" + SIZE + "x" + SIZE + ")");
    }

    /** Sunset gradient: saffron gold -> coral -> pomegranate. */
    private static void background(Graphics2D g) {
        g.setPaint(new GradientPaint(4f, 0f, new Color(0xFF, 0xD1, 0x4E), 88f, 108f, new Color(0xAF, 0x14, 0x28)));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // coral mid-band so the ramp passes through warm orange instead of going flat
        g.setPaint(new GradientPaint(0f, 30f, new Color(0xF9, 0x74, 0x33, 0), 108f, 80f, new Color(0xF3, 0x4F, 0x33, 165)));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // light bloom, top-left
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(18, 8), 46f,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 248, 206, 96), new Color(255, 248, 206, 0)}));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // warm depth, bottom-right
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(98, 106), 76f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x5E, 0x08, 0x16, 150), new Color(0x5E, 0x08, 0x16, 0)}));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // halo behind the bowl so the cream ceramic separates from the sky
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(54, 66), 34f,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 233, 186, 90), new Color(255, 233, 186, 0)}));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));
    }

    /** Soft specular streak across the upper-left, keeps the tile from looking flat. */
    private static void glow(Graphics2D g) {
        AffineTransform saved = g.getTransform();
        g.rotate(Math.toRadians(-24), 30, 26);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(30, 26), 34f,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, 34), new Color(255, 255, 255, 0)}));
        g.fill(new Ellipse2D.Double(-6, 16, 68, 20));
        g.setTransform(saved);
    }

    /** Elliptical contact shadow under the bowl. */
    private static void bowlShadow(Graphics2D g) {
        AffineTransform saved = g.getTransform();
        g.translate(54, 85.5);
        g.scale(1, 0.17);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(0, 0), 27f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x5A, 0x0C, 0x10, 105), new Color(0x5A, 0x0C, 0x10, 0)}));
        g.fill(new Ellipse2D.Double(-27, -27, 54, 54));
        g.setTransform(saved);
    }

    private static void steam(Graphics2D g) {
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // each wisp starts on the rice dome surface, so the base is hidden by the mound
        g.setColor(new Color(255, 252, 240, 150));
        g.draw(curve(46.0, 47.6,
                42.6, 44.0, 49.4, 41.0, 46.0, 37.4,
                42.6, 33.8, 49.4, 30.8, 46.0, 27.2,
                42.6, 23.6, 48.6, 20.6, 46.0, 17.8));
        g.setColor(new Color(255, 252, 240, 108));
        g.draw(curve(54.0, 44.4,
                50.6, 40.6, 57.4, 37.4, 54.0, 33.6,
                50.6, 29.8, 57.4, 26.6, 54.0, 22.8,
                50.6, 19.0, 56.6, 16.8, 54.0, 14.8));
        g.setColor(new Color(255, 252, 240, 72));
        g.draw(curve(62.0, 47.2,
                58.6, 43.8, 65.4, 40.8, 62.0, 37.4,
                58.6, 34.0, 65.4, 31.0, 62.0, 27.6,
                58.6, 24.2, 64.6, 22.4, 62.0, 20.8));
    }

    /** Saffron rice dome with barberries and chopped herbs. */
    private static void riceMound(Graphics2D g) {
        Path2D mound = closed(
                30.5, 58.5,
                32.0, 48.5, 41.0, 42.6, 54.0, 42.6,
                67.0, 42.6, 76.0, 48.5, 77.5, 58.5);
        g.setPaint(new GradientPaint(0f, 42f, new Color(0xFF, 0xE6, 0xAE), 0f, 59f, new Color(0xEE, 0x9F, 0x33)));
        g.fill(mound);

        // soft highlight on the crown
        AffineTransform saved = g.getTransform();
        g.translate(46, 48);
        g.scale(1, 0.62);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(0, 0), 14f,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 235, 120), new Color(255, 255, 235, 0)}));
        g.fill(new Ellipse2D.Double(-14, -14, 28, 28));
        g.setTransform(saved);

        // barberries
        g.setColor(new Color(0xC0, 0x28, 0x28));
        double[][] berries = {
            {44.5, 50.4}, {49.0, 47.2}, {53.6, 50.8}, {58.4, 47.8},
            {62.8, 50.2}, {67.0, 53.0}, {46.8, 54.2}, {57.0, 53.2}, {52.0, 54.6}
        };
        for (double[] b : berries) {
            g.fill(new Ellipse2D.Double(b[0] - 1.25, b[1] - 1.25, 2.5, 2.5));
        }
        g.setColor(new Color(255, 150, 140, 190));
        for (double[] b : berries) {
            g.fill(new Ellipse2D.Double(b[0] - 0.75, b[1] - 0.95, 0.85, 0.85));
        }

        // herb flecks
        g.setColor(new Color(0x3F, 0x7A, 0x3C, 220));
        double[][] herbs = {
            {47.0, 52.6}, {55.6, 46.4}, {61.0, 52.4}, {65.6, 50.6},
            {51.2, 49.4}, {59.8, 55.0}, {42.8, 53.0}
        };
        for (double[] h : herbs) {
            g.fill(new Ellipse2D.Double(h[0] - 1.5, h[1] - 0.8, 3.0, 1.6));
        }
    }

    private static void bowl(Graphics2D g) {
        // body
        Path2D body = new Path2D.Double();
        body.moveTo(29, 58);
        body.curveTo(29, 70.5, 36.5, 77.6, 46, 78.6);
        body.lineTo(62, 78.6);
        body.curveTo(71.5, 77.6, 79, 70.5, 79, 58);
        body.closePath();
        g.setPaint(new GradientPaint(0f, 58f, new Color(0xFF, 0xFA, 0xEF), 0f, 79f, new Color(0xEC, 0xD6, 0xB8)));
        g.fill(body);

        // right-side shading for roundness
        Path2D shade = new Path2D.Double();
        shade.moveTo(62, 78.6);
        shade.curveTo(71.5, 77.6, 79, 70.5, 79, 58);
        shade.lineTo(72, 58);
        shade.curveTo(72, 69, 68, 76.2, 62, 78.6);
        shade.closePath();
        g.setPaint(new GradientPaint(68f, 58f, new Color(0xE2, 0xC7, 0xA4, 90), 79f, 74f, new Color(0xD3, 0xB0, 0x88, 150)));
        g.fill(shade);

        // foot
        Path2D foot = new Path2D.Double();
        foot.moveTo(46.5, 78.4);
        foot.lineTo(61.5, 78.4);
        foot.lineTo(61.5, 81.0);
        foot.curveTo(61.5, 82.2, 60.6, 83.0, 59.4, 83.0);
        foot.lineTo(48.6, 83.0);
        foot.curveTo(47.4, 83.0, 46.5, 82.2, 46.5, 81.0);
        foot.closePath();
        g.setColor(new Color(0xD6, 0xBC, 0x9A));
        g.fill(foot);

        // rim
        g.setPaint(new GradientPaint(0f, 54f, new Color(0xFF, 0x9E, 0x6E), 0f, 61.5f, new Color(0xD9, 0x5C, 0x33)));
        g.fill(new RoundRectangle2D.Double(27.6, 54.2, 52.8, 7.6, 7.6, 7.6));

        // rim gloss
        Path2D gloss = new Path2D.Double();
        gloss.moveTo(31.4, 54.9);
        gloss.lineTo(76.6, 54.9);
        gloss.curveTo(78.4, 54.9, 79.6, 55.6, 80.2, 56.8);
        gloss.lineTo(27.8, 56.8);
        gloss.curveTo(28.4, 55.6, 29.6, 54.9, 31.4, 54.9);
        gloss.closePath();
        g.setColor(new Color(255, 220, 196, 175));
        g.fill(gloss);
    }

    /** Single mint leaf on a thin stem, resting on the right of the rim. */
    private static void sprig(Graphics2D g) {
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x2E, 0x66, 0x42));
        g.draw(curve(71.4, 55.6, 71.9, 51.6, 72.4, 47.8, 72.8, 44.6));

        g.setPaint(new GradientPaint(69f, 32f, new Color(0xC8, 0xF0, 0x98), 79f, 46f, new Color(0x2F, 0x7C, 0x45)));
        g.fill(closed(72.6, 44.8,
                69.0, 38.4, 71.6, 32.4, 79.0, 31.6,
                78.4, 39.4, 76.0, 43.2, 72.6, 44.8));

        g.setColor(new Color(0xEC, 0xF8, 0xD8, 205));
        g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(73.1, 44.0, 78.0, 33.0));
        g.draw(new Line2D.Double(75.2, 40.6, 77.2, 39.2));
        g.draw(new Line2D.Double(76.2, 37.8, 78.2, 36.4));
    }

    /** Builds a path from a flat list: x0,y0 then groups of 6 (c1x,c1y,c2x,c2y,x,y). */
    private static Path2D curve(double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i + 5 < p.length; i += 6) {
            path.curveTo(p[i], p[i + 1], p[i + 2], p[i + 3], p[i + 4], p[i + 5]);
        }
        return path;
    }

    /** Builds a closed path from a flat list: x0,y0 then groups of 6. */
    private static Path2D closed(double... p) {
        Path2D path = curve(p);
        path.closePath();
        return path;
    }
}
