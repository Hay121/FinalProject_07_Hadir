package hadir.server;

import hadir.presensi.SesiPresensi;

/**
 * Sumber sesi presensi yang sedang dibuka. Server tidak menyimpan sesi sendiri, karena dosen
 * bisa menutup lalu membuka pertemuan baru tanpa mematikan server.
 */
public interface PenyediaSesi {

    /** @return sesi yang sedang dibuka, atau null jika belum ada */
    SesiPresensi sesiAktif();
}
