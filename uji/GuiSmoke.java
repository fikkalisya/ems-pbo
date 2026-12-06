import ems.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Smoke test GUI di layar virtual (Xvfb). Argumen: folder keluaran screenshot. */
public class GuiSmoke {
    static Object ambil(Object o, String f) throws Exception {
        Field x = o.getClass().getDeclaredField(f);
        x.setAccessible(true);
        return x.get(o);
    }

    static JButton cariTombol(Container c, String teks) {
        for (Component k : c.getComponents()) {
            if (k instanceof JButton && ((JButton) k).getText().startsWith(teks)) return (JButton) k;
            if (k instanceof Container) {
                JButton r = cariTombol((Container) k, teks);
                if (r != null) return r;
            }
        }
        return null;
    }

    static void foto(JFrame f, String nama, String dir) throws Exception {
        BufferedImage img = new BufferedImage(f.getWidth(), f.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        f.paint(g);
        g.dispose();
        ImageIO.write(img, "png", new File(dir, nama));
    }

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        // data awal (cwd = folder kerja sementara)
        List<Perangkat> data = new ArrayList<>();
        data.add(new KipasAngin(1, "Kipas Angin Kamar", 45, 10));
        data.add(new Lampu(2, "Lampu LED", 15, 12));
        data.add(new Elektronik(3, "Televisi", 80, 5, "Televisi"));
        data.add(new Elektronik(4, "Laptop", 65, 8, "Laptop"));
        new PenyimpananData().simpan(data);

        final MainFrame[] fr = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> { fr[0] = new MainFrame(); fr[0].setVisible(true); });
        Thread.sleep(500);
        JTabbedPane tabs = null;
        for (Component c : fr[0].getContentPane().getComponents()) if (c instanceof JTabbedPane) tabs = (JTabbedPane) c;
        final JTabbedPane t = tabs;
        boolean ok = true;

        // data dimuat dari file?
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) ambil(fr[0], "model");
        System.out.println("Baris tabel setelah muat: " + model.getRowCount());
        ok &= model.getRowCount() == 4;

        for (int i = 0; i < t.getTabCount(); i++) {
            final int idx = i;
            SwingUtilities.invokeAndWait(() -> t.setSelectedIndex(idx));
            Thread.sleep(250);
            if (i == 1) foto(fr[0], "2_data_perangkat.png", dir);
            if (i == 0) foto(fr[0], "1_dashboard.png", dir);
        }

        // tab Kalkulator: klik hitung
        SwingUtilities.invokeAndWait(() -> t.setSelectedIndex(2));
        JButton hitung = cariTombol((Container) t.getComponentAt(2), "Hitung Laporan");
        SwingUtilities.invokeAndWait(hitung::doClick);
        Thread.sleep(250);
        JTextArea hasilK = null;
        for (Component c : ((Container) ((JScrollPane) findScroll((Container) t.getComponentAt(2))).getViewport()).getComponents())
            if (c instanceof JTextArea) hasilK = (JTextArea) c;
        System.out.println("--- Laporan ---\n" + hasilK.getText());
        ok &= hasilK.getText().contains("46,50 kWh") || hasilK.getText().contains("46.50 kWh");
        ok &= !hasilK.getText().contains("\\n");
        foto(fr[0], "3_kalkulator.png", dir);

        // tab Simulasi
        SwingUtilities.invokeAndWait(() -> t.setSelectedIndex(3));
        JTextField batas = (JTextField) ambil(fr[0], "batasJamField");
        JTextField dayaBaru = (JTextField) ambil(fr[0], "dayaBaruField");
        @SuppressWarnings("unchecked")
        JComboBox<Object> combo = (JComboBox<Object>) ambil(fr[0], "penggantiCombo");
        SwingUtilities.invokeAndWait(() -> { batas.setText("6"); combo.setSelectedIndex(4); dayaBaru.setText("30"); });
        JButton jalan = cariTombol((Container) t.getComponentAt(3), "Tampilkan Peringkat");
        SwingUtilities.invokeAndWait(jalan::doClick);
        Thread.sleep(300);
        JTextArea hs = (JTextArea) ambil(fr[0], "hasilSimulasi");
        System.out.println("--- Simulasi ---\n" + hs.getText());
        ok &= hs.getText().contains("REKOMENDASI: Batasi pemakaian maks. 6 jam/hari");
        ok &= hs.getText().contains("1. Laptop");
        foto(fr[0], "4_peringkat_simulasi.png", dir);

        System.out.println(ok ? "GUI SMOKE: LULUS" : "GUI SMOKE: GAGAL");
        System.exit(ok ? 0 : 1);
    }

    static Component findScroll(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JScrollPane) return k;
            if (k instanceof Container) { Component r = findScroll((Container) k); if (r != null) return r; }
        }
        return null;
    }
}
