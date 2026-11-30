package hadir.galat;

/**
 * Dosen sudah menutup presensi untuk pertemuan ini.
 */
public class SesiDitutupException extends PresensiDitolakException {

    public SesiDitutupException() {
        super("Presensi sudah ditutup", "Dosen sudah menutup presensi pertemuan ini. Hubungi dosen jika kamu hadir.", false);
    }
}
