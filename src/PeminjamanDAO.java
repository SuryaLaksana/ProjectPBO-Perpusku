import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PeminjamanDAO implements Peminjaman {
    String pesanError;

    /** Membuat objek Fiksi / NonFiksi sesuai nilai kolom jenis di database. */
    private static Koleksi buatKoleksi(int id, String judul, String penulis, String tahun, String jenis, int stok) {
        if ("Fiksi".equals(jenis)) {
            return new Fiksi(id, judul, penulis, tahun, stok);
        }
        return new NonFiksi(id, judul, penulis, tahun, stok);
    }

    private static String formatRupiah(int nominal) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + nf.format(nominal);
    }

    @Override
    public int pinjam(int idKoleksi, int idPeminjam) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Koleksi koleksi = ambilKoleksi(conn, idKoleksi);
                if (koleksi == null || koleksi.getStok() <= 0) {
                    conn.rollback();
                    pesanError = "Stok habis, peminjaman ditolak.";
                    return -1;
                }
                int id = simpanPeminjaman(conn, koleksi, idPeminjam);
                kurangiStok(conn, idKoleksi);
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    private Koleksi ambilKoleksi(Connection conn, int idKoleksi) throws SQLException {
        String sql = "SELECT judul, penulis, tahun_terbit, jenis, stok FROM koleksi WHERE id = ? FOR UPDATE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKoleksi);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return buatKoleksi(idKoleksi, rs.getString("judul"), rs.getString("penulis"),
                        rs.getString("tahun_terbit"), rs.getString("jenis"), rs.getInt("stok"));
            }
        }
    }

    private int simpanPeminjaman(Connection conn, Koleksi koleksi, int idPeminjam) throws SQLException {
        String sql = "INSERT INTO peminjaman (id_koleksi, id_peminjam, tgl_pinjam, batas_kembali) VALUES (?, ?, ?, ?)";
        LocalDate hariIni = LocalDate.now();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, koleksi.getId());
            stmt.setInt(2, idPeminjam);
            stmt.setDate(3, Date.valueOf(hariIni));
            stmt.setDate(4, Date.valueOf(hariIni.plusDays(koleksi.getLamaPinjam())));
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("ID peminjaman tidak tersedia.");
            }
        }
    }

    private void kurangiStok(Connection conn, int idKoleksi) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("UPDATE koleksi SET stok = stok - 1 WHERE id = ?")) {
            stmt.setInt(1, idKoleksi);
            stmt.executeUpdate();
        }
    }

    // ===================== KEMBALIKAN =====================

    @Override
    public int kembalikan(int idPeminjaman) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "SELECT p.id_koleksi, p.batas_kembali, p.status, k.jenis "
                        + "FROM peminjaman p JOIN koleksi k ON k.id = p.id_koleksi "
                        + "WHERE p.id = ? FOR UPDATE";
                int idKoleksi;
                String jenis;
                LocalDate batas;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, idPeminjaman);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next() || !"Dipinjam".equals(rs.getString("status"))) {
                            conn.rollback();
                            pesanError = "Data peminjaman tidak ditemukan atau sudah dikembalikan.";
                            return -1;
                        }
                        idKoleksi = rs.getInt("id_koleksi");
                        jenis = rs.getString("jenis");
                        batas = rs.getDate("batas_kembali").toLocalDate();
                    }
                }
                LocalDate hariIni = LocalDate.now();
                int hariTerlambat = (int) Math.max(0, ChronoUnit.DAYS.between(batas, hariIni));
                // Polymorphism: hitungDenda() berbeda untuk tiap jenis koleksi
                int denda = buatKoleksi(idKoleksi, "", "", "", jenis, 0).hitungDenda(hariTerlambat);

                tutupPeminjaman(conn, idPeminjaman, hariIni, denda);
                tambahStok(conn, idKoleksi);
                conn.commit();
                return denda;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    private void tutupPeminjaman(Connection conn, int id, LocalDate tglKembali, int denda) throws SQLException {
        String sql = "UPDATE peminjaman SET tgl_kembali = ?, denda = ?, status = 'Dikembalikan' WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tglKembali));
            stmt.setInt(2, denda);
            stmt.setInt(3, id);
            stmt.executeUpdate();
        }
    }

    private void tambahStok(Connection conn, int idKoleksi) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("UPDATE koleksi SET stok = stok + 1 WHERE id = ?")) {
            stmt.setInt(1, idKoleksi);
            stmt.executeUpdate();
        }
    }

    List<Object[]> daftarAktif() {
        String sql = "SELECT p.id, m.nama, k.judul, k.jenis, p.tgl_pinjam, p.batas_kembali "
                + "FROM peminjaman p JOIN peminjam m ON m.id = p.id_peminjam "
                + "JOIN koleksi k ON k.id = p.id_koleksi "
                + "WHERE p.status = 'Dipinjam' ORDER BY p.batas_kembali";
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            LocalDate hariIni = LocalDate.now();
            while (rs.next()) {
                LocalDate batas = rs.getDate("batas_kembali").toLocalDate();
                int telat = (int) Math.max(0, ChronoUnit.DAYS.between(batas, hariIni));
                int denda = buatKoleksi(0, "", "", "", rs.getString("jenis"), 0).hitungDenda(telat);
                daftar.add(new Object[]{rs.getInt("id"), rs.getString("nama"), rs.getString("judul"),
                        rs.getString("jenis"), rs.getDate("tgl_pinjam"), batas, telat, formatRupiah(denda)});
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    /** Semua transaksi, terbaru di atas. Return null jika gagal. */
    List<Object[]> daftarRiwayat() {
        String sql = "SELECT p.id, m.nama, k.judul, p.tgl_pinjam, p.batas_kembali, p.tgl_kembali, p.denda, p.status "
                + "FROM peminjaman p JOIN peminjam m ON m.id = p.id_peminjam "
                + "JOIN koleksi k ON k.id = p.id_koleksi ORDER BY p.id DESC";
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Object[]{rs.getInt("id"), rs.getString("nama"), rs.getString("judul"),
                        rs.getDate("tgl_pinjam"), rs.getDate("batas_kembali"), rs.getDate("tgl_kembali"),
                        rs.getInt("denda"), rs.getString("status")});
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    int hitungDipinjam() {
        return angka("SELECT COUNT(*) FROM peminjaman WHERE status = 'Dipinjam'");
    }

    int hitungTerlambat() {
        return angka("SELECT COUNT(*) FROM peminjaman WHERE status = 'Dipinjam' AND batas_kembali < CURDATE()");
    }

    private int angka(String sql) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }
}