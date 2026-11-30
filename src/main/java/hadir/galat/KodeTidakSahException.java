package hadir.galat;

/**
 * Kode tidak berasal dari sesi presensi yang sedang berjalan: diketik asal, diubah, atau dari sesi lain.
 */
public class KodeTidakSahException extends PresensiDitolakException {

    public KodeTidakSahException() {
        super("Kode QR tidak dikenali", "Kode ini bukan dari presensi yang sedang berjalan. Pindai kode di layar kelas.", false);
    }
}
