package ems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Perhitungan energi (kWh), biaya, dan peringkat perangkat berdasarkan konsumsi. */
public class KalkulatorEnergi {

    public double hitungKWh(Perangkat perangkat, int jumlahHari) {
        if (perangkat == null) throw new IllegalArgumentException("Perangkat belum dipilih.");
        if (jumlahHari <= 0) throw new IllegalArgumentException("Jumlah hari harus lebih dari 0.");
        return perangkat.hitungKWh(jumlahHari);
    }

    public double hitungBiaya(double energiKWh, double tarifPerKWh) {
        if (!(energiKWh >= 0) || !(tarifPerKWh >= 0)) throw new IllegalArgumentException("Nilai tidak boleh negatif.");
        return energiKWh * tarifPerKWh;
    }

    public double totalEnergi(List<Perangkat> daftar, int hari) {
        double total = 0;
        for (Perangkat p : daftar) total += hitungKWh(p, hari);
        return total;
    }

    /** Mengembalikan paling banyak n perangkat dengan konsumsi energi terbesar (urut menurun). */
    public List<Perangkat> peringkat(List<Perangkat> daftar, int hari, int n) {
        if (n <= 0) throw new IllegalArgumentException("Jumlah peringkat harus lebih dari 0.");
        final int h = hari;
        List<Perangkat> urut = new ArrayList<>(daftar);
        urut.sort(new Comparator<Perangkat>() {
            @Override
            public int compare(Perangkat a, Perangkat b) {
                return Double.compare(hitungKWh(b, h), hitungKWh(a, h));
            }
        });
        return new ArrayList<>(urut.subList(0, Math.min(n, urut.size())));
    }
}
