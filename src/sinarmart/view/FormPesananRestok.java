package sinarmart.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;

public class FormPesananRestok extends javax.swing.JFrame {

    private final int penggunaId;

    public FormPesananRestok() {
        this(3);
    }

    public FormPesananRestok(int penggunaId) {
        this.penggunaId = penggunaId;
        initComponents();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        txtTanggal.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        muatPemasok();
        muatBarang();
        muatTabelPesanan();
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
            JOptionPane.showMessageDialog(this, "Gagal memuat pemasok: " + e.getMessage());
        }
    }

    private void muatBarang() {
        cbBarang.removeAllItems();
        String sql = "SELECT kode, nama, stok, stok_minimum FROM barang WHERE aktif = 1 ORDER BY kode ASC";
        try (Connection conn = Koneksi.configDB();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getString("kode") + " - " + rs.getString("nama")
                        + " (Stok: " + rs.getInt("stok") + " / Min: " + rs.getInt("stok_minimum") + ")";
                cbBarang.addItem(item);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat barang: " + e.getMessage());
        }
    }

    private void muatTabelPesanan() {
        DefaultTableModel model = (DefaultTableModel) tblPesanan.getModel();
        model.setRowCount(0);
        String sql = "SELECT pr.id, pr.no_po, pr.tanggal, pm.nama AS nama_pemasok, "
                + "CONCAT(pr.kode_barang, ' - ', b.nama) AS nama_barang, "
                + "pr.jumlah_pesanan, pr.status, COALESCE(pr.catatan, '-') AS catatan "
                + "FROM pesanan_restok pr "
                + "JOIN pemasok pm ON pm.id = pr.pemasok_id "
                + "JOIN barang b ON b.kode = pr.kode_barang "
                + "ORDER BY pr.id DESC";
        try (Connection conn = Koneksi.configDB();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("no_po"),
                    rs.getString("tanggal"),
                    rs.getString("nama_pemasok"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah_pesanan"),
                    rs.getString("status"),
                    rs.getString("catatan")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pesanan: " + e.getMessage());
        }
    }

    private String generateNoPo(Connection conn, String tanggal) throws Exception {
        String tglCompact = tanggal.replace("-", "");
        String prefix = "PO-" + tglCompact + "-";
        int nextNum = 1;
        String sql = "SELECT COALESCE(MAX(CAST(RIGHT(no_po, 3) AS UNSIGNED)), 0) + 1 AS urut "
                + "FROM pesanan_restok WHERE no_po LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nextNum = rs.getInt("urut");
                }
            }
        }
        return prefix + String.format("%03d", nextNum);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlUtama = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubjudul = new javax.swing.JLabel();
        lblPemasok = new javax.swing.JLabel();
        cbPemasok = new javax.swing.JComboBox<>();
        lblBarang = new javax.swing.JLabel();
        cbBarang = new javax.swing.JComboBox<>();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        lblTanggal = new javax.swing.JLabel();
        txtTanggal = new javax.swing.JTextField();
        lblCatatan = new javax.swing.JLabel();
        txtCatatan = new javax.swing.JTextField();
        btnBuatPesanan = new javax.swing.JButton();
        btnBatalkan = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        scrPesanan = new javax.swing.JScrollPane();
        tblPesanan = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Sinar Mart - Pesanan Restok");

        pnlUtama.setBackground(new java.awt.Color(255, 255, 255));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 18)); 
        lblJudul.setForeground(new java.awt.Color(30, 30, 30));
        lblJudul.setText("PESANAN RESTOK KE PEMASOK");

        lblSubjudul.setForeground(new java.awt.Color(110, 110, 110));
        lblSubjudul.setText("Buat pesanan pembelian (PO) untuk stok menipis atau pengadaan barang");

        lblPemasok.setText("Pemasok");

        lblBarang.setText("Barang");

        lblJumlah.setText("Jumlah Pesanan");

        lblTanggal.setText("Tanggal (YYYY-MM-DD)");

        lblCatatan.setText("Catatan");

        btnBuatPesanan.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnBuatPesanan.setText("Buat Pesanan Restok");
        btnBuatPesanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuatPesananActionPerformed(evt);
            }
        });

        btnBatalkan.setText("Batalkan Pesanan");
        btnBatalkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalkanActionPerformed(evt);
            }
        });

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

        tblPesanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "No. PO", "Tanggal", "Pemasok", "Barang", "Jumlah", "Status", "Catatan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrPesanan.setViewportView(tblPesanan);

        javax.swing.GroupLayout pnlUtamaLayout = new javax.swing.GroupLayout(pnlUtama);
        pnlUtama.setLayout(pnlUtamaLayout);
        pnlUtamaLayout.setHorizontalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrPesanan)
                    .addGroup(pnlUtamaLayout.createSequentialGroup()
                        .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblJudul)
                            .addComponent(lblSubjudul))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefresh)
                        .addGap(8, 8, 8)
                        .addComponent(btnTutup))
                    .addGroup(pnlUtamaLayout.createSequentialGroup()
                        .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblPemasok)
                            .addComponent(cbPemasok, 0, 240, Short.MAX_VALUE)
                            .addComponent(lblTanggal)
                            .addComponent(txtTanggal))
                        .addGap(16, 16, 16)
                        .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlUtamaLayout.createSequentialGroup()
                                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblBarang)
                                    .addComponent(cbBarang, 0, 320, Short.MAX_VALUE))
                                .addGap(16, 16, 16)
                                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblJumlah)
                                    .addComponent(txtJumlah, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)))
                            .addGroup(pnlUtamaLayout.createSequentialGroup()
                                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblCatatan)
                                    .addComponent(txtCatatan))
                                .addGap(16, 16, 16)
                                .addComponent(btnBuatPesanan)
                                .addGap(8, 8, 8)
                                .addComponent(btnBatalkan)))))
                .addGap(24, 24, 24))
        );
        pnlUtamaLayout.setVerticalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlUtamaLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addGap(2, 2, 2)
                        .addComponent(lblSubjudul))
                    .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnTutup)
                        .addComponent(btnRefresh)))
                .addGap(20, 20, 20)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPemasok)
                    .addComponent(lblBarang)
                    .addComponent(lblJumlah))
                .addGap(6, 6, 6)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbPemasok, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggal)
                    .addComponent(lblCatatan))
                .addGap(6, 6, 6)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCatatan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuatPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatalkan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(scrPesanan, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addGap(20, 20, 20))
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

    private void btnBuatPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuatPesananActionPerformed
        if (cbPemasok.getSelectedItem() == null || cbBarang.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih pemasok dan barang terlebih dahulu.");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah pesanan harus lebih dari 0.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah pesanan harus berupa angka.");
            return;
        }

        String tanggal = txtTanggal.getText().trim();
        if (tanggal.isEmpty()) {
            tanggal = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            txtTanggal.setText(tanggal);
        }

        int pemasokId = Integer.parseInt(cbPemasok.getSelectedItem().toString().split(" - ")[0].trim());
        String kodeBarang = cbBarang.getSelectedItem().toString().split(" - ")[0].trim();
        String catatan = txtCatatan.getText().trim();

        try (Connection conn = Koneksi.configDB()) {
            String noPo = generateNoPo(conn, tanggal);
            String sql = "INSERT INTO pesanan_restok "
                    + "(no_po, pemasok_id, kode_barang, jumlah_pesanan, tanggal, status, dibuat_oleh, catatan) "
                    + "VALUES (?, ?, ?, ?, ?, 'menunggu_penerimaan', ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, noPo);
                ps.setInt(2, pemasokId);
                ps.setString(3, kodeBarang);
                ps.setInt(4, jumlah);
                ps.setString(5, tanggal);
                ps.setInt(6, penggunaId);
                ps.setString(7, catatan.isEmpty() ? null : catatan);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Pesanan restok " + noPo + " berhasil dibuat.");
            txtJumlah.setText("");
            txtCatatan.setText("");
            muatTabelPesanan();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuat pesanan: " + e.getMessage());
        }
    }//GEN-LAST:event_btnBuatPesananActionPerformed

    private void btnBatalkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalkanActionPerformed
        int row = tblPesanan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan pada tabel terlebih dahulu.");
            return;
        }
        int id = Integer.parseInt(tblPesanan.getValueAt(row, 0).toString());
        String noPo = tblPesanan.getValueAt(row, 1).toString();
        String status = tblPesanan.getValueAt(row, 6).toString();

        if (!"menunggu_penerimaan".equals(status)) {
            JOptionPane.showMessageDialog(this, "Hanya pesanan berstatus menunggu_penerimaan yang dapat dibatalkan.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Batalkan pesanan " + noPo + "?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE pesanan_restok SET status = 'dibatalkan' WHERE id = ? AND status = 'menunggu_penerimaan'";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            muatTabelPesanan();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membatalkan pesanan: " + e.getMessage());
        }
    }//GEN-LAST:event_btnBatalkanActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatPemasok();
        muatBarang();
        muatTabelPesanan();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupActionPerformed
        dispose();
    }//GEN-LAST:event_btnTutupActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatalkan;
    private javax.swing.JButton btnBuatPesanan;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTutup;
    private javax.swing.JComboBox<String> cbBarang;
    private javax.swing.JComboBox<String> cbPemasok;
    private javax.swing.JLabel lblBarang;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblPemasok;
    private javax.swing.JLabel lblSubjudul;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JPanel pnlUtama;
    private javax.swing.JScrollPane scrPesanan;
    private javax.swing.JTable tblPesanan;
    private javax.swing.JTextField txtCatatan;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextField txtTanggal;
    // End of variables declaration//GEN-END:variables
}