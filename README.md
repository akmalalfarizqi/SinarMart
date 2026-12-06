# Aplikasi Kasir (POS) Toko Sinar Mart

Aplikasi Point of Sale (POS) desktop berbasis **Java Swing (Apache NetBeans)** yang dibangun dengan pendekatan Pemrograman Berorientasi Objek (PBO) dan terintegrasi dengan database **MySQL (`sinar_mart`)**. Aplikasi ini mendukung pencatatan transaksi kasir, validasi aturan bisnis, pencetakan struk `.txt`, pengelolaan stok dan pengadaan, retur barang, laporan pemilik, serta mekanisme sinkronisasi **Offline-to-Online** yang aman dari pencatatan ganda (*idempotent*).

---

## 1. STRUKTUR DAN DESAIN KELAS (OOP)

Aplikasi dirancang dengan memisahkan Model Data (`sinarmart.model`), Layanan & Sinkronisasi (`sinarmart.service`), Utilitas (`sinarmart.util`), dan Antarmuka Pengguna (`sinarmart.view`):

- **`sinarmart.model.Barang`**: Menyimpan atribut barang (`kode`, `nama`, `kategori`, `satuan`, `hargaBeli`, `hargaJual`, `stok`, `stokMinimum`, `aktif`), metode `cekStok()`, `kurangiStok()`, `tambahStok()`, serta peringatan `stokMenipis()` (Aturan 1, 2, dan 8).
- **`sinarmart.model.DetailTransaksi`**: Menyimpan objek `Barang`, jumlah beli, harga satuan saat transaksi, harga beli, dan kalkulasi `getSubtotal()`.
- **`sinarmart.model.Transaksi`**: Inti transaksi yang menghasilkan nomor otomatis berurutan `TRX-yyyyMMdd-NNNN` (Aturan 5), membuat `kunciIdempoten` unik (UUID), menghitung diskon 5% hanya jika subtotal `> Rp100.000` (Aturan 3), serta mengunci transaksi agar tidak dapat diubah/dihapus setelah lunas (Aturan 6).
- **`sinarmart.model.Pembayaran` (Abstrak)**:
  - **`sinarmart.model.Tunai`**: Memvalidasi nominal tunai diterima, menolak pembayaran kurang (Aturan 4), dan menghitung kembalian.
  - **`sinarmart.model.NonTunai`**: Memvalidasi pembayaran QRIS / Transfer Bank dengan kembalian `Rp0`.
- **`sinarmart.model.Shift`**: Mengelola modal awal laci kas, pencatatan waktu buka/tutup, penghitungan selisih uang fisik saat `tutupShift()`, dan penguncian shift (Aturan 9).
- **`sinarmart.util.Struk`**: Memformat nomor transaksi dan teks struk pembayaran sesuai contoh soal, serta menyimpan berkas fisik `.txt` ke folder `struk/`.
- **`sinarmart.service.AntreanKirim`**: Menyimpan transaksi lunas ke berkas lokal (`antrean_lokal.json`) berstatus `Menunggu kirim` saat offline dan mengirim ulang antrean ke server saat koneksi pulih.
- **`sinarmart.service.LayananServer`**: Simulasi layanan server dengan tombol putus/sambung koneksi, simulasi respons hilang, dan pengecekan `kunciIdempoten` untuk mencegah transaksi ganda (Bukti 1 & 2).
- **`sinarmart.service.Koneksi`**: Manajemen koneksi JDBC ke database MySQL `sinar_mart` dengan cadangan mode offline.

---

## 2. SELURUH FORM MENGGUNAKAN JFRAME FORM (NETBEANS BUILDER COMPATIBLE)

Setiap halaman antarmuka dibuat menggunakan **JFrame Form** NetBeans (`.java` berpasangan dengan `.form` XML) di package `sinarmart.view`:

