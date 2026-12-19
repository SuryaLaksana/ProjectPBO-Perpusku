public abstract class Peminjam extends Pengguna {

    public Peminjam(int id, String nama, String telepon) {
        super(id, nama, telepon);
    }

    public abstract int getMaksimalBuku();

    public abstract int getDurasiPinjam();

    public boolean bolehMeminjam(int jumlahSedangDipinjam) {
        return jumlahSedangDipinjam < getMaksimalBuku();
    }

    @Override
    public String toString() {
        if (this instanceof Member) {
            return getNama() + " (Member)";
        }

        return getNama() + " (Umum)";
    }

}
