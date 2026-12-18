import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HalamanRiwayat extends Halaman {
    private final PeminjamanDAO dao = new PeminjamanDAO();
    private final DefaultTableModel model = modelTabel(
            "ID", "Peminjam", "Judul", "Tgl Pinjam", "Batas Kembali", "Tgl Kembali", "Denda", "Status"
    );
    private final JTable tabel = new JTable(model);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Semua", "Dipinjam", "Dikembalikan"});

    public HalamanRiwayat() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Riwayat Peminjaman"), BorderLayout.NORTH);

        JPanel filterPanel = Theme.kartu(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterPanel.add(Theme.label("Filter Status", 14, false, Theme.TEKS));
        cmbStatus.setPreferredSize(new Dimension(160, 34));
        filterPanel.add(cmbStatus);

        JButton btnMuat = Theme.tombol("Muat Ulang", true);
        filterPanel.add(btnMuat);

        JPanel tengah = Theme.panel(new BorderLayout(0, 12));
        tengah.setBorder(new EmptyBorder(0, 0, 0, 0));
        tengah.add(filterPanel, BorderLayout.NORTH);
        tengah.add(Theme.tabel(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cmbStatus.addActionListener(e -> refresh());
        btnMuat.addActionListener(e -> refresh());
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        List<Object[]> data = dao.daftarRiwayat();
        if (data == null) {
            error(this, "Gagal memuat riwayat: " + dao.pesanError);
            return;
        }
        String filterStatus = (String) cmbStatus.getSelectedItem();
        for (Object[] baris : data) {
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