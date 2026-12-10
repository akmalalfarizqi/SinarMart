package sinarmart.model;

/**
 *
 * @author Akmal Alfarizqi
 */
public class NonTunai extends Pembayaran {
    private final String noReferensi;

    public NonTunai(double totalTransaksi, String metode) {
        this(totalTransaksi, metode, "");
    }

    public NonTunai(double totalTransaksi, String metode, String noReferensi) {
        super(totalTransaksi, metode);
        this.noReferensi = noReferensi == null ? "" : noReferensi.trim();
    }

    public String getNoReferensi() {
        return noReferensi;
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
