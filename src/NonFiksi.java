public class NonFiksi extends KoleksiBuku {

    public NonFiksi(int id, String judul, String penulis, String tahunTerbit, int stok) {
        super(id, judul, penulis, tahunTerbit, stok);
    }

    @Override
    public String getJenis() {
        return "Non-Fiksi";
    }

    @Override
    public int hitungDenda(int hariTerlambat) {
        return Math.max(0, hariTerlambat) * 1000; // denda Rp 1000 per hari
    }

}