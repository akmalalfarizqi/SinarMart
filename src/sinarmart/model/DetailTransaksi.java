/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public class DetailTransaksi {
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;
    private double hargaBeli;

    public DetailTransaksi(Barang barang, int jumlah) {
        if (!barang.cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok " + barang.getNama() + " tidak mencukupi.");
        }
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual();
        this.hargaBeli = barang.getHargaBeli();
    }

    public double getSubtotal() {
        return hargaSatuan * jumlah;
    }

    public void setJumlah(int jumlahBaru) {
        if (!barang.cekStok(jumlahBaru)) {
            throw new IllegalArgumentException("Stok " + barang.getNama() + " tidak mencukupi untuk jumlah " + jumlahBaru);
        }
        this.jumlah = jumlahBaru;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
    public double getHargaBeli() { return hargaBeli; }
}
