import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDAO implements CrudDAO<Anggota> {

    private Anggota dariRow(ResultSet rs) throws SQLException {
        return new Anggota(rs.getInt("id"), rs.getString("nama"), rs.getString("telepon"));
    }

    @Override
    public List<Anggota> getAll() throws SQLException {
        List<Anggota> list = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nama, telepon FROM anggota ORDER BY id")) {
            while (rs.next()) list.add(dariRow(rs));
        }
        return list;
    }

    @Override
    public void tambah(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (nama, telepon) VALUES (?, ?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNama());
            ps.setString(2, a.getTelepon());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET nama = ?, telepon = ? WHERE id = ?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNama());
            ps.setString(2, a.getTelepon());
            ps.setInt(3, a.getId());
            ps.executeUpdate();
        }
    }

    /** Anggota yang masih punya riwayat peminjaman tidak boleh dihapus. */
    public boolean punyaRiwayat(int id) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        if (punyaRiwayat(id)) {
            throw new SQLException("Anggota masih punya riwayat peminjaman, tidak bisa dihapus.");
        }
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}