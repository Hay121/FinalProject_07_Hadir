package hadir.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import hadir.galat.DataRusakException;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.penyimpanan.HasilImpor;
import hadir.penyimpanan.ImporMahasiswa;

/**
 * Tab Mahasiswa: daftar peserta kelas dengan persentase kehadirannya. Peserta bisa ditempel dari Excel,
 * diimpor dari CSV, ditambah satu per satu, diubah, dan dihapus. Ubah dan hapus dikunci selama presensi berjalan.
 */
public class PanelMahasiswa extends JPanel {

    private static final String KARTU_TABEL = "tabel";
    private static final String KARTU_KOSONG = "kosong";

    private final ModelTabelMahasiswa model = new ModelTabelMahasiswa();
    private final JTable tabel = new JTable(model);
    private final JTextField isianCari = new JTextField(20);
    private final JButton tombolHapus = new JButton("Hapus", new Ikon(Ikon.Bentuk.HAPUS, 14, Tema.TINTA));
    private final JButton tombolUbah = new JButton("Ubah", new Ikon(Ikon.Bentuk.UBAH, 14, Tema.TINTA));
    private final CardLayout kartu = new CardLayout();
    private final JPanel wadah = new JPanel(kartu);
    private final Runnable saatBerubah;
    private Kelas kelas;
    private boolean sesiBerjalan;

