package hadir.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Data yang ditampilkan layar proyektor dan pratinjaunya: nama kelas, jumlah hadir, alamat QR,
 * dan daftar kedatangan terbaru. Hanya diubah di Event Dispatch Thread, lalu semua kanvas diberi kabar.
 */
public class TampilanSesi {

    public static final int JUMLAH_KABAR = 4;

    private final String namaKelas;
    private final String infoPertemuan;
    private final Supplier<String> pembuatAlamat;
    private final long lamaKodeMs;
    private final String petunjukJaringan;
    private final List<KabarKedatangan> daftarKabar = new ArrayList<>();
    private final List<ChangeListener> daftarPendengar = new ArrayList<>();
    private int jumlahTepatWaktu;
    private int jumlahTerlambat;
    private int jumlahPeserta;
    private boolean ditutup;

    public TampilanSesi(String namaKelas, String infoPertemuan, long lamaKodeMs, String petunjukJaringan, Supplier<String> pembuatAlamat) {
        this.petunjukJaringan = petunjukJaringan;
        this.namaKelas = namaKelas;
        this.infoPertemuan = infoPertemuan;
        this.lamaKodeMs = lamaKodeMs;
        this.pembuatAlamat = pembuatAlamat;
    }

    public void tambahPendengar(ChangeListener pendengar) {
        daftarPendengar.add(pendengar);
    }

    public void hapusPendengar(ChangeListener pendengar) {
        daftarPendengar.remove(pendengar);
    }

    public void setJumlah(int tepatWaktu, int terlambat, int peserta) {
        jumlahTepatWaktu = tepatWaktu;
        jumlahTerlambat = terlambat;
        jumlahPeserta = peserta;
        kabari();
    }

    public void tambahKabar(KabarKedatangan kabar) {
        daftarKabar.add(0, kabar);
        if (daftarKabar.size() > JUMLAH_KABAR + 1) {
            daftarKabar.remove(daftarKabar.size() - 1);
        }
        // satu baris cadangan di bawah batas tampil, supaya baris lama ikut bergeser keluar saat ada yang baru
        assert daftarKabar.size() <= JUMLAH_KABAR + 1 : "daftar kabar melebihi batas: " + daftarKabar.size();
        kabari();
    }

    public void tandaiDitutup() {
        ditutup = true;
        kabari();
    }

    private void kabari() {
        ChangeEvent peristiwa = new ChangeEvent(this);
        for (ChangeListener pendengar : new ArrayList<>(daftarPendengar)) {
            pendengar.stateChanged(peristiwa);
        }
    }

    /** Alamat lengkap untuk kode QR saat ini, misalnya http://192.168.137.1:8787/h/1x2kq9w-... */
    public String alamatQrSekarang() {
        return pembuatAlamat.get();
    }

    public List<KabarKedatangan> salinDaftarKabar() {
        return new ArrayList<>(daftarKabar);
    }

    /** Satu kalimat untuk mahasiswa tentang jaringan yang harus dipakai HP, berbeda antara mode lokal dan internet. */
    public String getPetunjukJaringan() {
        return petunjukJaringan;
    }

    public long getLamaKodeMs() {
        return lamaKodeMs;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public String getInfoPertemuan() {
        return infoPertemuan;
    }

    public int getJumlahTepatWaktu() {
        return jumlahTepatWaktu;
    }

    public int getJumlahTerlambat() {
        return jumlahTerlambat;
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    public boolean isDitutup() {
        return ditutup;
    }
}
