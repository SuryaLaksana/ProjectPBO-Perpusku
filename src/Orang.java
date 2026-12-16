/**
 * Kelas abstrak untuk semua "orang" di sistem perpustakaan.
 * Anggota (dan nanti petugas, kalau ada) mewarisi kelas ini.
 */
public abstract class Orang {
    private int id;
    private String nama;
    private String telepon;

    public Orang(int id, String nama, String telepon) {
        this.id = id;
        this.nama = nama;
        this.telepon = telepon;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getTelepon() { return telepon; }

    public void setId(int id) { this.id = id; }
    public void setNama(String nama) { this.nama = nama; }
    public void setTelepon(String telepon) { this.telepon = telepon; }

    /** Peran orang ini di perpustakaan (diisi oleh subclass). */
    public abstract String getPeran();

    @Override
    public String toString() {
        return nama + " (" + getPeran() + ")";
    }
}