import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public abstract class Halaman extends JPanel {
    protected Halaman() {
        Theme.halaman(this);
    }

    public abstract void muat();

    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    protected static void tampilkanInfo(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected static void tampilkanGagal(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
