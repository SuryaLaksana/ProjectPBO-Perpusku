
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeminjamDAO {

    String pesanError;

    // ===================== SIMPAN PEMINJAM =====================

    int simpan(Peminjam peminjam) {
        pesanError = null;

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int id = simpanPeminjam(conn, peminjam);
                conn.commit();
                return id;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            pesanError = e.getErrorCode() == 1062
                    ? "Nomor telepon sudah terdaftar."
                    : e.getMessage();
            return -1;
        }
    }

    // ===================== CARI PEMINJAM =====================

    // Mengembalikan null jika tidak ada. Jika null karena gagal, pesanError terisi.
    Peminjam cariTelepon(String telepon) {
        pesanError = null;

        String sql = "SELECT id, nama, telepon, jenis_peminjam, id_member "
                + "FROM peminjam WHERE telepon = ? LIMIT 1";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, telepon);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? buatPeminjam(rs) : null;
            }

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    // Mencari semua peminjam (member dan biasa) lewat nama, telepon, atau ID member. Mengembalikan null jika gagal.
    List<Peminjam> cariPeminjam(String kata) {
        pesanError = null;

        String sql = "SELECT id, nama, telepon, jenis_peminjam, id_member "
                + "FROM peminjam "
                + "WHERE (nama LIKE ? OR telepon LIKE ? OR id_member LIKE ?) "
                + "ORDER BY nama LIMIT 20";

        List<Peminjam> daftar = new ArrayList<>();
        String pola = "%" + kata + "%";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pola);
            stmt.setString(2, pola);
            stmt.setString(3, pola);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    daftar.add(buatPeminjam(rs));
                }
            }

            return daftar;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    // ===================== JADIKAN MEMBER =====================

    boolean jadikanMember(int id) {
        pesanError = null;

        String sql = "UPDATE peminjam SET jenis_peminjam = 'MEMBER', id_member = ? "
                + "WHERE id = ? AND jenis_peminjam = 'UMUM'";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, buatIdMember(id));
            stmt.setInt(2, id);

            if (stmt.executeUpdate() == 0) {
                pesanError = "Data peminjam tidak ditemukan atau sudah member.";
                return false;
            }

            return true;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    private Peminjam buatPeminjam(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String telepon = rs.getString("telepon");

        if ("MEMBER".equalsIgnoreCase(rs.getString("jenis_peminjam"))) {
            return new Member(id, nama, telepon, rs.getString("id_member"));
        }

        return new PeminjamUmum(id, nama, telepon);
    }

    // ===================== INSERT PEMINJAM =====================

    private int simpanPeminjam(Connection conn, Peminjam peminjam)
            throws SQLException {

        String sql = "INSERT INTO peminjam "
                + "(nama, telepon, jenis_peminjam, id_member) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, peminjam.getNama());
            stmt.setString(2, peminjam.getTelepon());
            stmt.setString(3, jenisPeminjam(peminjam));

            // ID Member dibuat setelah ID peminjam diperoleh.
            stmt.setNull(4, Types.VARCHAR);

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException("ID peminjam tidak tersedia.");
                }

                int id = keys.getInt(1);

                if (peminjam instanceof Member) {

                    String idMember = buatIdMember(id);

                    String update = "UPDATE peminjam "
                            + "SET id_member = ? WHERE id = ?";

                    try (PreparedStatement ps =
                            conn.prepareStatement(update)) {

                        ps.setString(1, idMember);
                        ps.setInt(2, id);
                        ps.executeUpdate();
                    }
                }

                return id;
            }
        }
    }

    // ===================== JENIS PEMINJAM =====================

    private String jenisPeminjam(Peminjam peminjam) {

        if (peminjam instanceof Member) {
            return "MEMBER";
        }

        return "UMUM";
    }

    private String buatIdMember(int id) {
        return String.format("MBR%04d", id);
    }

    // ===================== AMBIL SEMUA PEMINJAM =====================

    List<Peminjam> getAll() {

        String sql = "SELECT id, nama, telepon, "
                + "jenis_peminjam, id_member "
                + "FROM peminjam ORDER BY nama";

        List<Peminjam> daftar = new ArrayList<>();

        pesanError = null;

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                String telepon = rs.getString("telepon");
                String jenis = rs.getString("jenis_peminjam");

                Peminjam peminjam;

                if ("MEMBER".equalsIgnoreCase(jenis)) {

                    peminjam = new Member(
                            id,
                            nama,
                            telepon,
                            rs.getString("id_member")
                    );

                } else {

                    peminjam = new PeminjamUmum(
                            id,
                            nama,
                            telepon
                    );
                }

                daftar.add(peminjam);
            }

            return daftar;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    // ===================== DAFTAR PEMINJAM =====================

    List<Object[]> daftarPeminjam() {

        String sql = "SELECT p.id, p.nama, p.telepon, "
                + "p.jenis_peminjam, p.id_member, "
                + "COUNT(m.id) AS jumlah "
                + "FROM peminjam p "
                + "LEFT JOIN peminjaman m "
                + "ON m.id_peminjam = p.id "
                + "AND m.status = 'Dipinjam' "
                + "GROUP BY p.id, p.nama, p.telepon, "
                + "p.jenis_peminjam, p.id_member "
                + "ORDER BY p.nama";

        List<Object[]> daftar = new ArrayList<>();

        pesanError = null;

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String telepon = rs.getString("telepon");
                String jenis = rs.getString("jenis_peminjam");
                String idMember = rs.getString("id_member");

                daftar.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama"),
                    telepon == null ? "—" : telepon,
                    jenis,
                    idMember == null ? "—" : idMember,
                    rs.getInt("jumlah")
                });
            }

            return daftar;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }
}
