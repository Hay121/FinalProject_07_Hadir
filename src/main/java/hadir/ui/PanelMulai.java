package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

import hadir.model.Kelas;
import hadir.server.AlamatLokal;
import hadir.teks.FormatWaktu;

/**
 * Kartu untuk membuka pertemuan baru: topik, jam mulai, batas terlambat, dan jaringan yang dipakai.
 * Di bawah pilihan jaringan ada petunjuk yang berubah sesuai pilihannya, karena jaringan adalah
 * penyebab paling sering HP tidak bisa membuka halaman presensi.
 */
public class PanelMulai extends Kartu {

    private static final String ALAMAT_HOTSPOT = "192.168.137.1";
    private static final String ALAMAT_LAPTOP = "127.0.0.1";

    private final AksiPresensi aksi;
    private final JLabel judul = Tema.judul(" ", 24);
    private final JLabel keterangan = Tema.labelRedup(" ");
    private final JTextField isianTopik = new JTextField(22);
    private final JSpinner pilihanJam = new JSpinner(new SpinnerDateModel());
    private final JSpinner pilihanBatas = new JSpinner(new SpinnerNumberModel(15, 0, 180, 5));
    private final JComboBox<AlamatLokal> pilihanAlamat = new JComboBox<>();
    private final JLabel saranJaringan = Tema.labelRedup(" ");
    private final JButton tombolMulai = new JButton("Mulai presensi", new Ikon(Ikon.Bentuk.MAIN, 13, Color.WHITE));
    private boolean adaJaringan;
    private boolean adaPeserta;

    public PanelMulai(AksiPresensi aksi) {
        super(new BorderLayout(0, 18), 28);
        this.aksi = aksi;
        JPanel kepala = new JPanel(new GridLayout(2, 1, 0, 4));
        kepala.setOpaque(false);
        kepala.add(judul);
        kepala.add(keterangan);
        Tema.jadikanTombolUtama(tombolMulai);
        tombolMulai.addActionListener(e -> mulai());
        pilihanAlamat.addActionListener(e -> perbaruiSaran());
        add(kepala, BorderLayout.NORTH);
        add(susunIsian(), BorderLayout.CENTER);
        add(tombolMulai, BorderLayout.SOUTH);
    }

    private JPanel susunIsian() {
        pilihanJam.setEditor(new JSpinner.DateEditor(pilihanJam, "HH.mm"));
        JButton tombolMuatUlang = new JButton("Muat ulang", new Ikon(Ikon.Bentuk.WIFI, 14, Tema.TINTA));
        tombolMuatUlang.addActionListener(e -> aksi.muatUlangAlamat());
        JPanel barisAlamat = new JPanel(new BorderLayout(8, 0));
        barisAlamat.setOpaque(false);
        barisAlamat.add(pilihanAlamat, BorderLayout.CENTER);
        barisAlamat.add(tombolMuatUlang, BorderLayout.EAST);
        JPanel barisBatas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisBatas.setOpaque(false);
        barisBatas.add(pilihanBatas);
        barisBatas.add(Tema.labelRedup("   menit setelah jam mulai"));
        TataFormulir formulir = new TataFormulir();
        formulir.tambah("Topik", isianTopik, "Boleh dikosongkan.");
        formulir.tambah("Jam mulai", pilihanJam, null);
        formulir.tambah("Batas terlambat", barisBatas, "Yang datang lewat batas ini tercatat Terlambat.");
        formulir.tambah("Jaringan", barisAlamat, null);
        formulir.tambah("", susunSaran(), null);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(formulir, BorderLayout.NORTH);
        return atas;
    }

    private JPanel susunSaran() {
        JPanel saran = new JPanel(new BorderLayout(0, 8));
        saran.setOpaque(false);
        saran.add(saranJaringan, BorderLayout.NORTH);
        if (PengaturanSistem.isWindows()) {
            JButton tombolHotspot = new JButton("Buka pengaturan hotspot Windows", new Ikon(Ikon.Bentuk.WIFI, 14, Tema.BIRU));
            tombolHotspot.setForeground(Tema.BIRU);
            tombolHotspot.addActionListener(e -> {
                if (!PengaturanSistem.bukaHotspot()) {
                    tampilkanSaran("Buka sendiri: Settings, Network & internet, Mobile hotspot.", Tema.MERAH);
                }
            });
            JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            baris.setOpaque(false);
            baris.add(tombolHotspot);
            saran.add(baris, BorderLayout.CENTER);
        }
        return saran;
    }

