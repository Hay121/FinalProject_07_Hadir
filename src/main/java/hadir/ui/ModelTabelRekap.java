package hadir.ui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;

/**
 * Isi tabel rekap: satu baris per mahasiswa, satu kolom per pertemuan, lalu persentase kehadiran.
 */
public class ModelTabelRekap extends AbstractTableModel {

    private final List<Mahasiswa> daftarMahasiswa = new ArrayList<>();
    private final List<Pertemuan> daftarPertemuan = new ArrayList<>();
    private Kelas kelas;
    private Pertemuan pertemuanAktif;

    public void isi(Kelas kelasBaru, Pertemuan aktif) {
        kelas = kelasBaru;
        pertemuanAktif = aktif;
        daftarMahasiswa.clear();
        daftarMahasiswa.addAll(kelas.salinDaftarMahasiswa());
        boolean kolomBerubah = daftarPertemuan.size() != kelas.salinDaftarPertemuan().size();
        daftarPertemuan.clear();
        daftarPertemuan.addAll(kelas.salinDaftarPertemuan());
        if (kolomBerubah) {
            fireTableStructureChanged();
        } else {
            fireTableDataChanged();
        }
    }

    public boolean isKolomPertemuan(int kolom) {
        return kolom >= 1 && kolom <= daftarPertemuan.size();
    }

    public Pertemuan getPertemuan(int kolom) {
        return daftarPertemuan.get(kolom - 1);
    }

    public boolean isPertemuanAktif(int kolom) {
        return isKolomPertemuan(kolom) && getPertemuan(kolom) == pertemuanAktif;
    }

    public Mahasiswa getMahasiswa(int baris) {
        return daftarMahasiswa.get(baris);
    }

    @Override
    public int getRowCount() {
        return daftarMahasiswa.size();
    }

    @Override
    public int getColumnCount() {
        return daftarPertemuan.size() + 2;
    }

    @Override
    public String getColumnName(int kolom) {
        if (kolom == 0) {
            return "Mahasiswa";
        }
        return isKolomPertemuan(kolom) ? "P" + getPertemuan(kolom).getNomor() : "Kehadiran";
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Mahasiswa mahasiswa = daftarMahasiswa.get(baris);
        if (kolom == 0) {
            return mahasiswa;
        }
        if (isKolomPertemuan(kolom)) {
            return getPertemuan(kolom).getKehadiran(mahasiswa.getKunci());
        }
        return kelas.persenKehadiran(mahasiswa);
    }
}
