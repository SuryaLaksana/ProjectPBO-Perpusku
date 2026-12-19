import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HalamanPeminjaman extends Halaman {
    private DefaultTableModel model = modelTabel(
            "ID", "Peminjam", "Judul", "Kategori",
            "Tgl Pinjam", "Batas Kembali", "Telat (Hari)", "Denda"
    );
    private JTable tabel = new JTable(model);

    // Pertanyaan pertama petugas: sudah pernah terdaftar (member atau biasa) atau belum.
    private JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Sudah terdaftar", "Belum terdaftar"});
    private CardLayout kartuPeminjam = new CardLayout();
    private JPanel panelKartu = Theme.panel(kartuPeminjam);

    // Kartu "Sudah terdaftar": cari lalu pilih (member maupun peminjam biasa).
    private JTextField txtCari = Theme.field(10);
    private JButton btnCari = Theme.tombol("Cari", false);
    private JComboBox<Peminjam> cmbHasil = new JComboBox<>();
    private JLabel lblDetail = Theme.label(" ", 12, false, Theme.REDUP);

    // Kartu "Belum terdaftar": daftar member atau peminjam biasa.
    private JComboBox<String> cmbPilihanBaru = new JComboBox<>(new String[]{"Daftar jadi member", "Peminjam biasa"});
    private JTextField txtNama = Theme.field(18);
    private JTextField txtTelepon = Theme.field(18);

    private JComboBox<Buku> cmbBuku = new JComboBox<>();
    private JButton btnPinjam = Theme.tombol("Pinjam", true);
    private JButton btnKembali = Theme.tombol("Kembalikan", false);
    private JButton btnBersih = Theme.tombol("Bersihkan", false);
    private JButton btnMuat = Theme.tombol("Muat Ulang", false);
    private int idTerpilih = -1;
    private int nomorPemuatan;
    private int nomorPencarian;

    public HalamanPeminjaman() {
        setLayout(new BorderLayout(0, 0));
        add(Theme.judulHalaman("Transaksi Peminjaman"), BorderLayout.NORTH);

        cmbStatus.setPreferredSize(new Dimension(220, 34));
        cmbPilihanBaru.setPreferredSize(new Dimension(220, 34));
        cmbHasil.setPreferredSize(new Dimension(220, 34));
        cmbBuku.setPreferredSize(new Dimension(220, 34));

        // Kartu 1: sudah terdaftar
        JPanel panelMember = Theme.panel(new GridBagLayout());
        GridBagConstraints batasMember = batasBaru(0);
        JPanel panelCari = Theme.panel(new BorderLayout(6, 0));
        panelCari.add(txtCari, BorderLayout.CENTER);
        panelCari.add(btnCari, BorderLayout.EAST);
        baris(panelMember, batasMember, 0, "Cari", panelCari);
        baris(panelMember, batasMember, 1, "Hasil", cmbHasil);
        batasMember.gridx = 1;
        batasMember.gridy = 2;
        panelMember.add(lblDetail, batasMember);

        // Kartu 2: belum terdaftar
        JPanel panelBaru = Theme.panel(new GridBagLayout());
        GridBagConstraints batasKartuBaru = batasBaru(0);
        baris(panelBaru, batasKartuBaru, 0, "Pilihan", cmbPilihanBaru);
        baris(panelBaru, batasKartuBaru, 1, "Nama", txtNama);
        baris(panelBaru, batasKartuBaru, 2, "Telepon", txtTelepon);

        panelKartu.add(panelMember, "member");
        panelKartu.add(panelBaru, "baru");

        // Form utama
        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints batas = batasBaru(4);
        baris(form, batas, 0, "Status", cmbStatus);
        batas.gridx = 0;
        batas.gridy = 1;
        batas.gridwidth = 2;
        form.add(panelKartu, batas);
        baris(form, batas, 2, "Buku", cmbBuku);

        JPanel tombol = Theme.panel(new GridLayout(2, 2, 8, 8));
        tombol.add(btnPinjam);
        tombol.add(btnKembali);
        tombol.add(btnBersih);
        tombol.add(btnMuat);
        batas.gridx = 0;
        batas.gridy = 3;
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
            if (!e.getValueIsAdjusting()) {
                int baris = tabel.getSelectedRow();
                if (baris >= 0) {
                    idTerpilih = (Integer) model.getValueAt(baris, 0);
                }
            }
        });
        cmbStatus.addActionListener(e -> {
            kartuPeminjam.show(panelKartu, cmbStatus.getSelectedIndex() == 0 ? "member" : "baru");
        });
        btnCari.addActionListener(e -> cariPeminjam());
        txtCari.addActionListener(e -> cariPeminjam());
        cmbHasil.addActionListener(e -> perbaruiDetail());
        btnPinjam.addActionListener(e -> pinjam());
        btnKembali.addActionListener(e -> kembalikan());
        btnBersih.addActionListener(e -> bersihkan());
        btnMuat.addActionListener(e -> muat());
    }

    private GridBagConstraints batasBaru(int kiri) {
        GridBagConstraints batas = new GridBagConstraints();
        batas.insets = new Insets(5, kiri, 5, 4);
        batas.anchor = GridBagConstraints.WEST;
        batas.fill = GridBagConstraints.HORIZONTAL;
        return batas;
    }

    private void baris(JPanel panel, GridBagConstraints batas, int nomorBaris, String nama, JComponent isi) {
        batas.gridx = 0;
        batas.gridy = nomorBaris;
        batas.gridwidth = 1;
        JLabel label = Theme.label(nama, 14, false, Theme.TEKS);
        label.setPreferredSize(new Dimension(72, 28));
        panel.add(label, batas);
        batas.gridx = 1;
        panel.add(isi, batas);
    }

    private void aturTombol(boolean aktif) {
        btnPinjam.setEnabled(aktif);
        btnKembali.setEnabled(aktif);
        btnMuat.setEnabled(aktif);
    }

    // ===================== CARI PEMINJAM =====================

    private void cariPeminjam() {
        String kata = txtCari.getText().trim();
        if (kata.isEmpty()) {
            tampilkanGagal(this, "Ketik nama, telepon, atau ID member dulu.");
            return;
        }
        nomorPencarian++;
        int nomor = nomorPencarian;
        btnCari.setEnabled(false);

        Thread thread = new Thread(() -> {
            PeminjamDAO dao = new PeminjamDAO();
            List<Peminjam> hasil = dao.cariPeminjam(kata);
            String pesanError = dao.pesanError;
            SwingUtilities.invokeLater(() -> tampilkanHasilCari(nomor, hasil, pesanError));
        });
        thread.start();
    }

    private void tampilkanHasilCari(int nomor, List<Peminjam> hasil, String pesanError) {
        if (nomor != nomorPencarian) return;
        btnCari.setEnabled(true);
        if (hasil == null) {
            tampilkanGagal(this, "Gagal mencari peminjam: " + pesanError);
            return;
        }
        cmbHasil.removeAllItems();
        for (Peminjam peminjam : hasil) {
            cmbHasil.addItem(peminjam);
        }
        if (hasil.isEmpty()) {
            lblDetail.setText("Data tidak ditemukan. Coba kata lain atau pilih Belum terdaftar.");
        } else {
            perbaruiDetail();
        }
    }

    private void perbaruiDetail() {
        Peminjam peminjam = (Peminjam) cmbHasil.getSelectedItem();
        if (peminjam == null) {
            lblDetail.setText(" ");
            return;
        }
        String keterangan = peminjam instanceof Member ? "ID " + ((Member) peminjam).getIdMember() : "Peminjam biasa";
        lblDetail.setText("Telepon " + peminjam.getTelepon() + "  |  " + keterangan);
    }

    // ===================== PINJAM =====================

    private String bersihkanTelepon(String telepon) {
        return telepon.trim().replace(" ", "").replace("-", "");
    }

    private void pinjam() {
        Buku buku = (Buku) cmbBuku.getSelectedItem();
        if (buku == null) {
            tampilkanGagal(this, "Pilih buku terlebih dahulu.");
            return;
        }
        if (buku.getStok() <= 0) {
            tampilkanGagal(this, "Stok buku sedang habis.");
            return;
        }

        // Sudah terdaftar: pakai peminjam yang dipilih dari hasil pencarian.
        if (cmbStatus.getSelectedIndex() == 0) {
            Peminjam peminjam = (Peminjam) cmbHasil.getSelectedItem();
            if (peminjam == null) {
                tampilkanGagal(this, "Cari dan pilih peminjam dulu.");
                return;
            }
            selesaikan(buku, null, peminjam.getId(), false);
            return;
        }

        // Belum terdaftar: nama dan telepon wajib diisi.
        String nama = txtNama.getText().trim();
        String telepon = bersihkanTelepon(txtTelepon.getText());
        if (nama.isEmpty()) {
            tampilkanGagal(this, "Nama tidak boleh kosong.");
            return;
        }
        if (!telepon.matches("\\+?\\d{8,15}")) {
            tampilkanGagal(this, "Nomor telepon wajib diisi, 8 sampai 15 digit angka.");
            return;
        }
        boolean daftarMember = cmbPilihanBaru.getSelectedIndex() == 0;
        cekTelepon(buku, nama, telepon, daftarMember);
    }

    // Cek dulu apakah nomor ini sudah pernah terdaftar supaya satu orang tidak tersimpan dobel.
    private void cekTelepon(Buku buku, String nama, String telepon, boolean daftarMember) {
        aturTombol(false);
        Thread thread = new Thread(() -> {
            PeminjamDAO dao = new PeminjamDAO();
            Peminjam ada = dao.cariTelepon(telepon);
            String pesanError = dao.pesanError;
            SwingUtilities.invokeLater(() ->
                    lanjutkanSetelahCek(buku, nama, telepon, daftarMember, ada, pesanError));
        });
        thread.start();
    }

    private void lanjutkanSetelahCek(Buku buku, String nama, String telepon, boolean daftarMember,
                                     Peminjam ada, String pesanError) {
        if (pesanError != null) {
            aturTombol(true);
            tampilkanGagal(this, "Gagal memeriksa nomor telepon: " + pesanError);
            return;
        }

        // Nomor belum ada: simpan sebagai peminjam baru.
        if (ada == null) {
            Peminjam baru = daftarMember
                    ? new Member(0, nama, telepon, null)
                    : new PeminjamUmum(0, nama, telepon);
            selesaikan(buku, baru, 0, false);
            return;
        }

        // Nomor sudah ada: tanya petugas, jangan buat data dobel.
        boolean naikkan = daftarMember && !(ada instanceof Member);
        String jenis = ada instanceof Member ? "Member" : "peminjam biasa";
        String pesan = "Nomor " + telepon + " sudah terdaftar sebagai " + jenis
                + " atas nama " + ada.getNama() + ".\n"
                + (naikkan ? "Naikkan jadi Member dan pakai data ini?" : "Pakai data ini?");
        int ok = JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            aturTombol(true);
            return;
        }
        selesaikan(buku, null, ada.getId(), naikkan);
    }

    private void selesaikan(Buku buku, Peminjam baru, int idAda, boolean naikkan) {
        aturTombol(false);
        Thread thread = new Thread(() -> kerjakanPinjam(buku, baru, idAda, naikkan));
        thread.start();
    }

    // Dijalankan di thread pekerja: simpan atau naikkan peminjam bila perlu, lalu catat peminjaman.
    private void kerjakanPinjam(Buku buku, Peminjam baru, int idAda, boolean naikkan) {
        PeminjamDAO peminjamDAO = new PeminjamDAO();
        int idPeminjam = idAda;
        String catatan = "";
        String pesanError = null;

        if (baru != null) {
            idPeminjam = peminjamDAO.simpan(baru);
            if (idPeminjam == -1) {
                pesanError = peminjamDAO.pesanError;
            } else {
                Peminjam tersimpan = peminjamDAO.cariTelepon(baru.getTelepon());
                if (tersimpan instanceof Member) {
                    catatan = "Member baru terdaftar dengan ID " + ((Member) tersimpan).getIdMember() + ".\n";
                } else {
                    catatan = "Peminjam baru tersimpan.\n";
                }
            }
        } else if (naikkan) {
            if (peminjamDAO.jadikanMember(idAda)) {
                catatan = "Peminjam sudah dinaikkan jadi Member.\n";
            } else {
                pesanError = peminjamDAO.pesanError;
            }
        }

        int idPinjam = -1;
        if (pesanError == null) {
            PeminjamanDAO dao = new PeminjamanDAO();
            idPinjam = dao.pinjam(buku.getId(), idPeminjam);
            if (idPinjam == -1) {
                pesanError = dao.getPesanError() != null ? dao.getPesanError() : "Gagal meminjam.";
            }
        }

        int hasilId = idPinjam;
        String hasilError = pesanError;
        String hasilCatatan = catatan;
        SwingUtilities.invokeLater(() -> selesai(hasilId, hasilError, hasilCatatan));
    }

    private void selesai(int idPinjam, String pesanError, String catatan) {
        aturTombol(true);
        if (pesanError != null) {
            tampilkanGagal(this, catatan + pesanError);
            return;
        }
        tampilkanInfo(this, catatan + "Peminjaman buku berhasil dicatat (ID: " + idPinjam + ").");
        bersihkan();
        muat();
    }

    // ===================== KEMBALIKAN =====================

    private void kembalikan() {
        if (idTerpilih < 0) {
            tampilkanGagal(this, "Pilih data peminjaman aktif di tabel dulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Kembalikan buku ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        int idPeminjaman = idTerpilih;
        aturTombol(false);
        Thread thread = new Thread(() -> {
            PeminjamanDAO dao = new PeminjamanDAO();
            int denda = dao.kembalikan(idPeminjaman);
            String pesanError = dao.getPesanError();
            SwingUtilities.invokeLater(() -> {
                aturTombol(true);
                if (denda == -1) {
                    tampilkanGagal(this, pesanError != null ? pesanError : "Gagal mengembalikan.");
                    return;
                }
                tampilkanInfo(this, "Buku berhasil dikembalikan. Total denda: " + Teks.rupiah(denda));
                idTerpilih = -1;
                tabel.clearSelection();
                muat();
            });
        });
        thread.start();
    }

    private void bersihkan() {
        idTerpilih = -1;
        cmbStatus.setSelectedIndex(0);
        kartuPeminjam.show(panelKartu, "member");
        txtCari.setText("");
        cmbHasil.removeAllItems();
        lblDetail.setText(" ");
        cmbPilihanBaru.setSelectedIndex(0);
        txtNama.setText("");
        txtTelepon.setText("");
        if (cmbBuku.getItemCount() > 0) {
            cmbBuku.setSelectedIndex(0);
        }
        tabel.clearSelection();
    }

    // ===================== MUAT =====================

    @Override
    public void muat() {
        nomorPemuatan++;
        int nomor = nomorPemuatan;
        Thread thread = new Thread(() -> ambilData(nomor));
        thread.start();
    }

    // Dijalankan di thread pekerja. Setiap pemuatan memakai DAO baru agar pesanError tidak tertimpa.
    private void ambilData(int nomor) {
        PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

        List<Buku> daftarBuku = null;
        String pesanError = null;
        try {
            daftarBuku = new BukuDAO().getTersedia();
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }

        List<Object[]> daftarAktif = peminjamanDAO.daftarAktif();
        if (daftarAktif == null && pesanError == null) {
            pesanError = peminjamanDAO.getPesanError();
        }

        List<Buku> hasilBuku = daftarBuku;
        String hasilError = pesanError;
        SwingUtilities.invokeLater(() -> tampilkan(nomor, hasilBuku, daftarAktif, hasilError));
    }

    private void tampilkan(int nomor, List<Buku> daftarBuku, List<Object[]> daftarAktif, String pesanError) {
        if (nomor != nomorPemuatan) return;
        if (daftarBuku == null || daftarAktif == null) {
            tampilkanGagal(this, "Gagal memuat data: " + pesanError);
            return;
        }
        idTerpilih = -1;

        cmbBuku.removeAllItems();
        for (Buku buku : daftarBuku) {
            cmbBuku.addItem(buku);
        }
        model.setRowCount(0);
        for (Object[] baris : daftarAktif) {
            model.addRow(baris);
        }
    }
}
