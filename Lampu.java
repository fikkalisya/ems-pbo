package ems;

public class Lampu extends Perangkat {
    private static final long serialVersionUID = 1L;

    public Lampu(int id, String nama, double daya, double jam) {
        super(id, nama, daya, jam);
    }

    @Override
    public String getKategori() { return "Lampu"; }
}
