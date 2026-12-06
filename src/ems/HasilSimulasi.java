package ems;

/** Menyimpan perbandingan konsumsi sebelum dan sesudah satu kebijakan (objek nilai, tidak dapat diubah). */
public class HasilSimulasi {
    private final String namaKebijakan;
    private final double kwhSebelum;
    private final double kwhSesudah;
    private final double tarif;

    public HasilSimulasi(String namaKebijakan, double kwhSebelum, double kwhSesudah, double tarif) {
        this.namaKebijakan = namaKebijakan;
        this.kwhSebelum = kwhSebelum;
        this.kwhSesudah = kwhSesudah;
        this.tarif = tarif;
    }

    public String getNamaKebijakan() { return namaKebijakan; }
    public double getKwhSebelum() { return kwhSebelum; }
    public double getKwhSesudah() { return kwhSesudah; }
    public double getKwhHemat() { return kwhSebelum - kwhSesudah; }
    public double getBiayaHemat() { return getKwhHemat() * tarif; }
}
