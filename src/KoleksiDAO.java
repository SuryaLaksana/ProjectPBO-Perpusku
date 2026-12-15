import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KoleksiDAO {

    public static Koleksi buat(int id, String judul, String penulis, String tahunTerbit, String jenis, int stok) {
        if ("Fiksi".equals(jenis)) {
            return new Fiksi(id, judul, penulis, tahunTerbit, stok);
        }
        return new NonFiksi(id, judul, penulis, tahunTerbit, stok);
    }

    private Koleksi dariRow(ResultSet rs) throws SQLException {
        return buat(
                rs.getInt("id"),
                rs.getString("judul"),
                rs.getString("penulis"),
                rs.getString("tahun_terbit"),
                rs.getString("jenis"),
                rs.getInt("stok")
        );
    }

    public List<Koleksi> getAll() throws SQLException {
        List<Koleksi> list = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM koleksi ORDER BY judul")) {
            while (rs.next()) list.add(dariRow(rs));
        }
        return list;
    }

    public List<Koleksi> getTersedia() throws SQLException {
        List<Koleksi> list = new ArrayList<>();
        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM koleksi WHERE stok > 0 ORDER BY judul")) {
            while (rs.next()) list.add(dariRow(rs));
        }
        return list;
    }

    public void tambah(Koleksi k) throws SQLException {
        String sql = "INSERT INTO koleksi (judul, penulis, tahun_terbit, jenis, stok) VALUES (?,?,?,?,?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getJudul());
            ps.setString(2, k.getPenulis());
            ps.setString(3, k.getTahunTerbit());
            ps.setString(4, k.getJenis());
            ps.setInt(5, k.getStok());
            ps.executeUpdate();
        }
    }

    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET judul=?, penulis=?, tahun_terbit=?, jenis=?, stok=? WHERE id=?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getJudul());
            ps.setString(2, k.getPenulis());
            ps.setString(3, k.getTahunTerbit());
            ps.setString(4, k.getJenis());
            ps.setInt(5, k.getStok());
            ps.setInt(6, k.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM koleksi WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int hitungJudul() throws SQLException {
        return angka("SELECT COUNT(*) FROM koleksi");
    }

    public int hitungTotalStok() throws SQLException {
        return angka("SELECT COALESCE(SUM(stok),0) FROM koleksi");
    }

    private int angka(String sql) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

}
