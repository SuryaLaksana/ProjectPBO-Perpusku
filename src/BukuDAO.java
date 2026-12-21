
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuDAO implements CrudDAO<Buku> {

    private Buku dariRow(ResultSet rs) throws SQLException {
        return new Buku(
                rs.getInt("id"),
                rs.getString("judul"),
                rs.getString("penulis"),
                rs.getString("tahun_terbit"),
                rs.getInt("stok"),
                rs.getString("kategori")
        );
    }

    // Mengambil semua buku
    @Override
    public List<Buku> getAll() throws SQLException {
        List<Buku> list = new ArrayList<>();

        String sql = "SELECT * FROM buku ORDER BY id";

        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(dariRow(rs));
            }
        }

        return list;
    }

    // Mengambil buku yang stoknya masih tersedia
    public List<Buku> getTersedia() throws SQLException {
        List<Buku> list = new ArrayList<>();

        String sql = "SELECT * FROM buku WHERE stok > 0 ORDER BY judul";

        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(dariRow(rs));
            }
        }

        return list;
    }

    // Menambahkan buku
    @Override
    public void tambah(Buku b) throws SQLException {
        String sql = "INSERT INTO buku "
                + "(judul, penulis, tahun_terbit, kategori, stok) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, b.getJudul());
            ps.setString(2, b.getPenulis());
            ps.setString(3, b.getTahunTerbit());
            ps.setString(4, b.getKategori());
            ps.setInt(5, b.getStok());

            ps.executeUpdate();
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE buku AUTO_INCREMENT = 1");
            }
        }
    }

    // Mengubah data buku
    @Override
    public void ubah(Buku b) throws SQLException {
        String sql = "UPDATE buku SET "
                + "judul=?, penulis=?, tahun_terbit=?, "
                + "kategori=?, stok=? WHERE id=?";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, b.getJudul());
            ps.setString(2, b.getPenulis());
            ps.setString(3, b.getTahunTerbit());
            ps.setString(4, b.getKategori());
            ps.setInt(5, b.getStok());
            ps.setInt(6, b.getId());

            ps.executeUpdate();
        }
    }

    // Menghapus buku
    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM buku WHERE id=?";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Menghitung jumlah judul buku
    public int hitungJudul() throws SQLException {
        return angka("SELECT COUNT(*) FROM buku");
    }

    // Menghitung total seluruh stok buku
    public int hitungTotalStok() throws SQLException {
        return angka("SELECT COALESCE(SUM(stok), 0) FROM buku");
    }

    private int angka(String sql) throws SQLException {
        try (Connection c = DatabaseHelper.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
