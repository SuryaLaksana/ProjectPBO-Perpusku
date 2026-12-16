public class Anggota extends Orang {

    public Anggota(int id, String nama, String telepon) {
        super(id, nama, telepon);
    }

    @Override
    public String getPeran() {
        return "Anggota";
    }
}