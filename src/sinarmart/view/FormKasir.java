package sinarmart.view;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import sinarmart.model.Barang;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.NonTunai;
import sinarmart.model.Pembayaran;
import sinarmart.model.Shift;
import sinarmart.model.Transaksi;
import sinarmart.model.Tunai;
import sinarmart.service.AntreanKirim;
import sinarmart.service.Koneksi;
import sinarmart.service.LayananServer;
import sinarmart.util.Struk;

public class FormKasir extends javax.swing.JFrame {

    private final String namaKasir;
    private final List<Barang> daftarBarang = new ArrayList<>();
    private final LayananServer server = new LayananServer();
    private final AntreanKirim antrean = new AntreanKirim();

    private Shift shiftAktif = null;
    private Transaksi transaksiAktif = null;
    private Transaksi transaksiTerakhirLunas = null;
    private int urutanTrx = 1;
    private double totalTunaiShift = 0;
    private double totalQrisShift = 0;
    private double totalTransferShift = 0;

    public FormKasir() {
        this("Rina");
    }

    public FormKasir(String namaKasir) {
        this.namaKasir = namaKasir;
        initComponents();
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        lblKasir.setText("Kasir: " + namaKasir);
        muatDataBarang();
        tampilkanBarangKeCombo("");
        perbaruiTampilanStatus();
        perbaruiRingkasanShift();
    }

    private void muatDataBarang() {
        daftarBarang.clear();
        String sql = "SELECT kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, aktif FROM barang WHERE aktif = 1";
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
    }

    private void tampilkanBarangKeCombo(String kataKunci) {
        cmbBarang.removeAllItems();
        String cari = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        for (Barang b : daftarBarang) {
            if (cari.isEmpty() || b.getNama().toLowerCase().contains(cari) || b.getKode().toLowerCase().contains(cari)) {
                cmbBarang.addItem(b);
            }
        }
    }

    private void mulaiTransaksiBaru() {
        String noTrx = Struk.buatNoTransaksi(LocalDate.now(), urutanTrx++);
        transaksiAktif = new Transaksi(noTrx, shiftAktif.getId());
        perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        DefaultTableModel model = (DefaultTableModel) tblKeranjang.getModel();
        model.setRowCount(0);
        if (transaksiAktif != null) {
            for (DetailTransaksi d : transaksiAktif.getDaftarItem()) {
                model.addRow(new Object[]{
                    d.getBarang().getKode(),
                    d.getBarang().getNama(),
                    Struk.formatAngka(d.getHargaSatuan()),
                    d.getJumlah(),
                    Struk.formatAngka(d.getSubtotal())
                });
            }
            lblSubtotal.setText("Subtotal: Rp" + Struk.formatAngka(transaksiAktif.getSubtotal()));
            lblDiskon.setText("Diskon 5%: Rp" + Struk.formatAngka(transaksiAktif.getDiskon()));
            lblTotal.setText("TOTAL: Rp" + Struk.formatAngka(transaksiAktif.getTotal()));
        } else {
            lblSubtotal.setText("Subtotal: Rp0");
            lblDiskon.setText("Diskon 5%: Rp0");
            lblTotal.setText("TOTAL: Rp0");
        }
    }

