public abstract class Koleksi {
    private int id;
    private String judul;
    private String penulis;
    private String tahunTerbit;
    private int stok;

    public Koleksi(int id, String judul, String penulis, String tahunTerbit, int stok) {
        this.id = id;
        this.judul = judul;
        this.penulis = penulis;
        this.tahunTerbit = tahunTerbit;
        this.stok = stok;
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
    
    public abstract String getJenis();
    public abstract int getLamaPinjam();
    public abstract int hitungDenda(int hariTerlambat);

    @Override
    public String toString() {
        return judul + " (" + getJenis() + ")";
    }
}
