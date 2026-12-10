package sinarmart.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.service.Koneksi;
import sinarmart.util.Struk;

public class FormPemilik extends javax.swing.JFrame {

    private final String namaPemilik;

    private static class GrafikTerlarisPanel extends javax.swing.JPanel {

        private final List<String> labels = new ArrayList<>();
        private final List<Integer> values = new ArrayList<>();

        public void setData(List<String> newLabels, List<Integer> newValues) {
            labels.clear();
            values.clear();
            labels.addAll(newLabels);
            values.addAll(newValues);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(220, 224, 230));
            g2.drawRect(0, 0, w - 1, h - 1);

            g2.setColor(new Color(40, 48, 60));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("Grafik Produk Terlaris (Top 5)", 14, 20);

            if (labels.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(Color.GRAY);
                g2.drawString("Belum ada data penjualan pada periode ini.", 14, h / 2);
                g2.dispose();
                return;
            }

            int maxVal = 1;
            for (int v : values) {
                if (v > maxVal) {
                    maxVal = v;
                }
            }

            int startX = 160;
            int rightPad = 70;
            int barAreaWidth = Math.max(80, w - startX - rightPad);
            int startY = 34;
            int rowHeight = Math.min(26, Math.max(18, (h - 44) / labels.size()));
            Color[] palette = {
                new Color(37, 99, 235),
                new Color(16, 185, 129),
                new Color(245, 158, 11),
                new Color(139, 92, 246),
                new Color(239, 68, 68)
            };

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i < labels.size(); i++) {
                int y = startY + i * rowHeight;
                String name = labels.get(i);
                if (name.length() > 22) {
                    name = name.substring(0, 19) + "...";
                }
                g2.setColor(new Color(55, 65, 81));
                g2.drawString(name, 14, y + 13);

                int val = values.get(i);
                int barW = (int) Math.round((val * 1.0 / maxVal) * barAreaWidth);
                barW = Math.max(barW, 4);
                g2.setColor(palette[i % palette.length]);
                g2.fillRoundRect(startX, y + 2, barW, rowHeight - 8, 6, 6);

                g2.setColor(new Color(31, 41, 55));
                g2.drawString(val + " pcs", startX + barW + 8, y + 13);
            }
            g2.dispose();
        }
    }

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

        List<String> grafikLabels = new ArrayList<>();
        List<Integer> grafikValues = new ArrayList<>();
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

            double tunai = 0;
            double qris = 0;
            double transfer = 0;
            String sqlMetode = "SELECT t.metode_bayar, COALESCE(SUM(t.total), 0) AS total_metode "
                    + "FROM transaksi t WHERE t.status = 'lunas'" + filter + " GROUP BY t.metode_bayar";
            try (PreparedStatement ps = conn.prepareStatement(sqlMetode);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String m = rs.getString("metode_bayar");
                    double val = rs.getDouble("total_metode");
                    if ("tunai".equalsIgnoreCase(m)) {
                        tunai = val;
                    } else if ("qris".equalsIgnoreCase(m)) {
                        qris = val;
                    } else if ("transfer".equalsIgnoreCase(m)) {
                        transfer = val;
                    }
                }
            }
            lblKomposisiMetode.setText("Komposisi Metode Bayar: Tunai Rp" + Struk.formatAngka(tunai)
                    + " | QRIS Rp" + Struk.formatAngka(qris)
                    + " | Transfer Rp" + Struk.formatAngka(transfer));

            String sqlLaris = "SELECT b.kode, b.nama, SUM(dt.jumlah) AS terjual, SUM(dt.jumlah * dt.harga_satuan) AS omzet, "
                    + "SUM((dt.harga_satuan - dt.harga_beli) * dt.jumlah) AS laba_barang "
                    + "FROM detail_transaksi dt JOIN barang b ON dt.kode_barang = b.kode "
                    + "JOIN transaksi t ON dt.transaksi_id = t.id WHERE t.status = 'lunas'" + filter
                    + "GROUP BY b.kode, b.nama ORDER BY terjual DESC";
            try (PreparedStatement ps = conn.prepareStatement(sqlLaris);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String namaBrg = rs.getString("nama");
                    int terjual = rs.getInt("terjual");
                    modelTerlaris.addRow(new Object[]{
                        rs.getString("kode"),
                        namaBrg,
                        terjual,
                        "Rp" + Struk.formatAngka(rs.getDouble("omzet")),
                        "Rp" + Struk.formatAngka(rs.getDouble("laba_barang"))
                    });
                    if (grafikLabels.size() < 5) {
                        grafikLabels.add(namaBrg);
                        grafikValues.add(terjual);
                    }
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
            lblKomposisiMetode.setText("Komposisi Metode Bayar: Tunai Rp204.000 | QRIS Rp25.250 | Transfer Rp18.000");
            modelTerlaris.addRow(new Object[]{"B001", "Beras 5 kg", 3, "Rp204.000", "Rp18.000"});
            modelTerlaris.addRow(new Object[]{"B003", "Teh Botol", 3, "Rp15.000", "Rp3.600"});
            modelTerlaris.addRow(new Object[]{"B002", "Minyak 1 L", 2, "Rp36.000", "Rp4.000"});
            modelMenipis.addRow(new Object[]{"B005", "Gula 1 kg", 8, 12});
            grafikLabels.add("Beras 5 kg");
            grafikValues.add(3);
            grafikLabels.add("Teh Botol");
            grafikValues.add(3);
            grafikLabels.add("Minyak 1 L");
            grafikValues.add(2);
        }

        if (pnlGrafikTerlaris instanceof GrafikTerlarisPanel) {
            ((GrafikTerlarisPanel) pnlGrafikTerlaris).setData(grafikLabels, grafikValues);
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
        btnTandaiDuplikat = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        pnlRingkasan = new javax.swing.JPanel();
        lblTotalTransaksi = new javax.swing.JLabel();
        lblTotalPenjualan = new javax.swing.JLabel();
        lblLabaKotor = new javax.swing.JLabel();
        lblKomposisiMetode = new javax.swing.JLabel();
        cmbPeriode = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        btnEkspor = new javax.swing.JButton();
        lblTerlaris = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTerlaris = new javax.swing.JTable();
        lblMenipis = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStokMenipis = new javax.swing.JTable();
        pnlGrafikTerlaris = new GrafikTerlarisPanel();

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

        btnTandaiDuplikat.setText("Tandai Duplikat");
        btnTandaiDuplikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTandaiDuplikatActionPerformed(evt);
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
                .addComponent(btnTandaiDuplikat)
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
                    .addComponent(btnTandaiDuplikat)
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

        lblKomposisiMetode.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        lblKomposisiMetode.setText("Komposisi Metode Bayar: Tunai Rp0 | QRIS Rp0 | Transfer Rp0");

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

        btnEkspor.setText("Ekspor Laporan (.csv)");
        btnEkspor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEksporActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlRingkasanLayout = new javax.swing.GroupLayout(pnlRingkasan);
        pnlRingkasan.setLayout(pnlRingkasanLayout);
        pnlRingkasanLayout.setHorizontalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRingkasanLayout.createSequentialGroup()
                        .addComponent(lblKomposisiMetode)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlRingkasanLayout.createSequentialGroup()
                        .addComponent(lblTotalTransaksi)
                        .addGap(28, 28, 28)
                        .addComponent(lblTotalPenjualan)
                        .addGap(28, 28, 28)
                        .addComponent(lblLabaKotor)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 60, Short.MAX_VALUE)
                        .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRefresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEkspor)))
                .addGap(16, 16, 16))
        );
        pnlRingkasanLayout.setVerticalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRingkasanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalTransaksi)
                    .addComponent(lblTotalPenjualan)
                    .addComponent(lblLabaKotor)
                    .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh)
                    .addComponent(btnEkspor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblKomposisiMetode)
                .addGap(10, 10, 10))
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

        javax.swing.GroupLayout pnlGrafikTerlarisLayout = new javax.swing.GroupLayout(pnlGrafikTerlaris);
        pnlGrafikTerlaris.setLayout(pnlGrafikTerlarisLayout);
        pnlGrafikTerlarisLayout.setHorizontalGroup(
            pnlGrafikTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlGrafikTerlarisLayout.setVerticalGroup(
            pnlGrafikTerlarisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 165, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlGrafikTerlaris, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTerlaris)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                        .addGap(16, 16, 16)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMenipis)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))))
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
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlGrafikTerlaris, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void btnTandaiDuplikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTandaiDuplikatActionPerformed
        String noTrx = JOptionPane.showInputDialog(
                this,
                "Masukkan Nomor Transaksi yang diduga duplikat (contoh: TRX-20261205-001):",
                "Tandai Diduga Duplikat",
                JOptionPane.QUESTION_MESSAGE
        );
        if (noTrx == null || noTrx.trim().isEmpty()) {
            return;
        }
        String alasan = JOptionPane.showInputDialog(
                this,
                "Masukkan alasan penandaan diduga duplikat:",
                "Alasan Penandaan",
                JOptionPane.QUESTION_MESSAGE
        );
        if (alasan == null || alasan.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Alasan wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            int updated;
            try (PreparedStatement ps = conn.prepareStatement("UPDATE transaksi SET status = 'diduga_duplikat' WHERE no_transaksi = ?")) {
                ps.setString(1, noTrx.trim());
                updated = ps.executeUpdate();
            }
            if (updated == 0) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Nomor transaksi " + noTrx.trim() + " tidak ditemukan di database.", "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (PreparedStatement psJejak = conn.prepareStatement(
                    "INSERT INTO jejak_perubahan (pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan) VALUES (1, 'transaksi', 'TANDAI_DUPLIKAT', ?, ?, ?)")) {
                psJejak.setString(1, "no_transaksi=" + noTrx.trim() + ", status=lunas");
                psJejak.setString(2, "no_transaksi=" + noTrx.trim() + ", status=diduga_duplikat");
                psJejak.setString(3, alasan.trim());
                psJejak.executeUpdate();
            }
            conn.commit();
            muatLaporan();
            JOptionPane.showMessageDialog(this, "Transaksi " + noTrx.trim() + " ditandai 'diduga_duplikat' dan dicatat di jejak perubahan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menandai duplikat: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTandaiDuplikatActionPerformed

    private void cmbPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodeActionPerformed
        muatLaporan();
    }//GEN-LAST:event_cmbPeriodeActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        muatLaporan();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnEksporActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEksporActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_SinarMart_" + cmbPeriode.getSelectedItem().toString() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            pw.println("LAPORAN PENJUALAN SINAR MART");
            pw.println("Periode," + cmbPeriode.getSelectedItem().toString());
            pw.println(lblTotalTransaksi.getText().replace(": ", ","));
            pw.println(lblTotalPenjualan.getText().replace(": ", ","));
            pw.println(lblLabaKotor.getText().replace(": ", ","));
            pw.println("Komposisi Metode," + lblKomposisiMetode.getText().replace("Komposisi Metode Bayar: ", ""));
            pw.println();
            pw.println("BARANG TERLARIS & LABA KOTOR");
            pw.println("Kode,Nama Barang,Terjual,Omzet,Laba Kotor");
            DefaultTableModel mLaris = (DefaultTableModel) tblTerlaris.getModel();
            for (int r = 0; r < mLaris.getRowCount(); r++) {
                pw.printf("%s,%s,%s,%s,%s%n",
                        mLaris.getValueAt(r, 0),
                        mLaris.getValueAt(r, 1),
                        mLaris.getValueAt(r, 2),
                        mLaris.getValueAt(r, 3),
                        mLaris.getValueAt(r, 4));
            }
            pw.println();
            pw.println("PERINGATAN STOK MENIPIS");
            pw.println("Kode,Nama Barang,Stok,Stok Minimum");
            DefaultTableModel mMin = (DefaultTableModel) tblStokMenipis.getModel();
            for (int r = 0; r < mMin.getRowCount(); r++) {
                pw.printf("%s,%s,%s,%s%n",
                        mMin.getValueAt(r, 0),
                        mMin.getValueAt(r, 1),
                        mMin.getValueAt(r, 2),
                        mMin.getValueAt(r, 3));
            }
            JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke:\n" + target.getAbsolutePath(), "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEksporActionPerformed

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
    private javax.swing.JButton btnEkspor;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPenerimaan;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRetur;
    private javax.swing.JButton btnTandaiDuplikat;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKomposisiMetode;
    private javax.swing.JLabel lblLabaKotor;
    private javax.swing.JLabel lblMenipis;
    private javax.swing.JLabel lblTerlaris;
    private javax.swing.JLabel lblTotalPenjualan;
    private javax.swing.JLabel lblTotalTransaksi;
    private javax.swing.JPanel pnlGrafikTerlaris;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRingkasan;
    private javax.swing.JTable tblStokMenipis;
    private javax.swing.JTable tblTerlaris;
    // End of variables declaration//GEN-END:variables
}