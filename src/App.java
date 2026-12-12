import java.util.ArrayList;
import java.util.Scanner;

public class App {
    private static Scanner scanner = new Scanner(System.in);
    private static ArrayList<Menu> daftarMenu = new ArrayList<>();
    private static double biayaTetapBulanan = 3000000;
    private static int hariKerjaSebulan = 22;

    public static void main(String[] args) {
        int pilihan = 0;

        do {
            tampilkanHeader();
            System.out.println("| [1] Atur Biaya Tetap Usaha (Fixed Cost)                        |");
            System.out.println("| [2] Tambah Menu Baru & Hitung HPP                              |");
            System.out.println("| [3] Lihat Tabel Analisis Harga Jual & BEP                      |");
            System.out.println("| [4] Simulasi Skenario Penjualan                                |");
            System.out.println("| [5] Ekspor Laporan ke CSV                                      |");
            System.out.println("| [0] Keluar Program                                             |");
            System.out.println("------------------------------------------------------------------");
            System.out.print("  Pilih menu [0-5] > ");

            pilihan = bacaIntValid();

            switch (pilihan) {
                case 1:
                    aturBiayaTetap();
                    if (!konfirmasiKembali()) pilihan = 0;
                    break;
                case 2:
                    tambahMenuBaru();
                    if (!konfirmasiKembali()) pilihan = 0;
                    break;
                case 3:
                    tampilkanAnalisisMenu();
                    if (!konfirmasiKembali()) pilihan = 0;
                    break;
                case 4:
                    simulasiPenjualan();
                    if (!konfirmasiKembali()) pilihan = 0;
                    break;
                case 5:
                    FileManager.simpanKeCSV(daftarMenu, biayaTetapBulanan, hariKerjaSebulan);
                    if (!konfirmasiKembali()) pilihan = 0;
                    break;
                case 0:
                    System.out.println("\n  [INFO] Terima kasih telah menggunakan program ini.");
                    break;
                default:
                    System.out.println("\n  [!] Pilihan tidak tersedia. Masukkan angka 0 - 5.");
            }
        } while (pilihan != 0);
    }

    private static boolean konfirmasiKembali() {
        System.out.print("\n  > Kembali ke menu utama? (y/n) > ");
        String jawab = scanner.nextLine().trim().toLowerCase();
        if (!jawab.equals("y")) {
            System.out.print("\n  > (Peringatan kedua) Kembali ke menu utama? (y/n) > ");
            String keluar = scanner.nextLine().trim().toLowerCase();
            if (!keluar.equals("y")) {
                System.out.println("\n  [INFO] Terima kasih telah menggunakan program ini.");
                return false;
            }
        }
        return true;
    }

    private static void tampilkanHeader() {
        System.out.println("\n==================================================================");
        System.out.println("|             SISTEM PENENTUAN HARGA JUAL (HPP & BEP)            |");
        System.out.println("------------------------------------------------------------------");
        System.out.printf("| Biaya Tetap Aktif : Rp %,-14.0f (%2d hari kerja/bulan)    |%n",
                biayaTetapBulanan, hariKerjaSebulan);
        System.out.println("==================================================================");
    }

    private static void aturBiayaTetap() {
        System.out.println("\n==================================================================");
        System.out.println("|                 PENGATURAN BIAYA TETAP BULANAN                 |");
        System.out.println("==================================================================");
        System.out.print("  > Sewa Tempat / Bulan (Rp)              : ");
        double sewa = bacaDoubleValid();
        System.out.print("  > Total Gaji Karyawan / Bulan (Rp)      : ");
        double gaji = bacaDoubleValid();
        System.out.print("  > Listrik, Air & Internet / Bulan (Rp)  : ");
        double utilitas = bacaDoubleValid();
        System.out.print("  > Jumlah Hari Kerja dalam Sebulan       : ");
        hariKerjaSebulan = bacaIntValid();

        if (hariKerjaSebulan <= 0)
            hariKerjaSebulan = 26;
        biayaTetapBulanan = sewa + gaji + utilitas;

        System.out.println("------------------------------------------------------------------");
        System.out.printf("  [OK] Biaya Tetap Baru : Rp %,.0f/bln (Rp %,.0f/hari)%n",
                biayaTetapBulanan, (biayaTetapBulanan / hariKerjaSebulan));
    }

