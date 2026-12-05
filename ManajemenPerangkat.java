package ems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mengelola koleksi objek Perangkat (CRUD). Perangkat bersifat aggregation: dapat berdiri sendiri. */
public class ManajemenPerangkat {
    private final List<Perangkat> daftar = new ArrayList<>();

    public List<Perangkat> getDaftar() { return Collections.unmodifiableList(daftar); }

    public void tambah(Perangkat p) {
        if (p == null) throw new IllegalArgumentException("Data perangkat kosong.");
        if (cari(p.getId()) != null) throw new IllegalArgumentException("ID sudah digunakan.");
        daftar.add(p);
    }

    public void ubah(int id, Perangkat baru) {
        int i = indexOf(id);
        if (i < 0) throw new IllegalArgumentException("Perangkat tidak ditemukan.");
        for (Perangkat p : daftar) {
            if (p.getId() == baru.getId() && p.getId() != id) throw new IllegalArgumentException("ID sudah digunakan.");
        }
        daftar.set(i, baru);
    }

    public void hapus(int id) {
        int i = indexOf(id);
        if (i < 0) throw new IllegalArgumentException("Perangkat tidak ditemukan.");
        daftar.remove(i);
    }

    public Perangkat cari(int id) {
        for (Perangkat p : daftar) if (p.getId() == id) return p;
        return null;
    }

    public int idBerikutnya() {
        int max = 0;
        for (Perangkat p : daftar) max = Math.max(max, p.getId());
        return max + 1;
    }

    private int indexOf(int id) {
        for (int i = 0; i < daftar.size(); i++) if (daftar.get(i).getId() == id) return i;
        return -1;
    }

    public void muat(List<Perangkat> data) {
        daftar.clear();
        if (data != null) daftar.addAll(data);
    }
}
