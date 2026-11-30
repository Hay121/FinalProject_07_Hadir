package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.presensi.SesiPresensi;

/**
 * Tampilan selama presensi berjalan: pratinjau persis layar proyektor dan tombol kendali di kiri,
 * angka ringkasan dan daftar seluruh peserta di kanan. Klik kanan nama untuk mengisi status dari laptop.
 */
public class PanelBerjalan extends JPanel {

    private static final String[] JUDUL_ANGKA = {"Hadir", "Terlambat", "Belum hadir", "Ditolak"};
    private static final Color[] WARNA_ANGKA = {Tema.HIJAU, Tema.ORANYE, Tema.TINTA, Tema.MERAH};

    private final AksiPresensi aksi;
    private final JPanel wadahPratinjau = new JPanel(new BorderLayout());
    private final JLabel alamatPresensi = Tema.labelRedup(" ");
    private final JLabel kabarSalin = Tema.labelRedup(" ");
    private final JLabel[] angka = new JLabel[JUDUL_ANGKA.length];
    private final JTextField isianCari = new JTextField(14);
    private final JCheckBox hanyaBelumHadir = new JCheckBox("Hanya yang belum hadir");
    private final ModelTabelSesi modelTabel = new ModelTabelSesi();
    private final JTable tabel = new JTable(modelTabel);
    private final JToggleButton tombolSuara = new JToggleButton(new Ikon(Ikon.Bentuk.SUARA_MATI, 16, Tema.TINTA));
    private final JLabel keteranganLuar = new JLabel(" ");
    private final JButton tombolTerima = new JButton("Terima jaringan ini");
    private final Kartu stripLuar = new Kartu(new BorderLayout(0, 10), 16);
    private String alamatTertolak;
    private TampilanSesi tampilanAktif;
    private Kelas kelas;
    private SesiPresensi sesi;

