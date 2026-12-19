import java.sql.*;

public class PetugasDAO {
    private String pesanError;

    public Petugas login(String username, String password) {
        pesanError = null;
        String sql = "SELECT id, nama, telepon, username "
                + "FROM petugas WHERE username = ? AND password = ? LIMIT 1";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    pesanError = "Username atau password salah.";
                    return null;
                }
                return new Petugas(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("telepon"),
                        rs.getString("username")
                );
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    public String getPesanError() {
        return pesanError;
    }
}