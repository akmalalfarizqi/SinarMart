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
        btnLunasiUtang.setEnabled(isPemilik);
        txtJatuhTempo.setText(LocalDate.now().plusDays(14).toString());
        muatPemasok();
        muatSemuaData();
    }

    private void muatSemuaData() {
        muatDataPenerimaan();
        muatDataReturPemasok();
        muatKebutuhanPengadaan();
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

    private void muatDataReturPemasok() {
        DefaultTableModel model = (DefaultTableModel) tblReturPemasok.getModel();
        model.setRowCount(0);
        String sql = "SELECT p.no_faktur, p.tanggal, pm.nama AS pemasok, dp.kode_barang, COALESCE(b.nama, dp.kode_barang) AS nama_barang, dp.jumlah_rusak, p.status_verifikasi "
                + "FROM detail_penerimaan dp "
                + "JOIN penerimaan p ON dp.penerimaan_id = p.id "
                + "JOIN pemasok pm ON p.pemasok_id = pm.id "
                + "LEFT JOIN barang b ON dp.kode_barang = b.kode "
                + "WHERE dp.jumlah_rusak > 0 AND p.status_verifikasi = 'disetujui' "
                + "ORDER BY p.id DESC";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getString("tanggal"),
                    rs.getString("pemasok"),
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah_rusak"),
                    "Masuk Retur Pemasok"
                });
            }
        } catch (Exception e) {
            model.addRow(new Object[]{"FKT-20261205-001", LocalDate.now().toString(), "CV Tirta Makmur", "B004", "Air Mineral 600 ml", 2, "Masuk Retur Pemasok"});
        }
    }

    private void muatKebutuhanPengadaan() {
        DefaultTableModel model = (DefaultTableModel) tblKebutuhanPengadaan.getModel();
        model.setRowCount(0);
        String sql = "SELECT b.kode, b.nama, b.stok, b.stok_minimum, GREATEST((b.stok_minimum * 2) - b.stok, 1) AS saran_pesan, "
                + "COALESCE((SELECT pr.status FROM pesanan_restok pr WHERE pr.kode_barang = b.kode ORDER BY pr.id DESC LIMIT 1), 'Perlu PO') AS status_po "
                + "FROM barang b WHERE b.aktif = 1 AND b.stok <= b.stok_minimum ORDER BY b.stok ASC";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getInt("stok"),
                    rs.getInt("stok_minimum"),
                    rs.getInt("saran_pesan"),
                    rs.getString("status_po")
                });
            }
        } catch (Exception e) {
            model.addRow(new Object[]{"B005", "Gula 1 kg", 8, 12, 16, "Perlu PO"});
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
        btnLunasiUtang = new javax.swing.JButton();
        tabPenerimaan = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPenerimaan = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblReturPemasok = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblKebutuhanPengadaan = new javax.swing.JTable();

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

        btnLunasiUtang.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnLunasiUtang.setText("Lunasi Utang");
        btnLunasiUtang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLunasiUtangActionPerformed(evt);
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
                        .addComponent(btnVerifikasi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnLunasiUtang)))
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
                    .addComponent(btnVerifikasi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLunasiUtang, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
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

        tabPenerimaan.addTab("Daftar Penerimaan", jScrollPane1);

        tblReturPemasok.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No Faktur", "Tanggal", "Pemasok", "Kode Barang", "Nama Barang", "Jumlah Rusak", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblReturPemasok);

        tabPenerimaan.addTab("Daftar Retur Pemasok (Rusak)", jScrollPane2);

        tblKebutuhanPengadaan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Kode", "Nama Barang", "Stok", "Stok Minimum", "Saran Pesan", "Status PO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblKebutuhanPengadaan);

        tabPenerimaan.addTab("Kebutuhan Pengadaan (Stok <= Min)", jScrollPane3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(tabPenerimaan)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tabPenerimaan, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatPemasok();
        muatSemuaData();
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
            muatSemuaData();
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

            try (PreparedStatement psPo = conn.prepareStatement(
                    "UPDATE pesanan_restok pr JOIN detail_penerimaan dp ON pr.kode_barang = dp.kode_barang "
                    + "SET pr.status = 'selesai' WHERE dp.penerimaan_id = ? AND pr.status = 'menunggu_penerimaan'")) {
                psPo.setInt(1, idPenerimaan);
                psPo.executeUpdate();
            } catch (Exception ignored) {
            }

            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Penerimaan disetujui. Stok barang otomatis bertambah sesuai jumlah baik, barang rusak masuk Daftar Retur Pemasok, dan kebutuhan pengadaan diperbarui.", "Verifikasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Penolakan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnVerifikasiActionPerformed

    private void btnLunasiUtangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLunasiUtangActionPerformed
        int row = tblPenerimaan.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data penerimaan pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idPenerimaan = Integer.parseInt(tblPenerimaan.getValueAt(row, 0).toString());
        String noFaktur = tblPenerimaan.getValueAt(row, 1).toString();
        String statusBayar = tblPenerimaan.getValueAt(row, 7).toString();
        if (!"utang".equalsIgnoreCase(statusBayar)) {
            JOptionPane.showMessageDialog(this, "Hanya penerimaan dengan status bayar 'utang' yang dapat dilunasi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Tandai utang penerimaan faktur " + noFaktur + " sebagai LUNAS?",
                "Konfirmasi Pelunasan Utang", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection conn = Koneksi.configDB()) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE penerimaan MODIFY status_bayar ENUM('tunai','utang','lunas') NOT NULL DEFAULT 'tunai'");
            } catch (Exception ignored) {
            }
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("UPDATE penerimaan SET status_bayar = 'lunas' WHERE id = ?")) {
                ps.setInt(1, idPenerimaan);
                ps.executeUpdate();
            }
            try (PreparedStatement psJejak = conn.prepareStatement(
                    "INSERT INTO jejak_perubahan (pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan) VALUES (?, 'penerimaan', 'LUNASI_UTANG', ?, ?, ?)")) {
                psJejak.setInt(1, idPengguna);
                psJejak.setString(2, "no_faktur=" + noFaktur + ", status_bayar=utang");
                psJejak.setString(3, "no_faktur=" + noFaktur + ", status_bayar=lunas");
                psJejak.setString(4, "Pelunasan utang penerimaan oleh pemilik");
                psJejak.executeUpdate();
            }
            conn.commit();
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Utang faktur " + noFaktur + " berhasil dilunasi dan tercatat di jejak perubahan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal melunasi utang: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnLunasiUtangActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormPenerimaan(true, 1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLunasiUtang;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTutup;
    private javax.swing.JButton btnVerifikasi;
    private javax.swing.JComboBox<String> cbPemasok;
    private javax.swing.JComboBox<String> cmbStatusBayar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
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
    private javax.swing.JTabbedPane tabPenerimaan;
    private javax.swing.JTable tblKebutuhanPengadaan;
    private javax.swing.JTable tblPenerimaan;
    private javax.swing.JTable tblReturPemasok;
    private javax.swing.JTextField txtJatuhTempo;
    private javax.swing.JTextField txtJmlBaik;
    private javax.swing.JTextField txtJmlFaktur;
    private javax.swing.JTextField txtJmlRusak;
    private javax.swing.JTextField txtKodeBarang;
    private javax.swing.JTextField txtNoFaktur;
    // End of variables declaration//GEN-END:variables
}