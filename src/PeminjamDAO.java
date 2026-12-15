import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeminjamDAO {
    String pesanError;

    int simpan(Peminjam peminjam) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = cariId(conn, peminjam);
                if (id == -1) {
                    id = simpanPeminjam(conn, peminjam);
                }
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

    private int cariId(Connection conn, Peminjam peminjam) throws SQLException {
        String sql = "SELECT id FROM peminjam WHERE nama = ? AND telepon <=> ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, peminjam.getNama());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("id") : -1;
            }
        }
    }

    private int simpanPeminjam(Connection conn, Peminjam peminjam) throws SQLException {
        String sql = "INSERT INTO peminjam (nama, telepon) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, peminjam.getNama());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("ID peminjam tidak tersedia.");
            }
        }
    }

    /** Daftar semua peminjam beserta jumlah pinjamannya. Return null jika gagal. */
    List<Object[]> daftarPeminjam() {
        String sql = "SELECT p.id, p.nama, p.telepon, COUNT(m.id) AS jumlah "
                + "FROM peminjam p LEFT JOIN peminjaman m ON m.id_peminjam = p.id "
                + "GROUP BY p.id, p.nama, p.telepon "
                + "ORDER BY p.nama";
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String telepon = rs.getString("telepon");
                daftar.add(new Object[]{rs.getInt("id"), rs.getString("nama"),
                        telepon == null ? "—" : telepon, rs.getInt("jumlah")});
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }
}