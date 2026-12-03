/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public class NonTunai extends Pembayaran {
    public NonTunai(double totalTransaksi, String metode) {
        super(totalTransaksi, metode);
    }

    @Override
    public boolean validasi(double totalTransaksi) {
        if (nominal < totalTransaksi) {
            throw new IllegalArgumentException("Nominal pembayaran non-tunai tidak sesuai total transaksi!");
        }
        return true;
    }

    @Override
    public double hitungKembalian(double totalTransaksi) {
        return 0;
    }
}
