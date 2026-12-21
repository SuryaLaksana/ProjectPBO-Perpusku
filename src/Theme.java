import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class Theme {
    static Color BIRU = new Color(27, 52, 89);
    static Color KUNING = new Color(212, 168, 62);
    static Color TEKS = new Color(45, 48, 58);
    static Color REDUP = new Color(110, 105, 95);
    static Color LATAR = new Color(250, 245, 234);
    static Color GARIS = new Color(228, 214, 184);
    static Color PUTIH = new Color(255, 252, 245);
    static Color MERAH = new Color(194, 90, 72);
    public static final Color PILIH = new Color(253, 236, 200);

    static JLabel label(String teks, int ukuran, boolean tebal, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font(Font.SANS_SERIF, tebal ? Font.BOLD : Font.PLAIN, ukuran));
        label.setForeground(warna);
        return label;
    }
    public static JLabel judulHalaman(String teks) {
        JLabel l = label(teks, 30, true, BIRU);
        l.setFont(new Font(Font.SERIF, Font.BOLD, 30));
        l.setBorder(new EmptyBorder(0, 0, 16, 0));
        return l;
    }

    static JButton tombol(String teks, boolean utama) {
        JButton tombol = new JButton(teks);
        tombol.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
                g2.setColor(KUNING);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
                g2.dispose();
                super.paint(g, c);
            }
        });
        tombol.setOpaque(false);
        tombol.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        tombol.setBackground(utama ? KUNING : PUTIH);
        tombol.setForeground(utama ? Color.WHITE : BIRU);
        tombol.setBorder(new EmptyBorder(9, 16, 9, 16));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel kartu(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PUTIH);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(GARIS);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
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

    public static JTextField field(int lebar) {
        JTextField f = new JTextField(lebar);
        f.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        f.setForeground(TEKS);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), new EmptyBorder(6, 8, 6, 8)));
        return f;
    }

     public static JScrollPane tabel(JTable t) {
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setBackground(PUTIH);
        t.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        t.setForeground(TEKS);
        t.setGridColor(GARIS);
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(BIRU);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
            }

            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s,
                                                           boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(BIRU);
                setForeground(PUTIH);
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, KUNING), new EmptyBorder(10, 8, 10, 8)));
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(PUTIH);
        return sp;
    }
}