    public PanelBerjalan(AksiPresensi aksi) {
        super(new BorderLayout(20, 0));
        this.aksi = aksi;
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        wadahPratinjau.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        JPanel kiri = new JPanel(new BorderLayout(0, 14)) {
            /** Pratinjau selebar kolom dengan rasio layar proyektor 16:9, tetapi tidak melebihi tinggi yang ada. */
            @Override
            public void doLayout() {
                int tinggi = Math.min(getWidth() * 9 / 16, Math.max(0, getHeight() - 100));
                wadahPratinjau.setPreferredSize(new Dimension(getWidth(), tinggi));
                super.doLayout();
            }
        };
        kiri.setOpaque(false);
        JPanel bawahPratinjau = new JPanel(new BorderLayout());
        bawahPratinjau.setOpaque(false);
        bawahPratinjau.add(susunKendali(), BorderLayout.NORTH);
        kiri.add(wadahPratinjau, BorderLayout.NORTH);
        kiri.add(bawahPratinjau, BorderLayout.CENTER);
        JPanel kanan = new JPanel(new BorderLayout(0, 14));
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(430, 0));
        JPanel atasKanan = new JPanel(new BorderLayout(0, 12));
        atasKanan.setOpaque(false);
        atasKanan.add(susunAngka(), BorderLayout.NORTH);
        atasKanan.add(susunStripLuar(), BorderLayout.SOUTH);
        kanan.add(atasKanan, BorderLayout.NORTH);
        kanan.add(susunTabel(), BorderLayout.CENTER);
        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
    }

    private JPanel susunKendali() {
        JButton tombolProyektor = new JButton("Tampilkan di proyektor", new Ikon(Ikon.Bentuk.LAYAR, 16, Color.WHITE));
        Tema.jadikanTombolUtama(tombolProyektor);
        tombolProyektor.setToolTipText("Membuka layar penuh di layar kedua. Tekan Esc untuk menutupnya.");
        tombolProyektor.addActionListener(e -> aksi.tampilkanProyektor());
        tombolSuara.setSelectedIcon(new Ikon(Ikon.Bentuk.SUARA, 16, Tema.BIRU));
        tombolSuara.setToolTipText("Bunyi di laptop saat presensi tercatat atau ditolak");
        tombolSuara.addActionListener(e -> aksi.aturSuara(tombolSuara.isSelected()));
        JButton tombolTutup = new JButton("Tutup presensi", new Ikon(Ikon.Bentuk.BERHENTI, 13, Tema.MERAH));
        Tema.jadikanTombolBahaya(tombolTutup);
        tombolTutup.addActionListener(e -> aksi.tutupPresensi());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolSuara);
        tombol.add(tombolTutup);
        tombol.add(tombolProyektor);
        // alamat server mendapat baris sendiri, karena alamat mode internet panjang
        JPanel baris = new JPanel(new BorderLayout(0, 10));
        baris.setOpaque(false);
        baris.add(tombol, BorderLayout.NORTH);
        baris.add(susunAlamat(), BorderLayout.CENTER);
        return baris;
    }

    private JPanel susunAlamat() {
        JButton tombolSalin = new JButton("Salin tautan", new Ikon(Ikon.Bentuk.SALIN, 14, Tema.BIRU));
        tombolSalin.putClientProperty("JButton.buttonType", "toolBarButton");
        tombolSalin.setForeground(Tema.BIRU);
        tombolSalin.setToolTipText("Untuk mencoba presensi di browser laptop ini; tautannya berlaku selama kodenya tampil.");
        tombolSalin.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(tampilanAktif.alamatQrSekarang()), null);
            kabarSalin.setText("Disalin. Berlaku sampai kode berganti.  ");
        });
        JPanel barisSalin = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barisSalin.setOpaque(false);
        barisSalin.add(kabarSalin);
        barisSalin.add(tombolSalin);
        JPanel kiri = new JPanel(new BorderLayout(12, 0));
        kiri.setOpaque(false);
        kiri.add(alamatPresensi, BorderLayout.CENTER);
        kiri.add(barisSalin, BorderLayout.EAST);
        return kiri;
    }

    /**
     * Pemberitahuan di laptop saat HP ditolak karena di luar jaringan (mode internet). Jaringan kampus bisa
     * memakai alamat keluar yang tidak terduga, jadi dosen yang menilai dan bisa menerima jaringannya.
     */
    private Kartu susunStripLuar() {
        keteranganLuar.setFont(Tema.huruf(false, 13));
        Tema.jadikanTombolUtama(tombolTerima);
        tombolTerima.addActionListener(e -> terimaJaringan());
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(tombolTerima);
        stripLuar.add(keteranganLuar, BorderLayout.CENTER);
        stripLuar.add(barisTombol, BorderLayout.SOUTH);
        stripLuar.setVisible(false);
        return stripLuar;
    }

    public void tampilkanLuarJaringan(String alamatHp, List<String> alamatLaptop) {
        alamatTertolak = alamatHp;
        keteranganLuar.setText("<html><body style='width:280px'><b>HP dari jaringan lain ditolak.</b><br>Alamat HP: " + alamatHp
                + "<br>Alamat laptop: " + String.join(", ", alamatLaptop)
                + "<br>Jika HP itu memang di WiFi kampus, terima jaringannya lalu minta mahasiswa memindai ulang.</body></html>");
        tombolTerima.setVisible(true);
        stripLuar.setVisible(true);
        revalidate();
    }

    private void terimaJaringan() {
        String blok = aksi.terimaJaringan(alamatTertolak);
        keteranganLuar.setText("<html><body style='width:280px'>Jaringan <b>" + (blok == null ? alamatTertolak : blok)
                + "</b> diterima untuk presensi ini. Minta mahasiswa itu memindai ulang kode di layar.</body></html>");
        tombolTerima.setVisible(false);
    }

    /** Empat angka dalam satu strip dengan garis pemisah tipis, supaya terbaca sebagai satu ringkasan. */
    private JPanel susunAngka() {
        Kartu strip = new Kartu(new GridLayout(1, JUDUL_ANGKA.length), 0);
        for (int i = 0; i < JUDUL_ANGKA.length; i++) {
            angka[i] = new JLabel("0");
            angka[i].setFont(Tema.huruf(true, 30));
            angka[i].setForeground(WARNA_ANGKA[i]);
            JPanel bagian = new JPanel(new BorderLayout());
            bagian.setOpaque(false);
            bagian.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, i == 0 ? 0 : 1, 0, 0, Tema.GARIS_HALUS),
                    BorderFactory.createEmptyBorder(12, 16, 12, 8)));
            bagian.add(angka[i], BorderLayout.CENTER);
            bagian.add(Tema.labelRedup(JUDUL_ANGKA[i]), BorderLayout.SOUTH);
            strip.add(bagian);
        }
        return strip;
    }

    private JPanel susunTabel() {
        isianCari.putClientProperty("JTextField.placeholderText", "Cari nama atau NIM");
        isianCari.getDocument().addDocumentListener(new PendengarTeks(this::perbarui));
        hanyaBelumHadir.setOpaque(false);
        hanyaBelumHadir.addActionListener(e -> perbarui());
        JPanel saring = new JPanel(new BorderLayout(10, 0));
        saring.setOpaque(false);
        saring.add(isianCari, BorderLayout.CENTER);
        saring.add(hanyaBelumHadir, BorderLayout.EAST);
        tabel.setFillsViewportHeight(true);
        tabel.setRowHeight(48);
        tabel.getTableHeader().setReorderingAllowed(false);
        PenyajiSel.Jenis[] jenis = {PenyajiSel.Jenis.MAHASISWA, PenyajiSel.Jenis.STATUS, PenyajiSel.Jenis.JAM};
        int[] lebar = {230, 110, 60};
        for (int i = 0; i < jenis.length; i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(new PenyajiSel(jenis[i]));
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        pasangMenuStatus();
        PenyajiJudul.pasang(tabel, kolom -> false);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(saring, BorderLayout.NORTH);
        panel.add(gulir, BorderLayout.CENTER);
        return panel;
    }

    /** Klik kanan pada nama memilih baris itu lalu membuka menu status. */
    private void pasangMenuStatus() {
        JPopupMenu menu = new JPopupMenu();
        tambahPilihan(menu, "Tandai hadir", StatusKehadiran.HADIR);
        tambahPilihan(menu, "Tandai izin", StatusKehadiran.IZIN);
        tambahPilihan(menu, "Tandai sakit", StatusKehadiran.SAKIT);
        menu.addSeparator();
        tambahPilihan(menu, "Hapus catatan", null);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int baris = tabel.rowAtPoint(e.getPoint());
                if (SwingUtilities.isRightMouseButton(e) && baris >= 0) {
                    tabel.setRowSelectionInterval(baris, baris);
                    menu.show(tabel, e.getX(), e.getY());
                }
            }
        });
    }

    private void tambahPilihan(JPopupMenu menu, String teks, StatusKehadiran status) {
        JMenuItem pilihan = new JMenuItem(teks);
        pilihan.addActionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                aksi.ubahStatus(modelTabel.getMahasiswa(baris), status);
            }
        });
        menu.add(pilihan);
    }

    public void tampilkan(Kelas kelasBaru, SesiPresensi sesiBaru, TampilanSesi tampilan, String alamat, boolean suara) {
        kelas = kelasBaru;
        sesi = sesiBaru;
        tampilanAktif = tampilan;
        wadahPratinjau.removeAll();
        wadahPratinjau.add(new KanvasProyektor(tampilan), BorderLayout.CENTER);
        wadahPratinjau.revalidate();
        kabarSalin.setText(" ");
        alamatPresensi.setText("<html>Server presensi: <b>" + alamat + "</b></html>");
        tombolSuara.setSelected(suara);
        isianCari.setText("");
        hanyaBelumHadir.setSelected(false);
        stripLuar.setVisible(false);
        perbarui();
    }

    /** Melepas pratinjau saat presensi ditutup, supaya pewaktu kanvasnya ikut berhenti. */
    public void kosongkan() {
        sesi = null;
        wadahPratinjau.removeAll();
    }

    /** Dipanggil di EDT setiap ada perubahan kehadiran. Pilihan baris dipertahankan. */
    public void perbarui() {
        if (sesi == null) {
            return;
        }
        Pertemuan pertemuan = sesi.getPertemuan();
        int tercatat = pertemuan.salinDaftarKehadiran().size();
        angka[0].setText(String.valueOf(pertemuan.hitung(StatusKehadiran.HADIR)));
        angka[1].setText(String.valueOf(pertemuan.hitung(StatusKehadiran.TERLAMBAT)));
        angka[2].setText(String.valueOf(Math.max(0, kelas.getJumlahMahasiswa() - tercatat)));
        angka[3].setText(String.valueOf(sesi.getJumlahDitolak()));
        Mahasiswa terpilih = tabel.getSelectedRow() >= 0 ? modelTabel.getMahasiswa(tabel.getSelectedRow()) : null;
        modelTabel.isi(kelas, pertemuan, isianCari.getText(), hanyaBelumHadir.isSelected());
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (modelTabel.getMahasiswa(i) == terpilih) {
                tabel.setRowSelectionInterval(i, i);
            }
        }
    }
}
