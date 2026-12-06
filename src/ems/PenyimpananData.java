package ems;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/** Menyimpan dan memuat daftar perangkat ke file lokal memakai Java Object Serialization. */
public class PenyimpananData {
    private final File file;

    public PenyimpananData() { this(new File("data_perangkat.ser")); }

    public PenyimpananData(File file) { this.file = file; }

    public void simpan(List<Perangkat> daftar) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(new ArrayList<>(daftar));
        }
    }

    @SuppressWarnings("unchecked")
    public List<Perangkat> baca() throws IOException, ClassNotFoundException {
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Perangkat>) in.readObject();
        }
    }
}
