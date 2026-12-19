import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HalamanBuku extends Halaman {
    private DefaultTableModel model = modelTabel("ID", "Judul", "Penulis", "Tahun Terbit", "Kategori", "Stok");
    private JTable tabel = new JTable(model);
    private JTextField txtJudul = Theme.field(18);
    private JTextField txtPenulis = Theme.field(18);
    private JTextField txtTahunTerbit = Theme.field(18);
    private JComboBox<String> cmbKategori = new JComboBox<>(new String[]{"Fiksi", "Non-Fiksi"});
    private JSpinner spnStok = new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    private JButton btnTambah = Theme.tombol("Tambah", true);
    private JButton btnUbah = Theme.tombol("Ubah", false);
    private JButton btnHapus = Theme.tombol("Hapus", false);
    private JButton btnBersih = Theme.tombol("Bersihkan", false);
    private int idTerpilih = -1;
    private int nomorPemuatan;

    public HalamanBuku() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Data Buku"), BorderLayout.NORTH);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints batas = new GridBagConstraints();
        batas.insets = new Insets(5, 4, 5, 4);
        batas.anchor = GridBagConstraints.WEST;
        batas.fill = GridBagConstraints.HORIZONTAL;
        baris(form, batas, 0, "Judul", txtJudul);
        baris(form, batas, 1, "Penulis", txtPenulis);
        baris(form, batas, 2, "Tahun Terbit", txtTahunTerbit);
        baris(form, batas, 3, "Kategori", cmbKategori);
        baris(form, batas, 4, "Stok", spnStok);

        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        batas.gridx = 0;
        batas.gridy = 5;
        batas.gridwidth = 2;
        batas.insets = new Insets(14, 4, 4, 4);
        form.add(tombol, batas);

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

    private void baris(JPanel panel, GridBagConstraints batas, int nomorBaris, String nama, JComponent isi) {
        batas.gridx = 0;
        batas.gridy = nomorBaris;
        batas.gridwidth = 1;
        panel.add(Theme.label(nama, 14, false, Theme.TEKS), batas);
        batas.gridx = 1;
        panel.add(isi, batas);
    }

    private Buku dariForm(int id) {
        return new Buku(
                id,
                txtJudul.getText().trim(),
                txtPenulis.getText().trim(),
                txtTahunTerbit.getText().trim(),
                (Integer) spnStok.getValue(),
                (String) cmbKategori.getSelectedItem()
        );
    }

    private boolean valid() {
        if (txtJudul.getText().trim().isEmpty()) {
            tampilkanGagal(this, "Judul tidak boleh kosong.");
            return false;
        }
        String tahun = txtTahunTerbit.getText().trim();
        if (!tahun.isEmpty() && tahun.length() != 4) {
            tampilkanGagal(this, "Tahun terbit harus 4 digit.");
            return false;
        }
        return true;
    }

    private void aturTombol(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
    }

    private void tambah() {
        if (!valid()) return;
        kerjakan("menambah", dariForm(0), 0);
    }

    private void ubah() {
        if (idTerpilih < 0) {
            tampilkanGagal(this, "Pilih data di tabel dulu.");
            return;
        }
        if (!valid()) return;
        kerjakan("mengubah", dariForm(idTerpilih), idTerpilih);
    }

    private void hapus() {
        if (idTerpilih < 0) {
            tampilkanGagal(this, "Pilih data di tabel dulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus buku ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        kerjakan("menghapus", null, idTerpilih);
    }

    // Menjalankan tambah, ubah, atau hapus di thread pekerja agar jendela tetap merespons klik.
    private void kerjakan(String aksi, Buku buku, int id) {
        aturTombol(false);
        Thread thread = new Thread(() -> {
            BukuDAO dao = new BukuDAO();
            try {
                if (aksi.equals("menambah")) {
                    dao.tambah(buku);
                } else if (aksi.equals("mengubah")) {
                    dao.ubah(buku);
                } else {
                    dao.hapus(id);
                }
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    bersihkan();
                    muat();
                });
            } catch (SQLException e) {
                String pesanError = e.getMessage();
                SwingUtilities.invokeLater(() -> {
                    aturTombol(true);
                    String petunjuk = aksi.equals("menghapus")
                            ? "\nBuku mungkin masih punya riwayat peminjaman." : "";
                    tampilkanGagal(this, "Gagal " + aksi + ": " + pesanError + petunjuk);
                });
            }
        });
        thread.start();
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) return;
        idTerpilih = (Integer) model.getValueAt(baris, 0);
        Object judul = model.getValueAt(baris, 1);
        Object penulis = model.getValueAt(baris, 2);
        Object tahun = model.getValueAt(baris, 3);
        txtJudul.setText(judul == null ? "" : judul.toString());
        txtPenulis.setText(penulis == null ? "" : penulis.toString());
        txtTahunTerbit.setText(tahun == null ? "" : tahun.toString());
        cmbKategori.setSelectedItem(model.getValueAt(baris, 4));
        spnStok.setValue(model.getValueAt(baris, 5));
    }

    private void bersihkan() {
        idTerpilih = -1;
        txtJudul.setText("");
        txtPenulis.setText("");
        txtTahunTerbit.setText("");
        cmbKategori.setSelectedIndex(0);
        spnStok.setValue(1);
        tabel.clearSelection();
    }

    @Override
    public void muat() {
        nomorPemuatan++;
        int nomor = nomorPemuatan;
        Thread thread = new Thread(() -> {
            BukuDAO dao = new BukuDAO();
            try {
                List<Buku> daftar = dao.getAll();
                SwingUtilities.invokeLater(() -> tampilkan(nomor, daftar, null));
            } catch (SQLException e) {
                String pesanError = e.getMessage();
                SwingUtilities.invokeLater(() -> tampilkan(nomor, null, pesanError));
            }
        });
        thread.start();
    }

    private void tampilkan(int nomor, List<Buku> daftar, String pesanError) {
        if (nomor != nomorPemuatan) return;
        if (daftar == null) {
            tampilkanGagal(this, "Gagal memuat buku: " + pesanError);
            return;
        }
        idTerpilih = -1;
        model.setRowCount(0);
        for (Buku buku : daftar) {
            model.addRow(new Object[]{
                    buku.getId(),
                    buku.getJudul(),
                    buku.getPenulis(),
                    buku.getTahunTerbit(),
                    buku.getKategori(),
                    buku.getStok()
            });
        }
    }
}
