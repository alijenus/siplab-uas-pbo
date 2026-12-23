package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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
        super("SIPLab - Login Petugas");
        JLabel judul = new JLabel("SIPLab", JLabel.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 26f));
        JPanel atas = new JPanel(new GridLayout(0, 1));
        atas.add(judul);
        atas.add(new JLabel("Sistem Informasi Peminjaman Alat Laboratorium", JLabel.CENTER));

        JPanel input = Ui.panelInput();
        Ui.tambahBaris(input, 0, new JLabel("Username"), txtUsername);
        Ui.tambahBaris(input, 1, new JLabel("Password"), txtPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnKeluar = new JButton("Keluar");
        btnLogin.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        tombol.add(btnLogin);
        tombol.add(btnKeluar);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        setContentPane(panel);
        getRootPane().setDefaultButton(btnLogin);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        Ui.jalankan(this, () -> {
            String password = new String(txtPassword.getPassword());
            Petugas petugas = petugasDao.login(txtUsername.getText().trim(), password);
            if (petugas == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        });
    }
}
