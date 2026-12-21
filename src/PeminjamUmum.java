public class PeminjamUmum extends Peminjam {

    public PeminjamUmum(int id, String nama, String telepon) {
        super(id, nama, telepon);
    }

    @Override
    public int getMaksimalBuku() {
        return 2;
    }

    @Override
    public int getDurasiPinjam() {
        return 3;
    }

    @Override
    public String toString() {
        return getNama() + " (Umum)";
    }
}
