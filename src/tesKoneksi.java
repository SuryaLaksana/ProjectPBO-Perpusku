import java.sql.Connection;

public class tesKoneksi {
    public static void main(String[] args) {
        try(Connection c = DatabaseHelper.getConnection()) {
            System.out.println("Koneksi Berhasil ke : " + c.getCatalog());
        }catch (Exception e) {
            System.out.println("Koneksi Gagal : " + e.getMessage());
        }
    }
}
