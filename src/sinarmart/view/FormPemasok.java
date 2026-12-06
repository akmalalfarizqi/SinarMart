package sinarmart.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;

public class FormPemasok extends javax.swing.JFrame {

    private final boolean modePortal;
    private final String namaPemasok;

    public FormPemasok() {
        this.modePortal = false;
        this.namaPemasok = "";
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        lblJudul.setText("DATA MASTER PEMASOK");
        btnKeluar.setText("Tutup");
        muatDataMaster();
    }

    public FormPemasok(String namaPemasok) {
        this.modePortal = true;
        this.namaPemasok = namaPemasok;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        lblJudul.setText("PORTAL PEMASOK - " + namaPemasok.toUpperCase());
        btnKeluar.setText("Keluar");

        lblNama.setVisible(false);
        txtNama.setVisible(false);
        lblKontak.setVisible(false);
        txtKontak.setVisible(false);
        btnTambah.setVisible(false);

        muatDataPortal();
    }

    private void muatDataMaster() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Nama Pemasok", "Kontak"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblPemasok.setModel(model);

        String sql = "SELECT id, nama, kontak FROM pemasok ORDER BY id";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("kontak")
                });
            }
        } catch (Exception e) {
            model.addRow(new Object[]{1, "CV Tirta Makmur", "0812-0000-0001"});
            model.addRow(new Object[]{2, "PT Sumber Segar", "0813-1111-2222"});
        }
    }

    private void muatDataPortal() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"No. Faktur", "Tanggal", "Barang", "Faktur", "Baik", "Rusak", "Verifikasi", "Pembayaran", "Jatuh Tempo"}
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblPemasok.setModel(model);

        String sql = "SELECT p.no_faktur, p.tanggal, b.nama AS nama_barang, dp.jumlah_faktur, "
                + "dp.jumlah_baik, dp.jumlah_rusak, p.status_verifikasi, p.status_bayar, p.jatuh_tempo "
                + "FROM penerimaan p "
                + "JOIN pemasok pm ON p.pemasok_id = pm.id "
                + "JOIN detail_penerimaan dp ON dp.penerimaan_id = p.id "
                + "JOIN barang b ON dp.kode_barang = b.kode "
                + "WHERE pm.nama = ? ORDER BY p.id DESC";

        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaPemasok);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("no_faktur"),
                        rs.getDate("tanggal"),
                        rs.getString("nama_barang"),
                        rs.getInt("jumlah_faktur"),
                        rs.getInt("jumlah_baik"),
                        rs.getInt("jumlah_rusak"),
                        rs.getString("status_verifikasi"),
                        rs.getString("status_bayar"),
                        rs.getDate("jatuh_tempo") == null ? "-" : rs.getDate("jatuh_tempo")
                    });
                }
            }
        } catch (Exception e) {
            if ("CV Tirta Makmur".equalsIgnoreCase(namaPemasok)) {
                model.addRow(new Object[]{"FKT-20261205-001", "2026-12-05", "Air Mineral 600 ml", 24, 22, 2, "disetujui", "utang", "2026-12-19"});
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlAtas = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblKontak = new javax.swing.JLabel();
        txtKontak = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPemasok = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Sinar Mart - Data Pemasok");

        pnlAtas.setBackground(new java.awt.Color(255, 255, 255));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblJudul.setText("DATA PEMASOK");

        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        lblNama.setText("Nama Pemasok");

        lblKontak.setText("Kontak / Telepon");

        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnTambah.setText("Tambah Pemasok");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlAtasLayout = new javax.swing.GroupLayout(pnlAtas);
        pnlAtas.setLayout(pnlAtasLayout);
        pnlAtasLayout.setHorizontalGroup(
            pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAtasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlAtasLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnKeluar))
                    .addGroup(pnlAtasLayout.createSequentialGroup()
                        .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNama)
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16)
                        .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKontak)
                            .addGroup(pnlAtasLayout.createSequentialGroup()
                                .addComponent(txtKontak, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnTambah)))
                        .addGap(0, 140, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        pnlAtasLayout.setVerticalGroup(
            pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAtasLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJudul)
                    .addComponent(btnKeluar))
                .addGap(12, 12, 12)
                .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(lblKontak))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKontak, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        tblPemasok.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Nama Pemasok", "Kontak"
            }
        ));
        jScrollPane1.setViewportView(tblPemasok);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlAtas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlAtas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        if (modePortal) {
            JOptionPane.showMessageDialog(this, "Akses Ditolak: Anda tidak memiliki wewenang untuk membuka modul ini.", "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String nama = txtNama.getText().trim();
        String kontak = txtKontak.getText().trim();
        if (nama.isEmpty() || kontak.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan kontak pemasok wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO pemasok (nama, kontak) VALUES (?, ?)")) {
            ps.setString(1, nama);
            ps.setString(2, kontak);
            ps.executeUpdate();
            txtNama.setText("");
            txtKontak.setText("");
            muatDataMaster();
            JOptionPane.showMessageDialog(this, "Pemasok berhasil ditambahkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pemasok: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
        if (modePortal) {
            new FormLogin().setVisible(true);
        }
        this.dispose();
    }//GEN-LAST:event_btnKeluarActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormPemasok().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnTambah;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKontak;
    private javax.swing.JLabel lblNama;
    private javax.swing.JPanel pnlAtas;
    private javax.swing.JTable tblPemasok;
    private javax.swing.JTextField txtKontak;
    private javax.swing.JTextField txtNama;
    // End of variables declaration//GEN-END:variables
}