package hadir.model;

/**
 * Status kehadiran seorang mahasiswa dalam satu pertemuan, beserta singkatan untuk tabel rekap.
 * Hanya Hadir dan Terlambat yang dihitung sebagai hadir dalam persentase kehadiran.
 */
public enum StatusKehadiran {
    HADIR("Hadir", "H", true),
    TERLAMBAT("Terlambat", "T", true),
    IZIN("Izin", "I", false),
    SAKIT("Sakit", "S", false),
    ALPA("Alpa", "A", false);

    private final String label;
    private final String singkatan;
    private final boolean dihitungHadir;

    StatusKehadiran(String label, String singkatan, boolean dihitungHadir) {
        this.label = label;
        this.singkatan = singkatan;
        this.dihitungHadir = dihitungHadir;
    }

    public String getLabel() {
        return label;
    }

    public String getSingkatan() {
        return singkatan;
    }

    public boolean isDihitungHadir() {
        return dihitungHadir;
    }
}
