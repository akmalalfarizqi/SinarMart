package sinarmart.view;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import sinarmart.service.Koneksi;

public class FormLogin extends javax.swing.JFrame {

    public FormLogin() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return "";
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlUtama = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubjudul = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtFieldUser = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtFieldPass = new javax.swing.JPasswordField();
        btnMasuk = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sinar Mart - Login");
        setResizable(false);

        pnlUtama.setBackground(new java.awt.Color(255, 255, 255));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 20)); 
        lblJudul.setForeground(new java.awt.Color(30, 30, 30));
        lblJudul.setText("LOGIN SINAR MART");

        lblSubjudul.setForeground(new java.awt.Color(110, 110, 110));
        lblSubjudul.setText("Masuk ke sistem kasir");

        lblUsername.setForeground(new java.awt.Color(50, 50, 50));
        lblUsername.setText("Username");

        txtFieldUser.setFont(new java.awt.Font("Segoe UI", 0, 13)); 

        lblPassword.setForeground(new java.awt.Color(50, 50, 50));
        lblPassword.setText("Password");

        txtFieldPass.setFont(new java.awt.Font("Segoe UI", 0, 13)); 

        btnMasuk.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        btnMasuk.setText("Masuk");
        btnMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMasukActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlUtamaLayout = new javax.swing.GroupLayout(pnlUtama);
        pnlUtama.setLayout(pnlUtamaLayout);
        pnlUtamaLayout.setHorizontalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblJudul)
                    .addComponent(lblSubjudul)
                    .addComponent(lblUsername)
                    .addComponent(txtFieldUser)
                    .addComponent(lblPassword)
                    .addComponent(txtFieldPass)
                    .addComponent(btnMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        pnlUtamaLayout.setVerticalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(lblJudul)
                .addGap(4, 4, 4)
                .addComponent(lblSubjudul)
                .addGap(28, 28, 28)
                .addComponent(lblUsername)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFieldUser, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(lblPassword)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFieldPass, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(btnMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlUtama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlUtama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMasukActionPerformed
        String username = txtFieldUser.getText().trim();
        String password = new String(txtFieldPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = null;
        String peran = null;

        String sql = "SELECT nama, peran FROM pengguna WHERE username = ? AND password_hash = ? AND aktif = 1 LIMIT 1";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nama = rs.getString("nama");
                    peran = rs.getString("peran");
                }
            }
        } catch (Exception e) {
            // 2. Cadangan login lokal jika database sedang offline
            if ("rina".equals(username) && "rina_123".equals(password)) {
                nama = "Rina";
                peran = "kasir";
            } else if ("pemilik".equals(username) && "pemilik_123".equals(password)) {
                nama = "Pemilik";
                peran = "pemilik";
            } else if ("admin_gudang".equals(username) && "admin_gudang_123".equals(password)) {
                nama = "Admin Gudang";
                peran = "admin_gudang";
            } else if ("pemasok".equals(username) && "pemasok_123".equals(password)) {
                nama = "CV Tirta Makmur";
                peran = "pemasok";
            }
        }

        if (nama == null) {
            JOptionPane.showMessageDialog(this, "Username atau password salah.", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            txtFieldPass.setText("");
            return;
        }

        JOptionPane.showMessageDialog(this, "Login berhasil sebagai " + nama + " (" + peran + ").", "Informasi", JOptionPane.INFORMATION_MESSAGE);

        if ("kasir".equalsIgnoreCase(peran)) {
            new FormKasir(nama).setVisible(true);
        } else if ("admin_gudang".equalsIgnoreCase(peran)) {
            new FormGudang(nama, false).setVisible(true);
        } else if ("pemilik".equalsIgnoreCase(peran)) {
            new FormPemilik(nama).setVisible(true);
        } else if ("pemasok".equalsIgnoreCase(peran)) {
            new FormPemasok(nama).setVisible(true);
        }
        this.dispose();
    }//GEN-LAST:event_btnMasukActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMasuk;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblSubjudul;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel pnlUtama;
    private javax.swing.JPasswordField txtFieldPass;
    private javax.swing.JTextField txtFieldUser;
    // End of variables declaration//GEN-END:variables
}