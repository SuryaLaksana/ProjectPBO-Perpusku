import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class Theme {
    static Color BIRU = new Color(23, 56, 89);
    static Color KUNING = new Color(244, 190, 75);
    static Color TEKS = new Color(45, 62, 78);
    static Color REDUP = new Color(80, 97, 112);
    static Color LATAR = new Color(244, 247, 250);
    static Color GARIS = new Color(208, 219, 229);
    static Color PUTIH = Color.WHITE;

    static JLabel label(String teks, int ukuran, boolean tebal, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font(Font.SANS_SERIF, tebal ? Font.BOLD : Font.PLAIN, ukuran));
        label.setForeground(warna);
        return label;
    }

    static JButton tombol(String teks, boolean utama) {
        JButton tombol = new JButton(teks);
        tombol.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        tombol.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        tombol.setBackground(utama ? KUNING : PUTIH);
        tombol.setForeground(BIRU);
        tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(utama ? KUNING.darker() : GARIS),
                new EmptyBorder(9, 16, 9, 16)));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel kartu(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(PUTIH);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    static void halaman(JPanel panel) {
        panel.setBackground(LATAR);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
    }

    static JPanel baris(String nama, String nilai, boolean tebal) {
        JPanel panel = panel(new BorderLayout(16, 0));
        panel.add(label(nama, 15, tebal, TEKS), BorderLayout.WEST);
        panel.add(label(nilai, 15, tebal, BIRU), BorderLayout.EAST);
        return panel;
    }
}
