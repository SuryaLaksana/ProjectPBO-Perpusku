public class Fiksi extends Koleksi {

    public Fiksi(int id, String judul, String penulis, String tahunTerbit, int stok) {
        super(id, judul, penulis, tahunTerbit, stok);
    }

    @Override
    public String getJenis() {
        return "Fiksi";
    }

    @Override
    public int getLamaPinjam() {
        return 30; // lama pinjam 30 hari
    }

    @Override
    public int hitungDenda(int hariTerlambat) {
        return Math.max(0, hariTerlambat) * 1500; // denda Rp 1500 per hari
    }
    
}
