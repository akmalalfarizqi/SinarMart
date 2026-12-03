/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package sinarmart;

import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import sinarmart.model.Barang;
import sinarmart.model.NonTunai;
import sinarmart.model.Shift;
import sinarmart.model.Transaksi;
import sinarmart.model.Tunai;
import sinarmart.service.AntreanKirim;
import sinarmart.service.LayananServer;
import sinarmart.util.Struk;

/**
 *
 * @author Akmal Alfarizqi
 */
public class SinarMartTest {

    @Test
    public void test1_DiskonBukti1LebihDari100Ribu() {
        Barang beras = new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true);
        Barang minyak = new Barang("B002", "Minyak 1 L", "Sembako", "botol", 16000, 18000, 60, 15, true);
        Barang teh = new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 119, 24, true);

        Transaksi trx = new Transaksi("TRX-20261205-0007", 1);
        trx.tambahBarang(beras, 1);
        trx.tambahBarang(minyak, 2);
        trx.tambahBarang(teh, 3);
        trx.lunasi(new Tunai(120000));

        assertEquals(119000, trx.getSubtotal(), 0.01);
        assertEquals(5950, trx.getDiskon(), 0.01);
        assertEquals(113050, trx.getTotal(), 0.01);
        assertEquals(6950, trx.getKembalian(), 0.01);
    }

    @Test
    public void test2_BelanjaTepat100RibuTanpaDiskon() {
        Barang beras = new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true);
        Barang gula = new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14000, 16000, 8, 12, true);

        Transaksi trx = new Transaksi("TRX-20261205-0008", 1);
        trx.tambahBarang(beras, 1);
        trx.tambahBarang(gula, 2);

        assertEquals(100000, trx.getSubtotal(), 0.01);
        assertEquals(0, trx.getDiskon(), 0.01);
        assertEquals(100000, trx.getTotal(), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void test3_TolakStokTidakCukup() {
        Barang gula = new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14000, 16000, 8, 12, true);
        Transaksi trx = new Transaksi("TRX-20261205-0009", 1);
        trx.tambahBarang(gula, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void test4_TolakNominalTunaiKurang() {
        Barang beras = new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true);
        Transaksi trx = new Transaksi("TRX-20261205-0010", 1);
        trx.tambahBarang(beras, 1);
        trx.lunasi(new Tunai(50000));
    }

    @Test(expected = IllegalStateException.class)
    public void test5_TolakUbahTransaksiLunas() {
        Barang teh = new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 119, 24, true);
        Transaksi trx = new Transaksi("TRX-20261205-0011", 1);
        trx.tambahBarang(teh, 1);
        trx.lunasi(new Tunai(5000));
        trx.batalkanBarang("B003");
    }

    @Test
    public void test6_KirimUlangIdempotenTidakGanda() {
        Barang teh = new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 119, 24, true);
        Transaksi trx = new Transaksi("TRX-20261205-0012", 1);
        trx.tambahBarang(teh, 1);
        trx.lunasi(new Tunai(5000));

        LayananServer server = new LayananServer();
        server.setSimulasiResponsHilang(true);
        AntreanKirim antrean = new AntreanKirim("target_test_antrean.json");

        antrean.catatDanKirim(trx, server);
        assertEquals("Menunggu kirim", trx.getStatusKirim());

        antrean.kirimUlangAntrean(server);
        assertEquals("Terkirim", trx.getStatusKirim());
        assertEquals(1, server.getDataServer().size());
    }

    @Test
    public void test7_TutupShiftDanSelisihKas() {
        Shift shift = new Shift(1, 2, "Rina", 200000);
        shift.tutupShift(308050, 113050);

        assertTrue(shift.isTerkunci());
        assertEquals(-5000, shift.getSelisih(), 0.01);
    }

    @Test
    public void test8_PembayaranNonTunaiKembalianNol() {
        Barang beras = new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true);
        Transaksi trx = new Transaksi("TRX-20261205-0013", 1);
        trx.tambahBarang(beras, 1);
        trx.lunasi(new NonTunai(trx.getTotal(), "qris"));

        assertEquals("lunas", trx.getStatus());
        assertEquals(0, trx.getKembalian(), 0.01);
    }

    @Test
    public void test9_FormatNomorDanStruk() {
        String noTrx = Struk.buatNoTransaksi(LocalDate.of(2026, 12, 5), 7);
        assertEquals("TRX-20261205-0007", noTrx);

        Barang teh = new Barang("B003", "Teh Botol", "Minuman", "botol", 3800, 5000, 119, 24, true);
        Transaksi trx = new Transaksi(noTrx, 1);
        trx.tambahBarang(teh, 1);
        trx.lunasi(new Tunai(5000));

        String teks = Struk.formatStruk(trx, "Rina");
        assertTrue(teks.contains("TOKO SINAR MART"));
        assertTrue(teks.contains("TRX-20261205-0007"));
    }

    @Test
    public void test10_PeringatanStokMenipis() {
        Barang gula = new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14000, 16000, 8, 12, true);
        Barang beras = new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62000, 68000, 38, 10, true);

        assertTrue(gula.stokMenipis());
        assertFalse(beras.stokMenipis());
    }

    // TODO add test methods here.
    // The methods must be annotated with annotation @Test. For example:
    //
    // @Test
    // public void hello() {}
}
