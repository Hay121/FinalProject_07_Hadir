package hadir.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import hadir.galat.LuarJaringanException;
import hadir.galat.PresensiDitolakException;
import hadir.model.CaraPencatatan;
import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.penyimpanan.DataContoh;
import hadir.penyimpanan.PemindahData;
import hadir.penyimpanan.Pengaturan;
import hadir.penyimpanan.PenyimpanKelas;
import hadir.presensi.HasilPencatatan;
import hadir.presensi.PendengarSesi;
import hadir.presensi.PenyaringAsal;
import hadir.presensi.SesiPresensi;
import hadir.server.AlamatLokal;
import hadir.server.PencariAlamat;
import hadir.server.PemilikJaringan;
import hadir.server.PencariAsalLaptop;
import hadir.server.PenyediaSesi;
import hadir.server.ServerPresensi;
import hadir.server.Terowongan;
import hadir.suara.PemutarBunyi;
import hadir.teks.FormatWaktu;

/**
 * Jendela dosen. Merakit panel kelas, tiga tab, server presensi, bunyi, dan layar proyektor.
 * Kabar dari server datang lewat thread server, jadi selalu dipindah ke EDT sebelum menyentuh tampilan.
 * Perubahan data disimpan otomatis di thread penyimpan, paling lambat 1,5 detik setelah terjadi.
 */
public class JendelaUtama extends JFrame implements AksiPresensi, PenyediaSesi {

    private static final String[] JUDUL_TAB = {"Presensi", "Mahasiswa", "Rekap"};
    private static final String KARTU_TANPA_KELAS = "tanpa kelas";

    private final Path folderData;
    private final PenyimpanKelas penyimpan;
    private final Pengaturan pengaturan;
    private final ServerPresensi server = new ServerPresensi(this);
    private final PemutarBunyi bunyi = new PemutarBunyi();
    private final Terowongan terowongan;
    private final ExecutorService threadPenyimpan = Executors.newSingleThreadExecutor(tugas -> new Thread(tugas, "penyimpan-data"));
    private final Set<Kelas> perluDisimpan = new LinkedHashSet<>();
    private final Timer pewaktuSimpan = new Timer(1500, e -> simpanYangBerubah());
    private final List<Kelas> daftarKelas = new ArrayList<>();
    private final PanelKelas panelKelas;
    private final PanelPresensi panelPresensi = new PanelPresensi(this);
    private final PanelMahasiswa panelMahasiswa = new PanelMahasiswa(this::setelahDataBerubah);
    private final PanelRekap panelRekap = new PanelRekap(this::ubahStatusPertemuan, this::ubahPertemuan, this::hapusPertemuan);
    private final JLabel judulKelas = Tema.judul(" ", 24);
    private final JLabel infoKelas = Tema.labelRedup(" ");
    private final JButton tombolMenuKelas = new JButton(new Ikon(Ikon.Bentuk.LAINNYA, 18, Tema.REDUP));
    private final CardLayout kartuTab = new CardLayout();
    private final JPanel isiTab = new JPanel(kartuTab);
    private final JToggleButton[] tombolTab = new JToggleButton[JUDUL_TAB.length];
    private Kelas kelasTerpilih;
    private volatile SesiPresensi sesiAktif;
    private TampilanSesi tampilanSesi;
    private LayarProyektor layarProyektor;

