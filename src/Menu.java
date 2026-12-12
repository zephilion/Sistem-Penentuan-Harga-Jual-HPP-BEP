import java.util.ArrayList;

public class Menu {
    private String namaMenu;
    private ArrayList<BahanBaku> daftarBahan;
    private double biayaKemasan;
    private double targetMarginPersen;

    public Menu(String namaMenu, double biayaKemasan, double targetMarginPersen) {
        this.namaMenu = namaMenu;
        this.daftarBahan = new ArrayList<>();
        this.biayaKemasan = biayaKemasan;
        this.targetMarginPersen = targetMarginPersen;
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

    public double hitungHargaJualIdeal() {
        double hpp = hitungHPP();
        double marginDesimal = targetMarginPersen / 100.0;
        if (marginDesimal >= 1.0) return hpp * 2;
        return hpp / (1.0 - marginDesimal);
    }

    public double hitungHargaJualBulat() {
        double ideal = hitungHargaJualIdeal();
        return Math.ceil(ideal / 500.0) * 500.0;
    }

    public double hitungProfitPerPorsi() {
        return hitungHargaJualBulat() - hitungHPP();
    }

    public double hitungBEPUnitBulanan(double totalBiayaTetapBulanan) {
        double profitPerUnit = hitungProfitPerPorsi();
        if (profitPerUnit <= 0) return -1;
        return Math.ceil(totalBiayaTetapBulanan / profitPerUnit);
    }

    public String getNamaMenu() { return namaMenu; }
    public double getBiayaKemasan() { return biayaKemasan; }
    public double getTargetMarginPersen() { return targetMarginPersen; }
    public ArrayList<BahanBaku> getDaftarBahan() { return daftarBahan; }
}
