import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class FileManager {
    private static final String FILE_NAME = "laporan_analisis_hpp_bep.csv";

    public static void simpanKeCSV(ArrayList<Menu> daftarMenu, double biayaTetapBulanan, int hariKerja) {
        if (daftarMenu.isEmpty()) {
            System.out.println("\n  [ERROR] Belum ada data menu untuk diekspor.");
            return;
        }

        String waktuCetak = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        double biayaTetapHarian = biayaTetapBulanan / hariKerja;

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            // --- BAGIAN A: RINGKASAN BIAYA TETAP ---
            writer.println("LAPORAN ANALISIS HARGA POKOK PENJUALAN (HPP) & BEP");
            writer.println("Tanggal Cetak;" + waktuCetak);
            writer.println();
            writer.println("A. RINGKASAN BIAYA TETAP USAHA (FIXED COST)");
            writer.println("Keterangan;Nilai (Rp);Satuan");
            writer.printf("Total Biaya Tetap Bulanan;%.0f;per bulan%n", biayaTetapBulanan);
            writer.printf("Hari Kerja Operasional;%d;hari/bulan%n", hariKerja);
            writer.printf("Target Beban Tetap Harian;%.0f;per hari%n", biayaTetapHarian);
            writer.println();

            // --- BAGIAN B: TABEL PERBANDINGAN MENU ---
            writer.println("B. ANALISIS HARGA JUAL & TITIK IMPAS (BEP) PER MENU");
            writer.println("No;Nama Menu;Biaya Bahan (Rp);Biaya Kemasan (Rp);Total HPP (Rp);Margin (%);Harga Jual (Rp);Profit/Porsi (Rp);BEP Bulanan (Porsi);BEP Harian (Porsi)");

            double totalHppSemua = 0;
            double totalProfitSemua = 0;

            for (int i = 0; i < daftarMenu.size(); i++) {
                Menu m = daftarMenu.get(i);
                double hpp = m.hitungHPP();
                double profit = m.hitungProfitPerPorsi();
                double bepBulan = m.hitungBEPUnitBulanan(biayaTetapBulanan);
                double bepHari = 0;

                if (bepBulan > 0) {
                    bepHari = Math.ceil(bepBulan / hariKerja);
                } else {
                    bepBulan = 0;
                }

                totalHppSemua += hpp;
                totalProfitSemua += profit;

                writer.printf("%d;%s;%.0f;%.0f;%.0f;%.1f%%;%.0f;%.0f;%.0f;%.0f%n",
                        (i + 1), m.getNamaMenu().replace(";", " "),
                        m.hitungTotalBiayaBahan(), m.getBiayaKemasan(), hpp,
                        m.getTargetMargin(), m.hitungHargaJualBulat(), profit, bepBulan, bepHari);
            }

            // Baris Rata-Rata
            writer.printf(";RATA-RATA KESELURUHAN;;;%.0f;;;%.0f;;%n",
                    (totalHppSemua / daftarMenu.size()), (totalProfitSemua / daftarMenu.size()));
            writer.println();

            // --- BAGIAN C: RINCIAN BAHAN BAKU TIAP MENU ---
            writer.println("C. RINCIAN MODAL BAHAN BAKU PER MENU (BILL OF MATERIALS)");
            for (int i = 0; i < daftarMenu.size(); i++) {
                Menu m = daftarMenu.get(i);
                double hppMenu = m.hitungHPP();

                writer.printf("Menu #%d: %s (Target Margin: %.1f%%)%n",
                        (i + 1), m.getNamaMenu().replace(";", " "), m.getTargetMargin());
                writer.println("No;Nama Bahan Baku;Takaran Pakai;Satuan;Biaya Bersih/Porsi (Rp);Porsi Modal (%)");

                int noBahan = 1;
                for (BahanBaku b : m.getDaftarBahan()) {
                    double biaya = b.hitungBiayaPerPorsi();
                    double persen = (biaya / hppMenu) * 100;
                    writer.printf("%d;%s;%.1f;gr/ml;%.0f;%.1f%%%n",
                            noBahan++, b.getNama().replace(";", " "), b.getTakaranPakai(), biaya, persen);
                }

                double persenKemasan = (m.getBiayaKemasan() / hppMenu) * 100;
                writer.printf("%d;Kemasan / Cup / Packaging;1.0;pcs;%.0f;%.1f%%%n",
                        noBahan, m.getBiayaKemasan(), persenKemasan);
                writer.printf(";TOTAL HPP PER PORSI;;;%.0f;100.0%%%n%n", hppMenu);
            }

            System.out.println("\n  [OK] Laporan terstruktur berhasil diekspor ke: " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("\n  [ERROR] Gagal menyimpan file CSV: " + e.getMessage());
        }
    }
}
