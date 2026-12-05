package ems;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Antarmuka utama (Java Swing): Dashboard, Data Perangkat, Kalkulator & Laporan, Peringkat & Simulasi. */
public class MainFrame extends JFrame {
    private static final String TANPA_PENGGANTI = "- tidak ada -";

    private final ManajemenPerangkat manajemen = new ManajemenPerangkat();
    private final PenyimpananData penyimpanan = new PenyimpananData();
    private final KalkulatorEnergi kalkulator = new KalkulatorEnergi();
    private final SimulasiHemat simulasi = new SimulasiHemat();

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Nama", "Kategori", "Daya (W)", "Jam/Hari"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel ringkasan = new JLabel("Belum ada data perangkat.");

    // tab Kalkulator & Laporan
    private final JTextField tarifField = new JTextField("1500", 10);
    private final JSpinner hariSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));

    // tab Peringkat & Simulasi
    private final JTextField tarifSimField = new JTextField("1500", 10);
    private final JSpinner hariSimSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));
    private final JTextField batasJamField = new JTextField("", 10);
    private final JComboBox<Object> penggantiCombo = new JComboBox<>();
    private final JTextField dayaBaruField = new JTextField("", 10);
    private final JTextArea hasilSimulasi = new JTextArea(14, 55);

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    public MainFrame() {
        setTitle("Energy Management System");
        setSize(960, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        JLabel header = new JLabel("ENERGY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setBorder(BorderFactory.createEmptyBorder(18, 10, 12, 10));
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", buatDashboard());
        tabs.addTab("Data Perangkat", buatPanelPerangkat());
        tabs.addTab("Kalkulator & Laporan", buatPanelKalkulator());
        tabs.addTab("Peringkat & Simulasi", buatPanelSimulasi());
        add(tabs, BorderLayout.CENTER);
        add(new JLabel("  Simulasi estimasi konsumsi listrik - bukan alat ukur meteran aktual."), BorderLayout.SOUTH);

        muatData();
        perbaruiTabel();
        perbaruiDashboard();
    }

    // ------------------------------------------------------------------ panel
    private JPanel buatDashboard() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel judul = new JLabel("Ringkasan Penggunaan Energi");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        ringkasan.setFont(new Font("SansSerif", Font.PLAIN, 16));
        p.add(judul, BorderLayout.NORTH);
        p.add(ringkasan, BorderLayout.CENTER);
        JButton refresh = new JButton("Perbarui Ringkasan");
        refresh.addActionListener(e -> perbaruiDashboard());
        p.add(refresh, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatPanelPerangkat() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabel.setRowHeight(25);
        p.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton simpan = new JButton("Simpan Data");
        tambah.addActionListener(e -> dialogPerangkat(null));
        ubah.addActionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r < 0) { pesan("Pilih baris yang akan diubah."); return; }
            dialogPerangkat(manajemen.cari((int) model.getValueAt(r, 0)));
        });
        hapus.addActionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r < 0) { pesan("Pilih baris yang akan dihapus."); return; }
            int id = (int) model.getValueAt(r, 0);
            if (JOptionPane.showConfirmDialog(this, "Hapus perangkat terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                manajemen.hapus(id);
                simpanData();
                perbaruiTabel();
                perbaruiDashboard();
            }
        });
        simpan.addActionListener(e -> simpanData());
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(simpan);
        p.add(tombol, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatPanelKalkulator() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Periode perhitungan (hari):"), c);
        c.gridx = 1; p.add(hariSpinner, c);
        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Tarif simulasi (Rp/kWh, tanpa titik ribuan):"), c);
        c.gridx = 1; p.add(tarifField, c);
        JButton hitung = new JButton("Hitung Laporan");
        c.gridx = 1; c.gridy = 2; p.add(hitung, c);
        JTextArea hasil = new JTextArea(10, 45);
        hasil.setEditable(false);
        hasil.setFont(new Font("Monospaced", Font.PLAIN, 13));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; p.add(new JScrollPane(hasil), c);

        hitung.addActionListener(e -> {
            try {
                double tarif = parseAngka(tarifField.getText(), "Tarif");
                int hari = (int) hariSpinner.getValue();
                List<Perangkat> daftar = manajemen.getDaftar();
                double total = kalkulator.totalEnergi(daftar, hari);
                StringBuilder sb = new StringBuilder("LAPORAN ESTIMASI ENERGI\n");
                sb.append("Periode: ").append(hari).append(" hari\nTarif: ").append(rupiah.format(tarif)).append("/kWh\n\n");
                for (Perangkat d : daftar) {
                    double kwh = kalkulator.hitungKWh(d, hari);
                    sb.append(String.format("%-22s %8.2f kWh  %s%n", d.getNama(), kwh, rupiah.format(kalkulator.hitungBiaya(kwh, tarif))));
                }
                sb.append("\nTOTAL: ").append(String.format("%.2f kWh", total))
                  .append("\nESTIMASI BIAYA: ").append(rupiah.format(kalkulator.hitungBiaya(total, tarif)));
                hasil.setText(sb.toString());
            } catch (NumberFormatException ex) {
                pesan("Tarif harus berupa angka.");
            } catch (IllegalArgumentException ex) {
                pesan(ex.getMessage());
            }
        });
        return p;
    }

    private JPanel buatPanelSimulasi() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Periode (hari):"), c);
        c.gridx = 1; form.add(hariSimSpinner, c);
        c.gridx = 2; form.add(new JLabel("Tarif (Rp/kWh):"), c);
        c.gridx = 3; form.add(tarifSimField, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Kebijakan 1 - batas jam/hari (kosongkan jika tidak dipakai):"), c);
        c.gridx = 3; form.add(batasJamField, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Kebijakan 2 - ganti perangkat:"), c);
        c.gridx = 1; form.add(penggantiCombo, c);
        c.gridx = 2; form.add(new JLabel("dengan daya (W):"), c);
        c.gridx = 3; form.add(dayaBaruField, c);
        JButton jalan = new JButton("Tampilkan Peringkat & Jalankan Simulasi");
        c.gridx = 0; c.gridy = 3; c.gridwidth = 4; form.add(jalan, c);
        p.add(form, BorderLayout.NORTH);

        hasilSimulasi.setEditable(false);
        hasilSimulasi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        p.add(new JScrollPane(hasilSimulasi), BorderLayout.CENTER);
        jalan.addActionListener(e -> jalankanSimulasi());
        return p;
    }

    // ------------------------------------------------------------------ aksi
    private void jalankanSimulasi() {
        try {
            List<Perangkat> daftar = manajemen.getDaftar();
            if (daftar.isEmpty()) { pesan("Belum ada perangkat. Tambahkan data terlebih dahulu."); return; }
            int hari = (int) hariSimSpinner.getValue();
            double tarif = parseAngka(tarifSimField.getText(), "Tarif");

            StringBuilder sb = new StringBuilder();
            sb.append("PERINGKAT KONSUMSI TERTINGGI (").append(hari).append(" hari)\n");
            int no = 1;
            for (Perangkat d : kalkulator.peringkat(daftar, hari, 5)) {
                double kwh = kalkulator.hitungKWh(d, hari);
                sb.append(String.format("%d. %-20s %8.2f kWh  %s%n", no++, d.getNama(), kwh, rupiah.format(kalkulator.hitungBiaya(kwh, tarif))));
            }

            List<KebijakanHemat> kebijakan = new ArrayList<>();
            String batas = batasJamField.getText().trim();
            if (!batas.isEmpty()) kebijakan.add(new PembatasanDurasi(parseAngka(batas, "Batas jam")));
            Object pilih = penggantiCombo.getSelectedItem();
            if (pilih instanceof Perangkat) {
                kebijakan.add(new PenggantianAlat((Perangkat) pilih, parseAngka(dayaBaruField.getText(), "Daya pengganti")));
            }
            if (kebijakan.isEmpty()) {
                hasilSimulasi.setText(sb + "\nIsi minimal satu kebijakan untuk menjalankan simulasi.");
                return;
            }

            List<HasilSimulasi> hasil = simulasi.jalankan(daftar, kebijakan, hari, tarif);
            sb.append("\nSIMULASI KEBIJAKAN PENGHEMATAN\n");
            for (HasilSimulasi h : hasil) {
                sb.append(h.getNamaKebijakan()).append("\n");
                sb.append(String.format("   Sebelum: %.2f kWh | Sesudah: %.2f kWh | Hemat: %.2f kWh (%s)%n",
                        h.getKwhSebelum(), h.getKwhSesudah(), h.getKwhHemat(), rupiah.format(h.getBiayaHemat())));
            }
            HasilSimulasi rek = simulasi.rekomendasi(hasil);
            sb.append("\nREKOMENDASI: ");
            sb.append(rek == null ? "tidak ada kebijakan yang menghemat energi." : rek.getNamaKebijakan());
            hasilSimulasi.setText(sb.toString());
            hasilSimulasi.setCaretPosition(0);
        } catch (NumberFormatException ex) {
            pesan(ex.getMessage() != null && ex.getMessage().endsWith("harus berupa angka.") ? ex.getMessage() : "Input harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            pesan(ex.getMessage());
        }
    }

    private void dialogPerangkat(Perangkat lama) {
        JTextField nama = new JTextField(lama == null ? "" : lama.getNama(), 15);
        JTextField daya = new JTextField(lama == null ? "" : String.valueOf(lama.getDayaWatt()), 15);
        JTextField jam = new JTextField(lama == null ? "" : String.valueOf(lama.getJamPerHari()), 15);
        JComboBox<String> kategori = new JComboBox<>(new String[]{"Lampu", "Kipas Angin", "Elektronik Lainnya"});
        JTextField jenis = new JTextField(Elektronik.JENIS_DEFAULT, 15);
        if (lama instanceof Elektronik) {
            kategori.setSelectedItem("Elektronik Lainnya");   // perbaikan bug: jenis custom tidak ada di combo
            jenis.setText(((Elektronik) lama).getJenis());
        } else if (lama != null) {
            kategori.setSelectedItem(lama.getKategori());
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nama perangkat")); form.add(nama);
        form.add(new JLabel("Kategori")); form.add(kategori);
        form.add(new JLabel("Jenis (jika elektronik lain)")); form.add(jenis);
        form.add(new JLabel("Daya (Watt)")); form.add(daya);
        form.add(new JLabel("Jam pemakaian per hari")); form.add(jam);
        int ok = JOptionPane.showConfirmDialog(this, form, lama == null ? "Tambah Perangkat" : "Ubah Perangkat", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            int id = lama == null ? manajemen.idBerikutnya() : lama.getId();
            String k = (String) kategori.getSelectedItem();
            double w = parseAngka(daya.getText(), "Daya");
            double h = parseAngka(jam.getText(), "Jam pemakaian");
            Perangkat baru;
            if ("Lampu".equals(k)) baru = new Lampu(id, nama.getText(), w, h);
            else if ("Kipas Angin".equals(k)) baru = new KipasAngin(id, nama.getText(), w, h);
            else baru = new Elektronik(id, nama.getText(), w, h, jenis.getText());
            if (lama == null) manajemen.tambah(baru); else manajemen.ubah(id, baru);
            simpanData();
            perbaruiTabel();
            perbaruiDashboard();
        } catch (NumberFormatException ex) {
            pesan("Daya dan jam pemakaian harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            pesan(ex.getMessage());
        }
    }

    /** Parse angka desimal (titik sebagai pemisah desimal); menolak NaN/Infinity. */
    private double parseAngka(String teks, String label) {
        double v;
        try {
            v = Double.parseDouble(teks.trim());
        } catch (NumberFormatException ex) {
            throw new NumberFormatException(label + " harus berupa angka.");
        }
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new NumberFormatException(label + " harus berupa angka.");
        return v;
    }

    // ------------------------------------------------------------------ tampilan
    private void perbaruiTabel() {
        model.setRowCount(0);
        for (Perangkat d : manajemen.getDaftar()) {
            model.addRow(new Object[]{d.getId(), d.getNama(), d.getKategori(), d.getDayaWatt(), d.getJamPerHari()});
        }
        penggantiCombo.removeAllItems();
        penggantiCombo.addItem(TANPA_PENGGANTI);
        for (Perangkat d : manajemen.getDaftar()) penggantiCombo.addItem(d);
    }

    private void perbaruiDashboard() {
        List<Perangkat> daftar = manajemen.getDaftar();
        double total = kalkulator.totalEnergi(daftar, 30);
        String terboros = "-";
        if (!daftar.isEmpty()) terboros = escapeHtml(kalkulator.peringkat(daftar, 30, 1).get(0).getNama());
        ringkasan.setText("<html><h2>" + daftar.size() + " perangkat terdaftar</h2>"
                + "<p>Estimasi konsumsi seluruh perangkat selama 30 hari: <b>" + String.format("%.2f kWh", total) + "</b></p>"
                + "<p>Perangkat paling boros: <b>" + terboros + "</b></p>"
                + "<p>Tambahkan perangkat melalui tab Data Perangkat.</p></html>");
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void simpanData() {
        try {
            penyimpanan.simpan(manajemen.getDaftar());
        } catch (IOException ex) {
            pesan("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void muatData() {
        try {
            manajemen.muat(penyimpanan.baca());
        } catch (Exception ex) {
            pesan("Data belum dapat dimuat. Aplikasi akan mulai dengan data kosong.");
        }
    }

    private void pesan(String s) {
        JOptionPane.showMessageDialog(this, s, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
