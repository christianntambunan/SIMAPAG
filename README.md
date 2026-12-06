# SIMAPAG — Sistem Informasi Manajemen Perlengkapan dan Anggota Mapagratwa

## 1. Deskripsi Aplikasi
SIMAPAG adalah aplikasi desktop berbasis Java Swing dan basis data MySQL yang dirancang untuk mengelola inventaris peralatan *outdoor*, data keanggotaan, serta sirkulasi peminjaman dan pengembalian perlengkapan pada organisasi pecinta alam **Mapagratwa**. Aplikasi ini menggantikan pencatatan manual berbasis buku log agar pemantauan stok alat, batas maksimal peminjaman per status anggota, serta perhitungan denda keterlambatan berjalan secara otomatis, akurat, dan terdokumentasi dengan baik.

## 2. Fitur Utama
- **Manajemen Inventaris Perlengkapan (CRUD + Pencarian & Pengurutan):** Tambah, ubah, hapus, cari peralatan berdasarkan nama, serta urutkan peralatan berdasarkan stok paling sedikit menggunakan ekspresi *lambda* dan `Comparator`.
- **Manajemen Data Personel Polimorfik:** Pengelolaan data `AnggotaBiasa` (batas pinjam maksimal 3 unit, denda keterlambatan Rp5.000/hari) dan `PengurusInti` (batas pinjam maksimal 10 unit, denda keterlambatan Rp2.000/hari) tanpa pemeriksaan `instanceof`.
- **Transaksi Peminjaman & Pengembalian Otomatis:** Validasi kuota pinjam dan ketersediaan stok sebelum peminjaman diproses; stok alat otomatis berkurang saat dipinjam dan bertambah kembali saat status transaksi diubah menjadi `DIKEMBALIKAN`.
- **Ekspor Laporan ke CSV (`SwingWorker`):** Ekspor data inventaris alat dan riwayat transaksi ke berkas `.csv` di *background thread* menggunakan `SwingWorker` agar antarmuka tetap responsif.

## 3. Cara Menjalankan Aplikasi
1. **Prasyarat:** Pastikan **Java Development Kit (JDK) 17** dan **XAMPP (MySQL/MariaDB)** sudah terpasang.
2. **Persiapan Basis Data:**
   - Jalankan layanan **MySQL** melalui XAMPP Control Panel.
   - Impor skrip basis data `database/simapag.sql` ke MySQL melalui XAMPP Shell atau phpMyAdmin:
```bash
mysql -u root < database/simapag.sql