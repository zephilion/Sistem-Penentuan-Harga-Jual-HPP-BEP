# Sistem Penentuan Harga Jual (HPP & Break-Even Point) UMKM Kuliner

Program/Sistem berbasis konsol terminal yang dibangun menggunakan bahasa pemrograman **Java** untuk membantu para calon/pelaku UMKM menghitung Harga Pokok Penjualan (HPP), menentukan rekomendasi harga jual, serta memproyeksikan *Break-Even Point.

---

## Latar Belakang Masalah

Banyak calon/pelaku UMKM masih menentukan harga jual produk secara konvensional (perkiraan) tanpa memperhitungkan:

1. **Faktor Penyusutan Bahan Baku (*Waste/Shrinkage*):** Kehilangan berat atau volume bahan selama proses persiapan dan pengolahan (contoh: kulit dan biji buah yang terbuang saat dikupas, atau es batu yang mencair).
2. **Pemisahan Biaya Tetap (*Fixed Cost*) dan Biaya Variabel (*Variable Cost*):** Tanpa pemisahan ini, pemilik usaha tidak mengetahui target minimal penjualan harian/bulanan untuk menutup biaya operasional rutin (sewa tempat, gaji karyawan, listrik/air).

---

## Fitur Utama

* **Manajemen Biaya Tetap (*Fixed Cost*):** Mengatur beban operasional bulanan (sewa, gaji, dan utilitas) dan menghitung target beban tetap harian berdasarkan jumlah hari kerja.
* **Kalkulator Resep & HPP Presisi:** Menghitung modal bersih per porsi dari setiap bahan baku dengan mengonversi harga kemasan utuh ke takaran resep ditambah persentase penyusutan (*waste*).
* **Rekomendasi Harga Jual Ritel:** Menghitung harga jual berdasarkan margin ritel (`HPP / (1 - Margin%)`) dan membulatkannya ke kelipatan `Rp 500` terdekat agar lebih mudah untuk transaksi.
* **Analisis *Break-Even Point* (BEP):** Menampilkan tabel perbandingan seluruh menu beserta target minimal penjualan per bulan dan per hari agar usaha balik modal.
* **Simulasi Skenario Penjualan (*What-If Analysis*):** Memproyeksikan omzet kotor, total modal, estimasi laba bersih bulanan, serta status kesehatan usaha (`UNTUNG`, `IMPAS`, atau `RUGI`).
* **Ekspor Laporan Terstruktur ke CSV:** Menyimpan laporan lengkap ke `laporan_hpp_umkm.csv` (menggunakan pemisah `;` yang kompatibel langsung dengan Microsoft Excel pengaturan regional Indonesia).

---

## Struktur Proyek & Arsitektur Kelas

Pastikan seluruh berkas sumber berada di dalam satu direktori yang sama:

```text
├── App.java             # Kelas utama (entry point), antarmuka konsol bertabel, simulasi, & validasi input
├── Menu.java            # Model data menu, pengelola daftar bahan, kalkulasi HPP, harga jual, & BEP
├── BahanBaku.java       # Model data komponen bahan baku & perhitungan biaya bersih setelah penyusutan
├── FileManager.java     # Pengelola ekspor laporan 3 bagian (A, B, C) ke CSV
└── README.md            # Dokumentasi proyek
```

---

## Cara Compile & Menjalankan Program

### Prasyarat

* **Java Development Kit (JDK)** versi 8 atau lebih baru sudah terpasang di sistem.

### Langkah Eksekusi

1. Buka Terminal / Command Prompt (CMD) dan arahkan ke direktori tempat file `.java` disimpan.
2. Kompilasi seluruh berkas Java:

   ```bash
   javac *.java
   ```
3. Jalankan program utama:

   ```bash
   java App
   ```

---

## Contoh Skenario Uji Coba (Studi Kasus: Stand Jus Mangga)

Gunakan data berikut untuk menguji seluruh fitur program:

1. **Menu `[1]` Atur Biaya Tetap Usaha:**

   * Sewa Tempat: `800000` | Gaji Karyawan: `1200000` | Listrik & Air: `300000` | Hari Kerja: `22`
   * *Hasil:* Total Biaya Tetap = **Rp 2.300.000 / bulan** (Rp 88.461/ hari).

2. **Menu `[2]` Tambah Menu Baru:**

   * Nama Menu: `Jus Mangga` | Biaya Kemasan: `950` | Target Margin: `45` (%)
   * Daftar Bahan Baku:
     * **Buah Mangga:** Harga `20000`, Netto `1000` gr, Takaran `200` gr, Waste `10`% *(kulit & dll)*
     * **Gula Pasir:** Harga `18000`, Netto `1000` ml, Takaran `15` ml, Waste `0`%
     * **Susu 1 Liter:** Harga `25000`, Netto `1000` gr, Takaran `50` gr, Waste `2`%
     * **Es Batu:** Harga `10000`, Netto `5000` gr, Takaran `100` gr, Waste `10`% *(mencair)*
     * **Air Aqua:** Harga `25000`, Netto `80000` ml, Takaran `80` ml, Waste `0`%
   * *Hasil:* Total HPP = **Rp 7.140 / porsi** | Rekomendasi Harga Jual = **Rp 13.000 / porsi**.

3. **Menu `[3]` & `[4]` Analisis BEP & Simulasi Penjualan:**

   * Target BEP: **393 porsi / bulan** (minimal **18 porsi / hari**).
   * Simulasi laku `35` porsi/hari: Laba Bersih = **Rp 2.212.000,00 / bulan** (`UNTUNG`).

4. **Menu `[5]` Ekspor Laporan ke CSV:**

   * Menghasilkan berkas `laporan_hpp_umkm.csv` yang berisi ringkasan biaya tetap, tabel perbandingan menu, dan rincian kontribusi modal tiap bahan baku (*Bill of Materials*).

---

## Informasi Pengembang

Dibuat sebagai **Final Project Mata Kuliah Pemrograman Dasar**.

* **Nama:** \[Luthfi\]
* **NRP (3 Digit Terakhir):** \[016\]
* **Program Studi:** \[Sistem Informasi\]