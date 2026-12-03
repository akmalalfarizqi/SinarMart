/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public abstract class Pembayaran {
    protected double nominal;
    protected String metode;

    public Pembayaran(double nominal, String metode) {
        this.nominal = nominal;
        this.metode = metode;
    }

    public abstract boolean validasi(double totalTransaksi);
    public abstract double hitungKembalian(double totalTransaksi);

    public double getNominal() { return nominal; }
    public String getMetode() { return metode; }
}
