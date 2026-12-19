
public class Buku {
    private int id;
    private String judul;
    private String penulis;
    private String tahunTerbit;
    private int stok;
    private String kategori;

    public Buku(int id, String judul, String penulis,
                String tahunTerbit, int stok, String kategori) {
        this.id = id;
        this.judul = judul;
        this.penulis = penulis;
        this.tahunTerbit = tahunTerbit;
        this.stok = stok;
        this.kategori = kategori;
    }

    public int getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public String getPenulis() {
        return penulis;
    }

    public String getTahunTerbit() {
        return tahunTerbit;
    }

    public int getStok() {
        return stok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public void setTahunTerbit(String tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public boolean isTersedia() {
        return stok > 0;
    }

    public String getInfoSingkat() {
        String namaPenulis = (penulis == null || penulis.isEmpty())
                ? "-" : penulis;

        String tahun = (tahunTerbit == null || tahunTerbit.isEmpty())
                ? "-" : tahunTerbit;

        return judul + " - " + namaPenulis
                + " (" + tahun + ") [" + kategori + "]";
    }

    @Override
    public String toString() {
        return judul + " (" + kategori + ")";
    }
}
