public abstract class KoleksiBuku extends Koleksi {
    public static final int LAMA_PINJAM_HARI = 30;

    public KoleksiBuku(int id, String judul, String penulis, String tahunTerbit, int stok) {
        super(id, judul, penulis, tahunTerbit, stok);
    }

    @Override
    public int getLamaPinjam() {
        return LAMA_PINJAM_HARI;
    }

    public boolean isTersedia() {
        return getStok() > 0;
    }

    public String getInfoSingkat() {
        String penulis = (getPenulis() == null || getPenulis().isEmpty()) ? "-" : getPenulis();
        String tahun = (getTahunTerbit() == null || getTahunTerbit().isEmpty()) ? "-" : getTahunTerbit();
        return getJudul() + " - " + penulis + " (" + tahun + ") [" + getJenis() + "]";
    }
}