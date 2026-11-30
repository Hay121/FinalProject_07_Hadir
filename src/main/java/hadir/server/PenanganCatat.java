package hadir.server;

import java.io.IOException;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import hadir.galat.PresensiDitolakException;
import hadir.model.StatusKehadiran;
import hadir.presensi.HasilPencatatan;
import hadir.presensi.SesiPresensi;
import hadir.teks.FormatWaktu;
import hadir.teks.Formulir;
import hadir.teks.Json;

/**
 * Menerima NIM dari formulir di HP (POST /catat) dan menjawab dengan JSON berhasil atau ditolak.
 * Halaman di HP memakai jawaban ini untuk menampilkan layar hijau atau merah.
 */
public class PenanganCatat extends PenanganDasar {

    private static final int BATAS_ISI_BYTE = 2048;

    private final PenyediaSesi penyediaSesi;

    public PenanganCatat(PenyediaSesi penyediaSesi) {
        this.penyediaSesi = penyediaSesi;
    }

    @Override
    protected void layani(HttpExchange pertukaran) throws IOException {
        if (!"POST".equals(pertukaran.getRequestMethod())) {
            kirim(pertukaran, 405, "text/plain; charset=utf-8", new byte[0]);
            return;
        }
        String isi = bacaIsi(pertukaran, BATAS_ISI_BYTE);
        Map<String, String> formulir;
        try {
            formulir = isi == null ? null : Formulir.baca(isi);
        } catch (IllegalArgumentException e) {
            formulir = null;
        }
        if (formulir == null) {
            kirimJson(pertukaran, 400, tolak("Kiriman tidak bisa dibaca", "Muat ulang halaman, lalu coba lagi.", true));
            return;
        }
        SesiPresensi sesi = penyediaSesi.sesiAktif();
        if (sesi == null) {
            kirimJson(pertukaran, 409, tolak("Presensi sudah ditutup", "Dosen sudah menutup presensi pertemuan ini.", false));
            return;
        }
        catat(pertukaran, sesi, formulir);
    }

    private static void catat(HttpExchange pertukaran, SesiPresensi sesi, Map<String, String> formulir) throws IOException {
        String perangkat = kenaliPerangkat(pertukaran);
        try {
            sesi.pastikanSejaringan(asalPermintaan(pertukaran));
            HasilPencatatan hasil = sesi.catat(formulir.get("tiket"), perangkat, formulir.getOrDefault("nim", ""));
            kirimJson(pertukaran, 200, berhasil(sesi, hasil));
        } catch (PresensiDitolakException e) {
            kirimJson(pertukaran, 200, tolak(e.getJudul(), e.getMessage(), e.isBisaDicobaLagi()));
        }
    }

    private static String berhasil(SesiPresensi sesi, HasilPencatatan hasil) {
        boolean terlambat = hasil.getKehadiran().getStatus() == StatusKehadiran.TERLAMBAT;
        return new Json()
                .tambah("berhasil", true)
                .tambah("nama", hasil.getMahasiswa().getNama())
                .tambah("nim", hasil.getMahasiswa().getNim())
                .tambah("jam", FormatWaktu.jam(hasil.getKehadiran().getWaktu()))
                .tambah("terlambat", terlambat)
                .tambah("status", terlambat ? "Terlambat " + hasil.getMenitTerlambat() + " menit" : "Tepat waktu")
                .tambah("kelas", sesi.getKelas().getNama() + ", pertemuan " + sesi.getPertemuan().getNomor())
                .selesai();
    }

    private static String tolak(String judul, String pesan, boolean bisaDicobaLagi) {
        return new Json().tambah("berhasil", false).tambah("judul", judul).tambah("pesan", pesan)
                .tambah("bisaDicobaLagi", bisaDicobaLagi).selesai();
    }
}