    public PanelMahasiswa(Runnable saatBerubah) {
        super(new BorderLayout(0, 14));
        this.saatBerubah = saatBerubah;
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(360);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(1).setCellRenderer(new PenyajiSel(PenyajiSel.Jenis.NAMA));
        tabel.getColumnModel().getColumn(2).setCellRenderer(new PenyajiPersen());
        tabel.getSelectionModel().addListSelectionListener(e -> aturTombol());
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRowCount() == 1) {
                    ubahTerpilih();
                }
            }
        });
        PenyajiJudul.pasang(tabel, kolom -> false);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        wadah.setOpaque(false);
        wadah.add(gulir, KARTU_TABEL);
        wadah.add(new LayarKosong(Ikon.Bentuk.ORANG, "Belum ada mahasiswa",
                "Tempel dua kolom NIM dan Nama dari Excel, impor berkas CSV, atau tambah satu per satu.",
                tombolTempel(), tombolImpor(), tombolTambah()), KARTU_KOSONG);
        add(susunAtas(), BorderLayout.NORTH);
        add(wadah, BorderLayout.CENTER);
    }

    private JPanel susunAtas() {
        isianCari.putClientProperty("JTextField.placeholderText", "Cari nama atau NIM");
        isianCari.getDocument().addDocumentListener(new PendengarTeks(this::perbarui));
        tombolHapus.addActionListener(e -> hapusTerpilih());
        tombolUbah.addActionListener(e -> ubahTerpilih());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolHapus);
        tombol.add(tombolUbah);
        tombol.add(tombolImpor());
        tombol.add(tombolTempel());
        tombol.add(tombolTambah());
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(isianCari, BorderLayout.WEST);
        atas.add(tombol, BorderLayout.EAST);
        return atas;
    }

    private JButton tombolImpor() {
        JButton tombol = new JButton("Impor dari CSV", new Ikon(Ikon.Bentuk.IMPOR, 14, Tema.TINTA));
        tombol.addActionListener(e -> impor());
        return tombol;
    }

    private JButton tombolTempel() {
        JButton tombol = new JButton("Tempel daftar", new Ikon(Ikon.Bentuk.TEMPEL, 14, Tema.TINTA));
        tombol.setToolTipText("Menempel banyak mahasiswa sekaligus, misalnya dua kolom yang disalin dari Excel");
        tombol.addActionListener(e -> {
            DialogTempelMahasiswa dialog = new DialogTempelMahasiswa(SwingUtilities.getWindowAncestor(this), kelas);
            if (dialog.tampilkan()) {
                saatBerubah.run();
                JOptionPane.showMessageDialog(this, ringkasanImpor(dialog.getHasil()), "Daftar ditambahkan", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return tombol;
    }

    private JButton tombolTambah() {
        JButton tombol = new JButton("Tambah mahasiswa", new Ikon(Ikon.Bentuk.TAMBAH, 14, Color.WHITE));
        Tema.jadikanTombolUtama(tombol);
        tombol.addActionListener(e -> {
            if (new DialogMahasiswa(SwingUtilities.getWindowAncestor(this), kelas, null).tampilkan()) {
                saatBerubah.run();
            }
        });
        return tombol;
    }

    private void ubahTerpilih() {
        if (tabel.getSelectedRowCount() != 1) {
            return;
        }
        Mahasiswa terpilih = model.getMahasiswa(tabel.getSelectedRow());
        if (new DialogMahasiswa(SwingUtilities.getWindowAncestor(this), kelas, terpilih).tampilkan()) {
            saatBerubah.run();
        }
    }

    public void tampilkan(Kelas kelasBaru, boolean sesiSedangBerjalan) {
        kelas = kelasBaru;
        sesiBerjalan = sesiSedangBerjalan;
        perbarui();
    }

    public void perbarui() {
        if (kelas == null) {
            return;
        }
        model.isi(kelas, isianCari.getText());
        kartu.show(wadah, kelas.getJumlahMahasiswa() == 0 ? KARTU_KOSONG : KARTU_TABEL);
        aturTombol();
    }

    /** Selama presensi berjalan peserta tidak boleh dihapus atau diganti NIM-nya, karena sesi sedang memakainya. */
    private void aturTombol() {
        tombolHapus.setEnabled(!sesiBerjalan && tabel.getSelectedRowCount() > 0);
        tombolUbah.setEnabled(!sesiBerjalan && tabel.getSelectedRowCount() == 1);
        String alasan = sesiBerjalan ? "Tutup presensi dulu untuk mengubah atau menghapus peserta." : null;
        tombolHapus.setToolTipText(alasan);
        tombolUbah.setToolTipText(alasan == null ? "Ubah NIM atau nama (klik ganda pada baris)" : alasan);
    }

    private void impor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setFileFilter(new FileNameExtensionFilter("CSV dari Excel atau Google Sheets", "csv", "txt"));
        if (pemilih.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            HasilImpor hasil = ImporMahasiswa.impor(pemilih.getSelectedFile().toPath(), kelas);
            saatBerubah.run();
            JOptionPane.showMessageDialog(this, ringkasanImpor(hasil), "Impor selesai", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | DataRusakException e) {
            JOptionPane.showMessageDialog(this, "Berkas tidak bisa diimpor.\n" + e.getMessage(), "Impor gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String ringkasanImpor(HasilImpor hasil) {
        StringBuilder teks = new StringBuilder(hasil.getJumlahDitambah() + " mahasiswa ditambahkan.");
        if (hasil.getJumlahGanda() > 0) {
            teks.append("\n").append(hasil.getJumlahGanda()).append(" sudah ada di kelas, jadi dilewati.");
        }
        List<String> masalah = hasil.getDaftarMasalah();
        for (int i = 0; i < Math.min(6, masalah.size()); i++) {
            teks.append(i == 0 ? "\n\nBaris yang dilewati:\n" : "\n").append(masalah.get(i));
        }
        if (masalah.size() > 6) {
            teks.append("\n…dan ").append(masalah.size() - 6).append(" baris lain.");
        }
        return teks.toString();
    }

    private void hapusTerpilih() {
        List<Mahasiswa> terpilih = new ArrayList<>();
        for (int baris : tabel.getSelectedRows()) {
            terpilih.add(model.getMahasiswa(baris));
        }
        String nama = terpilih.size() == 1 ? terpilih.get(0).getNama() : terpilih.size() + " mahasiswa";
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus " + nama + " dari kelas " + kelas.getNama()
                + "?\nCatatan kehadirannya tidak ikut tampil di rekap lagi.", "Hapus mahasiswa", JOptionPane.OK_CANCEL_OPTION);
        if (jawab == JOptionPane.OK_OPTION) {
            for (Mahasiswa mahasiswa : terpilih) {
                kelas.hapusMahasiswa(mahasiswa);
            }
            saatBerubah.run();
        }
    }
}
