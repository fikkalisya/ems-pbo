package ems;

/**
 * Kelas abstrak kebijakan penghematan energi.
 * Subclass menentukan kapan kebijakan berlaku dan bagaimana energi dihitung ulang (polymorphism).
 * Kebijakan tidak mengubah objek Perangkat asli; hanya menghitung energi hipotetis.
 */
public abstract class KebijakanHemat {
    private final String nama;

    protected KebijakanHemat(String nama) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama kebijakan wajib diisi.");
        this.nama = nama.trim();
    }

    public String getNama() { return nama; }

    /** Apakah kebijakan berlaku untuk perangkat ini. */
    public abstract boolean berlakuUntuk(Perangkat p);

    /** Energi (kWh) perangkat setelah kebijakan diterapkan; dipanggil hanya jika berlaku. */
    protected abstract double terapkan(Perangkat p, int hari);

    /** Energi setelah kebijakan: jika tidak berlaku, energi tidak berubah. */
    public double hitung(Perangkat p, int hari) {
        return berlakuUntuk(p) ? terapkan(p, hari) : p.hitungKWh(hari);
    }
}
