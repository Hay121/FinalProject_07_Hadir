package hadir.presensi;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import hadir.galat.FormulirKedaluwarsaException;
import hadir.galat.LuarJaringanException;
import hadir.galat.NimTidakTerdaftarException;
import hadir.galat.PerangkatSudahDipakaiException;
import hadir.galat.PresensiDitolakException;
import hadir.galat.SesiDitutupException;
import hadir.galat.SudahHadirException;
import hadir.model.CaraPencatatan;
import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;

/**
 * Satu sesi presensi yang sedang dibuka untuk sebuah pertemuan. Semua aturan diperiksa di sini.
 * Banyak HP bisa mengirim bersamaan lewat thread server yang berbeda, jadi method yang mengubah
 * keadaan dibuat synchronized: pemeriksaan "sudah hadir?" dan pencatatannya tidak bisa diselip thread lain.
 */
public class SesiPresensi {

    public static final long LAMA_FORMULIR_MS = 120_000;
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");

    private final Kelas kelas;
    private final Pertemuan pertemuan;
    private final PembuatKode pembuatKode;
    private final Clock jam;
    private final Map<String, TiketFormulir> daftarTiket = new HashMap<>();
    private final Map<String, String> nimPerPerangkat = new HashMap<>();
    private final List<PendengarSesi> daftarPendengar = new CopyOnWriteArrayList<>();
    private final SecureRandom acak = new SecureRandom();
    private volatile PenyaringAsal penyaringAsal;
    private boolean terbuka = true;
    private int jumlahDitolak;

    public SesiPresensi(Kelas kelas, Pertemuan pertemuan, int lamaKodeDetik, Clock jam) {
        this.kelas = kelas;
        this.pertemuan = pertemuan;
        this.pembuatKode = new PembuatKode(kelas.getKode() + "#" + pertemuan.getNomor(), lamaKodeDetik);
        this.jam = jam;
    }

    public long getLamaKodeMs() {
        return pembuatKode.getLamaSlotMs();
    }

    /** Dipasang hanya pada mode internet; pada mode lokal jaringannya sendiri sudah membatasi siapa yang bisa masuk. */
    public void setPenyaringAsal(PenyaringAsal penyaring) {
        this.penyaringAsal = penyaring;
    }

    /** Dipanggil server sebelum membuka formulir atau mencatat, dengan alamat internet HP pengirim. */
    /**
     * Sengaja tidak synchronized: pemeriksaan pemilik jaringan bisa butuh beberapa detik, dan selama itu
     * HP lain harus tetap bisa membuka formulir dan mencatat. Hanya pelaporan penolakannya yang dikunci.
     */
    public void pastikanSejaringan(String alamatHp) throws LuarJaringanException {
        PenyaringAsal penyaring = penyaringAsal;
        if (penyaring != null && !penyaring.sejaringan(alamatHp)) {
            LuarJaringanException alasan = new LuarJaringanException(alamatHp);
            synchronized (this) {
                laporkanPenolakan(alasan, "");
            }
            throw alasan;
        }
    }

    /** @return blok jaringan yang diterima, atau null jika tidak ada penyaring atau alamatnya tidak sah */
    public String terimaJaringan(String alamatHp) {
        PenyaringAsal penyaring = penyaringAsal;
        return penyaring == null ? null : penyaring.terima(alamatHp);
    }

    public List<String> getRingkasanLaptop() {
        PenyaringAsal penyaring = penyaringAsal;
        return penyaring == null ? List.of() : penyaring.getRingkasanLaptop();
    }

    public void tambahPendengar(PendengarSesi pendengar) {
        daftarPendengar.add(pendengar);
    }

    public String kodeSekarang() {
        return pembuatKode.kodeUntuk(jam.millis());
    }

    /** Langkah pertama di HP: kode QR yang masih berlaku ditukar dengan formulir dua menit. */
    public synchronized TiketFormulir bukaFormulir(String kode, String perangkat) throws PresensiDitolakException {
        long sekarang = jam.millis();
        try {
            pastikanTerbuka();
            pembuatKode.periksa(kode, sekarang);
        } catch (PresensiDitolakException e) {
            laporkanPenolakan(e, "");
            throw e;
        }
        buangTiketLama(sekarang, perangkat);
        TiketFormulir tiket = new TiketFormulir(idAcak(), perangkat, sekarang + LAMA_FORMULIR_MS);
        daftarTiket.put(tiket.getId(), tiket);
        return tiket;
    }

