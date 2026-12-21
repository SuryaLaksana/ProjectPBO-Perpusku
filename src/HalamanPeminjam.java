import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HalamanPeminjam extends Halaman {
    private DefaultTableModel model = modelTabel(
            "ID", "Nama", "Telepon", "Jenis", "ID Member", "Sedang Dipinjam"
    );
    private JTable tabel = new JTable(model);
    private JButton btnMuat = Theme.tombol("Muat Ulang", true);
    private int nomorPemuatan;

    public HalamanPeminjam() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Data Peminjam"), BorderLayout.NORTH);
        add(Theme.tabel(tabel), BorderLayout.CENTER);

        JPanel bawah = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        bawah.add(btnMuat);
        add(bawah, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muat());
    }

    @Override
    public void muat() {
        nomorPemuatan++;
        int nomor = nomorPemuatan;
        model.setRowCount(0);
        btnMuat.setEnabled(false);

        Thread thread = new Thread(() -> {
            PeminjamDAO dao = new PeminjamDAO();
            List<Object[]> daftar = dao.daftarPeminjam();
            String pesanError = dao.pesanError;
            SwingUtilities.invokeLater(() -> tampilkan(nomor, daftar, pesanError));
        });
        thread.start();
    }

    private void tampilkan(int nomor, List<Object[]> daftar, String pesanError) {
        if (nomor != nomorPemuatan) return;
        btnMuat.setEnabled(true);
        if (daftar == null) {
            tampilkanGagal(this, "Gagal memuat peminjam: " + pesanError);
            return;
        }
        for (Object[] baris : daftar) {
            model.addRow(baris);
        }
    }
}