# Aplikasi Kasir (POS) Toko Sinar Mart

Aplikasi Point of Sale (POS) desktop berbasis Java Swing (Apache NetBeans) yang dibangun dengan pendekatan Pemrograman Berorientasi Objek (PBO) dan terintegrasi dengan database MySQL (`sinar_mart`). Aplikasi ini mendukung pencatatan transaksi kasir, validasi aturan bisnis, pencetakan struk `.txt`, pengelolaan stok dan pengadaan, retur barang, laporan pemilik, serta mekanisme sinkronisasi Offline-to-Online** yang aman dari pencatatan ganda (idempotent).

## Fitur Utama
* Autentikasi & Hak Akses 3 Peran:
  - Kasir (`FormKasir`):** Buka/tutup shift, transaksi penjualan, hitung diskon 5% otomatis (untuk belanja > Rp100.000), pembayaran Tunai/QRIS/Transfer, pratinjau & simpan struk `.txt`, serta simulasi mode Online/Offline dan kirim ulang antrean.
  - Admin Gudang (`FormGudang`, `FormPenerimaan`):** Kelola master barang, pencegahan duplikasi kode, peringatan stok menipis, pencatatan penerimaan barang masuk (baik/rusak, tunai/utang jatuh tempo).
  - Pemilik (`FormPemilik`):** Akses penuh ke seluruh menu, verifikasi penerimaan & persetujuan retur barang (`FormRetur`), pembaruan harga jual & penonaktifan barang, serta laporan penjualan berkala (Harian/Mingguan/Bulanan) dan laba kotor per barang.
* Sinkronisasi Offline-to-Online Aman:** Saat koneksi terputus, transaksi lunas tersimpan ke berkas lokal (`antrean_lokal.json`) berstatus `Menunggu kirim` dan struk tetap tercetak satu kali. Saat koneksi kembali online, antrean dikirim ulang ke `LayananServer` menggunakan `kunciIdempoten` unik sehingga tidak terjadi duplikasi transaksi.

## Prasyarat & Library
* Apache NetBeans IDE** dengan **JDK 21** (Java with Ant)
* XAMPP** (Apache & MySQL / phpMyAdmin)
* Library di folder `Libraries`:
  - `mysql-connector-j-26.7.0.jar`
  - `junit-4.13.2.jar`
  - `hamcrest-core.jar`

## Cara Menjalankan Aplikasi
1. Jalankan XAMPP Control Panel, lalu klik Start pada Apache dan MySQL.
2. Buka `http://localhost/phpmyadmin`, buat database bernama `sinar_mart`, lalu Import berkas `sinar_mart.sql`.
3. Perbarui hash password akun default di tab SQL phpMyAdmin:
   ```sql
   UPDATE pengguna SET password_hash = SHA2('pemilik_123', 256) WHERE username = 'pemilik';
   UPDATE pengguna SET password_hash = SHA2('rina_123', 256) WHERE username = 'rina';
   UPDATE pengguna SET password_hash = SHA2('admin_gudang_123', 256) WHERE username = 'admin_gudang';