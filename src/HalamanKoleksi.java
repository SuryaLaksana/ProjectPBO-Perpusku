import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HalamanKoleksi extends Halaman {
    private final KoleksiDAO dao = new KoleksiDAO();
    private final DefaultTableModel model = modelTabel("ID", "Judul", "Penulis", "Tahun Terbit", "Jenis", "Stok");
    private final JTable tabel = new JTable(model);
    private final JTextField txtJudul = Theme.field(18);
    private final JTextField txtPenulis = Theme.field(18);
    private final JTextField txtTahunTerbit = Theme.field(18);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Fiksi", "Non-Fiksi"});
    private final JSpinner spnStok = new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private int idTerpilih = -1;

    public HalamanKoleksi() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Data Koleksi"), BorderLayout.NORTH);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        baris(form, g, 0, "Judul", txtJudul);
        baris(form, g, 1, "Penulis", txtPenulis);
        baris(form, g, 2, "Tahun Terbit", txtTahunTerbit);
        baris(form, g, 3, "Jenis", cmbJenis);
        baris(form, g, 4, "Stok", spnStok);

        JButton btnTambah = Theme.tombol("Tambah", true);
        JButton btnUbah = Theme.tombol("Ubah", false);
        JButton btnHapus = Theme.tombol("Hapus", false);
        JButton btnBersih = Theme.tombol("Bersihkan", false);
        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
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

    private Koleksi dariForm(int id) {
        return KoleksiDAO.buat(
                id,
                txtJudul.getText().trim(),
                txtPenulis.getText().trim(),
                txtTahunTerbit.getText().trim(),
                (String) cmbJenis.getSelectedItem(),
                (Integer) spnStok.getValue()
        );
    }

    private boolean valid() {
        if (txtJudul.getText().trim().isEmpty()) {
            error(this, "Judul tidak boleh kosong.");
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
        int ok = JOptionPane.showConfirmDialog(this, "Hapus koleksi ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.hapus(idTerpilih);
            bersihkan();
            refresh();
        } catch (Exception e) {
            error(this, "Gagal menghapus. Koleksi mungkin masih punya riwayat peminjaman.\n" + e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        idTerpilih = (Integer) model.getValueAt(r, 0);
        Object judul = model.getValueAt(r, 1);
        Object penulis = model.getValueAt(r, 2);
        Object tahun = model.getValueAt(r, 3);
        txtJudul.setText(judul == null ? "" : judul.toString());
        txtPenulis.setText(penulis == null ? "" : penulis.toString());
        txtTahunTerbit.setText(tahun == null ? "" : tahun.toString());
        cmbJenis.setSelectedItem(model.getValueAt(r, 4));
        spnStok.setValue(model.getValueAt(r, 5));
    }

    private void bersihkan() {
        idTerpilih = -1;
        txtJudul.setText("");
        txtPenulis.setText("");
        txtTahunTerbit.setText("");
        cmbJenis.setSelectedIndex(0);
        spnStok.setValue(1);
        tabel.clearSelection();
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Koleksi k : dao.getAll()) {
                model.addRow(new Object[]{
                        k.getId(),
                        k.getJudul(),
                        k.getPenulis(),
                        k.getTahunTerbit(),
                        k.getJenis(),
                        k.getStok()
                });
            }
        } catch (Exception e) {
            error(this, "Gagal memuat koleksi: " + e.getMessage());
        }
    }
}
