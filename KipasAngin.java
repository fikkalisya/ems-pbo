package ems;

public class KipasAngin extends Perangkat {
    private static final long serialVersionUID = 1L;

    public KipasAngin(int id, String nama, double daya, double jam) {
        super(id, nama, daya, jam);
    }

    @Override
    public String getKategori() { return "Kipas Angin"; }
}
