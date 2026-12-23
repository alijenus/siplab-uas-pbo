package siplab.view;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import siplab.dao.PetugasDao;
import siplab.model.Petugas;

public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("Login - SIPLab");
        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> login());

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        panel.add(Ui.judul("SIPLab"));
        panel.add(new JLabel("Sistem Informasi Peminjaman Alat Laboratorium"));
        panel.add(new JLabel("Username"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password"));
        panel.add(txtPassword);
        panel.add(btnLogin);

        setContentPane(panel);
        getRootPane().setDefaultButton(btnLogin);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        Ui.jalankan(this, () -> {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        });
    }
}