    private void perbaruiRiwayat() {
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);
        for (Transaksi t : antrean.getRiwayatLokal()) {
            model.addRow(new Object[]{
                t.getNoTransaksi(),
                t.getKunciIdempoten(),
                "Rp" + Struk.formatAngka(t.getTotal()),
                t.getStatus(),
                t.getStatusKirim()
            });
        }
        lblInfoServer.setText("Data di Server: " + server.getDataServer().size() + " transaksi");
    }

    private void perbaruiTampilanStatus() {
        if (shiftAktif == null || shiftAktif.isTerkunci()) {
            lblStatusShift.setText("Shift: Belum Dibuka");
        } else {
            lblStatusShift.setText("Shift: Aktif (Modal Rp" + Struk.formatAngka(shiftAktif.getModalAwal()) + ")");
        }
        lblStatusKoneksi.setText(server.isOnline() ? "Koneksi: ONLINE" : "Koneksi: OFFLINE");
    }

    private void perbaruiRingkasanShift() {
        if (shiftAktif == null) {
            txtInfoShift.setText(
                    "Status Shift                   : BELUM DIBUKA\n"
                    + "Kasir                          : " + namaKasir + "\n"
                    + "--------------------------------------------------\n"
                    + "Modal Awal                     : Rp0\n"
                    + "Penjualan Tunai                : Rp0\n"
                    + "Penjualan QRIS                 : Rp0\n"
                    + "Penjualan Transfer             : Rp0\n"
                    + "Uang Seharusnya (Modal + Tunai): Rp0"
            );
            return;
        }
        double seharusnya = shiftAktif.getModalAwal() + totalTunaiShift;
        if (!shiftAktif.isTerkunci()) {
            txtInfoShift.setText(
                    "Status Shift                   : TERBUKA\n"
                    + "Kasir                          : " + namaKasir + "\n"
                    + "--------------------------------------------------\n"
                    + "Modal Awal                     : Rp" + Struk.formatAngka(shiftAktif.getModalAwal()) + "\n"
                    + "Penjualan Tunai                : Rp" + Struk.formatAngka(totalTunaiShift) + "\n"
                    + "Penjualan QRIS                 : Rp" + Struk.formatAngka(totalQrisShift) + "\n"
                    + "Penjualan Transfer             : Rp" + Struk.formatAngka(totalTransferShift) + "\n"
                    + "Uang Seharusnya (Modal + Tunai): Rp" + Struk.formatAngka(seharusnya)
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblKasir = new javax.swing.JLabel();
        lblStatusShift = new javax.swing.JLabel();
        lblStatusKoneksi = new javax.swing.JLabel();
        btnToggleKoneksi = new javax.swing.JButton();
        btnRetur = new javax.swing.JButton();
        btnKeluar = new javax.swing.JButton();
        chkResponsHilang = new javax.swing.JCheckBox();
        tabUtama = new javax.swing.JTabbedPane();
        pnlTabTransaksi = new javax.swing.JPanel();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        cmbBarang = new javax.swing.JComboBox<>();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKeranjang = new javax.swing.JTable();
        btnUbahJumlah = new javax.swing.JButton();
        btnHapusItem = new javax.swing.JButton();
        lblSubtotal = new javax.swing.JLabel();
        lblDiskon = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblMetode = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox<>();
        lblNominal = new javax.swing.JLabel();
        txtNominal = new javax.swing.JTextField();
        lblKembalian = new javax.swing.JLabel();
        btnBayar = new javax.swing.JButton();
        btnCetakStruk = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtAreaStruk = new javax.swing.JTextArea();
        pnlTabShift = new javax.swing.JPanel();
        lblModalAwal = new javax.swing.JLabel();
        txtModalAwal = new javax.swing.JTextField();
        btnBukaShift = new javax.swing.JButton();
        lblUangFisik = new javax.swing.JLabel();
        txtUangFisik = new javax.swing.JTextField();
        lblCatatanKlarifikasi = new javax.swing.JLabel();
        txtCatatanKlarifikasi = new javax.swing.JTextField();
        btnTutupShift = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtInfoShift = new javax.swing.JTextArea();
        pnlTabRiwayat = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        btnKirimUlang = new javax.swing.JButton();
        btnUjiUbahLunas = new javax.swing.JButton();
        btnTandaiDuplikat = new javax.swing.JButton();
        lblInfoServer = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sinar Mart - Kasir POS");

        pnlHeader.setBackground(new java.awt.Color(245, 245, 245));

        lblKasir.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblKasir.setText("Kasir: Rina");

        lblStatusShift.setFont(new java.awt.Font("Segoe UI", 0, 13)); 
        lblStatusShift.setText("Shift: Belum Dibuka");

        lblStatusKoneksi.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblStatusKoneksi.setText("Koneksi: ONLINE");

        btnToggleKoneksi.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        btnToggleKoneksi.setText("Putus / Sambung Koneksi");
        btnToggleKoneksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnToggleKoneksiActionPerformed(evt);
            }
        });

        btnRetur.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        btnRetur.setText("Retur");
        btnRetur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturActionPerformed(evt);
            }
        });

        btnKeluar.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        chkResponsHilang.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        chkResponsHilang.setText("Simulasi Respons Hilang");
        chkResponsHilang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkResponsHilangActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblKasir)
                .addGap(24, 24, 24)
                .addComponent(lblStatusShift)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(chkResponsHilang)
                .addGap(16, 16, 16)
                .addComponent(lblStatusKoneksi)
                .addGap(12, 12, 12)
                .addComponent(btnToggleKoneksi)
                .addGap(8, 8, 8)
                .addComponent(btnRetur)
                .addGap(8, 8, 8)
                .addComponent(btnKeluar)
                .addGap(16, 16, 16))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKasir)
                    .addComponent(lblStatusShift)
                    .addComponent(lblStatusKoneksi)
                    .addComponent(btnToggleKoneksi)
                    .addComponent(btnRetur)
                    .addComponent(btnKeluar)
                    .addComponent(chkResponsHilang))
                .addGap(12, 12, 12))
        );

        pnlTabTransaksi.setBackground(new java.awt.Color(255, 255, 255));

        lblCari.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        lblCari.setText("Cari Barang");

        txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariKeyReleased(evt);
            }
        });

        lblJumlah.setFont(new java.awt.Font("Segoe UI", 0, 12)); 
        lblJumlah.setText("Jumlah");

        txtJumlah.setText("1");

        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        tblKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Kode", "Nama Barang", "Harga", "Jumlah", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblKeranjang);

        btnUbahJumlah.setText("Ubah Jumlah");
        btnUbahJumlah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahJumlahActionPerformed(evt);
            }
        });

        btnHapusItem.setText("Batalkan Barang");
        btnHapusItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusItemActionPerformed(evt);
            }
        });

        lblSubtotal.setFont(new java.awt.Font("Segoe UI", 0, 13)); 
        lblSubtotal.setText("Subtotal: Rp0");

        lblDiskon.setFont(new java.awt.Font("Segoe UI", 0, 13)); 
        lblDiskon.setText("Diskon 5%: Rp0");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 16)); 
        lblTotal.setText("TOTAL: Rp0");

        lblMetode.setText("Metode");

        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tunai", "qris", "transfer" }));

        lblNominal.setText("Nominal Bayar");

        lblKembalian.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblKembalian.setText("Kembalian: Rp0");

        btnBayar.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        btnBayar.setText("Proses Pembayaran");
        btnBayar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBayarActionPerformed(evt);
            }
        });

        btnCetakStruk.setText("Simpan Struk (.txt)");
        btnCetakStruk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakStrukActionPerformed(evt);
            }
        });

        txtAreaStruk.setEditable(false);
        txtAreaStruk.setColumns(20);
        txtAreaStruk.setFont(new java.awt.Font("Monospaced", 0, 12)); 
        txtAreaStruk.setRows(5);
        jScrollPane2.setViewportView(txtAreaStruk);

        javax.swing.GroupLayout pnlTabTransaksiLayout = new javax.swing.GroupLayout(pnlTabTransaksi);
        pnlTabTransaksi.setLayout(pnlTabTransaksiLayout);
        pnlTabTransaksiLayout.setHorizontalGroup(
            pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                        .addComponent(lblCari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbBarang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblJumlah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTambah))
                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                        .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
                            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                                .addComponent(btnUbahJumlah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapusItem)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblSubtotal)
                                    .addComponent(lblDiskon)
                                    .addComponent(lblTotal))
                                .addGap(40, 40, 40)
                                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                                        .addComponent(lblMetode)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(lblNominal)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtNominal))
                                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                                        .addComponent(lblKembalian)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnBayar)))))
                        .addGap(16, 16, 16)
                        .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCetakStruk, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addGap(16, 16, 16))
        );
        pnlTabTransaksiLayout.setVerticalGroup(
            pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCari)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblJumlah)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnUbahJumlah)
                            .addComponent(btnHapusItem))
                        .addGap(18, 18, 18)
                        .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblSubtotal)
                            .addComponent(lblMetode)
                            .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNominal)
                            .addComponent(txtNominal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDiskon)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlTabTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotal)
                            .addComponent(lblKembalian)
                            .addComponent(btnBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlTabTransaksiLayout.createSequentialGroup()
                        .addComponent(jScrollPane2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCetakStruk, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );

        tabUtama.addTab("Transaksi & Struk", pnlTabTransaksi);

        pnlTabShift.setBackground(new java.awt.Color(255, 255, 255));

        lblModalAwal.setText("Modal Awal Laci (Rp)");

        btnBukaShift.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnBukaShift.setText("Buka Shift");
        btnBukaShift.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBukaShiftActionPerformed(evt);
            }
        });

        lblUangFisik.setText("Uang Fisik Akhir Shift (Rp)");

        lblCatatanKlarifikasi.setText("Catatan Kas Keluar / Klarifikasi");

        btnTutupShift.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnTutupShift.setText("Tutup & Kunci Shift");
        btnTutupShift.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTutupShiftActionPerformed(evt);
            }
        });

        txtInfoShift.setEditable(false);
        txtInfoShift.setColumns(20);
        txtInfoShift.setFont(new java.awt.Font("Monospaced", 0, 12)); 
        txtInfoShift.setRows(5);
        jScrollPane3.setViewportView(txtInfoShift);

        javax.swing.GroupLayout pnlTabShiftLayout = new javax.swing.GroupLayout(pnlTabShift);
        pnlTabShift.setLayout(pnlTabShiftLayout);
        pnlTabShiftLayout.setHorizontalGroup(
            pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabShiftLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblModalAwal)
                    .addComponent(txtModalAwal)
                    .addComponent(btnBukaShift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblUangFisik)
                    .addComponent(txtUangFisik)
                    .addComponent(lblCatatanKlarifikasi)
                    .addComponent(txtCatatanKlarifikasi)
                    .addComponent(btnTutupShift, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE))
                .addGap(24, 24, 24)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 566, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        pnlTabShiftLayout.setVerticalGroup(
            pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabShiftLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlTabShiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlTabShiftLayout.createSequentialGroup()
                        .addComponent(lblModalAwal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtModalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnBukaShift, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(lblUangFisik)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtUangFisik, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblCatatanKlarifikasi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCatatanKlarifikasi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnTutupShift, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(86, Short.MAX_VALUE))
        );

        tabUtama.addTab("Buka / Tutup Shift", pnlTabShift);

        pnlTabRiwayat.setBackground(new java.awt.Color(255, 255, 255));

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "No Transaksi", "Kunci Idempoten", "Total", "Status Bayar", "Status Kirim"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tblRiwayat);

        btnKirimUlang.setFont(new java.awt.Font("Segoe UI", 1, 12)); 
        btnKirimUlang.setText("Kirim Ulang Antrean");
        btnKirimUlang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimUlangActionPerformed(evt);
            }
        });

        btnUjiUbahLunas.setText("Uji Ubah Transaksi Lunas");
        btnUjiUbahLunas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUjiUbahLunasActionPerformed(evt);
            }
        });

        btnTandaiDuplikat.setText("Tandai Diduga Duplikat");
        btnTandaiDuplikat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTandaiDuplikatActionPerformed(evt);
            }
        });

        lblInfoServer.setFont(new java.awt.Font("Segoe UI", 1, 13)); 
        lblInfoServer.setText("Data di Server: 0 transaksi");

        javax.swing.GroupLayout pnlTabRiwayatLayout = new javax.swing.GroupLayout(pnlTabRiwayat);
        pnlTabRiwayat.setLayout(pnlTabRiwayatLayout);
        pnlTabRiwayatLayout.setHorizontalGroup(
            pnlTabRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabRiwayatLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTabRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE)
                    .addGroup(pnlTabRiwayatLayout.createSequentialGroup()
                        .addComponent(btnKirimUlang)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUjiUbahLunas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnTandaiDuplikat)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblInfoServer)))
                .addGap(16, 16, 16))
        );
        pnlTabRiwayatLayout.setVerticalGroup(
            pnlTabRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabRiwayatLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 386, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(pnlTabRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnKirimUlang, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUjiUbahLunas, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTandaiDuplikat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblInfoServer))
                .addGap(22, 22, 22))
        );

        tabUtama.addTab("Riwayat & Sinkronisasi", pnlTabRiwayat);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabUtama)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabUtama))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBukaShiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBukaShiftActionPerformed
        try {
            if (shiftAktif != null && !shiftAktif.isTerkunci()) {
                JOptionPane.showMessageDialog(this, "Shift masih terbuka. Satu kasir hanya boleh memiliki satu shift aktif.", "Penolakan Aturan 9", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double modal = Double.parseDouble(txtModalAwal.getText().trim());
            shiftAktif = new Shift(1, 2, namaKasir, modal);
            totalTunaiShift = 0;
            totalQrisShift = 0;
            totalTransferShift = 0;
            txtCatatanKlarifikasi.setText("");
            mulaiTransaksiBaru();
            perbaruiTampilanStatus();
            perbaruiRingkasanShift();
            JOptionPane.showMessageDialog(this, "Shift berhasil dibuka.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan modal awal berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBukaShiftActionPerformed

    private void btnTutupShiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupShiftActionPerformed
        try {
            if (shiftAktif == null || shiftAktif.isTerkunci()) {
                JOptionPane.showMessageDialog(this, "Tidak ada shift terbuka.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double uangFisik = Double.parseDouble(txtUangFisik.getText().trim());
            String catatan = txtCatatanKlarifikasi.getText().trim();
            shiftAktif.tutupShift(uangFisik, totalTunaiShift);
            double seharusnya = shiftAktif.getModalAwal() + totalTunaiShift;
            boolean perluKlarifikasi = Math.abs(shiftAktif.getSelisih()) > 0.001 || !catatan.isEmpty();

            try (Connection conn = Koneksi.configDB()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE shift SET waktu_tutup = NOW(), uang_fisik = ?, selisih = ?, terkunci = 1, catatan_klarifikasi = ? WHERE id = ?")) {
                    ps.setDouble(1, uangFisik);
                    ps.setDouble(2, shiftAktif.getSelisih());
                    ps.setString(3, catatan.isEmpty() ? null : catatan);
                    ps.setInt(4, shiftAktif.getId());
                    ps.executeUpdate();
                }
                if (perluKlarifikasi) {
                    try (PreparedStatement psJejak = conn.prepareStatement(
                            "INSERT INTO jejak_perubahan (pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan) VALUES (?, 'shift', 'TUTUP_SHIFT_KLARIFIKASI', ?, ?, ?)")) {
                        psJejak.setInt(1, shiftAktif.getKasirId());
                        psJejak.setString(2, "seharusnya=Rp" + Struk.formatAngka(seharusnya));
                        psJejak.setString(3, "fisik=Rp" + Struk.formatAngka(uangFisik) + ", selisih=Rp" + Struk.formatAngka(shiftAktif.getSelisih()));
                        psJejak.setString(4, catatan.isEmpty() ? "Selisih kas akhir shift" : catatan);
                        psJejak.executeUpdate();
                    }
                }
            } catch (Exception ignored) {
            }

            txtInfoShift.setText(
                    "Status Shift                   : DITUTUP & TERKUNCI\n"
                    + "Kasir                          : " + namaKasir + "\n"
                    + "--------------------------------------------------\n"
                    + "Modal Awal                     : Rp" + Struk.formatAngka(shiftAktif.getModalAwal()) + "\n"
                    + "Penjualan Tunai                : Rp" + Struk.formatAngka(totalTunaiShift) + "\n"
                    + "Penjualan QRIS                 : Rp" + Struk.formatAngka(totalQrisShift) + "\n"
                    + "Penjualan Transfer             : Rp" + Struk.formatAngka(totalTransferShift) + "\n"
                    + "Uang Seharusnya (Modal + Tunai): Rp" + Struk.formatAngka(seharusnya) + "\n"
                    + "Uang Fisik Laci                : Rp" + Struk.formatAngka(uangFisik) + "\n"
                    + "Selisih                        : Rp" + Struk.formatAngka(shiftAktif.getSelisih()) + "\n"
                    + "Status Klarifikasi             : " + (perluKlarifikasi ? "PERLU KLARIFIKASI" : "SESUAI") + "\n"
                    + "Catatan Klarifikasi            : " + (catatan.isEmpty() ? "-" : catatan)
            );
            perbaruiTampilanStatus();
            JOptionPane.showMessageDialog(this, "Shift berhasil ditutup dan dikunci.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah uang fisik berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTutupShiftActionPerformed

    private void txtCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariKeyReleased
        tampilkanBarangKeCombo(txtCari.getText());
    }//GEN-LAST:event_txtCariKeyReleased

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        try {
            if (shiftAktif == null || shiftAktif.isTerkunci()) {
                JOptionPane.showMessageDialog(this, "Buka shift terlebih dahulu sebelum transaksi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Barang b = (Barang) cmbBarang.getSelectedItem();
            if (b == null) {
                return;
            }
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            transaksiAktif.tambahBarang(b, jumlah);
            perbaruiKeranjang();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Penolakan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnUbahJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahJumlahActionPerformed
        int row = tblKeranjang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di keranjang terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kode = tblKeranjang.getValueAt(row, 0).toString();
        String input = JOptionPane.showInputDialog(this, "Masukkan jumlah baru:");
        if (input == null) {
            return;
        }
        try {
            transaksiAktif.ubahJumlah(kode, Integer.parseInt(input.trim()));
            perbaruiKeranjang();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Penolakan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnUbahJumlahActionPerformed

    private void btnHapusItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusItemActionPerformed
        int row = tblKeranjang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang ingin dibatalkan.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kode = tblKeranjang.getValueAt(row, 0).toString();
        transaksiAktif.batalkanBarang(kode);
        perbaruiKeranjang();
    }//GEN-LAST:event_btnHapusItemActionPerformed

    private void btnBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBayarActionPerformed
        try {
            if (transaksiAktif == null || transaksiAktif.getDaftarItem().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Keranjang masih kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String metode = cmbMetode.getSelectedItem().toString();
            Pembayaran pembayaran;
            if ("tunai".equalsIgnoreCase(metode)) {
                double nominal = Double.parseDouble(txtNominal.getText().trim());
                pembayaran = new Tunai(nominal);
            } else {
                String noRef = JOptionPane.showInputDialog(
                        this,
                        "Masukkan Nomor Referensi " + metode.toUpperCase() + ":",
                        "Nomor Referensi Non-Tunai",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (noRef == null || noRef.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nomor referensi wajib diisi untuk pembayaran " + metode.toUpperCase() + ".", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                pembayaran = new NonTunai(transaksiAktif.getTotal(), metode, noRef.trim());
            }

            transaksiAktif.lunasi(pembayaran);
            if ("tunai".equalsIgnoreCase(metode)) {
                totalTunaiShift += transaksiAktif.getTotal();
            } else if ("qris".equalsIgnoreCase(metode)) {
                totalQrisShift += transaksiAktif.getTotal();
            } else if ("transfer".equalsIgnoreCase(metode)) {
                totalTransferShift += transaksiAktif.getTotal();
            }
            perbaruiRingkasanShift();

            lblKembalian.setText("Kembalian: Rp" + Struk.formatAngka(transaksiAktif.getKembalian()));
            txtAreaStruk.setText(Struk.formatStruk(transaksiAktif, namaKasir));

            antrean.catatDanKirim(transaksiAktif, server);
            transaksiTerakhirLunas = transaksiAktif;
            chkResponsHilang.setSelected(server.isSimulasiResponsHilang());

            perbaruiRiwayat();
            tampilkanBarangKeCombo(txtCari.getText());
            mulaiTransaksiBaru();
            txtNominal.setText("");

            JOptionPane.showMessageDialog(this, "Pembayaran berhasil diproses.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal pembayaran yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Pembayaran Ditolak", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnBayarActionPerformed

    private void btnCetakStrukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakStrukActionPerformed
        if (transaksiTerakhirLunas == null) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi lunas untuk dicetak.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Path file = Struk.simpanTxt(transaksiTerakhirLunas, namaKasir, "struk");
            JOptionPane.showMessageDialog(this, "Struk disimpan ke: " + file.toAbsolutePath(), "Struk Tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan struk: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCetakStrukActionPerformed

    private void btnToggleKoneksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleKoneksiActionPerformed
        server.setOnline(!server.isOnline());
        perbaruiTampilanStatus();
    }//GEN-LAST:event_btnToggleKoneksiActionPerformed

    private void chkResponsHilangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkResponsHilangActionPerformed
        server.setSimulasiResponsHilang(chkResponsHilang.isSelected());
    }//GEN-LAST:event_chkResponsHilangActionPerformed

    private void btnKirimUlangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimUlangActionPerformed
        if (!server.isOnline()) {
            JOptionPane.showMessageDialog(this, "Koneksi masih OFFLINE. Sambungkan koneksi terlebih dahulu.", "Offline", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int terkirim = antrean.kirimUlangAntrean(server);
        perbaruiRiwayat();
        JOptionPane.showMessageDialog(this, "Sinkronisasi selesai. Transaksi disinkronkan: " + terkirim, "Sinkronisasi", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnKirimUlangActionPerformed

    private void btnUjiUbahLunasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUjiUbahLunasActionPerformed
        if (transaksiTerakhirLunas == null) {
            JOptionPane.showMessageDialog(this, "Lakukan minimal 1 transaksi lunas terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            transaksiTerakhirLunas.batalkanBarang(transaksiTerakhirLunas.getDaftarItem().get(0).getBarang().getKode());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Penolakan Aturan 6", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnUjiUbahLunasActionPerformed

    private void btnTandaiDuplikatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTandaiDuplikatActionPerformed
        int row = tblRiwayat.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi pada tabel riwayat terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String noTrx = tblRiwayat.getValueAt(row, 0).toString();
        String alasan = JOptionPane.showInputDialog(
                this,
                "Masukkan alasan penandaan diduga duplikat untuk " + noTrx + ":",
                "Tandai Diduga Duplikat",
                JOptionPane.QUESTION_MESSAGE
        );
        if (alasan == null || alasan.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Alasan penandaan duplikat wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (Transaksi t : antrean.getRiwayatLokal()) {
            if (t.getNoTransaksi().equals(noTrx)) {
                t.tandaiDidugaDuplikat();
                break;
            }
        }

        try (Connection conn = Koneksi.configDB()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("UPDATE transaksi SET status = 'diduga_duplikat' WHERE no_transaksi = ?")) {
                ps.setString(1, noTrx);
                ps.executeUpdate();
            }
            try (PreparedStatement psJejak = conn.prepareStatement(
                    "INSERT INTO jejak_perubahan (pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan) VALUES (?, 'transaksi', 'TANDAI_DUPLIKAT', ?, ?, ?)")) {
                psJejak.setInt(1, shiftAktif != null ? shiftAktif.getKasirId() : 2);
                psJejak.setString(2, "no_transaksi=" + noTrx + ", status=lunas");
                psJejak.setString(3, "no_transaksi=" + noTrx + ", status=diduga_duplikat");
                psJejak.setString(4, alasan.trim());
                psJejak.executeUpdate();
            }
            conn.commit();
        } catch (Exception ignored) {
        }

        perbaruiRiwayat();
        JOptionPane.showMessageDialog(this, "Transaksi " + noTrx + " ditandai 'diduga_duplikat' (nominal tidak dihapus) dan dicatat di jejak perubahan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnTandaiDuplikatActionPerformed

    private void btnReturActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturActionPerformed
        new FormRetur(false, 2).setVisible(true);
    }//GEN-LAST:event_btnReturActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {                                          
        if (getDefaultCloseOperation() == javax.swing.WindowConstants.EXIT_ON_CLOSE) {
            new FormLogin().setVisible(true);
        }
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormKasir("Rina").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnBukaShift;
    private javax.swing.JButton btnCetakStruk;
    private javax.swing.JButton btnHapusItem;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnKirimUlang;
    private javax.swing.JButton btnRetur;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTandaiDuplikat;
    private javax.swing.JButton btnToggleKoneksi;
    private javax.swing.JButton btnTutupShift;
    private javax.swing.JButton btnUbahJumlah;
    private javax.swing.JButton btnUjiUbahLunas;
    private javax.swing.JCheckBox chkResponsHilang;
    private javax.swing.JComboBox<Barang> cmbBarang;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblCatatanKlarifikasi;
    private javax.swing.JLabel lblDiskon;
    private javax.swing.JLabel lblInfoServer;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblKasir;
    private javax.swing.JLabel lblKembalian;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblModalAwal;
    private javax.swing.JLabel lblNominal;
    private javax.swing.JLabel lblStatusKoneksi;
    private javax.swing.JLabel lblStatusShift;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUangFisik;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTabRiwayat;
    private javax.swing.JPanel pnlTabShift;
    private javax.swing.JPanel pnlTabTransaksi;
    private javax.swing.JTabbedPane tabUtama;
    private javax.swing.JTable tblKeranjang;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextArea txtAreaStruk;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtCatatanKlarifikasi;
    private javax.swing.JTextArea txtInfoShift;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextField txtModalAwal;
    private javax.swing.JTextField txtNominal;
    private javax.swing.JTextField txtUangFisik;
    // End of variables declaration//GEN-END:variables
}