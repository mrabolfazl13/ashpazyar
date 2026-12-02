import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/**
 * Prepares the offline recipe photos bundled in assets/food.
 *
 * Reads a plan file with lines of the form:  <slot> <source-image>
 * For each source: center-crop to 4:3, scale to 640x480, then apply a gentle
 * editorial grade (auto-levels, saturation, warmth, vignette, light sharpening)
 * so photos from different sources look like one cohesive set.
 *
 * Run: java tools/prepare_photos.java tools/photo-plan.txt
 */
public class prepare_photos {

    static final int OUT_W = 640;
    static final int OUT_H = 480;
    static final float QUALITY = 0.84f;

    public static void main(String[] args) throws Exception {
        File plan = new File(args.length > 0 ? args[0] : "tools/photo-plan.txt");
        File outDir = new File(args.length > 1 ? args[1] : "app/src/main/assets/food");
        if (!plan.exists()) {
            System.out.println("missing plan: " + plan);
            return;
        }
        outDir.mkdirs();

        List<String> names = new ArrayList<>();
        long total = 0;
        int ok = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(plan))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;
                String slot = parts[0];
                File src = new File(parts[1]);
                if (!src.exists()) {
                    System.out.println("MISSING " + slot + " <- " + src.getPath());
                    skipped++;
                    continue;
                }
                BufferedImage img = ImageIO.read(src);
                if (img == null) {
                    System.out.println("UNREADABLE " + src.getPath());
                    skipped++;
                    continue;
                }
                BufferedImage out = grade(cover(img));
                File target = new File(outDir, slot + ".jpg");
                writeJpeg(out, target);
                total += target.length();
                names.add(slot);
                ok++;
                System.out.printf("ok %-14s %5d B  <- %s%n", slot, target.length(), src.getName());
            }
        }

        System.out.println("wrote " + ok + " photos, skipped " + skipped
                + ", total " + (total / 1024) + " KB");
        System.out.println("slots: " + String.join(",", names));
    }

    /** Scale to cover OUT_W x OUT_H, then center-crop. */
    private static BufferedImage cover(BufferedImage src) {
        double scale = Math.max(OUT_W / (double) src.getWidth(), OUT_H / (double) src.getHeight());
        int sw = (int) Math.round(src.getWidth() * scale);
        int sh = (int) Math.round(src.getHeight() * scale);
        BufferedImage scaled = new BufferedImage(sw, sh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, sw, sh, null);
        g.dispose();

        int x = (sw - OUT_W) / 2;
        int y = (sh - OUT_H) / 2;
        BufferedImage cropped = new BufferedImage(OUT_W, OUT_H, BufferedImage.TYPE_INT_RGB);
        Graphics2D cg = cropped.createGraphics();
        cg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        cg.drawImage(scaled, -x, -y, null);
        cg.dispose();
        return cropped;
    }

    /** Gentle editorial grade: auto-levels, contrast, saturation, warmth, vignette. */
    private static BufferedImage grade(BufferedImage src) {
        int[] samples = new int[OUT_W * OUT_H / 12];
        int n = 0;
        for (int y = 0; y < OUT_H; y += 4) {
            for (int x = 0; x < OUT_W; x += 4) {
                if (n >= samples.length) break;
                int rgb = src.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                samples[n++] = (int) (0.299 * r + 0.587 * g + 0.114 * b);
            }
        }
        Arrays.sort(samples, 0, n);
        int lo = samples[(int) (n * 0.02)];
        int hi = samples[(int) (n * 0.98)];
        if (hi - lo < 40) {
            lo = Math.max(0, lo - 20);
            hi = Math.min(255, hi + 20);
        }
        final double levelScale = 255.0 / (hi - lo);
        final double levelBase = lo;

        BufferedImage out = new BufferedImage(OUT_W, OUT_H, BufferedImage.TYPE_INT_RGB);
        double cx = (OUT_W - 1) / 2.0;
        double cy = (OUT_H - 1) / 2.0;
        double maxD = Math.sqrt(cx * cx + cy * cy);

        for (int y = 0; y < OUT_H; y++) {
            for (int x = 0; x < OUT_W; x++) {
                int rgb = src.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // auto-levels blended at 72% so the result stays natural
                double nr = 0.72 * clamp255((r - levelBase) * levelScale) + 0.28 * r;
                double ng = 0.72 * clamp255((g - levelBase) * levelScale) + 0.28 * g;
                double nb = 0.72 * clamp255((b - levelBase) * levelScale) + 0.28 * b;

                // saturation + subtle warmth
                double gray = 0.299 * nr + 0.587 * ng + 0.114 * nb;
                nr = gray + (nr - gray) * 1.12;
                ng = gray + (ng - gray) * 1.12;
                nb = gray + (nb - gray) * 1.12;
                nr *= 1.025;
                nb *= 0.985;

                // light vignette
                double d = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy)) / maxD;
                double vig = 1.0 - 0.11 * d * d;
                nr *= vig;
                ng *= vig;
                nb *= vig;

                out.setRGB(x, y, (clamp255(nr) << 16) | (clamp255(ng) << 8) | clamp255(nb));
            }
        }

        // gentle sharpening
        float k = 0.12f;
        float[] data = {
            0f, -k, 0f,
            -k, 1f + 4f * k, -k,
            0f, -k, 0f
        };
        return new ConvolveOp(new Kernel(3, 3, data), ConvolveOp.EDGE_NO_OP, null).filter(out, null);
    }

    private static int clamp255(double v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return (int) Math.round(v);
    }

    private static void writeJpeg(BufferedImage image, File target) throws Exception {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        try (ImageOutputStream stream = ImageIO.createImageOutputStream(target)) {
            writer.setOutput(stream);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(QUALITY);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }
}
