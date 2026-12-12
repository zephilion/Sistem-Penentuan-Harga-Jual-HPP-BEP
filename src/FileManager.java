import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class FileManager {
    private static final String FILE_NAME = "laporan_hpp_umkm.csv";

    public static void simpanKeCSV(ArrayList<Menu> daftarMenu, double biayaTetapBulanan, int hariKerjaSebulan) {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [INFO] Belum ada data menu untuk diekspor.");
            return;
        }

        LocalDateTime sekarang = LocalDateTime.now();
        DateTimeFormatter formatWaktu = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String waktuCetak = sekarang.format(formatWaktu);
        double biayaTetapHarian = biayaTetapBulanan / hariKerjaSebulan;

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            // =========================================================================
            // BAGIAN 1: KOP LAPORAN & RINGKASAN BIAYA TETAP (FIXED COST)
            // =========================================================================
            writer.println("LAPORAN ANALISIS HARGA POKOK PENJUALAN (HPP) & BREAK-EVEN POINT (BEP)");
            writer.println("Tanggal Cetak;" + waktuCetak);
            writer.println();
            writer.println("A. RINGKASAN BIAYA TETAP USAHA (FIXED COST)");
            writer.println("Keterangan;Nilai (Rp);Satuan");
            writer.printf("Total Biaya Tetap Bulanan;%.0f;per bulan%n", biayaTetapBulanan);
            writer.printf("Hari Kerja Operasional;%d;hari/bulan%n", hariKerjaSebulan);
            writer.printf("Target Beban Tetap Harian;%.0f;per hari%n", biayaTetapHarian);
            writer.println();

            // BAGIAN 2: TABEL UTAMA PERBANDINGAN MENU
            writer.println("B. ANALISIS HARGA JUAL & TITIK IMPAS (BEP) PER MENU");
            writer.println("No;Nama Menu;Biaya Bahan (Rp);Biaya Kemasan (Rp);Total HPP (Rp);Margin (%);Harga Jual (Rp);Profit/Porsi (Rp);BEP Bulanan (Porsi);BEP Harian (Porsi)");

            double totalHppSemua = 0;
            double totalProfitSemua = 0;

            for (int i = 0; i < daftarMenu.size(); i++) {
                Menu m = daftarMenu.get(i);
                double hpp = m.hitungHPP();
                double profit = m.hitungProfitPerPorsi();
                double bepBulan = m.hitungBEPUnitBulanan(biayaTetapBulanan);
                double bepHari = (bepBulan < 0) ? 0 : Math.ceil(bepBulan / hariKerjaSebulan);

                totalHppSemua += hpp;
                totalProfitSemua += profit;

                writer.printf("%d;%s;%.0f;%.0f;%.0f;%.1f%%;%.0f;%.0f;%.0f;%.0f%n",
                        (i + 1),
                        m.getNamaMenu().replace(";", " "),
                        m.hitungTotalBiayaBahan(),
                        m.getBiayaKemasan(),
                        hpp,
                        m.getTargetMarginPersen(),
                        m.hitungHargaJualBulat(),
                        profit,
                        (bepBulan < 0 ? 0 : bepBulan),
                        bepHari);
            }

            // Baris Rata-rata di bagian bawah tabel Excel
            int jumlahMenu = daftarMenu.size();
            writer.printf(";RATA-RATA KESELURUHAN;;;%.0f;;;%.0f;;%n",
                    (totalHppSemua / jumlahMenu),
                    (totalProfitSemua / jumlahMenu));
            writer.println();

            // BAGIAN 3: RINCIAN RESEP & KOMPOSISI BAHAN BAKU (BILL OF MATERIALS)
            writer.println("C. RINCIAN MODAL BAHAN BAKU PER MENU (BILL OF MATERIALS)");
            for (int i = 0; i < daftarMenu.size(); i++) {
                Menu m = daftarMenu.get(i);
                writer.printf("Menu #%d: %s (Target Margin: %.1f%%)%n",
                        (i + 1), m.getNamaMenu().replace(";", " "), m.getTargetMarginPersen());
                writer.println("No;Nama Bahan Baku;Takaran Pakai;Satuan;Biaya Bersih/Porsi (Rp);Porsi Modal (%)");

                ArrayList<BahanBaku> bahanList = m.getDaftarBahan();
                double hppMenu = m.hitungHPP();

                for (int j = 0; j < bahanList.size(); j++) {
                    BahanBaku b = bahanList.get(j);
                    double biayaBahan = b.hitungBiayaPerPorsi();
                    double kontribusiPersen = (hppMenu > 0) ? (biayaBahan / hppMenu) * 100.0 : 0;

                    writer.printf("%d;%s;%.1f;gr/ml;%.0f;%.1f%%%n",
                            (j + 1),
                            b.getNama().replace(";", " "),
                            b.getTakaranPakai(),
                            biayaBahan,
                            kontribusiPersen);
                }

                // Menambahkan baris Biaya Kemasan dan Subtotal HPP di setiap tabel resep
                double persenKemasan = (hppMenu > 0) ? (m.getBiayaKemasan() / hppMenu) * 100.0 : 0;
                writer.printf("%d;Kemasan / Cup / Packaging;1.0;pcs;%.0f;%.1f%%%n",
                        (bahanList.size() + 1), m.getBiayaKemasan(), persenKemasan);
                writer.printf(";TOTAL HPP PER PORSI;;;%.0f;100.0%%%n", hppMenu);
                writer.println();
            }

            System.out.println("\n  [OK] Laporan terstruktur berhasil diekspor ke: " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("\n  [ERROR] Gagal menyimpan file CSV: " + e.getMessage());
        }
    }

//

    private static String potongTeks(String teks, int max) {
        if (teks == null) return "";
        if (teks.length() <= max) return teks;
        return teks.substring(0, max - 2) + "..";
    }
}
