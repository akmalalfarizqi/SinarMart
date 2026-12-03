/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public class Tunai extends Pembayaran {
    public Tunai(double nominal) {
        super(nominal, "tunai");
    }

    @Override
    public boolean validasi(double totalTransaksi) {
        if (nominal < totalTransaksi) {
            throw new IllegalArgumentException("Pembayaran tunai kurang dari total belanja!");
        }
        return true;
    }

    @Override
    public double hitungKembalian(double totalTransaksi) {
        validasi(totalTransaksi);
        return nominal - totalTransaksi;
    }
}
