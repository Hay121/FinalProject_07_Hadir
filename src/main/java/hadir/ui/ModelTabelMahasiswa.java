package hadir.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.table.AbstractTableModel;

import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.teks.Nim;

/**
 * Isi tabel peserta kelas di tab Mahasiswa: NIM, nama, dan persentase kehadiran, bisa disaring kata cari.
 */
public class ModelTabelMahasiswa extends AbstractTableModel {

    private static final String[] JUDUL = {"NIM", "Nama", "Kehadiran"};

    private final List<Mahasiswa> daftar = new ArrayList<>();
    private Kelas kelas;

    public void isi(Kelas kelasBaru, String kataCari) {
        kelas = kelasBaru;
        daftar.clear();
        String cari = kataCari.trim().toLowerCase(Locale.ROOT);
        for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
            if (cari.isEmpty() || mahasiswa.getNama().toLowerCase(Locale.ROOT).contains(cari)
                    || mahasiswa.getKunci().contains(Nim.baku(cari))) {
                daftar.add(mahasiswa);
            }
        }
        fireTableDataChanged();
    }

    public Mahasiswa getMahasiswa(int baris) {
        return daftar.get(baris);
    }

    @Override
    public int getRowCount() {
        return daftar.size();
    }

    @Override
    public int getColumnCount() {
        return JUDUL.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return JUDUL[kolom];
    }

    @Override
    public Class<?> getColumnClass(int kolom) {
        if (kolom == 2) {
            return Double.class;
        }
        return kolom == 1 ? Mahasiswa.class : String.class;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Mahasiswa mahasiswa = daftar.get(baris);
        if (kolom == 0) {
            return mahasiswa.getNim();
        }
        return kolom == 1 ? mahasiswa : kelas.persenKehadiran(mahasiswa);
    }
}
