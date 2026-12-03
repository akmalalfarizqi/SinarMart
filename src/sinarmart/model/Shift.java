/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.model;

import java.time.LocalDateTime;

/**
 *
 * @author Akmal Alfarizqi
 */
public class Shift {
    private int id;
    private int kasirId;
    private String namaKasir;
    private LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private double modalAwal;
    private double uangFisik;
    private double selisih;
    private boolean terkunci;

    public Shift(int id, int kasirId, String namaKasir, double modalAwal) {
        if (modalAwal < 0) {
            throw new IllegalArgumentException("Modal awal tidak boleh negatif.");
        }
        this.id = id;
        this.kasirId = kasirId;
        this.namaKasir = namaKasir;
        this.waktuBuka = LocalDateTime.now();
        this.modalAwal = modalAwal;
        this.terkunci = false;
    }

    public void tutupShift(double uangFisik, double totalPenjualanTunai) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci.");
        }
        double seharusnya = modalAwal + totalPenjualanTunai;
        this.uangFisik = uangFisik;
        this.selisih = uangFisik - seharusnya;
        this.waktuTutup = LocalDateTime.now();
        this.terkunci = true;
    }

    public int getId() { return id; }
    public int getKasirId() { return kasirId; }
    public String getNamaKasir() { return namaKasir; }
    public LocalDateTime getWaktuBuka() { return waktuBuka; }
    public LocalDateTime getWaktuTutup() { return waktuTutup; }
    public double getModalAwal() { return modalAwal; }
    public double getUangFisik() { return uangFisik; }
    public double getSelisih() { return selisih; }
    public boolean isTerkunci() { return terkunci; }
}
