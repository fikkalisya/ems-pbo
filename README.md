# Energy Management System (EMS)
Project UAS Pemrograman Berorientasi Objek - Tema D14 (Smart Energy Consumption Management)

## Kebutuhan
- JDK 8 atau lebih baru (diuji dengan JDK 21)
- IDE NetBeans / IntelliJ IDEA / VS Code dengan Java Extension Pack

## Menjalankan
1. Buka folder `EMS_Java_Project` sebagai project Java (source di `src/`).
2. Pastikan seluruh file berada pada package `ems`.
3. Jalankan kelas `ems.MainFrame`.
4. Data disimpan otomatis pada file `data_perangkat.ser` di working directory aplikasi.

Alternatif terminal:
```bash
javac -d out src/ems/*.java
java -cp out ems.MainFrame
```

## Uji logika otomatis (opsional)
```bash
javac -cp out -d uji_out uji/UjiLogika.java
java -cp out:uji_out UjiLogika        # Windows: gunakan ; sebagai pengganti :
```

## Fitur
- Dashboard ringkasan (jumlah perangkat, estimasi energi 30 hari, perangkat paling boros)
- CRUD perangkat elektronik (Lampu, Kipas Angin, Elektronik lainnya)
- Perhitungan kWh dan estimasi biaya berdasarkan tarif input
- **Peringkat 5 perangkat dengan konsumsi tertinggi**
- **Simulasi kebijakan penghematan** (batas jam pemakaian, penggantian perangkat dengan daya lebih kecil) beserta rekomendasi
- Penyimpanan lokal menggunakan Java Serialization
- Validasi input dan penanganan exception

## Struktur kelas
- `Perangkat` (abstract) <- `Lampu`, `KipasAngin`, `Elektronik`
- `KebijakanHemat` (abstract) <- `PembatasanDurasi`, `PenggantianAlat`
- `ManajemenPerangkat`, `KalkulatorEnergi`, `SimulasiHemat`, `HasilSimulasi`, `PenyimpananData`, `MainFrame`

## Catatan batasan
Aplikasi ini merupakan simulasi estimasi, bukan pembacaan meteran listrik aktual. Tarif dimasukkan oleh pengguna (angka desimal memakai titik, tanpa pemisah ribuan). Penghitungan menggunakan daya nominal dan durasi pemakaian harian; belum memperhitungkan faktor daya, perubahan beban, pajak, biaya administrasi, atau skema tarif bertingkat.

## Anggota kelompok
Marcellino Herlambang	257006111195
Fikka Alisya Putri Taofik	257006111203
Muhammad Faiz Abdul Lathief	257006111214

