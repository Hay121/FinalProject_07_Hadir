package hadir.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hadir.teks.Nim;

/**
 * Satu kelas mata kuliah: daftar mahasiswa pesertanya dan semua pertemuan yang sudah berjalan.
 * Mahasiswa disimpan berdasarkan NIM baku supaya NIM yang sama tidak bisa masuk dua kali.
 */
public class Kelas {

    /** Batas kehadiran minimal yang umum dipakai kampus untuk syarat ikut ujian akhir. */
    public static final double BATAS_KEHADIRAN = 0.75;

    private String kode;
    private String nama;
    private final Map<String, Mahasiswa> daftarMahasiswa = new LinkedHashMap<>();
    private final List<Pertemuan> daftarPertemuan = new ArrayList<>();

    public Kelas(String kode, String nama) {
        ubahIdentitas(kode, nama);
    }

    /** Dipakai constructor dan saat dosen mengoreksi nama atau kode kelas. */
    public final synchronized void ubahIdentitas(String kodeBaru, String namaBaru) {
        if (kodeBaru == null || !kodeBaru.trim().matches("[A-Za-z0-9-]{2,12}")) {
            throw new IllegalArgumentException("Kode kelas 2 sampai 12 huruf, angka, atau tanda hubung.");
        }
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mata kuliah tidak boleh kosong.");
        }
        this.kode = kodeBaru.trim().toUpperCase();
        this.nama = namaBaru.trim();
    }

    /** @return false jika NIM ini sudah ada di kelas */
    public synchronized boolean tambahMahasiswa(Mahasiswa mahasiswa) {
        if (daftarMahasiswa.containsKey(mahasiswa.getKunci())) {
            return false;
        }
        daftarMahasiswa.put(mahasiswa.getKunci(), mahasiswa);
        return true;
    }

    public synchronized void hapusMahasiswa(Mahasiswa mahasiswa) {
        daftarMahasiswa.remove(mahasiswa.getKunci());
    }

    /**
     * Mengganti data seorang mahasiswa tanpa mengubah urutannya di daftar. Jika NIM-nya dikoreksi,
     * catatan kehadirannya di semua pertemuan ikut dipindah ke NIM baru.
     *
     * @return false jika NIM baru sudah dipakai mahasiswa lain
     */
    public synchronized boolean gantiMahasiswa(Mahasiswa lama, Mahasiswa baru) {
        boolean nimBerubah = !lama.getKunci().equals(baru.getKunci());
        if (nimBerubah && daftarMahasiswa.containsKey(baru.getKunci())) {
            return false;
        }
        Map<String, Mahasiswa> urutanBaru = new LinkedHashMap<>();
        for (Mahasiswa mahasiswa : daftarMahasiswa.values()) {
            Mahasiswa isi = mahasiswa.getKunci().equals(lama.getKunci()) ? baru : mahasiswa;
            urutanBaru.put(isi.getKunci(), isi);
        }
        daftarMahasiswa.clear();
        daftarMahasiswa.putAll(urutanBaru);
        if (nimBerubah) {
            for (Pertemuan pertemuan : daftarPertemuan) {
                pertemuan.pindahCatatan(lama.getKunci(), baru.getKunci());
            }
        }
        return true;
    }

    /** NIM yang diketik mahasiswa boleh berspasi, bertitik, atau berhuruf kecil. */
    public synchronized Mahasiswa cariMahasiswa(String nimMasukan) {
        return daftarMahasiswa.get(Nim.baku(nimMasukan));
    }

    public synchronized List<Mahasiswa> salinDaftarMahasiswa() {
        return new ArrayList<>(daftarMahasiswa.values());
    }

    public synchronized int getJumlahMahasiswa() {
        return daftarMahasiswa.size();
    }

    public synchronized Pertemuan buatPertemuan(LocalDate tanggal, LocalTime jamMulai, String topik, int batasTerlambatMenit) {
        Pertemuan pertemuan = new Pertemuan(daftarPertemuan.size() + 1, tanggal, jamMulai, topik, batasTerlambatMenit);
        daftarPertemuan.add(pertemuan);
        return pertemuan;
    }

    /** Dipakai saat memuat dari berkas; nomornya harus berurutan. */
    public synchronized void tambahPertemuan(Pertemuan pertemuan) {
        if (pertemuan.getNomor() != daftarPertemuan.size() + 1) {
            throw new IllegalArgumentException("Pertemuan ke-" + pertemuan.getNomor() + " tidak berurutan.");
        }
        daftarPertemuan.add(pertemuan);
    }

    /** Pertemuan sesudahnya dinomori ulang, supaya nomor tetap berurutan tanpa lubang. */
    public synchronized void hapusPertemuan(Pertemuan pertemuan) {
        daftarPertemuan.remove(pertemuan);
        for (int i = 0; i < daftarPertemuan.size(); i++) {
            daftarPertemuan.get(i).setNomor(i + 1);
        }
    }

    public synchronized List<Pertemuan> salinDaftarPertemuan() {
        return Collections.unmodifiableList(new ArrayList<>(daftarPertemuan));
    }

    /** Hadir dan Terlambat dihitung hadir; pertemuan yang belum ada tidak ikut dihitung. */
    public synchronized double persenKehadiran(Mahasiswa mahasiswa) {
        if (daftarPertemuan.isEmpty()) {
            return 1.0;
        }
        int hadir = 0;
        for (Pertemuan pertemuan : daftarPertemuan) {
            Kehadiran kehadiran = pertemuan.getKehadiran(mahasiswa.getKunci());
            if (kehadiran != null && kehadiran.getStatus().isDihitungHadir()) {
                hadir++;
            }
        }
        double persen = hadir / (double) daftarPertemuan.size();
        assert persen >= 0 && persen <= 1 : "persentase kehadiran di luar 0 sampai 1: " + persen;
        return persen;
    }

    public synchronized String getKode() {
        return kode;
    }

    public synchronized String getNama() {
        return nama;
    }
}
