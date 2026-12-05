package ems;

import java.io.Serializable;

/** Kelas abstrak induk untuk seluruh perangkat listrik. */
public abstract class Perangkat implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nama;
    private double dayaWatt;
    private double jamPerHari;

    public Perangkat(int id, String nama, double dayaWatt, double jamPerHari) {
        setId(id);
        setNama(nama);
        setDayaWatt(dayaWatt);
        setJamPerHari(jamPerHari);
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID harus positif.");
        this.id = id;
    }

    public String getNama() { return nama; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama wajib diisi.");
        this.nama = nama.trim();
    }

    public double getDayaWatt() { return dayaWatt; }

    public void setDayaWatt(double dayaWatt) {
        if (!(dayaWatt > 0)) throw new IllegalArgumentException("Daya harus lebih dari 0.");
        this.dayaWatt = dayaWatt;
    }

    public double getJamPerHari() { return jamPerHari; }

    public void setJamPerHari(double jamPerHari) {
        if (!(jamPerHari >= 0 && jamPerHari <= 24)) throw new IllegalArgumentException("Jam pemakaian harus 0 sampai 24.");
        this.jamPerHari = jamPerHari;
    }

    /** Abstract method: setiap subclass menentukan kategorinya sendiri (polymorphism). */
    public abstract String getKategori();

    /** Energi (kWh) = daya (W) x jam per hari x jumlah hari / 1000. */
    public double hitungKWh(int jumlahHari) {
        return dayaWatt * jamPerHari * jumlahHari / 1000.0;
    }

    @Override
    public String toString() { return nama + " (" + getKategori() + ")"; }
}
