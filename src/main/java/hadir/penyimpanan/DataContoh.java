package hadir.penyimpanan;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import hadir.model.CaraPencatatan;
import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;

/**
 * Data saat aplikasi pertama kali dibuka: dua kelas dengan peserta dan beberapa pertemuan lampau.
 * Tanggalnya dihitung mundur dari hari ini, dan pola kehadirannya dibuat dengan acak berbenih tetap,
 * jadi hasilnya selalu sama setiap kali dibuat.
 */
public final class DataContoh {

    private static final String[] NAMA = {
        "Rina Aprilia Sari", "Dimas Pratama", "Ahmad Fauzan", "Siti Nurhaliza", "Bagas Wicaksono", "Nadia Putri Ramadhani",
        "Yoga Adi Nugroho", "Fitri Handayani", "Rizky Maulana", "Dewi Kartika", "Hendra Saputra", "Laras Ayuningtyas",
        "Muhammad Ilham", "Anisa Rahmawati", "Galih Setiawan", "Putri Wulandari", "Arif Hidayat", "Citra Lestari",
        "Fajar Nugraha", "Intan Permatasari", "Kevin Wijaya", "Maya Anggraini", "Naufal Hakim", "Okta Viani",
        "Rangga Prasetyo", "Salsabila Azzahra", "Teguh Santoso", "Ulfa Khairunnisa", "Vina Melati", "Wahyu Kurniawan",
        "Yusuf Alfarizi", "Zahra Amelia", "Bima Aditya", "Clara Natalia", "Danang Wibowo", "Erlina Susanti",
        "Farhan Ramadhan", "Gita Savitri", "Hafiz Akbar", "Indah Puspitasari"
    };

    private DataContoh() {
    }

    public static List<Kelas> buat() {
        Random acak = new Random(20261116L);
        List<Kelas> hasil = new ArrayList<>();
        hasil.add(buatKelas("PBO-A", "Pemrograman Berorientasi Objek", "2305121", 0, 36, DayOfWeek.MONDAY,
                LocalTime.of(7, 30), new String[] {"Pengantar OOP", "Class, object, dan constructor", "Tipe data dan string",
                    "Inheritance", "Encapsulation"}, acak));
        hasil.add(buatKelas("SD-B", "Struktur Data", "2305121", 8, 30, DayOfWeek.WEDNESDAY,
                LocalTime.of(13, 0), new String[] {"Array dan list", "Stack dan queue", "Linked list", "Rekursi"}, acak));
        return hasil;
    }

    private static Kelas buatKelas(String kode, String nama, String awalanNim, int mulaiNama, int jumlah, DayOfWeek hari,
                                   LocalTime jam, String[] daftarTopik, Random acak) {
        Kelas kelas = new Kelas(kode, nama);
        for (int i = 0; i < jumlah; i++) {
            int nomor = mulaiNama + i;
            kelas.tambahMahasiswa(new Mahasiswa(awalanNim + String.format("%03d", nomor + 1), NAMA[nomor % NAMA.length]));
        }
        // pertemuan terakhir jatuh pada hari kuliah sebelum hari ini, mundur seminggu sekali
        LocalDate terakhir = LocalDate.now().minusDays(1).with(TemporalAdjusters.previousOrSame(hari));
        for (int i = 0; i < daftarTopik.length; i++) {
            LocalDate tanggal = terakhir.minusWeeks(daftarTopik.length - 1L - i);
            Pertemuan pertemuan = kelas.buatPertemuan(tanggal, jam, daftarTopik[i], 15);
            isiKehadiran(kelas, pertemuan, acak);
        }
        return kelas;
    }

    /** Sebagian besar hadir tepat waktu; dua mahasiswa pertama di daftar sengaja sering absen. */
    private static void isiKehadiran(Kelas kelas, Pertemuan pertemuan, Random acak) {
        LocalDateTime mulai = LocalDateTime.of(pertemuan.getTanggal(), pertemuan.getJamMulai());
        List<Mahasiswa> daftar = kelas.salinDaftarMahasiswa();
        for (int i = 0; i < daftar.size(); i++) {
            double peluang = acak.nextDouble();
            boolean seringAbsen = i == 5 || i == 17;
            StatusKehadiran status = pilihStatus(seringAbsen ? peluang * 0.55 + 0.45 : peluang);
            if (status == null) {
                continue;
            }
            LocalDateTime waktu = status == StatusKehadiran.TERLAMBAT
                    ? mulai.plusMinutes(16 + acak.nextInt(25)).plusSeconds(acak.nextInt(60))
                    : mulai.minusMinutes(9).plusSeconds(acak.nextInt(23 * 60));
            CaraPencatatan cara = status.isDihitungHadir() ? CaraPencatatan.QR : CaraPencatatan.MANUAL;
            pertemuan.catat(new Kehadiran(daftar.get(i).getKunci(), status, waktu, cara));
        }
    }

    /** @return null berarti tidak datang tanpa kabar (Alpa) */
    private static StatusKehadiran pilihStatus(double peluang) {
        if (peluang < 0.86) {
            return StatusKehadiran.HADIR;
        }
        if (peluang < 0.94) {
            return StatusKehadiran.TERLAMBAT;
        }
        if (peluang < 0.965) {
            return StatusKehadiran.IZIN;
        }
        return peluang < 0.985 ? StatusKehadiran.SAKIT : null;
    }
}
