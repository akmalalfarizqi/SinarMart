package sinarmart.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.NonTunai;
import sinarmart.model.Transaksi;

/**
 *
 * @author Akmal Alfarizqi
 */
public class LayananServer {
    private boolean online = true;
    private boolean simulasiResponsHilang = false;
    private final Set<String> kunciDiterima = new HashSet<>();
    private final List<Transaksi> dataServer = new ArrayList<>();

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean isOnline() {
        return online;
    }

    public void setSimulasiResponsHilang(boolean simulasiResponsHilang) {
        this.simulasiResponsHilang = simulasiResponsHilang;
    }

    public boolean isSimulasiResponsHilang() {
        return simulasiResponsHilang;
    }

    public boolean kirimTransaksi(Transaksi trx) {
        if (!online) {
            throw new IllegalStateException("Koneksi terputus (Offline). Data tidak dapat dikirim ke server.");
        }

        if (kunciDiterima.contains(trx.getKunciIdempoten())) {
            return false;
        }

        kunciDiterima.add(trx.getKunciIdempoten());
        dataServer.add(trx);
        simpanKeDatabaseJikaTersedia(trx);

        if (simulasiResponsHilang) {
            simulasiResponsHilang = false;
            throw new RuntimeException("Respons server hilang setelah data tersimpan!");
        }

        return true;
    }

    private void simpanKeDatabaseJikaTersedia(Transaksi trx) {
        String cekSql = "SELECT id FROM transaksi WHERE kunci_idempoten = ? LIMIT 1";
        String insertTrx = "INSERT INTO transaksi (no_transaksi, kunci_idempoten, shift_id, waktu, subtotal, diskon, total, metode_bayar, nominal_bayar, kembalian, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'lunas')";
        String insertDetail = "INSERT INTO detail_transaksi (transaksi_id, kode_barang, jumlah, harga_satuan, harga_beli) VALUES (?, ?, ?, ?, ?)";
        String insertJejak = "INSERT INTO jejak_perubahan (pengguna_id, tabel, aksi, nilai_lama, nilai_baru, alasan) VALUES (?, 'transaksi', 'PEMBAYARAN_NON_TUNAI', ?, ?, ?)";

        try (Connection conn = Koneksi.configDB()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                psCek.setString(1, trx.getKunciIdempoten());
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next()) {
                        return;
                    }
                }
            }

            conn.setAutoCommit(false);
            int trxId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertTrx, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, trx.getNoTransaksi());
                ps.setString(2, trx.getKunciIdempoten());
                ps.setInt(3, trx.getShiftId());
                ps.setTimestamp(4, Timestamp.valueOf(trx.getWaktu()));
                ps.setDouble(5, trx.getSubtotal());
                ps.setDouble(6, trx.getDiskon());
                ps.setDouble(7, trx.getTotal());
                ps.setString(8, trx.getPembayaran().getMetode());
                ps.setDouble(9, trx.getPembayaran().getNominal());
                ps.setDouble(10, trx.getKembalian());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        trxId = keys.getInt(1);
                    }
                }
            }

            try (PreparedStatement psDet = conn.prepareStatement(insertDetail)) {
                for (DetailTransaksi d : trx.getDaftarItem()) {
                    psDet.setInt(1, trxId);
                    psDet.setString(2, d.getBarang().getKode());
                    psDet.setInt(3, d.getJumlah());
                    psDet.setDouble(4, d.getHargaSatuan());
                    psDet.setDouble(5, d.getHargaBeli());
                    psDet.addBatch();
                }
                psDet.executeBatch();
            }

            if (trx.getPembayaran() instanceof NonTunai) {
                String ref = ((NonTunai) trx.getPembayaran()).getNoReferensi();
                if (!ref.isEmpty()) {
                    try (PreparedStatement psJejak = conn.prepareStatement(insertJejak)) {
                        psJejak.setInt(1, 2);
                        psJejak.setString(2, "no_transaksi=" + trx.getNoTransaksi());
                        psJejak.setString(3, "metode=" + trx.getPembayaran().getMetode() + ", no_referensi=" + ref);
                        psJejak.setString(4, "Pencatatan nomor referensi pembayaran non-tunai");
                        psJejak.executeUpdate();
                    }
                }
            }
            conn.commit();
        } catch (Exception ignored) {
        }
    }

    public List<Transaksi> getDataServer() {
        return Collections.unmodifiableList(dataServer);
    }
}
