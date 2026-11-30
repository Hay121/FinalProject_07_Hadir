package hadir.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Satu pertemuan kuliah: tanggal, jam mulai, topik, batas terlambat, dan catatan kehadirannya.
 * Mahasiswa tanpa catatan dianggap Alpa setelah pertemuan selesai. Semua method synchronized,
 * karena pertemuan dibaca tampilan sementara thread server mencatat kehadiran.
 */
public class Pertemuan {

    private int nomor;
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private String topik;
    private int batasTerlambatMenit;
    private final Map<String, Kehadiran> daftarKehadiran = new LinkedHashMap<>();

    public Pertemuan(int nomor, LocalDate tanggal, LocalTime jamMulai, String topik, int batasTerlambatMenit) {
        if (nomor < 1) {
            throw new IllegalArgumentException("Nomor pertemuan dimulai dari 1.");
        }
        this.nomor = nomor;
        isi(tanggal, jamMulai, topik, batasTerlambatMenit);
    }

    private void isi(LocalDate tanggalBaru, LocalTime jamBaru, String topikBaru, int batasBaru) {
        if (batasBaru < 0 || batasBaru > 180) {
            throw new IllegalArgumentException("Batas terlambat harus 0 sampai 180 menit.");
        }
        this.tanggal = tanggalBaru;
        this.jamMulai = jamBaru.withSecond(0).withNano(0);
        this.topik = topikBaru == null ? "" : topikBaru.trim();
        this.batasTerlambatMenit = batasBaru;
    }

    /**
     * Koreksi dari dosen. Catatan ikut pindah ke tanggal baru, dan status yang dicatat lewat QR dihitung
     * ulang karena bergantung pada jam mulai dan batas terlambat. Status yang diisi dosen tidak diubah.
     */
    public synchronized void ubah(LocalDate tanggalBaru, LocalTime jamBaru, String topikBaru, int batasBaru) {
        isi(tanggalBaru, jamBaru, topikBaru, batasBaru);
        for (Map.Entry<String, Kehadiran> catatan : daftarKehadiran.entrySet()) {
            Kehadiran lama = catatan.getValue();
            LocalDateTime waktu = LocalDateTime.of(tanggal, lama.getWaktu().toLocalTime());
            StatusKehadiran status = lama.getCara() == CaraPencatatan.QR ? statusUntukWaktu(waktu) : lama.getStatus();
            catatan.setValue(new Kehadiran(lama.getKunciNim(), status, waktu, lama.getCara()));
        }
    }

    /** Hadir jika datang sebelum jam mulai ditambah batas terlambat, selebihnya Terlambat. */
    public synchronized StatusKehadiran statusUntukWaktu(LocalDateTime waktuDatang) {
        LocalDateTime batas = LocalDateTime.of(tanggal, jamMulai).plusMinutes(batasTerlambatMenit);
        return waktuDatang.isAfter(batas) ? StatusKehadiran.TERLAMBAT : StatusKehadiran.HADIR;
    }

    /** Lama keterlambatan dihitung dari jam mulai, bukan dari batas terlambat. */
    public synchronized long menitTerlambat(LocalDateTime waktuDatang) {
        return Math.max(0, Duration.between(LocalDateTime.of(tanggal, jamMulai), waktuDatang).toMinutes());
    }

    public synchronized void catat(Kehadiran kehadiran) {
        daftarKehadiran.put(kehadiran.getKunciNim(), kehadiran);
    }

    public synchronized void hapusCatatan(String kunciNim) {
        daftarKehadiran.remove(kunciNim);
    }

    /** Dipakai saat NIM mahasiswa dikoreksi, supaya catatan kehadirannya tidak tertinggal di NIM lama. */
    synchronized void pindahCatatan(String kunciLama, String kunciBaru) {
        Kehadiran lama = daftarKehadiran.remove(kunciLama);
        if (lama != null) {
            daftarKehadiran.put(kunciBaru, new Kehadiran(kunciBaru, lama.getStatus(), lama.getWaktu(), lama.getCara()));
        }
    }

    /** @return catatan kehadiran, atau null jika mahasiswa ini belum tercatat */
    public synchronized Kehadiran getKehadiran(String kunciNim) {
        return daftarKehadiran.get(kunciNim);
    }

    public synchronized List<Kehadiran> salinDaftarKehadiran() {
        return new ArrayList<>(daftarKehadiran.values());
    }

    public synchronized int hitung(StatusKehadiran status) {
        int jumlah = 0;
        for (Kehadiran kehadiran : daftarKehadiran.values()) {
            if (kehadiran.getStatus() == status) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /** Nomor berubah hanya saat pertemuan sebelumnya dihapus, jadi hanya Kelas yang boleh mengaturnya. */
    synchronized void setNomor(int nomor) {
        this.nomor = nomor;
    }

    public synchronized int getNomor() {
        return nomor;
    }

    public synchronized LocalDate getTanggal() {
        return tanggal;
    }

    public synchronized LocalTime getJamMulai() {
        return jamMulai;
    }

    public synchronized String getTopik() {
        return topik;
    }

    public synchronized int getBatasTerlambatMenit() {
        return batasTerlambatMenit;
    }
}
