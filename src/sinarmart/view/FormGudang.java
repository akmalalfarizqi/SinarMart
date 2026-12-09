package sinarmart.view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.model.Barang;
import sinarmart.service.Koneksi;
import sinarmart.util.Struk;

public class FormGudang extends javax.swing.JFrame {

    private final String namaPengguna;
    private final boolean isPemilik;
    private final List<Barang> daftarBarang = new ArrayList<>();

    public FormGudang() {
        this("Admin Gudang", false);
    }

    public FormGudang(String namaPengguna, boolean isPemilik) {
        this.namaPengguna = namaPengguna;
        this.isPemilik = isPemilik;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        lblJudul.setText("KELOLA BARANG & STOK - " + namaPengguna.toUpperCase());
        if (isPemilik) {
            setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            btnLogout.setText("Tutup");
        }
        muatDataBarang();
    }

    private void muatDataBarang() {
        daftarBarang.clear();
        String sql = "SELECT kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, aktif FROM barang ORDER BY kode";
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarBarang.add(new Barang(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getString("kategori"),
                        rs.getString("satuan"),
                        rs.getDouble("harga_beli"),
                        rs.getDouble("harga_jual"),
                        rs.getInt("stok"),
                        rs.getInt("stok_minimum"),
                        rs.getBoolean("aktif")
                ));
            }
        } catch (Exception e) {
            daftarBarang.add(new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true));
            daftarBarang.add(new Barang("B002", "Minyak 1 L", "Sembako", "botol", 16000, 18000, 60, 15, true));
            daftarBarang.add(new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 119, 24, true));
            daftarBarang.add(new Barang("B004", "Air Mineral 600 ml", "Minuman", "botol", 2000, 3000, 32, 24, true));
            daftarBarang.add(new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14000, 16000, 8, 12, true));
        }
        perbaruiTabel();
    }

    private void perbaruiTabel() {
        DefaultTableModel model = (DefaultTableModel) tblBarang.getModel();
        model.setRowCount(0);
        StringBuilder menipis = new StringBuilder();
        int jumlahMenipis = 0;

        for (Barang b : daftarBarang) {
            String statusStok;
            if (!b.isAktif()) {
                statusStok = "Nonaktif";
            } else if (b.stokMenipis()) {
                statusStok = "MENIPIS";
                jumlahMenipis++;
                if (menipis.length() > 0) {
                    menipis.append(", ");
                }
                menipis.append(b.getNama()).append(" (").append(b.getStok()).append("/").append(b.getStokMinimum()).append(")");
            } else {
                statusStok = "Aman";
            }
            model.addRow(new Object[]{
                b.getKode(),
                b.getNama(),
                b.getKategori(),
                b.getSatuan(),
                Struk.formatAngka(b.getHargaBeli()),
                Struk.formatAngka(b.getHargaJual()),
                b.getStok(),
                b.getStokMinimum(),
                statusStok
            });
        }

        if (jumlahMenipis > 0) {
            lblPeringatan.setText("Peringatan Stok Menipis (" + jumlahMenipis + "): " + menipis);
        } else {
            lblPeringatan.setText("Peringatan Stok Menipis: Tidak ada");
        }
    }

    private boolean cekOtorisasiHarga(double hargaJual, double hargaBeli) {
        if (hargaJual < hargaBeli) {
            if (!isPemilik) {
                JOptionPane.showMessageDialog(this, "Harga jual tidak boleh lebih rendah dari harga beli kecuali disetujui pemilik.", "Penolakan Aturan 1", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                    "Harga jual (Rp" + Struk.formatAngka(hargaJual) + ") lebih rendah dari harga beli (Rp" + Struk.formatAngka(hargaBeli) + ").\nSetujui dengan otorisasi khusus Pemilik?",
                    "Otorisasi Khusus Pemilik", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            return konfirmasi == JOptionPane.YES_OPTION;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblPeringatan = new javax.swing.JLabel();
        btnPesananRestok = new javax.swing.JButton();
        btnPenerimaan = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblBarang = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblKategori = new javax.swing.JLabel();
        txtKategori = new javax.swing.JTextField();
        lblSatuan = new javax.swing.JLabel();
        txtSatuan = new javax.swing.JTextField();
        lblHargaBeli = new javax.swing.JLabel();
        txtHargaBeli = new javax.swing.JTextField();
        lblHargaJual = new javax.swing.JLabel();
        txtHargaJual = new javax.swing.JTextField();
        lblStok = new javax.swing.JLabel();
        txtStok = new javax.swing.JTextField();
        lblStokMin = new javax.swing.JLabel();
        txtStokMin = new javax.swing.JTextField();
        btnSimpanBarang = new javax.swing.JButton();
        btnTambahStok = new javax.swing.JButton();
        btnMuatUlang = new javax.swing.JButton();
        btnUbahHarga = new javax.swing.JButton();
        btnNonaktifkan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sinar Mart - Admin Gudang");

        pnlHeader.setBackground(new java.awt.Color(245, 245, 245));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); 
        lblJudul.setText("KELOLA BARANG & STOK");

        lblPeringatan.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        lblPeringatan.setText("Peringatan Stok Menipis: -");

        btnPesananRestok.setText("Pesanan Restok");
        btnPesananRestok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPesananRestokActionPerformed(evt);
            }
        });

        btnPenerimaan.setText("Penerimaan Barang");
        btnPenerimaan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPenerimaanActionPerformed(evt);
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
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addComponent(lblPeringatan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnPesananRestok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPenerimaan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout)
                .addGap(16, 16, 16))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPesananRestok)
                        .addComponent(btnPenerimaan)
                        .addComponent(btnLogout))
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addGap(4, 4, 4)
                        .addComponent(lblPeringatan)))
                .addGap(12, 12, 12))
        );

        tblBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama Barang", "Kategori", "Satuan", "Harga Beli", "Harga Jual", "Stok", "Stok Min", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblBarang);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));

        lblKode.setText("Kode");

        lblNama.setText("Nama Barang");

        lblKategori.setText("Kategori");

        lblSatuan.setText("Satuan");

        lblHargaBeli.setText("Harga Beli");

        lblHargaJual.setText("Harga Jual");

        lblStok.setText("Stok Awal");

        lblStokMin.setText("Stok Minimum");

        btnSimpanBarang.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnSimpanBarang.setText("Simpan Barang Baru");
        btnSimpanBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanBarangActionPerformed(evt);
            }
        });

        btnTambahStok.setText("Tambah Stok Terpilih");
        btnTambahStok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahStokActionPerformed(evt);
            }
        });

        btnMuatUlang.setText("Muat Ulang");
        btnMuatUlang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatUlangActionPerformed(evt);
            }
        });

        btnUbahHarga.setText("Ubah Harga Jual");
        btnUbahHarga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahHargaActionPerformed(evt);
            }
        });

        btnNonaktifkan.setText("Nonaktifkan Barang");
        btnNonaktifkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNonaktifkanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKode)
                            .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNama)
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKategori)
                            .addComponent(txtKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSatuan)
                            .addComponent(txtSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblHargaBeli)
                            .addComponent(txtHargaBeli, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblHargaJual)
                            .addComponent(txtHargaJual, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblStok)
                            .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblStokMin)
                            .addComponent(txtStokMin, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnSimpanBarang)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnTambahStok)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbahHarga)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnNonaktifkan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnMuatUlang)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKode)
                    .addComponent(lblNama)
                    .addComponent(lblKategori)
                    .addComponent(lblSatuan)
                    .addComponent(lblHargaBeli)
                    .addComponent(lblHargaJual)
                    .addComponent(lblStok)
                    .addComponent(lblStokMin))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHargaBeli, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHargaJual, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtStokMin, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahStok, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbahHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNonaktifkan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMuatUlang, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1)
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 310, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanBarangActionPerformed
        try {
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            String kategori = txtKategori.getText().trim();
            String satuan = txtSatuan.getText().trim();
            double hargaBeli = Double.parseDouble(txtHargaBeli.getText().trim());
            double hargaJual = Double.parseDouble(txtHargaJual.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            int stokMin = Integer.parseInt(txtStokMin.getText().trim());

            if (kode.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kode dan nama barang wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            for (Barang b : daftarBarang) {
                if (b.getKode().equalsIgnoreCase(kode)) {
                    JOptionPane.showMessageDialog(this, "Kode barcode sudah digunakan.", "Penolakan Aturan 1", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            if (!cekOtorisasiHarga(hargaJual, hargaBeli)) {
                return;
            }

            Barang baru = new Barang(kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMin, true);
            String sql = "INSERT INTO barang (kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, aktif) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";
            try (Connection conn = Koneksi.configDB();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kode);
                ps.setString(2, nama);
                ps.setString(3, kategori);
                ps.setString(4, satuan);
                ps.setDouble(5, hargaBeli);
                ps.setDouble(6, hargaJual);
                ps.setInt(7, stok);
                ps.setInt(8, stokMin);
                ps.executeUpdate();
            } catch (Exception ignored) {
            }

            daftarBarang.add(baru);
            perbaruiTabel();
            JOptionPane.showMessageDialog(this, "Barang berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pastikan harga dan stok diisi angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanBarangActionPerformed

    private void btnTambahStokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahStokActionPerformed
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Masukkan jumlah stok masuk:");
        if (input == null) {
            return;
        }
        try {
            int tambahan = Integer.parseInt(input.trim());
            Barang b = daftarBarang.get(row);
            b.tambahStok(tambahan);

            try (Connection conn = Koneksi.configDB();
                 PreparedStatement ps = conn.prepareStatement("UPDATE barang SET stok = ? WHERE kode = ?")) {
                ps.setInt(1, b.getStok());
                ps.setString(2, b.getKode());
                ps.executeUpdate();
            } catch (Exception ignored) {
            }

            perbaruiTabel();
            JOptionPane.showMessageDialog(this, "Stok berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahStokActionPerformed

    private void btnMuatUlangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatUlangActionPerformed
        muatDataBarang();
    }//GEN-LAST:event_btnMuatUlangActionPerformed

    private void btnUbahHargaActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Barang b = daftarBarang.get(row);
        String input = JOptionPane.showInputDialog(this, "Harga jual baru untuk " + b.getNama() + ":", (long) b.getHargaJual());
        if (input == null) {
            return;
        }
        try {
            double hargaBaru = Double.parseDouble(input.trim());
            if (!cekOtorisasiHarga(hargaBaru, b.getHargaBeli())) {
                return;
            }
            try (Connection conn = Koneksi.configDB();
                 PreparedStatement ps = conn.prepareStatement("UPDATE barang SET harga_jual = ? WHERE kode = ?")) {
                ps.setDouble(1, hargaBaru);
                ps.setString(2, b.getKode());
                ps.executeUpdate();
            } catch (Exception ignored) {
            }
            muatDataBarang();
            JOptionPane.showMessageDialog(this, "Harga jual berhasil diperbarui (tidak mengubah transaksi lama).", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan harga berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void btnNonaktifkanActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Barang b = daftarBarang.get(row);
        int statusBaru = b.isAktif() ? 0 : 1;
        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement("UPDATE barang SET aktif = ? WHERE kode = ?")) {
            ps.setInt(1, statusBaru);
            ps.setString(2, b.getKode());
            ps.executeUpdate();
        } catch (Exception ignored) {
        }
        muatDataBarang();
        String ket = statusBaru == 0 ? "dinonaktifkan (soft delete)." : "diaktifkan kembali.";
        JOptionPane.showMessageDialog(this, "Barang " + b.getNama() + " " + ket, "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        if (!isPemilik) {
            new FormLogin().setVisible(true);
        }
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnPesananRestokActionPerformed(java.awt.event.ActionEvent evt) {
        new FormPesananRestok(isPemilik ? 1 : 3).setVisible(true);
    }

    private void btnPenerimaanActionPerformed(java.awt.event.ActionEvent evt) {
        new FormPenerimaan(isPemilik, isPemilik ? 1 : 3).setVisible(true);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormGudang("Admin Gudang", false).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMuatUlang;
    private javax.swing.JButton btnNonaktifkan;
    private javax.swing.JButton btnPenerimaan;
    private javax.swing.JButton btnPesananRestok;
    private javax.swing.JButton btnSimpanBarang;
    private javax.swing.JButton btnTambahStok;
    private javax.swing.JButton btnUbahHarga;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHargaBeli;
    private javax.swing.JLabel lblHargaJual;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblPeringatan;
    private javax.swing.JLabel lblSatuan;
    private javax.swing.JLabel lblStok;
    private javax.swing.JLabel lblStokMin;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblBarang;
    private javax.swing.JTextField txtHargaBeli;
    private javax.swing.JTextField txtHargaJual;
    private javax.swing.JTextField txtKategori;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtSatuan;
    private javax.swing.JTextField txtStok;
    private javax.swing.JTextField txtStokMin;
    // End of variables declaration//GEN-END:variables
}