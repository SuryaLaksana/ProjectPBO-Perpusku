import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HalamanAnggota extends Halaman {
    private final AnggotaDAO dao = new AnggotaDAO();
    private final DefaultTableModel model = modelTabel("ID", "Nama", "Telepon");
    private final JTable tabel = new JTable(model);
    private final JTextField txtNama = Theme.field(18);
    private final JTextField txtTelepon = Theme.field(18);
    private int idTerpilih = -1;

    public HalamanAnggota() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Data Anggota"), BorderLayout.NORTH);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        baris(form, g, 0, "Nama", txtNama);
        baris(form, g, 1, "Telepon", txtTelepon);

        JButton btnTambah = Theme.tombol("Tambah", true);
        JButton btnUbah = Theme.tombol("Ubah", false);
        JButton btnHapus = Theme.tombol("Hapus", false);
        JButton btnBersih = Theme.tombol("Bersihkan", false);
        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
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
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
    }

    private void baris(JPanel p, GridBagConstraints g, int baris, String label, JComponent isi) {
        g.gridx = 0; g.gridy = baris; g.gridwidth = 1;
        p.add(Theme.label(label, 14, false, Theme.TEKS), g);
        g.gridx = 1;
        p.add(isi, g);
    }

    private Anggota dariForm(int id) {
        return new Anggota(id, txtNama.getText().trim(), txtTelepon.getText().trim());
    }

    private boolean valid() {
        String nama = txtNama.getText().trim();
        String telepon = txtTelepon.getText().trim();
        if (nama.isEmpty()) {
            error(this, "Nama tidak boleh kosong.");
            return false;
        }
        if (!telepon.isEmpty() && !telepon.matches("\\d{8,15}")) {
            error(this, "Telepon harus berupa angka saja, 8-15 digit.");
            return false;
        }
        return true;
    }

    private void tambah() {
        if (!valid()) return;
        try {
            dao.tambah(dariForm(0));
            bersihkan();
            refresh();
        } catch (Exception e) {
            error(this, "Gagal menambah: " + e.getMessage());
        }
    }

    private void ubah() {
        if (idTerpilih < 0) { error(this, "Pilih data di tabel dulu."); return; }
        if (!valid()) return;
        try {
            dao.ubah(dariForm(idTerpilih));
            bersihkan();
            refresh();
        } catch (Exception e) {
            error(this, "Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih < 0) { error(this, "Pilih data di tabel dulu."); return; }
        try {
            if (dao.punyaRiwayat(idTerpilih)) {
                error(this, "Anggota ini masih punya riwayat peminjaman, jadi tidak bisa dihapus.");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Hapus anggota ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            dao.hapus(idTerpilih);
            bersihkan();
            refresh();
        } catch (Exception e) {
            error(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        idTerpilih = (Integer) model.getValueAt(r, 0);
        Object nama = model.getValueAt(r, 1);
        Object telepon = model.getValueAt(r, 2);
        txtNama.setText(nama == null ? "" : nama.toString());
        txtTelepon.setText(telepon == null ? "" : telepon.toString());
    }

    private void bersihkan() {
        idTerpilih = -1;
        txtNama.setText("");
        txtTelepon.setText("");
        tabel.clearSelection();
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Anggota a : dao.getAll()) {
                model.addRow(new Object[]{a.getId(), a.getNama(), a.getTelepon()});
            }
        } catch (Exception e) {
            error(this, "Gagal memuat anggota: " + e.getMessage());
        }
    }
}