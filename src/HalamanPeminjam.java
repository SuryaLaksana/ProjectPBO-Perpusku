import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HalamanPeminjam extends Halaman {
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();
    private final AnggotaDAO anggotaDAO = new AnggotaDAO();
    private final KoleksiDAO koleksiDAO = new KoleksiDAO();

    private final DefaultTableModel model = modelTabel(
            "ID", "Peminjam", "Judul", "Jenis", "Tgl Pinjam", "Batas Kembali", "Telat (Hari)", "Denda"
    );
    private final JTable tabel = new JTable(model);

    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JComboBox<Koleksi> cmbKoleksi = new JComboBox<>();
    private int idTerpilih = -1;

    public HalamanPeminjam() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Transaksi Peminjaman"), BorderLayout.NORTH);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        cmbAnggota.setPreferredSize(new Dimension(220, 34));
        cmbKoleksi.setPreferredSize(new Dimension(220, 34));
        baris(form, g, 0, "Anggota", cmbAnggota);
        baris(form, g, 1, "Koleksi", cmbKoleksi);

        JButton btnPinjam = Theme.tombol("Pinjam", true);
        JButton btnKembali = Theme.tombol("Kembalikan", false);
        JButton btnBersih = Theme.tombol("Bersihkan", false);
        JButton btnMuat = Theme.tombol("Muat Ulang", false);

        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnPinjam);
        tombol.add(btnKembali);
        tombol.add(btnBersih);
        tombol.add(btnMuat);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        g.insets = new Insets(14, 4, 4, 4);
        form.add(tombol, g);

        JPanel kiri = Theme.panel(new BorderLayout());
        kiri.setBorder(new EmptyBorder(0, 0, 0, 18));
        kiri.add(form, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        add(Theme.tabel(tabel), BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tabel.getSelectedRow();
                if (r >= 0) idTerpilih = (Integer) model.getValueAt(r, 0);
            }
        });

        btnPinjam.addActionListener(e -> pinjam());
        btnKembali.addActionListener(e -> kembalikan());
        btnBersih.addActionListener(e -> bersihkan());
        btnMuat.addActionListener(e -> refresh());
    }

    private void baris(JPanel p, GridBagConstraints g, int baris, String label, JComponent isi) {
        g.gridx = 0; g.gridy = baris; g.gridwidth = 1;
        p.add(Theme.label(label, 14, false, Theme.TEKS), g);
        g.gridx = 1;
        p.add(isi, g);
    }

    private void pinjam() {
        Anggota a = (Anggota) cmbAnggota.getSelectedItem();
        Koleksi k = (Koleksi) cmbKoleksi.getSelectedItem();
        if (a == null || k == null) {
            error(this, "Pilih anggota dan koleksi terlebih dahulu.");
            return;
        }
        int idPinjam = peminjamanDAO.pinjam(k.getId(), a.getId());
        if (idPinjam == -1) {
            error(this, peminjamanDAO.pesanError != null ? peminjamanDAO.pesanError : "Gagal meminjam.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Peminjaman berhasil dicatat (ID: " + idPinjam + ").");
        bersihkan();
        refresh();
    }

    private void kembalikan() {
        if (idTerpilih < 0) {
            error(this, "Pilih data peminjaman aktif di tabel dulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Kembalikan buku ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        int denda = peminjamanDAO.kembalikan(idTerpilih);
        if (denda == -1) {
            error(this, peminjamanDAO.pesanError != null ? peminjamanDAO.pesanError : "Gagal mengembalikan.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Koleksi dikembalikan. Total denda: " + Teks.rupiah(denda));
        bersihkan();
        refresh();
    }

    private void bersihkan() {
        idTerpilih = -1;
        if (cmbAnggota.getItemCount() > 0) cmbAnggota.setSelectedIndex(0);
        if (cmbKoleksi.getItemCount() > 0) cmbKoleksi.setSelectedIndex(0);
        tabel.clearSelection();
    }

    @Override
    public void refresh() {
        try {
            cmbAnggota.removeAllItems();
            for (Anggota a : anggotaDAO.getAll()) {
                cmbAnggota.addItem(a);
            }
            cmbKoleksi.removeAllItems();
            for (Koleksi k : koleksiDAO.getAll()) {
                cmbKoleksi.addItem(k);
            }

            model.setRowCount(0);
            java.util.List<Object[]> aktif = peminjamanDAO.daftarAktif();
            if (aktif != null) {
                for (Object[] baris : aktif) {
                    model.addRow(baris);
                }
            } else if (peminjamanDAO.pesanError != null) {
                error(this, "Gagal memuat peminjaman aktif: " + peminjamanDAO.pesanError);
            }
        } catch (Exception e) {
            error(this, "Gagal memuat data: " + e.getMessage());
        }
    }
}