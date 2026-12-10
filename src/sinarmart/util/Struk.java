package sinarmart.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.NonTunai;
import sinarmart.model.Transaksi;

/**
 *
 * @author Akmal Alfarizqi
 */
public class Struk {

    public static final String NAMA_TOKO = "TOKO SINAR MART";
    public static final String ALAMAT_TOKO = "Jl. Mawar No. 12, Kota Jakarta Timur";

    public static String formatAngka(double nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", simbol);
        return df.format(nilai);
    }

    public static String buatNoTransaksi(LocalDate tanggal, int urutan) {
        String tgl = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("TRX-%s-%04d", tgl, urutan);
    }

    public static String formatStruk(Transaksi trx, String namaKasir) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmtWaktu = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        sb.append("            TOKO SINAR MART\n");
        sb.append("      Jl. Mawar No. 12, Kota Contoh\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("No   : %s\n", trx.getNoTransaksi()));
        sb.append(String.format("Tgl  : %s\n", trx.getWaktu().format(fmtWaktu)));
        sb.append(String.format("Kasir: %s\n", namaKasir));
        sb.append("----------------------------------------\n");

        for (DetailTransaksi item : trx.getDaftarItem()) {
            String nama = item.getBarang().getNama();
            if (nama.length() > 14) {
                nama = nama.substring(0, 14);
            }
            sb.append(String.format("%-14s %2d x %6s %10s\n",
                    nama,
                    item.getJumlah(),
                    formatAngka(item.getHargaSatuan()),
                    formatAngka(item.getSubtotal())));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("%-28s %11s\n", "Subtotal", formatAngka(trx.getSubtotal())));
        if (trx.getDiskon() > 0) {
            sb.append(String.format("%-28s %11s\n", "Diskon 5%", "-" + formatAngka(trx.getDiskon())));
        }
        sb.append(String.format("%-28s %11s\n", "TOTAL", formatAngka(trx.getTotal())));

        String labelBayar = "tunai".equalsIgnoreCase(trx.getPembayaran().getMetode())
                ? "Tunai"
                : trx.getPembayaran().getMetode().toUpperCase();
        sb.append(String.format("%-28s %11s\n", labelBayar, formatAngka(trx.getPembayaran().getNominal())));
        if (trx.getPembayaran() instanceof NonTunai) {
            String ref = ((NonTunai) trx.getPembayaran()).getNoReferensi();
            if (!ref.isEmpty()) {
                sb.append(String.format("No. Ref: %s\n", ref));
            }
        }
        sb.append(String.format("%-28s %11s\n", "Kembali", formatAngka(trx.getKembalian())));
        sb.append("----------------------------------------\n");
        sb.append("    Terima kasih, selamat belanja\n");

        return sb.toString();
    }

    public static Path simpanTxt(Transaksi trx, String namaKasir, String folderTujuan) throws IOException {
        Path dir = Paths.get(folderTujuan);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        Path file = dir.resolve("struk_" + trx.getNoTransaksi() + ".txt");
        Files.writeString(file, formatStruk(trx, namaKasir), StandardCharsets.UTF_8);
        return file;
    }
}
