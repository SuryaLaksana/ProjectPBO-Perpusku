public class Petugas extends Pengguna {
    private String username;

    public Petugas(int id, String nama, String telepon, String username) {
        super(id, nama, telepon);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}