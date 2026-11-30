package hadir.presensi;

import hadir.galat.PresensiDitolakException;
import hadir.model.Mahasiswa;

/**
 * Kabar dari sesi presensi untuk tampilan. Dipanggil dari thread server, jadi penerima
 * yang mengubah tampilan wajib memindahkan pekerjaannya ke Event Dispatch Thread.
 */
public interface PendengarSesi {

    void kehadiranTercatat(HasilPencatatan hasil);

    void kehadiranDihapus(Mahasiswa mahasiswa);

    void presensiDitolak(PresensiDitolakException alasan, String nimMasukan);
}
