import java.sql.SQLException;
import java.util.List;

public interface CrudDAO<T> {
    List<T> getAll() throws SQLException;
    void tambah(T data) throws SQLException;
    void ubah(T data) throws SQLException;
    void hapus(int id) throws SQLException;
}