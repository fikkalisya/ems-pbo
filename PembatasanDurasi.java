package ems;

/** Kebijakan: membatasi jam pemakaian per hari semua perangkat yang melebihi batas. */
public class PembatasanDurasi extends KebijakanHemat {
    private final double batasJam;

    public PembatasanDurasi(double batasJam) {
        super("Batasi pemakaian maks. " + formatJam(batasJam) + " jam/hari");
        if (!(batasJam >= 0 && batasJam <= 24)) throw new IllegalArgumentException("Batas jam harus 0 sampai 24.");
        this.batasJam = batasJam;
    }

    private static String formatJam(double j) {
        return j == Math.rint(j) ? String.valueOf((long) j) : String.valueOf(j);
    }

    public double getBatasJam() { return batasJam; }

    @Override
    public boolean berlakuUntuk(Perangkat p) { return p.getJamPerHari() > batasJam; }

    @Override
    protected double terapkan(Perangkat p, int hari) {
        return p.getDayaWatt() * batasJam * hari / 1000.0;
    }
}
