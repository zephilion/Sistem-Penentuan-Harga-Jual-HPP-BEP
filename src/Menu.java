import java.util.ArrayList;

public class Menu {
    private String namaMenu;
    private ArrayList<BahanBaku> daftarBahan = new ArrayList<>();
    private double biayaKemasan;
    private double targetMargin;

    public Menu(String namaMenu, double biayaKemasan, double targetMargin) {
        this.namaMenu = namaMenu;
        this.biayaKemasan = biayaKemasan;
        this.targetMargin = targetMargin;
    }

    public void tambahBahan(BahanBaku bahan) {
        daftarBahan.add(bahan);
    }

    public double hitungTotalBiayaBahan() {
        double total = 0;
        for (BahanBaku b : daftarBahan) {
            total += b.hitungBiayaPerPorsi();
        }
        return total;
    }

    public double hitungHPP() {
        return hitungTotalBiayaBahan() + biayaKemasan;
    }

    public double hitungHargaJualBulat() {
        double hpp = hitungHPP();
        double marginDesimal = targetMargin / 100;
        double hargaIdeal = hpp / (1 - marginDesimal);
        return Math.ceil(hargaIdeal / 500) * 500;
    }

    public double hitungProfitPerPorsi() {
        return hitungHargaJualBulat() - hitungHPP();
    }

    public double hitungBEPUnitBulanan(double biayaTetapBulanan) {
        double profit = hitungProfitPerPorsi();
        if (profit <= 0) {
            return -1;
        }
        return Math.ceil(biayaTetapBulanan / profit);
    }

    public String getNamaMenu() { return namaMenu; }
    public double getBiayaKemasan() { return biayaKemasan; }
    public double getTargetMargin() { return targetMargin; }
    public ArrayList<BahanBaku> getDaftarBahan() { return daftarBahan; }
}
