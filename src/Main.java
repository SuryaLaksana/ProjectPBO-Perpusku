import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("PerpusKu");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTabbedPane tab = new JTabbedPane();
            HalamanKoleksi koleksi = new HalamanKoleksi();
            HalamanAnggota anggota = new HalamanAnggota();
            tab.addTab("Data Koleksi", koleksi);
            tab.addTab("Data Anggota", anggota);
            tab.addChangeListener(e -> ((Halaman) tab.getSelectedComponent()).refresh());
            koleksi.refresh();
            f.add(tab);
            f.setSize(1000, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}