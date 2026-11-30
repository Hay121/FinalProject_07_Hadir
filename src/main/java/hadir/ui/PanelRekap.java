package hadir.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.penyimpanan.EksporRekap;
import hadir.teks.FormatWaktu;
import hadir.teks.Templat;

/**
 * Tab Rekap: status setiap mahasiswa di setiap pertemuan dan persentase kehadirannya.
 * Klik sebuah sel untuk mengoreksi statusnya, klik judul kolom P untuk mengubah atau menghapus
 * pertemuannya; tombol Ekspor menghasilkan CSV untuk Excel.
 */
public class PanelRekap extends JPanel {

    private static final String KARTU_TABEL = "tabel";
    private static final String KARTU_KOSONG = "kosong";

    private final ModelTabelRekap model = new ModelTabelRekap();
    private final JTable tabel = new JTable(model) {
        /** Mengisi lebar layar jika kolomnya sedikit; jika banyak pertemuan, tabel bisa digulir ke samping. */
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getPreferredSize().width < getParent().getWidth();
        }

        @Override
        protected JTableHeader createDefaultTableHeader() {
            return new JTableHeader(columnModel) {
                @Override
                public String getToolTipText(MouseEvent e) {
                    int kolom = columnAtPoint(e.getPoint());
                    return kolom >= 0 ? keteranganKolom(convertColumnIndexToModel(kolom)) : null;
                }
            };
        }
    };
    private final JLabel ringkasan = Tema.labelRedup(" ");
    private final CardLayout kartu = new CardLayout();
    private final JPanel wadah = new JPanel(kartu);
    private final PengubahStatus pengubah;
    private final Consumer<Pertemuan> aksiUbahPertemuan;
    private final Consumer<Pertemuan> aksiHapusPertemuan;
    private Kelas kelas;
    private Pertemuan pertemuanAktif;

    public PanelRekap(PengubahStatus pengubah, Consumer<Pertemuan> aksiUbahPertemuan, Consumer<Pertemuan> aksiHapusPertemuan) {
        super(new BorderLayout(0, 14));
        this.pengubah = pengubah;
        this.aksiUbahPertemuan = aksiUbahPertemuan;
        this.aksiHapusPertemuan = aksiHapusPertemuan;
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        siapkanTabel();
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        wadah.setOpaque(false);
        wadah.add(gulir, KARTU_TABEL);
        wadah.add(new LayarKosong(Ikon.Bentuk.TABEL, "Belum ada pertemuan", "Rekap muncul setelah presensi pertama dibuka di tab Presensi."), KARTU_KOSONG);
        JButton tombolEkspor = new JButton("Ekspor ke Excel", new Ikon(Ikon.Bentuk.EKSPOR, 14, Tema.TINTA));
        tombolEkspor.addActionListener(e -> ekspor());
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(ringkasan, BorderLayout.CENTER);
        atas.add(tombolEkspor, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);
        add(wadah, BorderLayout.CENTER);
    }

    /** Klik sel membuka menu status; klik judul kolom P membuka menu untuk pertemuannya. */
    private void siapkanTabel() {
        tabel.setFillsViewportHeight(true);
        tabel.setRowHeight(48);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        PenyajiJudul.pasang(tabel, model::isKolomPertemuan);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                bukaMenuStatus(e);
            }
        });
        tabel.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                bukaMenuPertemuan(e);
            }
        });
    }

    public void tampilkan(Kelas kelasBaru, Pertemuan aktif) {
        kelas = kelasBaru;
        pertemuanAktif = aktif;
        perbarui();
    }

    public void perbarui() {
        if (kelas == null) {
            return;
        }
        model.isi(kelas, pertemuanAktif);
        aturKolom();
        ringkasan.setText(teksRingkasan());
        boolean kosong = kelas.salinDaftarPertemuan().isEmpty() || kelas.getJumlahMahasiswa() == 0;
        kartu.show(wadah, kosong ? KARTU_KOSONG : KARTU_TABEL);
    }

    private void aturKolom() {
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            TableColumn kolom = tabel.getColumnModel().getColumn(i);
            if (i == 0) {
                kolom.setPreferredWidth(250);
                kolom.setCellRenderer(new PenyajiSel(PenyajiSel.Jenis.MAHASISWA));
            } else if (model.isKolomPertemuan(i)) {
                kolom.setPreferredWidth(58);
                kolom.setCellRenderer(new PenyajiSingkatan(model));
            } else {
                kolom.setPreferredWidth(200);
                kolom.setCellRenderer(new PenyajiPersen());
            }
        }
    }

    private String teksRingkasan() {
        int jumlahPertemuan = kelas.salinDaftarPertemuan().size();
        if (jumlahPertemuan == 0 || kelas.getJumlahMahasiswa() == 0) {
            return " ";
        }
        double total = 0;
        int kurang = 0;
        for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
            double persen = kelas.persenKehadiran(mahasiswa);
            total += persen;
            kurang += persen < Kelas.BATAS_KEHADIRAN ? 1 : 0;
        }
        String rataRata = Math.round(total / kelas.getJumlahMahasiswa() * 100) + "%";
        return jumlahPertemuan + " pertemuan. Rata-rata kehadiran " + rataRata + ". "
                + (kurang == 0 ? "Semua mahasiswa memenuhi batas 75%." : kurang + " mahasiswa di bawah batas 75%.");
    }

    private String keteranganKolom(int kolom) {
        if (!model.isKolomPertemuan(kolom)) {
            return null;
        }
        Pertemuan pertemuan = model.getPertemuan(kolom);
        return "<html>Pertemuan " + pertemuan.getNomor() + ", " + FormatWaktu.tanggalPanjang(pertemuan.getTanggal())
                + (pertemuan.getTopik().isEmpty() ? "" : ": " + Templat.amankanHtml(pertemuan.getTopik()))
                + "<br>Klik judul kolom untuk mengubah atau menghapus pertemuan ini.</html>";
    }

    /** Klik pada judul kolom P membuka menu untuk pertemuan itu; pertemuan yang sedang berjalan tidak bisa dihapus. */
    private void bukaMenuPertemuan(MouseEvent e) {
        int kolomTampil = tabel.getTableHeader().columnAtPoint(e.getPoint());
        int kolom = kolomTampil < 0 ? -1 : tabel.convertColumnIndexToModel(kolomTampil);
        if (!model.isKolomPertemuan(kolom)) {
            return;
        }
        Pertemuan pertemuan = model.getPertemuan(kolom);
        JPopupMenu menu = new JPopupMenu();
        JMenuItem ubah = new JMenuItem("Ubah pertemuan " + pertemuan.getNomor() + "…", new Ikon(Ikon.Bentuk.UBAH, 14, Tema.TINTA));
        ubah.addActionListener(a -> aksiUbahPertemuan.accept(pertemuan));
        JMenuItem hapus = new JMenuItem("Hapus pertemuan " + pertemuan.getNomor() + "…", new Ikon(Ikon.Bentuk.HAPUS, 14, Tema.MERAH));
        hapus.setForeground(Tema.MERAH);
        hapus.setEnabled(pertemuan != pertemuanAktif);
        hapus.addActionListener(a -> aksiHapusPertemuan.accept(pertemuan));
        menu.add(ubah);
        menu.add(hapus);
        menu.show(tabel.getTableHeader(), e.getX(), tabel.getTableHeader().getHeight());
    }

    private void bukaMenuStatus(MouseEvent e) {
        int baris = tabel.rowAtPoint(e.getPoint());
        int kolom = tabel.convertColumnIndexToModel(tabel.columnAtPoint(e.getPoint()));
        if (baris < 0 || !model.isKolomPertemuan(kolom)) {
            return;
        }
        Mahasiswa mahasiswa = model.getMahasiswa(baris);
        Pertemuan pertemuan = model.getPertemuan(kolom);
        JPopupMenu menu = new JPopupMenu();
        for (StatusKehadiran status : StatusKehadiran.values()) {
            JMenuItem pilihan = new JMenuItem(status.getLabel());
            pilihan.addActionListener(a -> pengubah.ubah(pertemuan, mahasiswa, status));
            menu.add(pilihan);
        }
        menu.show(tabel, e.getX(), e.getY());
    }

    private void ekspor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File("Rekap " + kelas.getKode() + ".csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = pemilih.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith(".csv")) {
            tujuan = new File(tujuan.getParentFile(), tujuan.getName() + ".csv");
        }
        try {
            EksporRekap.tulis(kelas, tujuan.toPath());
            JOptionPane.showMessageDialog(this, "Rekap disimpan di\n" + tujuan.getAbsolutePath(), "Ekspor selesai", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Rekap tidak bisa disimpan: " + ex.getMessage(), "Ekspor gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
