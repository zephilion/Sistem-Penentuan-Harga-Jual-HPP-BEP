public class BahanBaku {
    private String nama;
    private double hargaBeli;
    private double nettoKemasan;
    private double takaranPakai;
    private double persenSusut;

    public BahanBaku(String nama, double hargaBeli, double nettoKemasan, double takaranPakai, double persenSusut) {
        this.nama = nama;
        this.hargaBeli = hargaBeli;
        this.nettoKemasan = nettoKemasan;
        this.takaranPakai = takaranPakai;
        this.persenSusut = persenSusut;
    }

    // Rumus menghitung biaya bahan per porsi + faktor penyusutan (waste)
    public double hitungBiayaPerPorsi() {
        if (nettoKemasan <= 0) {
            return 0;
        }
        double hargaPerGram = hargaBeli / nettoKemasan;
        double faktorSusut = 1 + (persenSusut / 100);
        return hargaPerGram * takaranPakai * faktorSusut;
    }

    public String getNama() {
        return nama;
    }

    public double getTakaranPakai() {
        return takaranPakai;
    }
}
