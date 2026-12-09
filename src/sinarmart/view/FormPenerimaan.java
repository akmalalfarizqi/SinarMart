package sinarmart.view;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;

public class FormPenerimaan extends javax.swing.JFrame {

    private final boolean isPemilik;
    private final int idPengguna;

    public FormPenerimaan() {
        this(true, 1);
    }

    public FormPenerimaan(boolean isPemilik, int idPengguna) {
        this.isPemilik = isPemilik;
        this.idPengguna = idPengguna;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        btnVerifikasi.setEnabled(isPemilik);
        txtJatuhTempo.setText(LocalDate.now().plusDays(14).toString());
        muatPemasok();
        muatDataPenerimaan();
    }

    private void muatPemasok() {
        cbPemasok.removeAllItems();
        String sql = "SELECT id, nama FROM pemasok ORDER BY id ASC";
        try (Connection conn = Koneksi.configDB();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cbPemasok.addItem(rs.getInt("id") + " - " + rs.getString("nama"));
            }
        } catch (Exception e) {
            cbPemasok.addItem("1 - CV Tirta Makmur");
            cbPemasok.addItem("2 - PT Sumber Segar");
        }
    }

    private void muatDataPenerimaan() {
        DefaultTableModel model = (DefaultTableModel) tblPenerimaan.getModel();
        model.setRowCount(0);
        String sql = "SELECT p.id, p.no_faktur, pm.nama AS pemasok, dp.kode_barang, dp.jumlah_faktur, dp.jumlah_baik, dp.jumlah_rusak, p.status_bayar, p.jatuh_tempo, p.status_verifikasi "
                + "FROM penerimaan p JOIN pemasok pm ON p.pemasok_id = pm.id "
                + "JOIN detail_penerimaan dp ON dp.penerimaan_id = p.id ORDER BY p.id DESC";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("no_faktur"),
                    rs.getString("pemasok"),
                    rs.getString("kode_barang"),
                    rs.getInt("jumlah_faktur"),
                    rs.getInt("jumlah_baik"),
                    rs.getInt("jumlah_rusak"),
                    rs.getString("status_bayar"),
                    rs.getString("jatuh_tempo"),
                    rs.getString("status_verifikasi")
                });
            }
        } catch (Exception e) {
            model.addRow(new Object[]{1, "FKT-20261205-001", "CV Tirta Makmur", "B004", 24, 22, 2, "utang", "2026-12-19", "menunggu"});
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlForm = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        lblFaktur = new javax.swing.JLabel();
        txtNoFaktur = new javax.swing.JTextField();
        lblPemasok = new javax.swing.JLabel();
        cbPemasok = new javax.swing.JComboBox<>();
        lblKodeBarang = new javax.swing.JLabel();
        txtKodeBarang = new javax.swing.JTextField();
        lblJmlFaktur = new javax.swing.JLabel();
        txtJmlFaktur = new javax.swing.JTextField();
        lblJmlBaik = new javax.swing.JLabel();
        txtJmlBaik = new javax.swing.JTextField();
        lblJmlRusak = new javax.swing.JLabel();
        txtJmlRusak = new javax.swing.JTextField();
        lblBayar = new javax.swing.JLabel();
        cmbStatusBayar = new javax.swing.JComboBox<>();
        lblTempo = new javax.swing.JLabel();
        txtJatuhTempo = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnVerifikasi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPenerimaan = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Sinar Mart - Pengadaan & Penerimaan Barang");

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        lblJudul.setText("PENGADAAN & PENERIMAAN BARANG MASUK");

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnTutup.setText("Tutup");
        btnTutup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTutupActionPerformed(evt);
            }
        });

        lblFaktur.setText("No Faktur / PO");

        txtNoFaktur.setText("FKT-20261206-001");

        lblPemasok.setText("Pemasok");

        lblKodeBarang.setText("Kode Barang");

        txtKodeBarang.setText("B004");

        lblJmlFaktur.setText("Jml Faktur");

        txtJmlFaktur.setText("24");

        lblJmlBaik.setText("Jml Baik");

        txtJmlBaik.setText("22");

        lblJmlRusak.setText("Jml Rusak");

        txtJmlRusak.setText("2");

        lblBayar.setText("Pembayaran");

        cmbStatusBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tunai", "utang" }));

        lblTempo.setText("Jatuh Tempo");

        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnSimpan.setText("Catat Penerimaan");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnVerifikasi.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnVerifikasi.setText("Verifikasi Pemilik (Setujui)");
        btnVerifikasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerifikasiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefresh)
                        .addGap(8, 8, 8)
                        .addComponent(btnTutup))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFaktur)
                            .addComponent(txtNoFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPemasok)
                            .addComponent(cbPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKodeBarang)
                            .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJmlFaktur)
                            .addComponent(txtJmlFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJmlBaik)
                            .addComponent(txtJmlBaik, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJmlRusak)
                            .addComponent(txtJmlRusak, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblBayar)
                            .addComponent(cmbStatusBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTempo)
                            .addComponent(txtJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnSimpan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnVerifikasi)))
                .addGap(16, 16, 16))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudul)
                    .addComponent(btnRefresh)
                    .addComponent(btnTutup))
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFaktur)
                    .addComponent(lblPemasok)
                    .addComponent(lblKodeBarang)
                    .addComponent(lblJmlFaktur)
                    .addComponent(lblJmlBaik)
                    .addComponent(lblJmlRusak)
                    .addComponent(lblBayar)
                    .addComponent(lblTempo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNoFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJmlFaktur, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJmlBaik, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJmlRusak, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatusBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVerifikasi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        tblPenerimaan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "No Faktur", "Pemasok", "Kode", "Faktur", "Baik", "Rusak", "Bayar", "Jatuh Tempo", "Verifikasi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPenerimaan);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatPemasok();
        muatDataPenerimaan();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupActionPerformed
        dispose();
    }//GEN-LAST:event_btnTutupActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        if (cbPemasok.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih pemasok terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int pemasokId = Integer.parseInt(cbPemasok.getSelectedItem().toString().split(" - ")[0].trim());

        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            String sqlP = "INSERT INTO penerimaan (no_faktur, pemasok_id, tanggal, status_verifikasi, status_bayar, jatuh_tempo, dibuat_oleh) VALUES (?, ?, CURDATE(), 'menunggu', ?, ?, ?)";
            int pid = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, txtNoFaktur.getText().trim());
                ps.setInt(2, pemasokId);
                ps.setString(3, cmbStatusBayar.getSelectedItem().toString());
                ps.setString(4, "utang".equals(cmbStatusBayar.getSelectedItem().toString()) ? txtJatuhTempo.getText().trim() : null);
                ps.setInt(5, idPengguna);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pid = keys.getInt(1);
                    }
                }
            }
            String sqlD = "INSERT INTO detail_penerimaan (penerimaan_id, kode_barang, jumlah_faktur, jumlah_baik, jumlah_rusak, catatan) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psD = conn.prepareStatement(sqlD)) {
                psD.setInt(1, pid);
                psD.setString(2, txtKodeBarang.getText().trim());
                psD.setInt(3, Integer.parseInt(txtJmlFaktur.getText().trim()));
                psD.setInt(4, Integer.parseInt(txtJmlBaik.getText().trim()));
                psD.setInt(5, Integer.parseInt(txtJmlRusak.getText().trim()));
                psD.setString(6, "Menunggu verifikasi pemilik");
                psD.executeUpdate();
            }
            conn.commit();
            muatDataPenerimaan();
            JOptionPane.showMessageDialog(this, "Penerimaan dicatat dengan status menunggu verifikasi pemilik (stok jual belum bertambah).", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencatat penerimaan: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnVerifikasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerifikasiActionPerformed
        int row = tblPenerimaan.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data penerimaan pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idPenerimaan = Integer.parseInt(tblPenerimaan.getValueAt(row, 0).toString());
        try (Connection conn = Koneksi.configDB();
             CallableStatement cs = conn.prepareCall("{CALL sp_verifikasi_penerimaan(?, ?, 1)}")) {
            cs.setInt(1, idPenerimaan);
            cs.setInt(2, idPengguna);
            cs.execute();
            muatDataPenerimaan();
            JOptionPane.showMessageDialog(this, "Penerimaan disetujui. Stok barang otomatis bertambah sesuai jumlah baik.", "Verifikasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Penolakan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnVerifikasiActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormPenerimaan(true, 1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTutup;
    private javax.swing.JButton btnVerifikasi;
    private javax.swing.JComboBox<String> cbPemasok;
    private javax.swing.JComboBox<String> cmbStatusBayar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBayar;
    private javax.swing.JLabel lblFaktur;
    private javax.swing.JLabel lblJmlBaik;
    private javax.swing.JLabel lblJmlFaktur;
    private javax.swing.JLabel lblJmlRusak;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKodeBarang;
    private javax.swing.JLabel lblPemasok;
    private javax.swing.JLabel lblTempo;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JTable tblPenerimaan;
    private javax.swing.JTextField txtJatuhTempo;
    private javax.swing.JTextField txtJmlBaik;
    private javax.swing.JTextField txtJmlFaktur;
    private javax.swing.JTextField txtJmlRusak;
    private javax.swing.JTextField txtKodeBarang;
    private javax.swing.JTextField txtNoFaktur;
    // End of variables declaration//GEN-END:variables
}