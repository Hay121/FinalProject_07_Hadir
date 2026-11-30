package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

import hadir.model.Kelas;

/**
 * Panel kiri: nama aplikasi, daftar kelas yang diampu, serta tombol Kelas baru dan Pengaturan.
 * Selama presensi berjalan daftar dikunci, supaya dosen tidak berpindah kelas di tengah sesi.
 */
public class PanelKelas extends JPanel {

    private final DefaultListModel<Kelas> model = new DefaultListModel<>();
    private final JList<Kelas> daftar = new JList<>(model);
    private final JLabel keteranganKunci = Tema.labelRedup(" ");
    private final JLabel keteranganSimpan = Tema.labelRedup(" ");
    private boolean sedangMengisi;

    public PanelKelas(Consumer<Kelas> saatDipilih, Runnable aksiKelasBaru, Runnable aksiPengaturan) {
        super(new BorderLayout());
        setBackground(Tema.SAMPING);
        setPreferredSize(new Dimension(248, 0));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS),
                BorderFactory.createEmptyBorder(20, 12, 16, 12)));
        JLabel merek = new JLabel("Hadir", new Ikon(Ikon.Bentuk.QR, 20, Tema.BIRU), JLabel.LEFT);
        merek.setFont(Tema.huruf(true, 20));
        merek.setIconTextGap(10);
        merek.setBorder(BorderFactory.createEmptyBorder(0, 8, 20, 0));
        daftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftar.setOpaque(false);
        daftar.setCellRenderer(new PenyajiKelas());
        daftar.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMengisi && daftar.getSelectedValue() != null) {
                saatDipilih.accept(daftar.getSelectedValue());
            }
        });
        JScrollPane gulir = new JScrollPane(daftar);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        add(merek, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
        add(bagianBawah(aksiKelasBaru, aksiPengaturan), BorderLayout.SOUTH);
    }

    private JPanel bagianBawah(Runnable aksiKelasBaru, Runnable aksiPengaturan) {
        JButton tombolBaru = new JButton("Kelas baru", new Ikon(Ikon.Bentuk.TAMBAH, 14, Tema.TINTA));
        tombolBaru.addActionListener(e -> aksiKelasBaru.run());
        JButton tombolPengaturan = new JButton(new Ikon(Ikon.Bentuk.PENGATURAN, 16, Tema.TINTA));
        tombolPengaturan.setToolTipText("Pengaturan");
        tombolPengaturan.putClientProperty("JButton.buttonType", "toolBarButton");
        tombolPengaturan.addActionListener(e -> aksiPengaturan.run());
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        baris.setOpaque(false);
        baris.add(tombolBaru);
        baris.add(tombolPengaturan);
        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        keteranganKunci.setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 0));
        keteranganKunci.setAlignmentX(LEFT_ALIGNMENT);
        keteranganSimpan.setBorder(BorderFactory.createEmptyBorder(10, 8, 0, 0));
        keteranganSimpan.setAlignmentX(LEFT_ALIGNMENT);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        bawah.add(keteranganKunci);
        bawah.add(baris);
        bawah.add(keteranganSimpan);
        return bawah;
    }

    public void setDaftar(List<Kelas> semua, Kelas terpilih) {
        sedangMengisi = true;
        model.clear();
        for (Kelas kelas : semua) {
            model.addElement(kelas);
        }
        daftar.setSelectedValue(terpilih, true);
        sedangMengisi = false;
    }

    /** Menunjukkan bahwa perubahan sudah sampai ke disk, supaya dosen yakin sebelum menutup aplikasi. */
    public void setKeteranganSimpan(String teks) {
        keteranganSimpan.setText(teks);
    }

    public void fokuskan() {
        daftar.requestFocusInWindow();
    }

    public void segarkan() {
        daftar.repaint();
    }

    public void setTerkunci(boolean terkunci) {
        daftar.setEnabled(!terkunci);
        keteranganKunci.setText(terkunci ? "<html><body style='width:150px'>Kelas lain bisa dipilih setelah presensi ditutup.</body></html>" : " ");
    }

    /** Satu baris kelas: nama mata kuliah tebal, lalu kode dan jumlah peserta. */
    private class PenyajiKelas extends JComponent implements ListCellRenderer<Kelas> {

        private Kelas kelas;
        private boolean terpilih;

        PenyajiKelas() {
            setPreferredSize(new Dimension(200, 62));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Kelas> list, Kelas kelas, int indeks, boolean dipilih, boolean fokus) {
            this.kelas = kelas;
            this.terpilih = dipilih;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.haluskan(g2);
            if (terpilih) {
                g2.setColor(Tema.PERMUKAAN);
                g2.fillRoundRect(0, 3, getWidth(), getHeight() - 6, 12, 12);
                g2.setColor(Tema.BIRU);
                g2.fillRoundRect(0, 15, 3, getHeight() - 30, 3, 3);
            }
            g2.setFont(Tema.huruf(true, 14));
            g2.setColor(daftar.isEnabled() || terpilih ? Tema.TINTA : Tema.REDUP);
            g2.drawString(potong(g2, kelas.getNama(), getWidth() - 24), 14, 28);
            g2.setFont(Tema.huruf(false, 12.5f));
            g2.setColor(Tema.REDUP);
            g2.drawString(kelas.getKode() + ", " + kelas.getJumlahMahasiswa() + " mahasiswa", 14, 47);
            g2.dispose();
        }

        private String potong(Graphics2D g2, String teks, int lebar) {
            if (g2.getFontMetrics().stringWidth(teks) <= lebar) {
                return teks;
            }
            int panjang = teks.length();
            while (panjang > 0 && g2.getFontMetrics().stringWidth(teks.substring(0, panjang) + "…") > lebar) {
                panjang--;
            }
            return teks.substring(0, panjang) + "…";
        }
    }
}