    private static void tambahMenuBaru() {
        System.out.println("\n------------------------------------------------------------------");
        System.out.println("|                 INPUT RESEP & HPP MENU BARU                    |");
        System.out.println("------------------------------------------------------------------");
        System.out.print("  > Nama Menu   : ");
        String namaMenu = scanner.nextLine();

        System.out.print("  > Biaya Kemasan per Porsi (Rp)          : ");
        double kemasan = bacaDoubleValid();

        System.out.print("  > Target Margin Keuntungan (%)          : ");
        double margin = bacaDoubleValid();
        if (margin >= 95) {
            System.out.println("  [!] Margin dibatasi maksimal 95% agar perhitungan realistis.");
            margin = 95;
        }

        Menu menu = new Menu(namaMenu, kemasan, margin);

        boolean tambahLagi = true;
        int nomorBahan = 1;
        while (tambahLagi) {
            System.out.println("\n  --- Bahan Baku ke-" + nomorBahan + " ---");
            System.out.print("    Nama Bahan                            : ");
            String namaBahan = scanner.nextLine();
            System.out.print("    Harga Beli per Kemasan Utuh (Rp)      : ");
            double hargaBeli = bacaDoubleValid();
            System.out.print("    Netto/Isi Kemasan Utuh (gram/ml)      : ");
            double netto = bacaDoubleValid();
            System.out.print("    Takaran Pakai per 1 Porsi (gram/ml)   : ");
            double takaran = bacaDoubleValid();
            System.out.print("    Estimasi Penyusutan / Waste (%)       : ");
            double susut = bacaDoubleValid();

            menu.tambahBahan(new BahanBaku(namaBahan, hargaBeli, netto, takaran, susut));
            nomorBahan++;

            System.out.print("  > Tambah bahan baku lain? (y/n)         : ");
            String jawab = scanner.nextLine().trim().toLowerCase();
            if (!jawab.equals("y")) {
                tambahLagi = false;
            }
        }

        daftarMenu.add(menu);

        // Menampilkan struk ringkasan rincian bahan yang baru saja diinput
        System.out.println("\n------------------------------------------------------------------");
        System.out.printf("| RINCIAN BIAYA BAHAN: %-41s |%n", potongTeks(menu.getNamaMenu().toUpperCase(), 41));
        System.out.println("+----+----------------------------+---------------+--------------+");
        System.out.println("| No | Nama Bahan                 | Takaran       | Biaya/Porsi  |");
        System.out.println("+----+----------------------------+---------------+--------------+");
        ArrayList<BahanBaku> listBahan = menu.getDaftarBahan();
        for (int i = 0; i < listBahan.size(); i++) {
            BahanBaku b = listBahan.get(i);
            System.out.printf("| %-2d | %-26s | %8.1f gr/ml| Rp %9.0f |%n",
                    (i + 1), potongTeks(b.getNama(), 26), b.getTakaranPakai(), b.hitungBiayaPerPorsi());
        }
        System.out.println("+----+----------------------------+---------------+--------------+");
        System.out.printf("| Biaya Kemasan                                   | Rp %9.0f |%n", menu.getBiayaKemasan());
        System.out.printf("| TOTAL HPP PER PORSI                             | Rp %9.0f |%n", menu.hitungHPP());
        System.out.printf("| REKOMENDASI HARGA JUAL (Margin %4.1f%%)           | Rp %9.0f |%n",
                menu.getTargetMarginPersen(), menu.hitungHargaJualBulat());
        System.out.println("+-------------------------------------------------+--------------+");
    }

    private static void tampilkanAnalisisMenu() {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [INFO] Belum ada menu terdaftar. Pilih menu [2] terlebih dahulu.");
            return;
        }

        System.out.println("\n+=========================================================================================+");
        System.out.println("|                        TABEL ANALISIS HARGA JUAL & BREAK-EVEN POINT                     |");
        System.out.println("+----+----------------------+------------+------------+------------+----------+-----------+");
        System.out.println("| No | Nama Menu            | HPP/Porsi  | Harga Jual | Profit/Pcs | BEP/Bln  | BEP/Hari  |");
        System.out.println("+----+----------------------+------------+------------+------------+----------+-----------+");

