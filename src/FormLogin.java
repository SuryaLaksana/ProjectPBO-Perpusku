import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

public class FormLogin extends JFrame {
    private JTextField txtUsername = Theme.field(18);
    private JPasswordField txtPassword = new JPasswordField(18);
    private JButton btnMasuk = Theme.tombol("Masuk", true);
    private Consumer<Petugas> saatBerhasil;

    public FormLogin(Consumer<Petugas> saatBerhasil) {
        this.saatBerhasil = saatBerhasil;

        setTitle("Login Petugas - PerpusKu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        txtPassword.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        txtPassword.setForeground(Theme.TEKS);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GARIS),
                new EmptyBorder(6, 8, 6, 8)
        ));

        JPanel root = new JPanel(new BorderLayout());
        Theme.halaman(root);
        root.add(Theme.judulHalaman("Login Petugas"), BorderLayout.NORTH);

        JPanel form = Theme.kartu(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        form.add(Theme.label("Username", 14, false, Theme.TEKS), g);
        g.gridx = 1;
        form.add(txtUsername, g);

        g.gridx = 0; g.gridy = 1;
        form.add(Theme.label("Password", 14, false, Theme.TEKS), g);
        g.gridx = 1;
        form.add(txtPassword, g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        g.insets = new Insets(14, 4, 4, 4);
        form.add(btnMasuk, g);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);

        btnMasuk.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnMasuk.setEnabled(false);
        Thread thread = new Thread(() -> {
            PetugasDAO dao = new PetugasDAO();
            Petugas petugas = dao.login(username, password);
            String pesanError = dao.getPesanError();

            SwingUtilities.invokeLater(() -> {
                btnMasuk.setEnabled(true);
                if (petugas == null) {
                    JOptionPane.showMessageDialog(this,
                            pesanError != null ? pesanError : "Login gagal.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dispose();
                saatBerhasil.accept(petugas);
            });
        });
        thread.start();
    }
}