import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Renders the Chashika store icon (512x512) from the same geometry used by the
 * adaptive launcher icon vector. Run: java tools/render_icon.java
 */
public class render_icon {

    public static void main(String[] args) throws Exception {
        int size = 512;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / 108.0, size / 108.0);

        // deep forest gradient
        g.setPaint(new GradientPaint(4f, 0f, new Color(0x27, 0x55, 0x3C), 104f, 108f, new Color(0x0B, 0x18, 0x10)));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // warm saffron glow, top right
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(90, 10), 76f,
                new float[]{0f, 1f},
                new Color[]{new Color(232, 168, 124, 76), new Color(232, 168, 124, 0)}));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // soft vignette bottom left
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(16, 98), 62f,
                new float[]{0f, 1f},
                new Color[]{new Color(0, 0, 0, 46), new Color(0, 0, 0, 0)}));
        g.fill(new Rectangle2D.Double(0, 0, 108, 108));

        // steam
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(251, 243, 228, 92));
        g.draw(curve(40, 49, 36, 44, 44, 41, 40, 36, 37, 32, 41, 30, 40, 27));
        g.setColor(new Color(251, 243, 228, 66));
        g.draw(curve(50, 49, 46, 44, 54, 41, 50, 36, 47, 32, 51, 30, 50, 28));

        // leaf sprig
        g.setColor(new Color(0x93, 0xBE, 0x8C));
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(curve(68, 45, 67.5, 47, 67, 49, 66.5, 50.5));

        g.fill(closed(68, 30, 74, 34, 74, 41, 68, 45, 62, 41, 62, 34, 68, 30));

        g.setColor(new Color(220, 235, 210, 210));
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(68, 33.5, 68, 42));

        // bowl body
        Path2D bowl = new Path2D.Double();
        bowl.moveTo(26, 59);
        bowl.curveTo(26, 70.5, 34, 78, 43.5, 78.8);
        bowl.lineTo(64.5, 78.8);
        bowl.curveTo(74, 78, 82, 70.5, 82, 59);
        bowl.closePath();
        g.setColor(new Color(0xFB, 0xF3, 0xE4));
        g.fill(bowl);

        // inner shade along the bottom
        Path2D bowlShade = new Path2D.Double();
        bowlShade.moveTo(54, 78.8);
        bowlShade.curveTo(45, 78.8, 36, 74, 31, 67);
        bowlShade.curveTo(37, 73, 45, 76, 54, 76);
        bowlShade.curveTo(63, 76, 71, 73, 77, 67);
        bowlShade.curveTo(72, 74, 63, 78.8, 54, 78.8);
        bowlShade.closePath();
        g.setColor(new Color(0xE7, 0xDA, 0xC4));
        g.fill(bowlShade);

        // foot
        Path2D foot = new Path2D.Double();
        foot.moveTo(48, 78.8);
        foot.lineTo(60, 78.8);
        foot.lineTo(60, 81.6);
        foot.curveTo(60, 82.7, 59.1, 83.4, 58, 83.4);
        foot.lineTo(50, 83.4);
        foot.curveTo(48.9, 83.4, 48, 82.7, 48, 81.6);
        foot.closePath();
        g.setColor(new Color(0xE7, 0xDA, 0xC4));
        g.fill(foot);

        // rim
        g.setColor(new Color(0xE0, 0x7A, 0x52));
        g.fill(new RoundRectangle2D.Double(25, 51, 58, 8, 8, 8));

        Path2D rimHighlight = new Path2D.Double();
        rimHighlight.moveTo(29, 51);
        rimHighlight.lineTo(79, 51);
        rimHighlight.curveTo(81, 51, 82.6, 51.8, 83.6, 53);
        rimHighlight.lineTo(24.4, 53);
        rimHighlight.curveTo(25.4, 51.8, 27, 51, 29, 51);
        rimHighlight.closePath();
        g.setColor(new Color(0xF0, 0x9A, 0x73));
        g.fill(rimHighlight);

        g.dispose();
        File out = new File("store/chashika-icon-512.png");
        ImageIO.write(image, "png", out);
        System.out.println("wrote " + out.getPath() + " (" + size + "x" + size + ")");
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
