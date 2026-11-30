package hadir.model;

import java.time.LocalDateTime;

/**
 * Catatan kehadiran satu mahasiswa di satu pertemuan. Tidak bisa diubah setelah dibuat;
 * mengganti status berarti membuat catatan baru.
 */
public final class Kehadiran {

    private final String kunciNim;
    private final StatusKehadiran status;
    private final LocalDateTime waktu;
    private final CaraPencatatan cara;

    public Kehadiran(String kunciNim, StatusKehadiran status, LocalDateTime waktu, CaraPencatatan cara) {
        this.kunciNim = kunciNim;
        this.status = status;
        this.waktu = waktu;
        this.cara = cara;
    }

    public String getKunciNim() {
        return kunciNim;
    }

    public StatusKehadiran getStatus() {
        return status;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public CaraPencatatan getCara() {
        return cara;
    }
}
