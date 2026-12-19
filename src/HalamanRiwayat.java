import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HalamanRiwayat extends Halaman {
    private DefaultTableModel model = modelTabel(
            "ID", "Peminjam", "Judul", "Tgl Pinjam", "Batas Kembali", "Tgl Kembali", "Denda", "Status"
    );
    private JTable tabel = new JTable(model);
    private JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Dipinjam", "Dikembalikan"});
    private JButton btnMuat = Theme.tombol("Muat Ulang", true);
    private int nomorPemuatan;

    public HalamanRiwayat() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Riwayat Peminjaman"), BorderLayout.NORTH);

        JPanel filterPanel = Theme.kartu(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.add(Theme.label("Filter Status", 14, false, Theme.TEKS));
        cmbStatus.setPreferredSize(new Dimension(160, 34));
        filterPanel.add(cmbStatus);
        filterPanel.add(btnMuat);

        JPanel tengah = Theme.panel(new BorderLayout(0, 12));
        tengah.setBorder(new EmptyBorder(0, 0, 0, 0));
        tengah.add(filterPanel, BorderLayout.NORTH);
        tengah.add(Theme.tabel(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cmbStatus.addActionListener(e -> muat());
        btnMuat.addActionListener(e -> muat());
    }

    @Override
    public void muat() {
        nomorPemuatan++;
        int nomor = nomorPemuatan;
        String filterStatus = (String) cmbStatus.getSelectedItem();
        model.setRowCount(0);
        btnMuat.setEnabled(false);

        Thread thread = new Thread(() -> {
            PeminjamanDAO dao = new PeminjamanDAO();
            List<Object[]> daftar = dao.daftarRiwayat();
            String pesanError = dao.getPesanError();
            SwingUtilities.invokeLater(() -> tampilkan(nomor, filterStatus, daftar, pesanError));
        });
        thread.start();
    }

    private void tampilkan(int nomor, String filterStatus, List<Object[]> daftar, String pesanError) {
        if (nomor != nomorPemuatan) return;
        btnMuat.setEnabled(true);
        if (daftar == null) {
            tampilkanGagal(this, "Gagal memuat riwayat: " + pesanError);
            return;
        }
        for (Object[] baris : daftar) {
            String status = String.valueOf(baris[7]);
            if (!"Semua".equals(filterStatus) && !status.equals(filterStatus)) {
                continue;
            }
            Object[] tampil = baris.clone();
            if (tampil[5] == null) tampil[5] = "-";
            if (tampil[6] instanceof Integer) tampil[6] = Teks.rupiah((Integer) tampil[6]);
            model.addRow(tampil);
        }
    }
}
