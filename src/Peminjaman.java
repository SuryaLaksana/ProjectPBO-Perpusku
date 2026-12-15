public interface Peminjaman {
    int pinjam(int idKoleksi, int idPeminjam);
    int kembalikan(int idPeminjaman);
}