        for (int i = 0; i < daftarMenu.size(); i++) {
            Menu m = daftarMenu.get(i);
            double bepBulan = m.hitungBEPUnitBulanan(biayaTetapBulanan);
            double bepHari = Math.ceil(bepBulan / hariKerjaSebulan);

            String teksBepBln = (bepBulan < 0) ? "RUGI" : String.format("%.0f pcs", bepBulan);
            String teksBepHari = (bepBulan < 0) ? "-" : String.format("%.0f pcs", bepHari);

            System.out.printf("| %-2d | %-20s | Rp %7.0f | Rp %7.0f | Rp %7.0f | %8s | %9s |%n",
                    (i + 1),
                    potongTeks(m.getNamaMenu(), 20),
                    m.hitungHPP(),
                    m.hitungHargaJualBulat(),
                    m.hitungProfitPerPorsi(),
                    teksBepBln,
                    teksBepHari);
        }
        System.out.println("+----+----------------------+------------+------------+------------+----------+-----------+");
    }

    private static void simulasiPenjualan() {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [INFO] Belum ada menu untuk disimulasikan.");
            return;
        }

        tampilkanAnalisisMenu();
        System.out.print("\n  > Pilih nomor menu yang ingin disimulasikan : ");
        int idx = bacaIntValid() - 1;

        if (idx < 0 || idx >= daftarMenu.size()) {
            System.out.println("  [!] Nomor menu tidak valid.");
            return;
        }

        Menu m = daftarMenu.get(idx);
        System.out.print("  > Estimasi penjualan per hari (porsi)         : ");
        int terjualPerHari = bacaIntValid();

        int totalUnitBulan = terjualPerHari * hariKerjaSebulan;
        double omzetBulan = totalUnitBulan * m.hitungHargaJualBulat();
        double totalModalVariabel = totalUnitBulan * m.hitungHPP();
        double labaBersih = omzetBulan - totalModalVariabel - biayaTetapBulanan;
        String status = (labaBersih > 0) ? "UNTUNG" : (labaBersih == 0 ? "IMPAS (BEP)" : "RUGI");

        System.out.println("\n+----------------------------------------------------------------+");
        System.out.printf("| PROYEKSI BULANAN: %-44s |%n", potongTeks(m.getNamaMenu().toUpperCase(), 44));
        System.out.println("+-----------------------------------+----------------------------+");
        System.out.printf("| Volume Penjualan (%2d hari kerja)  | %,19d porsi  |%n", hariKerjaSebulan, totalUnitBulan);
        System.out.printf("| Omzet Kotor Bulanan               | Rp %,23.0f |%n", omzetBulan);
        System.out.printf("| Total Modal (Variabel + Tetap)    | Rp %,23.0f |%n", (totalModalVariabel + biayaTetapBulanan));
        System.out.println("+-----------------------------------+----------------------------+");
        System.out.printf("| ESTIMASI LABA BERSIH              | Rp %,23.0f |%n", labaBersih);
        System.out.printf("| STATUS KESEHATAN USAHA            | %-26s |%n", status);
        System.out.println("+-----------------------------------+----------------------------+");
    }

    private static String potongTeks(String teks, int maxPanjang) {
        if (teks.length() <= maxPanjang) return teks;
        return teks.substring(0, maxPanjang - 3) + "...";
    }

    private static int bacaIntValid() {
        while (true) {
            try {
                int nilai = Integer.parseInt(scanner.nextLine().trim());
                if (nilai < 0) {
                    System.out.print("  [!] Angka tidak boleh negatif. Masukkan ulang > ");
                    continue;
                }
                return nilai;
            } catch (NumberFormatException e) {
                System.out.print("  [!] Input harus bilangan bulat. Coba lagi > ");
            }
        }
    }

    private static double bacaDoubleValid() {
        while (true) {
            try {
                double nilai = Double.parseDouble(scanner.nextLine().trim());
                if (nilai < 0) {
                    System.out.print("  [!] Angka tidak boleh negatif. Masukkan ulang > ");
                    continue;
                }
                return nilai;
            } catch (NumberFormatException e) {
                System.out.print("  [!] Input harus angka (gunakan titik). Coba lagi > ");
            }
        }
    }
}
