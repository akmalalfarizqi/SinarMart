/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Akmal Alfarizqi
 */
public class Transaksi {
    private String noTransaksi;
    private final String kunciIdempoten;
    private int shiftId;
    private LocalDateTime waktu;
    private List<DetailTransaksi> daftarItem;
    private double subtotal;
    private double diskon;
    private double total;
    private Pembayaran pembayaran;
    private double kembalian;
    private String status;      
    private String statusKirim; 

    public Transaksi(String noTransaksi, int shiftId) {
        this.noTransaksi = noTransaksi;
        this.kunciIdempoten = "KUNCI-" + UUID.randomUUID().toString();
        this.shiftId = shiftId;
        this.waktu = LocalDateTime.now();
        this.daftarItem = new ArrayList<>();
        this.status = "draft";
        this.statusKirim = "Menunggu kirim";
    }

    private void pastikanBelumLunas() {
        if ("lunas".equalsIgnoreCase(status) || "diduga_duplikat".equalsIgnoreCase(status)) {
            throw new IllegalStateException("Transaksi lunas tidak boleh diubah atau dihapus; koreksi hanya melalui retur.");
        }
    }

    public void tambahBarang(Barang barang, int jumlah) {
        pastikanBelumLunas();
        for (DetailTransaksi item : daftarItem) {
            if (item.getBarang().getKode().equals(barang.getKode())) {
                item.setJumlah(item.getJumlah() + jumlah);
                hitungTotal();
                return;
            }
        }
        daftarItem.add(new DetailTransaksi(barang, jumlah));
        hitungTotal();
    }

    public void ubahJumlah(String kodeBarang, int jumlahBaru) {
        pastikanBelumLunas();
        for (DetailTransaksi item : daftarItem) {
            if (item.getBarang().getKode().equals(kodeBarang)) {
                item.setJumlah(jumlahBaru);
                hitungTotal();
                return;
            }
        }
        throw new IllegalArgumentException("Barang tidak ditemukan di keranjang.");
    }

    public void batalkanBarang(String kodeBarang) {
        pastikanBelumLunas();
        daftarItem.removeIf(item -> item.getBarang().getKode().equals(kodeBarang));
        hitungTotal();
    }

    public void hitungTotal() {
        subtotal = 0;
        for (DetailTransaksi item : daftarItem) {
            subtotal += item.getSubtotal();
        }
        // Diskon 5% HANYA bila subtotal > Rp100.000
        if (subtotal > 100000) {
            diskon = Math.round(subtotal * 0.05);
        } else {
            diskon = 0;
        }
        total = subtotal - diskon;
    }

    public void lunasi(Pembayaran pembayaran) {
        pastikanBelumLunas();
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Keranjang belanja masih kosong.");
        }
        hitungTotal();
        pembayaran.validasi(total);

        for (DetailTransaksi item : daftarItem) {
            item.getBarang().kurangiStok(item.getJumlah());
        }

        this.pembayaran = pembayaran;
        this.kembalian = pembayaran.hitungKembalian(total);
        this.status = "lunas";
        this.waktu = LocalDateTime.now();
    }

    public void tandaiDidugaDuplikat() {
        if (!"lunas".equalsIgnoreCase(status) && !"diduga_duplikat".equalsIgnoreCase(status)) {
            throw new IllegalStateException("Hanya transaksi lunas yang dapat ditandai diduga duplikat.");
        }
        this.status = "diduga_duplikat";
    }

    public String getNoTransaksi() { return noTransaksi; }
    public String getKunciIdempoten() { return kunciIdempoten; }
    public int getShiftId() { return shiftId; }
    public LocalDateTime getWaktu() { return waktu; }
    public List<DetailTransaksi> getDaftarItem() { return daftarItem; }
    public double getSubtotal() { return subtotal; }
    public double getDiskon() { return diskon; }
    public double getTotal() { return total; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public double getKembalian() { return kembalian; }
    public String getStatus() { return status; }
    public String getStatusKirim() { return statusKirim; }
    public void setStatusKirim(String statusKirim) { this.statusKirim = statusKirim; }
}