    public JendelaUtama(Path folderData) {
        super("Hadir");
        this.folderData = folderData;
        penyimpan = new PenyimpanKelas(folderData);
        pengaturan = new Pengaturan(folderData);
        terowongan = new Terowongan(folderData.resolve("alat"));
        panelKelas = new PanelKelas(this::pilihKelas, this::buatKelas, this::bukaPengaturan);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setIconImages(IkonAplikasi.buat());
        setMinimumSize(new Dimension(1160, 700));
        setSize(1380, 840);
        setLocationRelativeTo(null);
        setContentPane(susunTampilan());
        pewaktuSimpan.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                tutupAplikasi();
            }
        });
    }

    private JPanel susunTampilan() {
        JButton tombolBaru = new JButton("Kelas baru", new Ikon(Ikon.Bentuk.TAMBAH, 14, Color.WHITE));
        Tema.jadikanTombolUtama(tombolBaru);
        tombolBaru.addActionListener(e -> buatKelas());
        isiTab.add(panelPresensi, JUDUL_TAB[0]);
        isiTab.add(panelMahasiswa, JUDUL_TAB[1]);
        isiTab.add(panelRekap, JUDUL_TAB[2]);
        isiTab.add(new LayarKosong(Ikon.Bentuk.TABEL, "Belum ada kelas", "Buat kelas, lalu isi daftar mahasiswanya di tab Mahasiswa.", tombolBaru),
                KARTU_TANPA_KELAS);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Tema.LATAR);
        kanan.add(susunKepala(), BorderLayout.NORTH);
        kanan.add(isiTab, BorderLayout.CENTER);
        JPanel akar = new JPanel(new BorderLayout());
        akar.add(panelKelas, BorderLayout.WEST);
        akar.add(kanan, BorderLayout.CENTER);
        return akar;
    }

    private JPanel susunKepala() {
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(judulKelas);
        teks.add(infoKelas);
        tombolMenuKelas.putClientProperty("JButton.buttonType", "toolBarButton");
        tombolMenuKelas.setToolTipText("Ubah atau hapus kelas ini");
        tombolMenuKelas.addActionListener(e -> menuKelas().show(tombolMenuKelas, 0, tombolMenuKelas.getHeight()));
        JPanel barisJudul = new JPanel(new BorderLayout(8, 0));
        barisJudul.setOpaque(false);
        barisJudul.add(teks, BorderLayout.CENTER);
        JPanel wadahMenu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        wadahMenu.setOpaque(false);
        wadahMenu.add(tombolMenuKelas);
        barisJudul.add(wadahMenu, BorderLayout.EAST);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setBackground(Tema.PERMUKAAN);
        kepala.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(18, 24, 0, 16)));
        kepala.add(barisJudul, BorderLayout.CENTER);
        kepala.add(susunTab(), BorderLayout.SOUTH);
        return kepala;
    }

    private JPanel susunTab() {
        JPanel tab = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        tab.setOpaque(false);
        tab.setBorder(BorderFactory.createEmptyBorder(10, -8, 0, 0));
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < JUDUL_TAB.length; i++) {
            final String judul = JUDUL_TAB[i];
            tombolTab[i] = new JToggleButton(judul);
            tombolTab[i].putClientProperty("JButton.buttonType", "tab");
            tombolTab[i].setFont(Tema.huruf(true, 14));
            tombolTab[i].addActionListener(e -> kartuTab.show(isiTab, judul));
            grup.add(tombolTab[i]);
            tab.add(tombolTab[i]);
        }
        tombolTab[0].setSelected(true);
        return tab;
    }

    private JPopupMenu menuKelas() {
        JMenuItem ubah = new JMenuItem("Ubah nama atau kode kelas…", new Ikon(Ikon.Bentuk.UBAH, 14, Tema.TINTA));
        ubah.addActionListener(e -> ubahKelas());
        JMenuItem hapus = new JMenuItem("Hapus kelas…", new Ikon(Ikon.Bentuk.HAPUS, 14, Tema.MERAH));
        hapus.setForeground(Tema.MERAH);
        hapus.addActionListener(e -> hapusKelas());
        // kelas yang presensinya sedang berjalan tidak boleh diganti atau dihapus dari bawah sesi
        ubah.setEnabled(sesiAktif == null);
        hapus.setEnabled(sesiAktif == null);
        JPopupMenu menu = new JPopupMenu();
        menu.add(ubah);
        menu.add(hapus);
        return menu;
    }

    private void pilihTab(int nomor) {
        tombolTab[nomor].setSelected(true);
        kartuTab.show(isiTab, JUDUL_TAB[nomor]);
    }

    /**
     * Memuat pengaturan dan kelas di latar. Data dari folder lama disalin dulu jika ada, dan saat pertama
     * kali dibuka data contoh dibuat lalu disimpan.
     */
    public void muat(Path folderLama) {
        new SwingWorker<List<Kelas>, Void>() {
            private final List<String> peringatan = new ArrayList<>();

            @Override
            protected List<Kelas> doInBackground() throws IOException {
                if (PemindahData.salinJikaPerlu(folderLama, folderData)) {
                    peringatan.add("Data dari folder lama (" + folderLama.toAbsolutePath() + ") disalin ke " + folderData.toAbsolutePath()
                            + ". Mulai sekarang data selalu disimpan di sana, dari mana pun aplikasi dijalankan.");
                }
                pengaturan.muat();
                List<Kelas> hasil = penyimpan.muatSemua();
                peringatan.addAll(pengaturan.getDaftarPeringatan());
                peringatan.addAll(penyimpan.getDaftarPeringatan());
                if (hasil.isEmpty() && peringatan.isEmpty()) {
                    hasil = DataContoh.buat();
                    for (Kelas kelas : hasil) {
                        penyimpan.simpan(kelas);
                    }
                }
                return hasil;
            }

            @Override
            protected void done() {
                selesaiMemuat(this, peringatan);
            }
        }.execute();
    }

    private void selesaiMemuat(SwingWorker<List<Kelas>, Void> pemuat, List<String> peringatan) {
        try {
            daftarKelas.addAll(pemuat.get());
        } catch (Exception e) {
            peringatan.add("Data tidak bisa dibaca: " + (e.getCause() == null ? e : e.getCause()).getMessage());
        }
        bunyi.setAktif(pengaturan.isSuaraAktif());
        muatUlangAlamat();
        panelKelas.setKeteranganSimpan("Data tersimpan otomatis.");
        if (!peringatan.isEmpty()) {
            JOptionPane.showMessageDialog(this, String.join("\n\n", peringatan), "Catatan saat membuka data", JOptionPane.INFORMATION_MESSAGE);
        }
        tampilkanDaftarKelas(daftarKelas.isEmpty() ? null : daftarKelas.get(0));
        panelKelas.fokuskan();
    }

    /** @param terpilih kelas yang ditampilkan, atau null jika belum ada kelas sama sekali */
    private void tampilkanDaftarKelas(Kelas terpilih) {
        daftarKelas.sort((a, b) -> a.getNama().compareToIgnoreCase(b.getNama()));
        panelKelas.setDaftar(daftarKelas, terpilih);
        boolean adaKelas = terpilih != null;
        for (JToggleButton tombol : tombolTab) {
            tombol.setVisible(adaKelas);
        }
        tombolMenuKelas.setVisible(adaKelas);
        if (adaKelas) {
            pilihKelas(terpilih);
            pilihTab(0);
        } else {
            kelasTerpilih = null;
            judulKelas.setText("Hadir");
            infoKelas.setText("Belum ada kelas");
            kartuTab.show(isiTab, KARTU_TANPA_KELAS);
        }
    }

    private void pilihKelas(Kelas kelas) {
        kelasTerpilih = kelas;
        perbaruiKepala();
        panelPresensi.tampilkanMulai(kelas, pengaturan.getBatasTerlambatMenit());
        panelMahasiswa.tampilkan(kelas, false);
        panelRekap.tampilkan(kelas, null);
    }

    private void perbaruiKepala() {
        judulKelas.setText(kelasTerpilih.getNama());
        infoKelas.setText(kelasTerpilih.getKode() + ", " + kelasTerpilih.getJumlahMahasiswa() + " mahasiswa, "
                + kelasTerpilih.salinDaftarPertemuan().size() + " pertemuan");
    }

    private void buatKelas() {
        DialogKelas dialog = new DialogKelas(this, daftarKelas, null);
        if (dialog.tampilkan()) {
            Kelas kelas = dialog.getHasil();
            daftarKelas.add(kelas);
            tampilkanDaftarKelas(kelas);
            tandaiBerubah(kelas);
            pilihTab(1);
        }
    }

    /** Jika kodenya diganti, berkas baru disimpan dulu baru berkas lama dihapus, supaya data tidak pernah hilang. */
    private void ubahKelas() {
        Kelas kelas = kelasTerpilih;
        String kodeLama = kelas.getKode();
        if (!new DialogKelas(this, daftarKelas, kelas).tampilkan()) {
            return;
        }
        if (!kodeLama.equals(kelas.getKode())) {
            threadPenyimpan.execute(() -> {
                simpanSatu(kelas);
                hapusBerkas(kodeLama);
            });
        }
        daftarKelas.sort((a, b) -> a.getNama().compareToIgnoreCase(b.getNama()));
        panelKelas.setDaftar(daftarKelas, kelas);
        perbaruiKepala();
        tandaiBerubah(kelas);
    }

    private void hapusKelas() {
        Kelas kelas = kelasTerpilih;
        String pesan = "Hapus kelas " + kelas.getNama() + " (" + kelas.getKode() + ")?\n\n" + kelas.getJumlahMahasiswa()
                + " mahasiswa dan " + kelas.salinDaftarPertemuan().size() + " pertemuan beserta seluruh kehadirannya ikut terhapus.\n"
                + "Tindakan ini tidak bisa dibatalkan.";
        Object[] pilihan = {"Hapus kelas", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this, pesan, "Hapus kelas", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, pilihan, pilihan[1]);
        if (jawab != 0) {
            return;
        }
        daftarKelas.remove(kelas);
        perluDisimpan.remove(kelas);
        String kode = kelas.getKode();
        threadPenyimpan.execute(() -> hapusBerkas(kode));
        tampilkanDaftarKelas(daftarKelas.isEmpty() ? null : daftarKelas.get(0));
    }

    private void bukaPengaturan() {
        if (new DialogPengaturan(this, pengaturan, folderData, sesiAktif != null).tampilkan()) {
            bunyi.setAktif(pengaturan.isSuaraAktif());
            simpanPengaturan();
            if (sesiAktif == null && kelasTerpilih != null) {
                panelPresensi.tampilkanMulai(kelasTerpilih, pengaturan.getBatasTerlambatMenit());
            }
        }
    }

    @Override
    public SesiPresensi sesiAktif() {
        return sesiAktif;
    }

    @Override
    public void muatUlangAlamat() {
        panelPresensi.isiAlamat(PencariAlamat.cari(), pengaturan.getAlamatTerpilih());
    }

    @Override
    public void mulaiPresensi(String topik, LocalTime jamMulai, int batasTerlambatMenit, AlamatLokal alamat) {
        // pertemuan baru dibuat setelah jalurnya siap, supaya jalur yang gagal tidak meninggalkan pertemuan kosong
        siapkanJalur(alamat, () -> kelasTerpilih.buatPertemuan(LocalDate.now(), jamMulai, topik, batasTerlambatMenit));
    }

    @Override
    public void bukaLagiPresensi(Pertemuan pertemuan, AlamatLokal alamat) {
        siapkanJalur(alamat, () -> pertemuan);
    }

    private void siapkanJalur(AlamatLokal alamat, Supplier<Pertemuan> pembuatPertemuan) {
        try {
            server.nyalakan(pengaturan.getPort(), alamat.isLewatInternet());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Server presensi tidak bisa dinyalakan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        pengaturan.setAlamatTerpilih(alamat.getAlamat());
        if (alamat.isLewatInternet()) {
            bukaJalurInternet(pembuatPertemuan);
        } else {
            jalankanSesi(pembuatPertemuan.get(), "http://" + alamat.getAlamat() + ":" + server.getPort(), null,
                    "HP harus memakai WiFi yang sama dengan laptop dosen.");
        }
    }

    /** Membuka terowongan di thread latar sambil menampilkan dialog menunggu yang bisa dibatalkan. */
    private void bukaJalurInternet(Supplier<Pertemuan> pembuatPertemuan) {
        PembukaJalur pekerja = new PembukaJalur(pembuatPertemuan);
        pekerja.dialog = new DialogMenunggu(this, "Menyiapkan jalur internet", () -> pekerja.cancel(true));
        pekerja.execute();
        // dialog modal: baris ini baru selesai setelah pekerja menutup dialognya di done()
        pekerja.dialog.setVisible(true);
    }

    /** Hasilnya penyaring jaringan, atau null jika pembatasan mati atau alamat laptop tidak didapat. */
    private class PembukaJalur extends SwingWorker<PenyaringAsal, String> {

        private final Supplier<Pertemuan> pembuatPertemuan;
        private DialogMenunggu dialog;
        private String alamatPublik;

        PembukaJalur(Supplier<Pertemuan> pembuatPertemuan) {
            this.pembuatPertemuan = pembuatPertemuan;
        }

        @Override
        protected PenyaringAsal doInBackground() throws IOException, InterruptedException {
            alamatPublik = terowongan.buka(server.getPort(), this::publish);
            if (!pengaturan.isBatasiJaringan()) {
                return null;
            }
            publish("Memeriksa alamat internet laptop…");
            List<String> asalLaptop = PencariAsalLaptop.cari(alamatPublik);
            publish("Memeriksa pemilik jaringan kampus…");
            return asalLaptop.isEmpty() ? null : new PenyaringAsal(asalLaptop, new PemilikJaringan());
        }

        @Override
        protected void process(List<String> daftarKabar) {
            dialog.setKabar(daftarKabar.get(daftarKabar.size() - 1));
        }

        @Override
        protected void done() {
            dialog.dispose();
            try {
                mulaiSesiInternet(pembuatPertemuan.get(), alamatPublik, get());
            } catch (CancellationException e) {
                batalkanJalur(null);
            } catch (ExecutionException e) {
                batalkanJalur(e.getCause().getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** @param penyaring penyaring jaringan, atau null jika presensi tidak dibatasi jaringan */
    private void mulaiSesiInternet(Pertemuan pertemuan, String alamatPublik, PenyaringAsal penyaring) {
        jalankanSesi(pertemuan, alamatPublik, penyaring,
                penyaring != null ? "HP harus memakai WiFi kampus, bukan data seluler." : "HP harus tersambung ke internet.");
        if (pengaturan.isBatasiJaringan() && penyaring == null) {
            JOptionPane.showMessageDialog(this, "Alamat internet laptop tidak bisa dipastikan, jadi pembatasan jaringan dimatikan "
                    + "untuk presensi ini.\nHP dari jaringan mana pun bisa presensi selama memegang kode QR yang masih berlaku.",
                    "Pembatasan jaringan tidak aktif", JOptionPane.WARNING_MESSAGE);
        } else if (penyaring != null && !penyaring.isPemilikDiketahui()) {
            JOptionPane.showMessageDialog(this, "Pemilik jaringan kampus tidak bisa diperiksa, jadi hanya HP dengan alamat yang mirip "
                    + "laptop yang diterima otomatis.\nJika HP kampus tertolak, tekan Terima jaringan ini di laptop.",
                    "Pemeriksaan jaringan terbatas", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** @param pesan penyebab kegagalan, atau null jika dibatalkan dosen */
    private void batalkanJalur(String pesan) {
        terowongan.tutup();
        server.matikan();
        if (pesan != null) {
            JOptionPane.showMessageDialog(this, pesan, "Jalur internet tidak bisa dibuka", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void jalankanSesi(Pertemuan pertemuan, String alamatServer, PenyaringAsal penyaring, String petunjukJaringan) {
        SesiPresensi sesi = new SesiPresensi(kelasTerpilih, pertemuan, pengaturan.getLamaKodeDetik(), Clock.systemDefaultZone());
        sesi.setPenyaringAsal(penyaring);
        sesi.tambahPendengar(new PendengarJendela());
        String info = "Pertemuan " + pertemuan.getNomor() + (pertemuan.getTopik().isEmpty() ? "" : ", " + pertemuan.getTopik());
        tampilanSesi = new TampilanSesi(kelasTerpilih.getNama(), info, sesi.getLamaKodeMs(), petunjukJaringan,
                () -> alamatServer + "/h/" + sesi.kodeSekarang());
        sesiAktif = sesi;
        perbaruiHitungan();
        panelPresensi.tampilkanBerjalan(kelasTerpilih, sesi, tampilanSesi, alamatServer, pengaturan.isSuaraAktif());
        panelKelas.setTerkunci(true);
        panelMahasiswa.tampilkan(kelasTerpilih, true);
        panelRekap.tampilkan(kelasTerpilih, pertemuan);
        simpanPengaturan();
        tandaiBerubah(kelasTerpilih);
        perbaruiKepala();
        pilihTab(0);
    }

    @Override
    public void tampilkanProyektor() {
        if (layarProyektor == null || !layarProyektor.isDisplayable()) {
            layarProyektor = new LayarProyektor(tampilanSesi);
        }
        layarProyektor.setVisible(true);
        layarProyektor.toFront();
    }

    @Override
    public void tutupPresensi() {
        Pertemuan pertemuan = sesiAktif.getPertemuan();
        int hadir = pertemuan.hitung(StatusKehadiran.HADIR) + pertemuan.hitung(StatusKehadiran.TERLAMBAT);
        int belum = kelasTerpilih.getJumlahMahasiswa() - pertemuan.salinDaftarKehadiran().size();
        String pesan = "Tutup presensi pertemuan " + pertemuan.getNomor() + "?\n\n" + hadir + " mahasiswa hadir."
                + (belum > 0 ? "\n" + belum + " mahasiswa yang belum hadir akan tercatat Alpa." : "")
                + "\n\nJika tertutup tidak sengaja, presensi hari ini bisa dibuka lagi dari Riwayat pertemuan.";
        if (JOptionPane.showConfirmDialog(this, pesan, "Tutup presensi", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            akhiriSesi();
        }
    }

    /** Layar proyektor dibiarkan terbuka menampilkan hasil akhir; dosen menutupnya dengan Esc. */
    private void akhiriSesi() {
        sesiAktif.tutup();
        sesiAktif = null;
        terowongan.tutup();
        server.matikan();
        tampilanSesi.tandaiDitutup();
        panelKelas.setTerkunci(false);
        panelKelas.segarkan();
        panelPresensi.tampilkanMulai(kelasTerpilih, pengaturan.getBatasTerlambatMenit());
        panelMahasiswa.tampilkan(kelasTerpilih, false);
        panelRekap.tampilkan(kelasTerpilih, null);
        tandaiBerubah(kelasTerpilih);
    }

    @Override
    public void aturSuara(boolean aktif) {
        bunyi.setAktif(aktif);
        pengaturan.setSuaraAktif(aktif);
        simpanPengaturan();
    }

    @Override
    public String terimaJaringan(String alamatHp) {
        return sesiAktif == null ? null : sesiAktif.terimaJaringan(alamatHp);
    }

    @Override
    public void ubahStatus(Mahasiswa mahasiswa, StatusKehadiran status) {
        if (status == null) {
            sesiAktif.hapusCatatan(mahasiswa);
        } else {
            sesiAktif.catatManual(mahasiswa, status);
        }
    }

    /** Koreksi dari tab Rekap. Pertemuan yang sedang berjalan diubah lewat sesinya, supaya proyektor ikut berubah. */
    private void ubahStatusPertemuan(Pertemuan pertemuan, Mahasiswa mahasiswa, StatusKehadiran status) {
        SesiPresensi sesi = sesiAktif;
        if (sesi != null && sesi.getPertemuan() == pertemuan) {
            ubahStatus(mahasiswa, status == StatusKehadiran.ALPA ? null : status);
            return;
        }
        if (status == StatusKehadiran.ALPA) {
            pertemuan.hapusCatatan(mahasiswa.getKunci());
        } else {
            Kehadiran lama = pertemuan.getKehadiran(mahasiswa.getKunci());
            LocalDateTime waktu = lama != null ? lama.getWaktu() : LocalDateTime.of(pertemuan.getTanggal(), pertemuan.getJamMulai());
            pertemuan.catat(new Kehadiran(mahasiswa.getKunci(), status, waktu, CaraPencatatan.MANUAL));
        }
        setelahDataBerubah();
    }

    @Override
    public void ubahPertemuan(Pertemuan pertemuan) {
        if (new DialogPertemuan(this, pertemuan).tampilkan()) {
            setelahDataBerubah();
        }
    }

    @Override
    public void hapusPertemuan(Pertemuan pertemuan) {
        String pesan = "Hapus pertemuan " + pertemuan.getNomor() + " (" + FormatWaktu.tanggalPanjang(pertemuan.getTanggal()) + ")?\n\n"
                + pertemuan.salinDaftarKehadiran().size() + " catatan kehadiran ikut terhapus, dan pertemuan sesudahnya dinomori ulang.\n"
                + "Tindakan ini tidak bisa dibatalkan.";
        Object[] pilihan = {"Hapus pertemuan", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this, pesan, "Hapus pertemuan", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, pilihan, pilihan[1]);
        if (jawab == 0) {
            kelasTerpilih.hapusPertemuan(pertemuan);
            setelahDataBerubah();
        }
    }

    private void setelahDataBerubah() {
        perbaruiKepala();
        panelKelas.segarkan();
        panelPresensi.perbarui();
        panelMahasiswa.perbarui();
        panelRekap.perbarui();
        if (sesiAktif != null) {
            perbaruiHitungan();
        } else {
            panelPresensi.segarkan(kelasTerpilih);
        }
        tandaiBerubah(kelasTerpilih);
    }

    private void perbaruiHitungan() {
        Pertemuan pertemuan = sesiAktif.getPertemuan();
        tampilanSesi.setJumlah(pertemuan.hitung(StatusKehadiran.HADIR), pertemuan.hitung(StatusKehadiran.TERLAMBAT),
                kelasTerpilih.getJumlahMahasiswa());
    }

    /** Menerima kabar dari sesi di thread server dan meneruskannya ke EDT. */
    private class PendengarJendela implements PendengarSesi {

        @Override
        public void kehadiranTercatat(HasilPencatatan hasil) {
            SwingUtilities.invokeLater(() -> {
                if (hasil.getKehadiran().getCara() == CaraPencatatan.QR) {
                    bunyi.berhasil();
                    tampilanSesi.tambahKabar(kabarDari(hasil));
                }
                setelahDataBerubah();
            });
        }

        @Override
        public void kehadiranDihapus(Mahasiswa mahasiswa) {
            SwingUtilities.invokeLater(JendelaUtama.this::setelahDataBerubah);
        }

        @Override
        public void presensiDitolak(PresensiDitolakException alasan, String nimMasukan) {
            SwingUtilities.invokeLater(() -> {
                bunyi.ditolak();
                // NIM tidak ditampilkan di proyektor, supaya mahasiswa yang salah ketik tidak dipermalukan
                tampilanSesi.tambahKabar(new KabarKedatangan(KabarKedatangan.Jenis.DITOLAK, "!", alasan.getJudul(),
                        FormatWaktu.jam(LocalDateTime.now()), "Ditolak"));
                SesiPresensi sesi = sesiAktif;
                if (alasan instanceof LuarJaringanException && sesi != null) {
                    // alamat hanya ditampilkan di laptop, tidak di proyektor
                    panelPresensi.tampilkanLuarJaringan(((LuarJaringanException) alasan).getAlamatHp(), sesi.getRingkasanLaptop());
                }
                panelPresensi.perbarui();
            });
        }
    }

    private static KabarKedatangan kabarDari(HasilPencatatan hasil) {
        boolean terlambat = hasil.getKehadiran().getStatus() == StatusKehadiran.TERLAMBAT;
        return new KabarKedatangan(terlambat ? KabarKedatangan.Jenis.TERLAMBAT : KabarKedatangan.Jenis.TEPAT_WAKTU,
                hasil.getMahasiswa().getInisial(), hasil.getMahasiswa().getNama(), FormatWaktu.jam(hasil.getKehadiran().getWaktu()),
                terlambat ? "Terlambat " + hasil.getMenitTerlambat() + " menit" : "Tepat waktu");
    }

    private void tandaiBerubah(Kelas kelas) {
        perluDisimpan.add(kelas);
        panelKelas.setKeteranganSimpan("Menyimpan…");
    }

    /** Berkas ditulis di thread penyimpan, jadi tampilan tidak pernah menunggu disk. */
    private void simpanYangBerubah() {
        List<Kelas> antrean = new ArrayList<>(perluDisimpan);
        perluDisimpan.clear();
        for (Kelas kelas : antrean) {
            threadPenyimpan.execute(() -> simpanSatu(kelas));
        }
    }

    private void simpanSatu(Kelas kelas) {
        try {
            penyimpan.simpan(kelas);
            String jam = FormatWaktu.jam(LocalDateTime.now());
            SwingUtilities.invokeLater(() -> panelKelas.setKeteranganSimpan("Tersimpan otomatis pukul " + jam + "."));
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Data kelas " + kelas.getNama()
                    + " tidak bisa disimpan: " + e.getMessage(), "Gagal menyimpan", JOptionPane.ERROR_MESSAGE));
        }
    }

    private void hapusBerkas(String kodeKelas) {
        try {
            penyimpan.hapusBerkas(kodeKelas);
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Berkas kelas " + kodeKelas
                    + " tidak bisa dihapus: " + e.getMessage(), "Gagal menghapus", JOptionPane.ERROR_MESSAGE));
        }
    }

    private void simpanPengaturan() {
        threadPenyimpan.execute(() -> {
            try {
                pengaturan.simpan();
            } catch (IOException e) {
                System.err.println("Pengaturan tidak bisa disimpan: " + e.getMessage());
            }
        });
    }

    /** Presensi yang masih berjalan ditutup dulu, semua data disimpan, lalu server, bunyi, dan pewaktu dimatikan. */
    private void tutupAplikasi() {
        if (sesiAktif != null) {
            int jawab = JOptionPane.showConfirmDialog(this, "Presensi masih berjalan. Tutup presensi lalu keluar?\n\n"
                    + "Kehadiran yang sudah masuk tetap tersimpan.", "Keluar dari Hadir", JOptionPane.OK_CANCEL_OPTION);
            if (jawab != JOptionPane.OK_OPTION) {
                return;
            }
            akhiriSesi();
        }
        pewaktuSimpan.stop();
        simpanYangBerubah();
        threadPenyimpan.shutdown();
        try {
            threadPenyimpan.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        terowongan.tutup();
        server.matikan();
        bunyi.tutup();
        if (layarProyektor != null) {
            layarProyektor.dispose();
        }
        dispose();
    }
}
