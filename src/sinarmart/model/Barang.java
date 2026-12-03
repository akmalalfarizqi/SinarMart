/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private double hargaBeli;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  double hargaBeli, double hargaJual, int stok, int stokMinimum, boolean aktif) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = aktif;
    }

    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (!cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok barang " + nama + " tidak mencukupi (tersedia: " + stok + ")");
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0");
        }
        this.stok += jumlah;
    }

    public boolean stokMenipis() {
        return stok < stokMinimum;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getSatuan() { return satuan; }
    public double getHargaBeli() { return hargaBeli; }
    public double getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public boolean isAktif() { return aktif; }

    @Override
    public String toString() {
        return kode + " - " + nama + " (Rp" + String.format("%,.0f", hargaJual).replace(',', '.') + " | Stok: " + stok + ")";
    }
}
