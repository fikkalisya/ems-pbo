import ems.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Uji logika tanpa GUI. Jalankan: java -cp out:uji_out UjiLogika */
public class UjiLogika {
    static int gagal = 0, total = 0;

    static void cek(String nama, boolean ok) {
        total++;
        if (!ok) gagal++;
        System.out.println((ok ? "[LULUS] " : "[GAGAL] ") + nama);
    }

    static boolean dekat(double a, double b) { return Math.abs(a - b) < 1e-9; }

    static boolean melempar(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    public static void main(String[] args) throws Exception {
        ManajemenPerangkat m = new ManajemenPerangkat();
        m.tambah(new KipasAngin(1, "Kipas", 45, 10));
        m.tambah(new Lampu(2, "Lampu", 15, 12));
        m.tambah(new Elektronik(3, "TV", 80, 5, "Televisi"));
        m.tambah(new Elektronik(4, "Laptop", 65, 8, "Laptop"));
        KalkulatorEnergi k = new KalkulatorEnergi();
        List<Perangkat> d = m.getDaftar();

        // perhitungan dasar (skenario uji 7, 8 dan contoh 5.2 di laporan)
        cek("Kipas 45W 10j 30h = 13,5 kWh", dekat(k.hitungKWh(d.get(0), 30), 13.5));
        cek("Biaya 13,5 kWh x 1500 = 20250", dekat(k.hitungBiaya(13.5, 1500), 20250));
        cek("Total 4 perangkat = 46,5 kWh", dekat(k.totalEnergi(d, 30), 46.5));
        cek("Total biaya = 69750", dekat(k.hitungBiaya(46.5, 1500), 69750));

        // validasi (skenario uji 2, 3, 4)
        cek("Nama kosong ditolak", melempar(() -> new Lampu(9, "  ", 10, 1)));
        cek("Daya 0 ditolak", melempar(() -> new Lampu(9, "x", 0, 1)));
        cek("Daya negatif ditolak", melempar(() -> new Lampu(9, "x", -5, 1)));
        cek("Jam 25 ditolak", melempar(() -> new Lampu(9, "x", 10, 25)));
        cek("Daya NaN ditolak", melempar(() -> new Lampu(9, "x", Double.NaN, 1)));
        cek("Hari 0 ditolak", melempar(() -> k.hitungKWh(d.get(0), 0)));
        cek("Tarif negatif ditolak", melempar(() -> k.hitungBiaya(1, -1)));
        cek("ID duplikat ditolak", melempar(() -> m.tambah(new Lampu(1, "dup", 5, 1))));

        // polymorphism
        cek("getKategori polimorfik", d.get(0).getKategori().equals("Kipas Angin") && d.get(1).getKategori().equals("Lampu")
                && d.get(2).getKategori().equals("Televisi"));

        // peringkat
        List<Perangkat> top = k.peringkat(d, 30, 3);
        cek("Peringkat 1 = Laptop (15,6)", top.get(0).getNama().equals("Laptop") && dekat(k.hitungKWh(top.get(0), 30), 15.6));
        cek("Peringkat 2 = Kipas, 3 = TV", top.get(1).getNama().equals("Kipas") && top.get(2).getNama().equals("TV"));
        cek("Peringkat dibatasi n", top.size() == 3 && k.peringkat(d, 30, 10).size() == 4);

        // simulasi
        SimulasiHemat s = new SimulasiHemat();
        List<KebijakanHemat> kb = new ArrayList<>();
        kb.add(new PembatasanDurasi(6));
        kb.add(new PenggantianAlat(d.get(3), 30));
        List<HasilSimulasi> hs = s.jalankan(d, kb, 30, 1500);
        // batas 6 jam: Kipas 8,1 + Lampu 2,7 + TV 12 + Laptop 11,7 = 34,5 -> hemat 12,0 kWh = 18000
        cek("Urutan hasil: batas jam dulu", hs.get(0).getNamaKebijakan().contains("Batasi"));
        cek("Batas 6 jam: sesudah 34,5 kWh", dekat(hs.get(0).getKwhSesudah(), 34.5));
        cek("Batas 6 jam: hemat 12 kWh = Rp18000", dekat(hs.get(0).getKwhHemat(), 12.0) && dekat(hs.get(0).getBiayaHemat(), 18000));
        // ganti Laptop 30W: 7,2 kWh -> hemat 8,4 kWh = 12600
        cek("Ganti Laptop 30W: hemat 8,4 kWh = Rp12600", dekat(hs.get(1).getKwhHemat(), 8.4) && dekat(hs.get(1).getBiayaHemat(), 12600));
        cek("Rekomendasi = batas jam", s.rekomendasi(hs) == hs.get(0));
        cek("Data asli tidak berubah setelah simulasi", dekat(k.totalEnergi(d, 30), 46.5) && dekat(d.get(3).getDayaWatt(), 65));
        cek("Batas 24 jam: tidak ada penghematan, tanpa rekomendasi", s.rekomendasi(s.jalankan(d, java.util.Arrays.<KebijakanHemat>asList(new PembatasanDurasi(24)), 30, 1500)) == null);
        cek("Batas jam 30 ditolak", melempar(() -> new PembatasanDurasi(30)));
        cek("Daya pengganti 0 ditolak", melempar(() -> new PenggantianAlat(d.get(0), 0)));
        cek("Simulasi tanpa kebijakan ditolak", melempar(() -> s.jalankan(d, new ArrayList<KebijakanHemat>(), 30, 1500)));

        // ubah / hapus
        m.ubah(3, new Elektronik(3, "TV", 100, 5, "Televisi"));
        cek("Ubah perangkat", dekat(m.cari(3).getDayaWatt(), 100));
        m.hapus(2);
        cek("Hapus perangkat", m.cari(2) == null && m.getDaftar().size() == 3);
        cek("ID berikutnya", m.idBerikutnya() == 5);

        // persistensi (skenario uji 10)
        File f = File.createTempFile("ems_uji", ".ser");
        PenyimpananData p = new PenyimpananData(f);
        p.simpan(m.getDaftar());
        ManajemenPerangkat m2 = new ManajemenPerangkat();
        m2.muat(p.baca());
        cek("Simpan lalu muat kembali", m2.getDaftar().size() == 3 && m2.cari(4).getNama().equals("Laptop")
                && m2.cari(3).getKategori().equals("Televisi") && dekat(m2.cari(3).getDayaWatt(), 100));
        f.delete();
        cek("File belum ada -> daftar kosong", new PenyimpananData(new File("/tmp/tidak_ada_ems.ser")).baca().isEmpty());

        System.out.println("\nHasil: " + (total - gagal) + "/" + total + " lulus");
        System.exit(gagal == 0 ? 0 : 1);
    }
}
