package hadir.ui;

import java.time.LocalTime;

import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.server.AlamatLokal;

/**
 * Perintah dari tab Presensi ke jendela utama, yang memegang server, sesi, dan penyimpanan.
 */
public interface AksiPresensi {

    void mulaiPresensi(String topik, LocalTime jamMulai, int batasTerlambatMenit, AlamatLokal alamat);

    /** Membuka kembali presensi untuk pertemuan yang sudah ada, misalnya setelah tertutup tidak sengaja. */
    void bukaLagiPresensi(Pertemuan pertemuan, AlamatLokal alamat);

    void ubahPertemuan(Pertemuan pertemuan);

    void hapusPertemuan(Pertemuan pertemuan);

    void muatUlangAlamat();

    void tampilkanProyektor();

    void tutupPresensi();

    void aturSuara(boolean aktif);

    /** Menerima blok jaringan sebuah HP yang tertolak di mode internet. @return blok yang diterima, atau null */
    String terimaJaringan(String alamatHp);

    /** @param status status baru, atau null untuk menghapus catatan (kembali "belum hadir") */
    void ubahStatus(Mahasiswa mahasiswa, StatusKehadiran status);
}