    /** Langkah kedua: NIM dikirim bersama tiket formulir dari HP yang sama. */
    public synchronized HasilPencatatan catat(String idTiket, String perangkat, String nimMasukan) throws PresensiDitolakException {
        try {
            Mahasiswa mahasiswa = periksaPermintaan(idTiket, perangkat, nimMasukan);
            LocalDateTime waktu = LocalDateTime.now(jam).withNano(0);
            Kehadiran kehadiran = new Kehadiran(mahasiswa.getKunci(), pertemuan.statusUntukWaktu(waktu), waktu, CaraPencatatan.QR);
            pertemuan.catat(kehadiran);
            nimPerPerangkat.put(perangkat, mahasiswa.getKunci());
            daftarTiket.remove(idTiket);
            assert pertemuan.getKehadiran(mahasiswa.getKunci()) == kehadiran && !daftarTiket.containsKey(idTiket)
                    : "setelah tercatat, kehadiran harus tersimpan dan tiketnya tidak bisa dipakai lagi";
            HasilPencatatan hasil = new HasilPencatatan(mahasiswa, kehadiran, pertemuan.menitTerlambat(waktu));
            for (PendengarSesi pendengar : daftarPendengar) {
                pendengar.kehadiranTercatat(hasil);
            }
            return hasil;
        } catch (PresensiDitolakException e) {
            laporkanPenolakan(e, nimMasukan);
            throw e;
        }
    }

    private Mahasiswa periksaPermintaan(String idTiket, String perangkat, String nimMasukan) throws PresensiDitolakException {
        pastikanTerbuka();
        TiketFormulir tiket = idTiket == null ? null : daftarTiket.get(idTiket);
        if (tiket == null || !tiket.isBerlakuUntuk(perangkat, jam.millis())) {
            throw new FormulirKedaluwarsaException();
        }
        Mahasiswa mahasiswa = kelas.cariMahasiswa(nimMasukan);
        if (mahasiswa == null) {
            throw new NimTidakTerdaftarException(nimMasukan == null ? "" : nimMasukan, kelas.getNama());
        }
        Kehadiran sebelumnya = pertemuan.getKehadiran(mahasiswa.getKunci());
        // Izin atau Sakit yang diisi dosen boleh ditimpa jika ternyata mahasiswanya datang
        if (sebelumnya != null && sebelumnya.getStatus().isDihitungHadir()) {
            throw new SudahHadirException(mahasiswa.getNama(), sebelumnya.getWaktu().format(FORMAT_JAM));
        }
        String kunciLain = nimPerPerangkat.get(perangkat);
        if (kunciLain != null && !kunciLain.equals(mahasiswa.getKunci())) {
            throw new PerangkatSudahDipakaiException(kelas.cariMahasiswa(kunciLain).getNama());
        }
        return mahasiswa;
    }

    /** Dosen mengisi status dari laptop, misalnya Izin atau Sakit, atau Hadir untuk yang HP-nya mati. */
    public synchronized void catatManual(Mahasiswa mahasiswa, StatusKehadiran status) {
        LocalDateTime waktu = LocalDateTime.now(jam).withNano(0);
        Kehadiran kehadiran = new Kehadiran(mahasiswa.getKunci(), status, waktu, CaraPencatatan.MANUAL);
        pertemuan.catat(kehadiran);
        HasilPencatatan hasil = new HasilPencatatan(mahasiswa, kehadiran, 0);
        for (PendengarSesi pendengar : daftarPendengar) {
            pendengar.kehadiranTercatat(hasil);
        }
    }

    public synchronized void hapusCatatan(Mahasiswa mahasiswa) {
        pertemuan.hapusCatatan(mahasiswa.getKunci());
        nimPerPerangkat.values().remove(mahasiswa.getKunci());
        for (PendengarSesi pendengar : daftarPendengar) {
            pendengar.kehadiranDihapus(mahasiswa);
        }
    }

    public synchronized void tutup() {
        terbuka = false;
        daftarTiket.clear();
    }

    private void pastikanTerbuka() throws SesiDitutupException {
        if (!terbuka) {
            throw new SesiDitutupException();
        }
    }

    private void laporkanPenolakan(PresensiDitolakException alasan, String nimMasukan) {
        jumlahDitolak++;
        for (PendengarSesi pendengar : daftarPendengar) {
            pendengar.presensiDitolak(alasan, nimMasukan == null ? "" : nimMasukan.trim());
        }
    }

    /**
     * Tiket kedaluwarsa dan tiket lama milik HP yang sama dibuang setiap kali ada formulir baru,
     * jadi satu HP hanya punya satu formulir aktif dan peta tiket tidak terus membesar.
     */
    private void buangTiketLama(long sekarang, String perangkat) {
        Iterator<TiketFormulir> iterator = daftarTiket.values().iterator();
        while (iterator.hasNext()) {
            TiketFormulir tiket = iterator.next();
            if (tiket.isKedaluwarsa(sekarang) || tiket.getPerangkat().equals(perangkat)) {
                iterator.remove();
            }
        }
    }

    private String idAcak() {
        byte[] isi = new byte[16];
        acak.nextBytes(isi);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(isi);
    }

    public synchronized int getJumlahDitolak() {
        return jumlahDitolak;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public Pertemuan getPertemuan() {
        return pertemuan;
    }
}
