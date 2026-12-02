import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import javax.imageio.ImageIO;

/** Contact sheet for reviewing downloaded food photos. */
public class montage {
    static final int CELL = 220;
    static final int PAD = 8;
    static final int COLS = 5;

    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "food-photos/raw");
        File out = new File(args.length > 1 ? args[1] : "food-photos/contact-sheet.png");
        File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".jpg"));
        if (files == null || files.length == 0) {
            System.out.println("no files in " + dir);
            return;
        }
        Arrays.sort(files, Comparator.comparing(File::getName));
        int rows = (files.length + COLS - 1) / COLS;
        int w = COLS * (CELL + PAD) + PAD;
        int h = rows * (CELL + 26 + PAD) + PAD;
        BufferedImage sheet = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x11, 0x14, 0x12));
        g.fillRect(0, 0, w, h);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));

        for (int i = 0; i < files.length; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = PAD + col * (CELL + PAD);
            int y = PAD + row * (CELL + 26 + PAD);
            BufferedImage img = ImageIO.read(files[i]);
            if (img != null) {
                double scale = Math.min(CELL / (double) img.getWidth(), CELL / (double) img.getHeight());
                int dw = (int) Math.round(img.getWidth() * scale);
                int dh = (int) Math.round(img.getHeight() * scale);
                g.drawImage(img, x + (CELL - dw) / 2, y + (CELL - dh) / 2, dw, dh, null);
            }
            g.setColor(Color.WHITE);
            String label = files[i].getName().replace(".jpg", "");
            g.drawString(label, x + 2, y + CELL + 18);
        }
        g.dispose();
        ImageIO.write(sheet, "png", out);
        System.out.println("wrote " + out.getPath() + " (" + files.length + " photos)");
    }
}
