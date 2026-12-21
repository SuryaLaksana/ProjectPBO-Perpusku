import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;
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
    private JLabel lblRingkasan = Theme.label(" ", 14, true, Theme.BIRU);

    private JTextField txtCari = Theme.field(20);

    public HalamanBuku() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Data Buku"), BorderLayout.NORTH);

        cmbKategori.setEditable(true);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints batas = new GridBagConstraints();
        batas.insets = new Insets(5, 4, 5, 4);
        batas.anchor = GridBagConstraints.WEST;
        batas.fill = GridBagConstraints.HORIZONTAL;
        batas.gridwidth = 2;
        JLabel judulForm = Theme.label("Form Input Data Buku", 18, true, Theme.BIRU);
        judulForm.setFont(new Font(Font.SERIF, Font.BOLD, 20));
        batas.gridx = 0;
        batas.gridy = 0;
        form.add(judulForm, batas);
        baris(form, batas, 1, "Judul", txtJudul);
        baris(form, batas, 2, "Penulis", txtPenulis);
        baris(form, batas, 3, "Tahun Terbit", txtTahunTerbit);
        baris(form, batas, 4, "Kategori", cmbKategori);
        baris(form, batas, 5, "Stok", spnStok);

        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);
        batas.gridx = 0;
        batas.gridy = 6;
        batas.gridwidth = 2;
        batas.insets = new Insets(14, 4, 4, 4);
        form.add(tombol, batas);

        JPanel kiri = Theme.panel(new BorderLayout());
        kiri.setBorder(new EmptyBorder(0, 0, 0, 18));
        kiri.add(form, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        JPanel judulTabel = Theme.panel(new BorderLayout());
        judulTabel.add(Theme.label("Daftar Buku", 18, true, Theme.BIRU), BorderLayout.WEST);
        JPanel cari = Theme.panel(new BorderLayout(8, 0));
        cari.add(Theme.label("Cari", 14, false, Theme.REDUP), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        judulTabel.add(cari, BorderLayout.EAST);

        JPanel kanan = Theme.panel(new BorderLayout(0, 12));
        kanan.add(judulTabel, BorderLayout.NORTH);
        kanan.add(Theme.tabel(tabel), BorderLayout.CENTER);
        add(kanan, BorderLayout.CENTER);
        pasangPencarian();
        btnHapus.setBackground(Theme.MERAH);
        btnHapus.setForeground(Color.WHITE);
        JPanel bawah = Theme.kartu(new BorderLayout());
        bawah.add(lblRingkasan, BorderLayout.WEST);
        JPanel jarak = Theme.panel(new BorderLayout());
        jarak.setBorder(new EmptyBorder(14, 0, 0, 0));
        jarak.add(bawah, BorderLayout.CENTER);
        add(jarak, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
    }

    // Kotak cari dan warna label kategori di tabel.
    private void pasangPencarian() {
        TableRowSorter<DefaultTableModel> penyaring = new TableRowSorter<>(model);
        tabel.setRowSorter(penyaring);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            private void saring() {
                String kata = Pattern.quote(txtCari.getText().trim());
                penyaring.setRowFilter(RowFilter.regexFilter("(?i)" + kata, 1, 2, 4));
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saring();
            }
        });

        tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        tabel.getColumnModel().getColumn(5).setMaxWidth(70);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                                                           boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, false, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createMatteBorder(7, 8, 7, 8, Theme.PUTIH));
                setBackground("Fiksi".equals(v) ? new Color(208, 228, 228) : new Color(246, 224, 170));
                setForeground(Theme.BIRU);
                return this;
            }
        });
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
                String.valueOf(cmbKategori.getEditor().getItem()).trim()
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
        String kategori = String.valueOf(cmbKategori.getEditor().getItem()).trim();
        if (kategori.isEmpty() || kategori.length() > 50) {
            tampilkanGagal(this, "Kategori wajib diisi, maksimal 50 karakter.");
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
        baris = tabel.convertRowIndexToModel(baris);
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
                PeminjamanDAO pinjamDao = new PeminjamanDAO();
                String ringkasan = "Jumlah judul: " + dao.hitungJudul()
                        + "   |   Total stok: " + dao.hitungTotalStok()
                        + "   |   Sedang dipinjam: " + pinjamDao.hitungDipinjam()
                        + "   |   Terlambat: " + pinjamDao.hitungTerlambat();
                SwingUtilities.invokeLater(() -> {
                    lblRingkasan.setText(ringkasan);
                    tampilkan(nomor, daftar, null);
                });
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
            DefaultComboBoxModel<String> pilihan = (DefaultComboBoxModel<String>) cmbKategori.getModel();
            if (pilihan.getIndexOf(buku.getKategori()) == -1) {
                cmbKategori.addItem(buku.getKategori());
            }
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