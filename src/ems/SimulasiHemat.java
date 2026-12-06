package ems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Menjalankan simulasi kebijakan penghematan dan memilih rekomendasi terbaik. */
public class SimulasiHemat {

    /** Hitung tiap kebijakan secara terpisah; hasil diurutkan dari penghematan terbesar. Data asli tidak berubah. */
    public List<HasilSimulasi> jalankan(List<Perangkat> daftar, List<KebijakanHemat> kebijakan, int hari, double tarif) {
        if (hari <= 0) throw new IllegalArgumentException("Jumlah hari harus lebih dari 0.");
        if (!(tarif >= 0)) throw new IllegalArgumentException("Tarif tidak boleh negatif.");
        if (kebijakan == null || kebijakan.isEmpty()) throw new IllegalArgumentException("Pilih minimal satu kebijakan.");
        double sebelum = 0;
        for (Perangkat p : daftar) sebelum += p.hitungKWh(hari);
        List<HasilSimulasi> hasil = new ArrayList<>();
        for (KebijakanHemat k : kebijakan) {
            double sesudah = 0;
            for (Perangkat p : daftar) sesudah += k.hitung(p, hari); // polymorphism
            hasil.add(new HasilSimulasi(k.getNama(), sebelum, sesudah, tarif));
        }
        hasil.sort(new Comparator<HasilSimulasi>() {
            @Override
            public int compare(HasilSimulasi a, HasilSimulasi b) {
                return Double.compare(b.getBiayaHemat(), a.getBiayaHemat());
            }
        });
        return hasil;
    }

    /** Kebijakan dengan penghematan terbesar yang lebih dari 0; null jika tidak ada. */
    public HasilSimulasi rekomendasi(List<HasilSimulasi> hasil) {
        HasilSimulasi terbaik = null;
        for (HasilSimulasi h : hasil) {
            if (h.getKwhHemat() > 1e-9 && (terbaik == null || h.getBiayaHemat() > terbaik.getBiayaHemat())) terbaik = h;
        }
        return terbaik;
    }
}
