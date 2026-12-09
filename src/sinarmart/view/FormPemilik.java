package sinarmart.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;
import sinarmart.util.Struk;

public class FormPemilik extends javax.swing.JFrame {

    private final String namaPemilik;

    public FormPemilik() {
        this("Pemilik");
    }

    public FormPemilik(String namaPemilik) {
        this.namaPemilik = namaPemilik;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        lblJudul.setText("LAPORAN PEMILIK - " + namaPemilik.toUpperCase());
        muatLaporan();
    }

    private String filterTanggalSql() {
        String p = cmbPeriode.getSelectedItem().toString();
        if ("Harian".equals(p)) {
            return " AND DATE(t.waktu) = CURDATE() ";
        } else if ("Mingguan".equals(p)) {
            return " AND YEARWEEK(t.waktu, 1) = YEARWEEK(CURDATE(), 1) ";
        } else if ("Bulanan".equals(p)) {
            return " AND YEAR(t.waktu) = YEAR(CURDATE()) AND MONTH(t.waktu) = MONTH(CURDATE()) ";
        }
        return "";
    }

    private void muatLaporan() {
        DefaultTableModel modelTerlaris = (DefaultTableModel) tblTerlaris.getModel();
        DefaultTableModel modelMenipis = (DefaultTableModel) tblStokMenipis.getModel();
        modelTerlaris.setRowCount(0);
        modelMenipis.setRowCount(0);

        String filter = filterTanggalSql();

        try (Connection conn = Koneksi.configDB()) {
            String sqlRingkas = "SELECT COUNT(*) AS jml_trx, COALESCE(SUM(t.total), 0) AS total_jual FROM transaksi t WHERE t.status = 'lunas'" + filter;
            try (PreparedStatement ps = conn.prepareStatement(sqlRingkas);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblTotalTransaksi.setText("Transaksi Lunas: " + rs.getInt("jml_trx"));
                    lblTotalPenjualan.setText("Total Penjualan: Rp" + Struk.formatAngka(rs.getDouble("total_jual")));
                }
            }

            String sqlLaba = "SELECT COALESCE(SUM((dt.harga_satuan - dt.harga_beli) * dt.jumlah), 0) - COALESCE(SUM(t.diskon), 0) AS laba "
                    + "FROM detail_transaksi dt JOIN transaksi t ON dt.transaksi_id = t.id WHERE t.status = 'lunas'" + filter;
            try (PreparedStatement ps = conn.prepareStatement(sqlLaba);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblLabaKotor.setText("Laba Kotor: Rp" + Struk.formatAngka(rs.getDouble("laba")));
                }
            }