1. **`FormLogin`** (`FormLogin.java` & `FormLogin.form`): Halaman masuk multi-role (`kasir`, `admin_gudang`, `pemilik`, dan `pemasok`) menggunakan hash SHA-256.
2. **`FormKasir`** (`FormKasir.java` & `FormKasir.form`): Antarmuka kasir berbasis tab yang memuat transaksi & keranjang, kalkulasi diskon otomatis, pembayaran Tunai/QRIS/Transfer, pratinjau & simpan struk `.txt`, buka/tutup shift & selisih kas, indikator & simulasi Online/Offline, simulasi respons hilang, riwayat antrean lokal, serta uji proteksi transaksi lunas.
3. **`FormGudang`** (`FormGudang.java` & `FormGudang.form`): Manajemen produk untuk Admin Gudang / Pemilik dengan validasi duplikasi kode barang, peringatan stok menipis, tambah stok masuk, ubah harga jual, penonaktifan barang (*soft delete*), serta akses ke Data Pemasok dan Penerimaan Barang.
4. **`FormPenerimaan`** (`FormPenerimaan.java` & `FormPenerimaan.form`): Pencatatan pengadaan/barang masuk (jumlah faktur, baik vs rusak), opsi pembayaran Tunai / Utang Dagang beserta jatuh tempo, serta verifikasi Pemilik (`sp_verifikasi_penerimaan`) sebelum stok bertambah.
5. **`FormPemasok`** (`FormPemasok.java` & `FormPemasok.form`): Portal & pengelolaan data master pemasok (terhubung ke tabel `pemasok` serta dapat diakses saat login sebagai peran `pemasok`).
6. **`FormRetur`** (`FormRetur.java` & `FormRetur.form`): Pengajuan retur pelanggan (validasi nomor struk & batas maksimal 2 hari sesuai Aturan 7) dan persetujuan Pemilik (barang layak jual masuk kembali ke stok; barang rusak dicatat sebagai kerugian).
7. **`FormPemilik`** (`FormPemilik.java` & `FormPemilik.form`): Dashboard Pemilik dengan filter periode (**Semua / Harian / Mingguan / Bulanan**), total penjualan, laba kotor per produk, peringatan stok menipis, serta akses penuh ke seluruh menu.

---

