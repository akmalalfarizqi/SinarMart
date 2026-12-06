package sinarmart.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;

public class FormRetur extends javax.swing.JFrame {

    private final boolean isPemilik;
    private final int idPengguna;

    public FormRetur() {
        this(true, 1);
    }

    public FormRetur(boolean isPemilik, int idPengguna) {
        this.isPemilik = isPemilik;
        this.idPengguna = idPengguna;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        btnSetujui.setEnabled(isPemilik);
        muatDataRetur();
    }

    private void muatDataRetur() {
        DefaultTableModel model = (DefaultTableModel) tblRetur.getModel();
        model.setRowCount(0);
        String sql = "SELECT r.id, r.no_retur, t.no_transaksi, r.kode_barang, r.jumlah, r.alasan, r.tindakan, r.layak_jual, r.status "
                + "FROM retur r JOIN transaksi t ON r.transaksi_id = t.id ORDER BY r.id DESC";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("no_retur"),
                    rs.getString("no_transaksi"),
                    rs.getString("kode_barang"),
                    rs.getInt("jumlah"),
                    rs.getString("alasan"),
                    rs.getString("tindakan"),
                    rs.getBoolean("layak_jual") ? "Ya" : "Tidak (Rusak)",
                    rs.getString("status")
                });
            }
        } catch (Exception e) {
            model.addRow(new Object[]{1, "RTR-20261206-0001", "TRX-20261205-0007", "B003", 1, "Botol bocor", "uang_kembali", "Tidak (Rusak)", "menunggu"});
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlForm = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblNoTrx = new javax.swing.JLabel();
        txtNoTransaksi = new javax.swing.JTextField();
        lblKode = new javax.swing.JLabel();
        txtKodeBarang = new javax.swing.JTextField();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        lblAlasan = new javax.swing.JLabel();
        txtAlasan = new javax.swing.JTextField();
        lblTindakan = new javax.swing.JLabel();
        cmbTindakan = new javax.swing.JComboBox<>();
        chkLayakJual = new javax.swing.JCheckBox();
        btnAjukan = new javax.swing.JButton();
        btnSetujui = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRetur = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Sinar Mart - Retur Barang");

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblJudul.setText("RETUR BARANG PELANGGAN (MAKS. 2 HARI)");

        lblNoTrx.setText("No Transaksi (Struk)");

        txtNoTransaksi.setText("TRX-20261205-0007");

        lblKode.setText("Kode Barang");

        txtKodeBarang.setText("B003");

        lblJumlah.setText("Jumlah");

        txtJumlah.setText("1");

        lblAlasan.setText("Alasan Retur");

        txtAlasan.setText("Botol bocor");

        lblTindakan.setText("Tindakan");

        cmbTindakan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "uang_kembali", "tukar_barang" }));

        chkLayakJual.setText("Layak Jual Kembali");

        btnAjukan.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnAjukan.setText("Ajukan Retur");
        btnAjukan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAjukanActionPerformed(evt);
            }
        });

        btnSetujui.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnSetujui.setText("Setujui Retur (Pemilik)");
        btnSetujui.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSetujuiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNoTrx)
                            .addComponent(txtNoTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKode)
                            .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJumlah)
                            .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblAlasan)
                            .addComponent(txtAlasan, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTindakan)
                            .addGroup(pnlFormLayout.createSequentialGroup()
                                .addComponent(cmbTindakan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(chkLayakJual))))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnAjukan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSetujui)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblJudul)
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNoTrx)
                    .addComponent(lblKode)
                    .addComponent(lblJumlah)
                    .addComponent(lblAlasan)
                    .addComponent(lblTindakan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNoTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAlasan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTindakan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkLayakJual))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAjukan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSetujui, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        tblRetur.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "No Retur", "No Transaksi", "Kode", "Jumlah", "Alasan", "Tindakan", "Layak Jual", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblRetur);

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

    private void btnAjukanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAjukanActionPerformed
        String noTrx = txtNoTransaksi.getText().trim();
        if (noTrx.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor transaksi (struk) wajib diisi.", "Penolakan Aturan 7", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = Koneksi.configDB()) {
            String sqlTrx = "SELECT id, DATE(waktu) AS tgl FROM transaksi WHERE no_transaksi = ? AND status = 'lunas' LIMIT 1";
            int trxId = -1;
            LocalDate tglTrx = null;
            try (PreparedStatement ps = conn.prepareStatement(sqlTrx)) {
                ps.setString(1, noTrx);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        trxId = rs.getInt("id");
                        tglTrx = rs.getDate("tgl").toLocalDate();
                    }
                }
            }
            if (trxId == -1) {
                JOptionPane.showMessageDialog(this, "Nomor transaksi tidak ditemukan atau belum lunas.", "Penolakan Aturan 7", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long selisihHari = Math.abs(ChronoUnit.DAYS.between(tglTrx, LocalDate.now()));
            if (selisihHari > 2) {
                JOptionPane.showMessageDialog(this, "Retur ditolak: batas maksimal retur adalah 2 hari setelah pembelian.", "Penolakan Aturan 7", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String noRetur = "RTR-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + (System.currentTimeMillis() % 10000);
            String sqlIns = "INSERT INTO retur (no_retur, transaksi_id, kode_barang, jumlah, alasan, tindakan, layak_jual, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'menunggu')";
            try (PreparedStatement ps = conn.prepareStatement(sqlIns)) {
                ps.setString(1, noRetur);
                ps.setInt(2, trxId);
                ps.setString(3, txtKodeBarang.getText().trim());
                ps.setInt(4, Integer.parseInt(txtJumlah.getText().trim()));
                ps.setString(5, txtAlasan.getText().trim());
                ps.setString(6, cmbTindakan.getSelectedItem().toString());
                ps.setInt(7, chkLayakJual.isSelected() ? 1 : 0);
                ps.executeUpdate();
            }
            muatDataRetur();
            JOptionPane.showMessageDialog(this, "Pengajuan retur dicatat dengan status menunggu persetujuan pemilik.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengajukan retur: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAjukanActionPerformed

    private void btnSetujuiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSetujuiActionPerformed
        if (!isPemilik) {
            JOptionPane.showMessageDialog(this, "Hanya pemilik yang berhak menyetujui retur.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tblRetur.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data retur pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idRetur = Integer.parseInt(tblRetur.getValueAt(row, 0).toString());
        String kode = tblRetur.getValueAt(row, 3).toString();
        int jumlah = Integer.parseInt(tblRetur.getValueAt(row, 4).toString());
        boolean layakJual = "Ya".equalsIgnoreCase(tblRetur.getValueAt(row, 7).toString());

        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("UPDATE retur SET status = 'disetujui', disetujui_oleh = ? WHERE id = ?")) {
                ps.setInt(1, idPengguna);
                ps.setInt(2, idRetur);
                ps.executeUpdate();
            }
            if (layakJual) {
                try (PreparedStatement psStok = conn.prepareStatement("UPDATE barang SET stok = stok + ? WHERE kode = ?")) {
                    psStok.setInt(1, jumlah);
                    psStok.setString(2, kode);
                    psStok.executeUpdate();
                }
            }
            conn.commit();
            muatDataRetur();
            String info = layakJual ? "Stok layak jual dikembalikan ke katalog." : "Barang tidak layak jual dicatat sebagai kerugian dan TIDAK menambah stok jual.";
            JOptionPane.showMessageDialog(this, "Retur disetujui. " + info, "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyetujui retur: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSetujuiActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormRetur(true, 1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAjukan;
    private javax.swing.JButton btnSetujui;
    private javax.swing.JCheckBox chkLayakJual;
    private javax.swing.JComboBox<String> cmbTindakan;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAlasan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblNoTrx;
    private javax.swing.JLabel lblTindakan;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JTable tblRetur;
    private javax.swing.JTextField txtAlasan;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextField txtKodeBarang;
    private javax.swing.JTextField txtNoTransaksi;
    // End of variables declaration//GEN-END:variables
}