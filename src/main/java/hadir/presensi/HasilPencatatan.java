package hadir.presensi;

import hadir.model.Kehadiran;
import hadir.model.Mahasiswa;

/**
 * Hasil presensi yang berhasil: siapa mahasiswanya, catatan kehadirannya, dan berapa menit terlambat.
 */
public final class HasilPencatatan {

    private final Mahasiswa mahasiswa;
    private final Kehadiran kehadiran;
    private final long menitTerlambat;

    public HasilPencatatan(Mahasiswa mahasiswa, Kehadiran kehadiran, long menitTerlambat) {
        this.mahasiswa = mahasiswa;
        this.kehadiran = kehadiran;
        this.menitTerlambat = menitTerlambat;
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public Kehadiran getKehadiran() {
        return kehadiran;
    }

    public long getMenitTerlambat() {
        return menitTerlambat;
    }
}
