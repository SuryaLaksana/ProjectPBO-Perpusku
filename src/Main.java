import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("PerpusKu");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTabbedPane tab = new JTabbedPane();
            HalamanBuku buku = new HalamanBuku();
            HalamanPeminjaman peminjaman = new HalamanPeminjaman();
            HalamanRiwayat riwayat = new HalamanRiwayat();
            tab.addTab("Data Buku", buku);
            tab.addTab("Peminjaman", peminjaman);
            tab.addTab("Riwayat Peminjaman", riwayat);
            tab.addChangeListener(e -> ((Halaman) tab.getSelectedComponent()).muat());
            buku.muat();
            frame.add(tab);
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
