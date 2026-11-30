package hadir.galat;

/**
 * Satu HP sudah dipakai mencatat mahasiswa lain di pertemuan ini, tanda kemungkinan titip absen.
 */
public class PerangkatSudahDipakaiException extends PresensiDitolakException {

    public PerangkatSudahDipakaiException(String namaLain) {
        super("HP ini sudah dipakai", "HP ini sudah mencatat kehadiran " + namaLain
                + ". Setiap mahasiswa melakukan presensi dari HP masing-masing.", false);
    }
}
