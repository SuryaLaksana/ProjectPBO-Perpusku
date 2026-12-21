import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormLogin(petugas -> bukaAplikasi(petugas)).setVisible(true);
        });
    }

    private static void bukaAplikasi(Petugas petugas) {
        JFrame frame = new JFrame("PerpusKu - Petugas: " + petugas.getNama());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        CardLayout navigasi = new CardLayout();
        JPanel isi = new JPanel(navigasi);
        Halaman[] daftar = {new HalamanBuku(), new HalamanPeminjaman(),
                new HalamanRiwayat(), new HalamanPeminjam()};
        String[] nama = {"Data Buku", "Peminjaman", "Riwayat Peminjaman", "Data Peminjam"};
        String[] ikon = {"buku", "pinjam", "jam", "orang"};
        JButton[] menu = new JButton[nama.length];

        JPanel kiri = Theme.panel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        for (int i = 0; i < nama.length; i++) {
            int nomor = i;
            isi.add(daftar[i], nama[i]);
            menu[i] = new JButton(nama[i]);
            menu[i].setIcon(new Ikon(ikon[i], Theme.KUNING));
            menu[i].setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            menu[i].setContentAreaFilled(false);
            menu[i].setFocusPainted(false);
            menu[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            menu[i].addActionListener(e -> {
                navigasi.show(isi, nama[nomor]);
                pilihMenu(menu, nomor);
                daftar[nomor].muat();
            });
            kiri.add(menu[i]);
        }
        pilihMenu(menu, 0);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss");
        JLabel jam = Theme.label(LocalTime.now().format(format), 15, true, Color.WHITE);
        jam.setBorder(new EmptyBorder(0, 0, 0, 24));
        new Timer(1000, e -> jam.setText(LocalTime.now().format(format))).start();

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(Theme.BIRU);
        atas.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.KUNING));
        atas.add(kiri, BorderLayout.WEST);
        atas.add(jam, BorderLayout.EAST);

        frame.add(atas, BorderLayout.NORTH);
        frame.add(isi, BorderLayout.CENTER);
        daftar[0].muat();
        frame.setSize(1150, 700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void pilihMenu(JButton[] menu, int aktif) {
        for (int i = 0; i < menu.length; i++) {
            menu[i].setForeground(i == aktif ? Theme.KUNING : Color.WHITE);
            menu[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 0, i == aktif ? Theme.KUNING : Theme.BIRU),
                    new EmptyBorder(8, 10, 8, 10)));
        }
    }
}