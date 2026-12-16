import java.util.ArrayList;
import java.util.Scanner;

public class App {
    private static Scanner scanner = new Scanner(System.in);
    private static ArrayList<Menu> daftarMenu = new ArrayList<>();
    private static double biayaTetapBulanan = 3000000;
    private static int hariKerjaSebulan = 22;

    public static void main(String[] args) {
        int pilihan;

        do {
            tampilkanHeader();
            System.out.println("| [1] Atur Biaya Tetap Usaha (Fixed Cost)                        |");
            System.out.println("| [2] Tambah Menu Baru & Hitung HPP                              |");
            System.out.println("| [3] Lihat Tabel Analisis Harga Jual & BEP                      |");
            System.out.println("| [4] Simulasi Skenario Penjualan                                |");
            System.out.println("| [5] Ekspor Laporan ke CSV                                      |");
            System.out.println("| [0] Keluar Program                                             |");
            System.out.println("==================================================================");
            System.out.print("  Pilih menu [1-5] atau [0] untuk keluar > ");

            pilihan = (int) bacaAngka();

            if (pilihan == 0) {
                System.out.println("\n  [INFO] Terima kasih telah menggunakan program ini.");
                break;
            }

            switch (pilihan) {
                case 1:
                    aturBiayaTetap();
                break;
                case 2:
                    tambahMenuBaru();
                break;
                case 3:
                    tampilkanAnalisisMenu();
                break;
                case 4:
                    simulasiPenjualan();
                break;
                case 5:
                    FileManager.simpanKeCSV(daftarMenu, biayaTetapBulanan, hariKerjaSebulan);
                break;
                default:
                    System.out.println("\n  [!] Pilihan tidak tersedia. Masukkan angka 0 - 5.");
                    continue;
            }

            if (!konfirmasiKembali()) {
                pilihan = 0;
            }
        } while (pilihan != 0);
    }

    private static boolean konfirmasiKembali() {
        System.out.print("\n  > Tekan Enter untuk kembali ke menu utama > ");
        String jawab = scanner.nextLine().trim().toLowerCase();
        if (jawab.equals("exit") || jawab.equals("keluar")) {
            System.out.println("\n  [INFO] Terima kasih telah menggunakan program ini.");
            return false;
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
        double sewa = bacaAngka();
        System.out.print("  > Total Gaji Karyawan / Bulan (Rp)      : ");
        double gaji = bacaAngka();
        System.out.print("  > Listrik, Air & Internet / Bulan (Rp)  : ");
        double utilitas = bacaAngka();
        System.out.print("  > Jumlah Hari Kerja dalam Sebulan       : ");
        hariKerjaSebulan = (int) bacaAngka();

        if (hariKerjaSebulan <= 0) hariKerjaSebulan = 26;
        biayaTetapBulanan = sewa + gaji + utilitas;

        System.out.println("------------------------------------------------------------------");
        System.out.printf("  [UPDATED] Biaya Tetap Baru : Rp %,.0f/bln (Rp %,.0f/hari)%n",
                biayaTetapBulanan, (biayaTetapBulanan / hariKerjaSebulan));
    }

    private static void tambahMenuBaru() {
        System.out.println("\n------------------------------------------------------------------");
        System.out.println("|                 INPUT RESEP & HPP MENU BARU                    |");
        System.out.println("------------------------------------------------------------------");
        System.out.print("  > Nama Menu                             : ");
        String namaMenu = scanner.nextLine();
        System.out.print("  > Biaya Kemasan per Porsi (Rp)          : ");
        double kemasan = bacaAngka();
        System.out.print("  > Target Margin Keuntungan (%)          : ");
        double margin = bacaAngka();

        if (margin >= 95) {
            System.out.println("  [!] Margin dibatasi maksimal 95% agar perhitungan realistis.");
            margin = 95;
        }

        Menu menu = new Menu(namaMenu, kemasan, margin);
        int noBahan = 1;

        while (true) {
            System.out.println("\n  --- Bahan Baku ke-" + noBahan++ + " ---");
            System.out.print("    Nama Bahan                            : ");
            String namaBahan = scanner.nextLine();
            System.out.print("    Harga Beli per Kemasan Utuh (Rp)      : ");
            double hargaBeli = bacaAngka();
            System.out.print("    Netto/Isi Kemasan Utuh (gram/ml)      : ");
            double netto = bacaAngka();
            System.out.print("    Takaran Pakai per 1 Porsi (gram/ml)   : ");
            double takaran = bacaAngka();
            System.out.print("    Estimasi Penyusutan / Waste (%)       : ");
            double susut = bacaAngka();

            menu.tambahBahan(new BahanBaku(namaBahan, hargaBeli, netto, takaran, susut));

            System.out.print("  > Tambah bahan baku lain? (y/n)         : ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
                break;
            }
        }

        daftarMenu.add(menu);

        System.out.println("\n------------------------------------------------------------------");
        System.out.printf("| RINCIAN BIAYA BAHAN: %-41s |%n", potongTeks(menu.getNamaMenu().toUpperCase(), 41));
        System.out.println("+----+----------------------------+---------------+--------------+");
        System.out.println("| No | Nama Bahan                 | Takaran       | Biaya/Porsi  |");
        System.out.println("+----+----------------------------+---------------+--------------+");

        int no = 1;
        for (BahanBaku b : menu.getDaftarBahan()) {
            System.out.printf("| %-2d | %-26s | %8.1f gr/ml| Rp %9.0f |%n",
                    no++, potongTeks(b.getNama(), 26), b.getTakaranPakai(), b.hitungBiayaPerPorsi());
        }

        System.out.println("+----+----------------------------+---------------+--------------+");
        System.out.printf("| Biaya Kemasan                                   | Rp %9.0f |%n", menu.getBiayaKemasan());
        System.out.printf("| TOTAL HPP PER PORSI                             | Rp %9.0f |%n", menu.hitungHPP());
        System.out.printf("| REKOMENDASI HARGA JUAL (Margin %4.1f%%)           | Rp %9.0f |%n",
                menu.getTargetMargin(), menu.hitungHargaJualBulat());
        System.out.println("+-------------------------------------------------+--------------+");
    }

    private static void tampilkanAnalisisMenu() {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [ERROR] Belum ada menu terdaftar. Pilih menu [2] terlebih dahulu.");
            return;
        }

        System.out.println("\n+=========================================================================================+");
        System.out.println("|                               TABEL ANALISIS HARGA JUAL & BEP                           |");
        System.out.println("|----+----------------------+------------+------------+------------+----------+-----------|");
        System.out.println("| No | Nama Menu            | HPP/Porsi  | Harga Jual | Profit/Pcs | BEP/Bln  | BEP/Hari  |");
        System.out.println("|----+----------------------+------------+------------+------------+----------+-----------|");

        for (int i = 0; i < daftarMenu.size(); i++) {
            Menu m = daftarMenu.get(i);
            double bepBulan = m.hitungBEPUnitBulanan(biayaTetapBulanan);
            String teksBepBln = "RUGI";
            String teksBepHari = "-";

            if (bepBulan >= 0) {
                double bepHari = Math.ceil(bepBulan / hariKerjaSebulan);
                teksBepBln = String.format("%.0f pcs", bepBulan);
                teksBepHari = String.format("%.0f pcs", bepHari);
            }

            System.out.printf("| %-2d | %-20s | Rp %7.0f | Rp %7.0f | Rp %7.0f | %8s | %9s |%n",
                    (i + 1), potongTeks(m.getNamaMenu(), 20),
                    m.hitungHPP(), m.hitungHargaJualBulat(), m.hitungProfitPerPorsi(),
                    teksBepBln, teksBepHari);
        }
        System.out.println("|----+----------------------+------------+------------+------------+----------+-----------|");
    }

