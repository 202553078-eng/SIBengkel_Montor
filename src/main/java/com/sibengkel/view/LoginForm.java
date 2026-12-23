package com.sibengkel.view;

import com.sibengkel.dao.PetugasDao;
import com.sibengkel.model.Petugas;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("SIBengkel - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buatTampilan();
        pack();
        setLocationRelativeTo(null);
    }

    private void buatTampilan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);

        JLabel judul = new JLabel("SIBengkel");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 24f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(judul, g);

        g.gridwidth = 1; g.anchor = GridBagConstraints.WEST;
        g.gridy = 1; g.gridx = 0; form.add(new JLabel("Username"), g);
        g.gridx = 1; form.add(txtUsername, g);
        g.gridy = 2; g.gridx = 0; form.add(new JLabel("Password"), g);
        g.gridx = 1; form.add(txtPassword, g);

        JButton btnLogin = new JButton("Login");
        JButton btnKeluar = new JButton("Keluar");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnLogin);
        tombol.add(btnKeluar);
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        form.add(tombol, g);

        btnLogin.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);
        setContentPane(form);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}