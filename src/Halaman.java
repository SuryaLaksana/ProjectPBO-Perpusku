import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;

public abstract class Halaman extends JPanel {
    protected Halaman() {
        Theme.halaman(this);
    }

    public abstract void refresh();

    protected static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    protected static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