    private static void simulasiPenjualan() {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [ERROR] Belum ada menu untuk disimulasikan.");
            return;
        }

        tampilkanAnalisisMenu();
        System.out.print("\n  > Pilih nomor menu yang ingin disimulasikan : ");
        int idx = (int) bacaAngka() - 1;

        if (idx < 0 || idx >= daftarMenu.size()) {
            System.out.println("  [!] Nomor menu tidak valid.");
            return;
        }

        Menu m = daftarMenu.get(idx);
        System.out.print("  > Estimasi penjualan per hari (porsi)         : ");
        int terjualPerHari = (int) bacaAngka();

        int totalUnitBulan = terjualPerHari * hariKerjaSebulan;
        double omzetBulan = totalUnitBulan * m.hitungHargaJualBulat();
        double totalModal = (totalUnitBulan * m.hitungHPP()) + biayaTetapBulanan;
        double labaBersih = omzetBulan - totalModal;

        String status = "IMPAS (BEP)";
        if (labaBersih > 0) status = "UNTUNG";
        else if (labaBersih < 0) status = "RUGI";

        System.out.println("\n+----------------------------------------------------------------+");
        System.out.printf("| PROYEKSI BULANAN: %-44s |%n", potongTeks(m.getNamaMenu().toUpperCase(), 44));
        System.out.println("|-----------------------------------+----------------------------|");
        System.out.printf("| Volume Penjualan (%2d hari kerja)  | %,19d porsi  |%n", hariKerjaSebulan, totalUnitBulan);
        System.out.printf("| Omzet Kotor Bulanan               | Rp %,23.0f |%n", omzetBulan);
        System.out.printf("| Total Modal (Variabel + Tetap)    | Rp %,23.0f |%n", totalModal);
        System.out.println("|-----------------------------------+----------------------------|");
        System.out.printf("| ESTIMASI LABA BERSIH              | Rp %,23.0f |%n", labaBersih);
        System.out.printf("| STATUS KESEHATAN USAHA            | %-26s |%n", status);
        System.out.println("+-----------------------------------+----------------------------+");
    }

    private static String potongTeks(String teks, int maxPanjang) {
        if (teks.length() <= maxPanjang) return teks;
        return teks.substring(0, maxPanjang - 3) + "...";
    }

    private static double bacaAngka() {
        while (true) {
            try {
                double nilai = Double.parseDouble(scanner.nextLine().trim());
                if (nilai < 0) {
                    System.out.print("  [!] Angka tidak boleh negatif. Masukkan ulang > ");
                    continue;
                }
                return nilai;
            } catch (NumberFormatException e) {
                System.out.print("  [!] Input harus berupa angka. Coba lagi > ");
            }
        }
    }
}
