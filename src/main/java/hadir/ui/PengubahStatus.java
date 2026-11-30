package hadir.ui;

import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;

/**
 * Perintah mengoreksi status kehadiran di pertemuan mana pun, dipakai tab Rekap.
 */
@FunctionalInterface
public interface PengubahStatus {

    void ubah(Pertemuan pertemuan, Mahasiswa mahasiswa, StatusKehadiran status);
}
