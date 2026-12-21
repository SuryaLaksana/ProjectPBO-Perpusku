public class Member extends Peminjam {

    private String idMember;

    public Member(int id, String nama, String telepon,
                  String idMember) {
        super(id, nama, telepon);
        this.idMember = idMember;
    }

    public String getIdMember() {
        return idMember;
    }

    @Override
    public int getMaksimalBuku() {
        return 5;
    }

    @Override
    public int getDurasiPinjam() {
        return 7;
    }

    @Override
    public String toString() {
        return getNama() + " (Member)";
    }
}
