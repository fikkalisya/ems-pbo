package ems;

/** Kebijakan: mengganti satu perangkat dengan perangkat lebih hemat (daya baru lebih kecil). */
public class PenggantianAlat extends KebijakanHemat {
    private final int idSasaran;
    private final double dayaBaru;

    public PenggantianAlat(Perangkat sasaran, double dayaBaru) {
        super("Ganti " + (sasaran == null ? "?" : sasaran.getNama()) + " dengan daya " + dayaBaru + " W");
        if (sasaran == null) throw new IllegalArgumentException("Perangkat yang diganti belum dipilih.");
        if (!(dayaBaru > 0)) throw new IllegalArgumentException("Daya pengganti harus lebih dari 0.");
        this.idSasaran = sasaran.getId();
        this.dayaBaru = dayaBaru;
    }

    @Override
    public boolean berlakuUntuk(Perangkat p) { return p.getId() == idSasaran; }

    @Override
    protected double terapkan(Perangkat p, int hari) {
        return dayaBaru * p.getJamPerHari() * hari / 1000.0;
    }
}