## 3. DATABASE (`sinar_mart.sql`)
Struktur database lengkap tersedia di berkas [sinar\_mart.sql](https://www.google.com/search?q=sinar_mart.sql) untuk diimpor ke MySQL / MariaDB (nama database: `sinar_mart`):
- **`pengguna`**: Akun login multi-role (`pemilik`, `kasir`, `admin_gudang`, `pemasok`) dengan `password_hash` SHA-256 serta relasi opsional `pemasok_id` ke tabel `pemasok`.
- **`barang`**: Data produk dengan kode unik, harga beli, harga jual, stok, stok minimum, status aktif, dan trigger audit perubahan harga (`tg_barang_au`).
- **`pemasok`**: Data master pemasok Toko Sinar Mart (`CV Tirta Makmur` dan `PT Sumber Segar`).
- **`pesanan_restok`**: Pencatatan pesanan pembelian (*Purchase Order*) ke pemasok dengan nomor PO otomatis.
- **`penerimaan` & `detail_penerimaan`**: Pencatatan faktur barang masuk, jumlah baik/rusak, pembayaran `tunai`/`utang` + jatuh tempo, serta prosedur verifikasi pemilik (`sp_verifikasi_penerimaan`).
- **`shift`**: Data shift kasir (modal awal, uang fisik, selisih, status terkunci, dan `sp_tutup_shift`).
- **`transaksi` & `detail_transaksi`**: Transaksi penjualan dengan `kunci_idempoten`, fungsi diskon (`fn_hitung_diskon`), prosedur `sp_simpan_transaksi`, trigger cek/kurangi stok (`tg_detail_transaksi_bi`, `tg_detail_transaksi_ai`), dan trigger proteksi transaksi lunas (`tg_transaksi_bd`, `tg_transaksi_bu`).
- **`retur`**: Data retur pelanggan dengan kondisi layak jual dan persetujuan pemilik.
- **`jejak_perubahan`**: Log audit perubahan harga, verifikasi penerimaan, dan penandaan duplikat.

---

## 4. AKUN PENGGUNA DEFAULT

| Username | Password | Nama Lengkap | Peran (*Role*) | Hak Akses |
| :--- | :--- | :--- | :--- | :--- |
| `kasir1` | `kasir123` | Kasir 1 | `kasir` | Buka Shift, Transaksi POS, Cetak Struk, Antrean Offline, Tutup Shift |
| `gudang1` | `gudang123` | Admin Gudang 1 | `admin_gudang` | Kelola Data Barang (cek duplikat kode), Tambah Stok, Data Pemasok, Catat Penerimaan Barang |
| `owner` | `owner123` | Pemilik Sinar Mart | `pemilik` | Semua Menu, Laporan Penjualan & Laba Kotor per Barang, Ubah Harga/Nonaktif Barang, Verifikasi Penerimaan & Retur |
| `pemasok1` | `pemasok123` | CV Tirta Makmur | `pemasok` | Portal Pemasok (`FormPemasok`) |
| `pemasok2` | `pemasok223` | PT Sumber Segar | `pemasok` | Portal Pemasok (`FormPemasok`) |

---

## 5. HASIL PENGUJIAN OTOMATIS (UNIT TEST)
Pengujian dijalankan menggunakan **JUnit 4 (`junit-4.13.2.jar` + `hamcrest-core.jar`)** pada `test/sinarmart/SinarMartTest.java` dengan hasil **10 / 10 LULUS (100.00%)**:

| No | Nama Unit Test | Kriteria Pengujian | Hasil |
| :---: | :--- | :--- | :---: |
| 1 | `test1_DiskonBukti1LebihDari100Ribu` | Belanja > Rp100.000 mendapat diskon 5% (Subtotal Rp119.000 -> Diskon Rp5.950 -> Total Rp113.050, Kembalian Rp6.950) | **LULUS** |
| 2 | `test2_BelanjaTepat100RibuTanpaDiskon` | Belanja tepat Rp100.000 tidak mendapat diskon (`diskon = 0`) | **LULUS** |
| 3 | `test3_TolakStokTidakCukup` | Transaksi ditolak (`IllegalArgumentException`) jika jumlah beli melebihi stok tersedia | **LULUS** |
| 4 | `test4_TolakNominalTunaiKurang` | Pembayaran tunai ditolak (`IllegalArgumentException`) jika nominal kurang dari total tagihan | **LULUS** |
| 5 | `test5_TolakUbahTransaksiLunas` | Transaksi lunas dikunci (`IllegalStateException`), pembatalan/perubahan item ditolak | **LULUS** |
| 6 | `test6_KirimUlangIdempotenTidakGanda` | Kirim ulang transaksi setelah simulasi respons hilang diabaikan server via `kunciIdempoten` (tetap 1 data) | **LULUS** |
| 7 | `test7_TutupShiftDanSelisihKas` | Perhitungan selisih uang fisik saat tutup shift akurat dan status shift terkunci | **LULUS** |
| 8 | `test8_PembayaranNonTunaiKembalianNol` | Pembayaran non-tunai (QRIS/Transfer) berstatus `lunas` dengan kembalian `0` | **LULUS** |
| 9 | `test9_FormatNomorDanStruk` | Format nomor `TRX-yyyyMMdd-NNNN` dan teks struk sesuai dengan contoh soal | **LULUS** |
| 10 | `test10_PeringatanStokMenipis` | Deteksi barang di bawah batas `stokMinimum` (`stokMenipis()`) berjalan akurat | **LULUS** |

---

## 6. CARA MENJALANKAN APLIKASI & PEMBAGIAN TUGAS

### Melalui Apache NetBeans IDE:
1. Nyalakan **Apache** dan **MySQL** di **XAMPP Control Panel**, lalu buat database `sinar_mart` di `http://localhost/phpmyadmin` dan impor **`sinar_mart.sql`**.
2. Buka aplikasi **Apache NetBeans IDE**, lalu pilih **File - Open Project** dan buka folder proyek **`SinarMart`**.
3. Pastikan library pada **Libraries** (`mysql-connector-j-26.7.0.jar`, `junit-4.13.2.jar`, `hamcrest-core.jar`) sudah terhubung.
4. Klik kanan `sinarmart.view.FormLogin.java` lalu pilih **Run File (`Shift + F6`)**.
5. Untuk menjalankan unit test, klik kanan `Test Packages - sinarmart - SinarMartTest.java` lalu pilih **Test File (`Ctrl + F6`)**.

### Pembagian Tugas
Proyek ini dikerjakan oleh **Akmal Alfarizqi** dengan pembagian modul pengembangan:
- **Modul Model & Aturan Bisnis (`sinarmart.model`):** `Barang`, `DetailTransaksi`, `Transaksi`, `Pembayaran`, `Tunai`, `NonTunai`, dan `Shift`.
- **Modul Layanan & Utilitas (`sinarmart.service` & `sinarmart.util`):** `Koneksi`, `AntreanKirim`, `LayananServer`, dan `Struk`.
- **Modul Antarmuka Grafis (`sinarmart.view`):** `FormLogin`, `FormKasir`, `FormGudang`, `FormPenerimaan`, `FormPemasok`, `FormRetur`, dan `FormPemilik`.
- **Modul Pengujian & Dokumentasi (`test` & GitHub):** 10 unit test JUnit (`SinarMartTest`), pengujian skenario LKPD, `README.md`, serta riwayat *commit* GitHub.