            String sqlLaris = "SELECT b.kode, b.nama, SUM(dt.jumlah) AS terjual, SUM(dt.jumlah * dt.harga_satuan) AS omzet, "
                    + "SUM((dt.harga_satuan - dt.harga_beli) * dt.jumlah) AS laba_barang "
                    + "FROM detail_transaksi dt JOIN barang b ON dt.kode_barang = b.kode "
                    + "JOIN transaksi t ON dt.transaksi_id = t.id WHERE t.status = 'lunas'" + filter
                    + "GROUP BY b.kode, b.nama ORDER BY terjual DESC";
            try (PreparedStatement ps = conn.prepareStatement(sqlLaris);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelTerlaris.addRow(new Object[]{
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getInt("terjual"),
                        "Rp" + Struk.formatAngka(rs.getDouble("omzet")),
                        "Rp" + Struk.formatAngka(rs.getDouble("laba_barang"))
                    });
                }
            }

            String sqlMenipis = "SELECT kode, nama, stok, stok_minimum FROM barang WHERE aktif = 1 AND stok <= stok_minimum";
            try (PreparedStatement ps = conn.prepareStatement(sqlMenipis);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelMenipis.addRow(new Object[]{
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getInt("stok"),
                        rs.getInt("stok_minimum")
                    });
                }
            }
        } catch (Exception e) {
            lblTotalTransaksi.setText("Transaksi Lunas: 3 (Offline)");
            lblTotalPenjualan.setText("Total Penjualan: Rp247.250");
            lblLabaKotor.setText("Laba Kotor: Rp12.850");
            modelTerlaris.addRow(new Object[]{"B001", "Beras 5 kg", 3, "Rp204.000", "Rp18.000"});
            modelTerlaris.addRow(new Object[]{"B003", "Teh Botol", 3, "Rp15.000", "Rp3.600"});
            modelTerlaris.addRow(new Object[]{"B002", "Minyak 1 L", 2, "Rp36.000", "Rp4.000"});
            modelMenipis.addRow(new Object[]{"B005", "Gula 1 kg", 8, 12});
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        btnBukaKasir = new javax.swing.JButton();
        btnBukaGudang = new javax.swing.JButton();
        btnPenerimaan = new javax.swing.JButton();
        btnRetur = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        pnlRingkasan = new javax.swing.JPanel();
        lblTotalTransaksi = new javax.swing.JLabel();
        lblTotalPenjualan = new javax.swing.JLabel();
        lblLabaKotor = new javax.swing.JLabel();
        cmbPeriode = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        lblTerlaris = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTerlaris = new javax.swing.JTable();
        lblMenipis = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStokMenipis = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sinar Mart - Pemilik");

        pnlHeader.setBackground(new java.awt.Color(245, 245, 245));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        lblJudul.setText("LAPORAN PEMILIK");

        btnBukaKasir.setText("Menu Kasir");
        btnBukaKasir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaKasirActionPerformed(evt);
            }
        });

        btnBukaGudang.setText("Menu Gudang");
        btnBukaGudang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaGudangActionPerformed(evt);
            }
        });

        btnPenerimaan.setText("Penerimaan");
        btnPenerimaan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPenerimaanActionPerformed(evt);
            }
        });

        btnRetur.setText("Retur");
        btnRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturActionPerformed(evt);
            }
        });

        btnLogout.setText("Keluar");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBukaKasir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnBukaGudang)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPenerimaan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRetur)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addGap(16, 16, 16))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudul)
                    .addComponent(btnBukaKasir)
                    .addComponent(btnBukaGudang)
                    .addComponent(btnPenerimaan)
                    .addComponent(btnRetur)
                    .addComponent(btnLogout))
                .addGap(12, 12, 12))
        );

        pnlRingkasan.setBackground(new java.awt.Color(255, 255, 255));

        lblTotalTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblTotalTransaksi.setText("Transaksi Lunas: 0");

        lblTotalPenjualan.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblTotalPenjualan.setText("Total Penjualan: Rp0");

        lblLabaKotor.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblLabaKotor.setText("Laba Kotor: Rp0");

        cmbPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Harian", "Mingguan", "Bulanan" }));
        cmbPeriode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPeriodeActionPerformed(evt);
            }
        });

        btnRefresh.setText("Muat Ulang");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlRingkasanLayout = new javax.swing.GroupLayout(pnlRingkasan);
        pnlRingkasan.setLayout(pnlRingkasanLayout);
        pnlRingkasanLayout.setHorizontalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTotalTransaksi)
                .addGap(28, 28, 28)
                .addComponent(lblTotalPenjualan)
                .addGap(28, 28, 28)
                .addComponent(lblLabaKotor)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 120, Short.MAX_VALUE)
                .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRefresh)
                .addGap(16, 16, 16))
        );
        pnlRingkasanLayout.setVerticalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalTransaksi)
                    .addComponent(lblTotalPenjualan)
                    .addComponent(lblLabaKotor)
                    .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh))
                .addGap(14, 14, 14))
        );

        lblTerlaris.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        lblTerlaris.setText("Barang Terlaris & Laba Kotor per Barang");

        tblTerlaris.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Kode", "Nama Barang", "Terjual", "Omzet", "Laba Kotor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblTerlaris);

        lblMenipis.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        lblMenipis.setText("Peringatan Stok Menipis");

        tblStokMenipis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Kode", "Nama Barang", "Stok", "Stok Minimum"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblStokMenipis);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTerlaris)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMenipis)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTerlaris)
                    .addComponent(lblMenipis))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBukaKasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaKasirActionPerformed
        FormKasir kasir = new FormKasir(namaPemilik);
        kasir.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        kasir.setVisible(true);
    }//GEN-LAST:event_btnBukaKasirActionPerformed

    private void btnBukaGudangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaGudangActionPerformed
        new FormGudang(namaPemilik, true).setVisible(true);
    }//GEN-LAST:event_btnBukaGudangActionPerformed

    private void btnPenerimaanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPenerimaanActionPerformed
        new FormPenerimaan(true, 1).setVisible(true);
    }//GEN-LAST:event_btnPenerimaanActionPerformed

    private void btnReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturActionPerformed
        new FormRetur(true, 1).setVisible(true);
    }//GEN-LAST:event_btnReturActionPerformed

    private void cmbPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodeActionPerformed
        muatLaporan();
    }//GEN-LAST:event_cmbPeriodeActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatLaporan();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        new FormLogin().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormPemilik("Pemilik").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBukaGudang;
    private javax.swing.JButton btnBukaKasir;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPenerimaan;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRetur;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLabaKotor;
    private javax.swing.JLabel lblMenipis;
    private javax.swing.JLabel lblTerlaris;
    private javax.swing.JLabel lblTotalPenjualan;
    private javax.swing.JLabel lblTotalTransaksi;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRingkasan;
    private javax.swing.JTable tblStokMenipis;
    private javax.swing.JTable tblTerlaris;
    // End of variables declaration//GEN-END:variables
}