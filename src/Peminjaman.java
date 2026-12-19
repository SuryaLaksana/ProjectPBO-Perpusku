public interface Peminjaman {
    int pinjam(int idBuku, int idPeminjam);
    int kembalikan(int idPeminjaman);
}