    private void mulai() {
        Date jam = (Date) pilihanJam.getValue();
        LocalTime jamMulai = jam.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
        aksi.mulaiPresensi(isianTopik.getText(), jamMulai, (Integer) pilihanBatas.getValue(), getAlamatTerpilih());
    }

    public AlamatLokal getAlamatTerpilih() {
        return (AlamatLokal) pilihanAlamat.getSelectedItem();
    }

    /** Dipanggil saat data kelas berubah; isian yang sedang diketik dosen tidak dihapus. */
    public void segarkan(Kelas kelas) {
        judul.setText("Pertemuan ke-" + (kelas.salinDaftarPertemuan().size() + 1));
        keterangan.setText(FormatWaktu.tanggalPanjang(LocalDate.now()));
        adaPeserta = kelas.getJumlahMahasiswa() > 0;
        tombolMulai.setEnabled(adaPeserta);
        tombolMulai.setToolTipText(adaPeserta ? null : "Tambahkan mahasiswa dulu di tab Mahasiswa.");
    }

    public void tampilkan(Kelas kelas, int batasBawaan) {
        segarkan(kelas);
        isianTopik.setText("");
        LocalTime sekarang = LocalTime.now().withSecond(0).withNano(0);
        LocalTime dibulatkan = sekarang.minusMinutes(sekarang.getMinute() % 5);
        pilihanJam.setValue(Date.from(dibulatkan.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant()));
        pilihanBatas.setValue(batasBawaan);
    }

    /** Pilihan "hanya laptop ini" selalu ada di akhir, untuk mencoba presensi lewat browser laptop tanpa HP. */
    public void isiAlamat(List<AlamatLokal> daftar, String alamatTerakhir) {
        adaJaringan = !daftar.isEmpty();
        pilihanAlamat.removeAllItems();
        AlamatLokal laptopSaja = new AlamatLokal(ALAMAT_LAPTOP, "hanya laptop ini, untuk mencoba tanpa HP", 9);
        for (AlamatLokal alamat : daftar) {
            pilihanAlamat.addItem(alamat);
        }
        pilihanAlamat.addItem(AlamatLokal.lewatInternet());
        pilihanAlamat.addItem(laptopSaja);
        // tanpa jaringan sama sekali, pilihan bawaannya mencoba di laptop ini, bukan lewat internet
        pilihanAlamat.setSelectedItem(adaJaringan ? pilihanAlamat.getItemAt(0) : laptopSaja);
        for (int i = 0; i < pilihanAlamat.getItemCount(); i++) {
            if (pilihanAlamat.getItemAt(i).getAlamat().equals(alamatTerakhir)) {
                pilihanAlamat.setSelectedIndex(i);
            }
        }
        perbaruiSaran();
    }

    private void perbaruiSaran() {
        AlamatLokal terpilih = getAlamatTerpilih();
        if (terpilih == null) {
            return;
        }
        if (terpilih.isLewatInternet()) {
            tampilkanSaran("Untuk WiFi kampus (SSO): laptop dan HP cukup tersambung ke internet seperti biasa, lalu presensi "
                    + "dilewatkan Cloudflare Tunnel. Pertama kali dipakai, alat sebesar 55 MB diunduh; membuka jalur butuh sekitar 10 detik.", Tema.REDUP);
        } else if (terpilih.getAlamat().equals(ALAMAT_HOTSPOT)) {
            tampilkanSaran("Hotspot laptop aktif. Sambungkan HP mahasiswa ke hotspot laptop ini.", Tema.HIJAU);
        } else if (!terpilih.getAlamat().equals(ALAMAT_LAPTOP)) {
            tampilkanSaran("HP harus memakai jaringan yang sama dengan laptop. WiFi kampus (SSO) biasanya memisahkan "
                    + "antarperangkat sehingga HP tidak bisa membuka halaman presensi; untuk itu pilih Lewat internet.", Tema.REDUP);
        } else if (adaJaringan) {
            tampilkanSaran("Hanya laptop ini: untuk mencoba lewat browser laptop dengan tombol Salin tautan. HP tidak bisa ikut.", Tema.REDUP);
        } else {
            tampilkanSaran("Laptop belum tersambung ke jaringan. Nyalakan hotspot laptop atau sambungkan ke WiFi, lalu tekan Muat ulang.", Tema.MERAH);
        }
    }

    private void tampilkanSaran(String teks, Color warna) {
        saranJaringan.setForeground(warna);
        // lebar dalam satuan HTML Swing, kira-kira 290 piksel di layar: selebar kolom isian
        saranJaringan.setText("<html><body style='width:220px'>" + teks + "</body></html>");
    }
}
