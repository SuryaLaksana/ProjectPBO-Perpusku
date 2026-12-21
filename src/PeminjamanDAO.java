import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDAO implements Peminjaman {

    private String pesanError;

    private static final int DENDA_PER_HARI = 1000;

    // ===================== PEMINJAMAN =====================

    @Override
    public int pinjam(int idBuku, int idPeminjam) {
        pesanError = null;

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Peminjam peminjam = ambilPeminjam(conn, idPeminjam);
                if (peminjam == null) {
                    conn.rollback();
                    pesanError = "Data peminjam tidak ditemukan.";
                    return -1;
                }

                if (hitungTelat(conn, idPeminjam) > 0) {
                    conn.rollback();
                    pesanError = "Peminjaman ditolak. " + peminjam.getNama()
                            + " masih punya buku yang telat dikembalikan.";
                    return -1;
                }

                int jumlahAktif = hitungJumlahAktif(conn, idPeminjam);
                if (!peminjam.bolehMeminjam(jumlahAktif)) {
                    conn.rollback();
                    pesanError = "Peminjaman ditolak. "
                            + peminjam.getNama()
                            + " sudah mencapai batas maksimal "
                            + peminjam.getMaksimalBuku() + " buku.";
                    return -1;
                }

                Buku buku = ambilBuku(conn, idBuku);
                if (buku == null || buku.getStok() <= 0) {
                    conn.rollback();
                    pesanError = "Stok buku habis atau buku tidak ditemukan.";
                    return -1;
                }

                int id = simpanPeminjaman(conn, buku, peminjam);
                kurangiStok(conn, idBuku);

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

    private Buku ambilBuku(Connection conn, int idBuku) throws SQLException {
        String sql = "SELECT judul, penulis, tahun_terbit, kategori, stok "
                + "FROM buku WHERE id = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idBuku);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                return new Buku(
                        idBuku,
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getString("tahun_terbit"),
                        rs.getInt("stok"),
                        rs.getString("kategori")
                );
            }
        }
    }

    private int simpanPeminjaman(Connection conn, Buku buku, Peminjam peminjam) throws SQLException {
        String sql = "INSERT INTO peminjaman "
                + "(id_buku, id_peminjam, tgl_pinjam, batas_kembali) "
                + "VALUES (?, ?, ?, ?)";

        LocalDate hariIni = LocalDate.now();
        LocalDate batasKembali = hariIni.plusDays(peminjam.getDurasiPinjam());

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, buku.getId());
            stmt.setInt(2, peminjam.getId());
            stmt.setDate(3, Date.valueOf(hariIni));
            stmt.setDate(4, Date.valueOf(batasKembali));

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("ID peminjaman tidak tersedia.");
            }
        }
    }

    private void kurangiStok(Connection conn, int idBuku) throws SQLException {
        String sql = "UPDATE buku SET stok = stok - 1 WHERE id = ? AND stok > 0";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idBuku);
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Gagal mengurangi stok buku.");
            }
        }
    }

    // ===================== PENGEMBALIAN =====================

    @Override
    public int kembalikan(int idPeminjaman) {
        pesanError = null;

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String sql = "SELECT p.id_buku, p.batas_kembali, p.status "
                        + "FROM peminjaman p "
                        + "WHERE p.id = ? FOR UPDATE";

                int idBuku;
                LocalDate batas;

                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, idPeminjaman);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next() || !"Dipinjam".equals(rs.getString("status"))) {
                            conn.rollback();
                            pesanError = "Data peminjaman tidak ditemukan atau sudah dikembalikan.";
                            return -1;
                        }

                        idBuku = rs.getInt("id_buku");
                        batas = rs.getDate("batas_kembali").toLocalDate();
                    }
                }

                LocalDate hariIni = LocalDate.now();
                int hariTerlambat = (int) Math.max(0, ChronoUnit.DAYS.between(batas, hariIni));
                int denda = hariTerlambat * DENDA_PER_HARI;

                tutupPeminjaman(conn, idPeminjaman, hariIni, denda);
                tambahStok(conn, idBuku);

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
        String sql = "UPDATE peminjaman "
                + "SET tgl_kembali = ?, denda = ?, status = 'Dikembalikan' "
                + "WHERE id = ? AND status = 'Dipinjam'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(tglKembali));
            stmt.setInt(2, denda);
            stmt.setInt(3, id);

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Gagal memperbarui status peminjaman.");
            }
        }
    }

    private void tambahStok(Connection conn, int idBuku) throws SQLException {
        String sql = "UPDATE buku SET stok = stok + 1 WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idBuku);
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Gagal menambahkan stok buku.");
            }
        }
    }

    // ===================== DAFTAR PEMINJAMAN AKTIF =====================

    List<Object[]> daftarAktif() {
        pesanError = null;
        String sql = "SELECT p.id, m.nama, b.judul, b.kategori, "
                + "p.tgl_pinjam, p.batas_kembali "
                + "FROM peminjaman p "
                + "JOIN peminjam m ON m.id = p.id_peminjam "
                + "JOIN buku b ON b.id = p.id_buku "
                + "WHERE p.status = 'Dipinjam' "
                + "ORDER BY p.batas_kembali";

        List<Object[]> daftar = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            LocalDate hariIni = LocalDate.now();
            while (rs.next()) {
                LocalDate batas = rs.getDate("batas_kembali").toLocalDate();
                int telat = (int) Math.max(0, ChronoUnit.DAYS.between(batas, hariIni));
                int denda = telat * DENDA_PER_HARI;

                daftar.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("judul"),
                    rs.getString("kategori"),
                    rs.getDate("tgl_pinjam"),
                    batas,
                    telat,
                    Teks.rupiah(denda)
                });
            }

            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    // ===================== RIWAYAT PEMINJAMAN =====================

    List<Object[]> daftarRiwayat() {
        pesanError = null;
        String sql = "SELECT p.id, m.nama, b.judul, "
                + "p.tgl_pinjam, p.batas_kembali, p.tgl_kembali, p.denda, p.status "
                + "FROM peminjaman p "
                + "JOIN peminjam m ON m.id = p.id_peminjam "
                + "JOIN buku b ON b.id = p.id_buku "
                + "ORDER BY p.id DESC";

        List<Object[]> daftar = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("judul"),
                    rs.getDate("tgl_pinjam"),
                    rs.getDate("batas_kembali"),
                    rs.getDate("tgl_kembali"),
                    rs.getInt("denda"),
                    rs.getString("status")
                });
            }

            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    // ===================== STATISTIK =====================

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

    // ===================== DATA PEMINJAM =====================

    private int hitungJumlahAktif(Connection conn, int idPeminjam) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE id_peminjam = ? AND status = 'Dipinjam'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeminjam);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int hitungTelat(Connection conn, int idPeminjam) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman "
                + "WHERE id_peminjam = ? AND status = 'Dipinjam' AND batas_kembali < CURDATE()";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeminjam);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Peminjam ambilPeminjam(Connection conn, int idPeminjam) throws SQLException {
        String sql = "SELECT id, nama, telepon, jenis_peminjam, id_member "
                + "FROM peminjam WHERE id = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeminjam);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                String telepon = rs.getString("telepon");
                String jenis = rs.getString("jenis_peminjam");

                if ("MEMBER".equalsIgnoreCase(jenis)) {
                    return new Member(id, nama, telepon, rs.getString("id_member"));
                }

                return new PeminjamUmum(id, nama, telepon);
            }
        }
    }

    // ===================== PESAN ERROR =====================

    public String getPesanError() {
        return pesanError;
    }
}