package ems;

public class Elektronik extends Perangkat {
    private static final long serialVersionUID = 1L;
    public static final String JENIS_DEFAULT = "Elektronik Lainnya";

    private String jenis;

    public Elektronik(int id, String nama, double daya, double jam, String jenis) {
        super(id, nama, daya, jam);
        this.jenis = (jenis == null || jenis.trim().isEmpty()) ? JENIS_DEFAULT : jenis.trim();
    }

    public String getJenis() { return jenis; }

    @Override
    public String getKategori() { return jenis; }
}
