package hadir.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.table.AbstractTableModel;

import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.teks.Nim;

/**
 * Isi tabel peserta selama presensi berjalan. Yang baru datang di paling atas, yang belum hadir
 * di paling bawah urut nama, supaya dosen langsung melihat siapa yang belum ada.
 */
public class ModelTabelSesi extends AbstractTableModel {

    public static final int KOLOM_MAHASISWA = 0;
    public static final int KOLOM_STATUS = 1;
    public static final int KOLOM_JAM = 2;
    private static final String[] JUDUL = {"Mahasiswa", "Status", "Jam"};

    private final List<Mahasiswa> daftar = new ArrayList<>();
    private Pertemuan pertemuan;

    public void isi(Kelas kelas, Pertemuan pertemuanBaru, String kataCari, boolean hanyaBelumHadir) {
        pertemuan = pertemuanBaru;
        daftar.clear();
        String cari = kataCari.trim().toLowerCase(Locale.ROOT);
        for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
            boolean cocok = cari.isEmpty() || mahasiswa.getNama().toLowerCase(Locale.ROOT).contains(cari)
                    || mahasiswa.getKunci().contains(Nim.baku(cari));
            if (cocok && (!hanyaBelumHadir || pertemuan.getKehadiran(mahasiswa.getKunci()) == null)) {
                daftar.add(mahasiswa);
            }
        }
        daftar.sort(Comparator.comparing((Mahasiswa m) -> pertemuan.getKehadiran(m.getKunci()) == null)
                .thenComparing(m -> waktu(m), Comparator.reverseOrder())
                .thenComparing(Mahasiswa::getNama));
        fireTableDataChanged();
    }

    private String waktu(Mahasiswa mahasiswa) {
        Kehadiran kehadiran = pertemuan.getKehadiran(mahasiswa.getKunci());
        return kehadiran == null ? "" : kehadiran.getWaktu().toString();
    }

    public Mahasiswa getMahasiswa(int baris) {
        return daftar.get(baris);
    }

    public Kehadiran getKehadiran(int baris) {
        return pertemuan.getKehadiran(daftar.get(baris).getKunci());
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
    public Object getValueAt(int baris, int kolom) {
        return kolom == KOLOM_MAHASISWA ? daftar.get(baris) : getKehadiran(baris);
    }
}
