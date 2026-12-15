public class NonFiksi extends Koleksi {
    
    public NonFiksi(int id, String judul, String penulis, String tahunTerbit, int stok) {
        super(id, judul, penulis, tahunTerbit, stok);
    }

    @Override
    public String getJenis() {
        return "Non-Fiksi";
    }

    @Override
    public int getLamaPinjam() {
        return 30; // lama pinjam 30 hari
    }

    @Override
    public int hitungDenda(int hariTerlambat) {
        return Math.max(0, hariTerlambat) * 1000; // denda Rp 1000 per hari
    }
    
}
