import javax.swing.*;
import java.awt.*;

// Ikon garis sederhana yang digambar sendiri, jadi tidak perlu file gambar.
public class Ikon implements Icon {
    private String jenis;
    private Color warna;

    Ikon(String jenis, Color warna) {
        this.jenis = jenis;
        this.warna = warna;
    }

    @Override
    public int getIconWidth() {
        return 18;
    }

    @Override
    public int getIconHeight() {
        return 18;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.6f));
        if (jenis.equals("buku")) {
            g2.drawRoundRect(3, 2, 12, 14, 3, 3);
            g2.drawLine(6, 2, 6, 16);
        } else if (jenis.equals("pinjam")) {
            g2.drawLine(2, 6, 14, 6);
            g2.drawLine(11, 3, 14, 6);
            g2.drawLine(11, 9, 14, 6);
            g2.drawLine(4, 12, 16, 12);
            g2.drawLine(4, 12, 7, 15);
        } else if (jenis.equals("jam")) {
            g2.drawOval(2, 2, 14, 14);
            g2.drawLine(9, 5, 9, 9);
            g2.drawLine(9, 9, 12, 11);
        } else {
            g2.drawOval(6, 2, 6, 6);
            g2.drawArc(3, 10, 12, 11, 0, 180);
        }
        g2.dispose();
    }
}