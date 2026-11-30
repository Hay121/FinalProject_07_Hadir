package hadir.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import hadir.galat.KodeKedaluwarsaException;
import hadir.galat.PresensiDitolakException;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.presensi.SesiPresensi;
import hadir.presensi.TiketFormulir;
import hadir.teks.FormatWaktu;
import hadir.teks.Templat;

/**
 * Melayani halaman yang terbuka saat QR dipindai: alamat /h/kode. Kode yang masih berlaku ditukar
 * dengan formulir NIM; kode yang ditolak menghasilkan halaman penjelasan.
 */
public class PenanganHalaman extends PenanganDasar {

    private final PenyediaSesi penyediaSesi;

    public PenanganHalaman(PenyediaSesi penyediaSesi) {
        this.penyediaSesi = penyediaSesi;
    }

    @Override
    protected void layani(HttpExchange pertukaran) throws IOException {
        String jalur = pertukaran.getRequestURI().getPath();
        if (!"GET".equals(pertukaran.getRequestMethod())) {
            kirim(pertukaran, 405, "text/plain; charset=utf-8", new byte[0]);
        } else if (jalur.startsWith("/h/")) {
            layaniKode(pertukaran, jalur.substring(3));
        } else if (jalur.equals("/asal")) {
            // dipakai laptop untuk mengetahui alamat internetnya sendiri lewat terowongan
            kirim(pertukaran, 200, "text/plain; charset=utf-8", asalPermintaan(pertukaran).getBytes(StandardCharsets.UTF_8));
        } else if (jalur.equals("/")) {
            kirimPesan(pertukaran, 200, "jam", "Pindai kode QR di layar kelas",
                    "Halaman presensi terbuka sendiri setelah kode QR di layar kelas dipindai dengan kamera HP.");
        } else {
            kirimPesan(pertukaran, 404, "silang", "Halaman tidak ditemukan", "Pindai kode QR di layar kelas untuk membuka presensi.");
        }
    }

    private void layaniKode(HttpExchange pertukaran, String kode) throws IOException {
        SesiPresensi sesi = penyediaSesi.sesiAktif();
        if (sesi == null) {
            kirimPesan(pertukaran, 404, "jam", "Belum ada presensi yang dibuka", "Tunggu dosen membuka presensi, lalu pindai kode di layar kelas.");
            return;
        }
        String perangkat = kenaliPerangkat(pertukaran);
        try {
            sesi.pastikanSejaringan(asalPermintaan(pertukaran));
            TiketFormulir tiket = sesi.bukaFormulir(kode, perangkat);
            Map<String, String> nilai = nilaiFormulir(sesi, tiket);
            nilai.put("kaki", lewatTerowongan(pertukaran) ? "Presensi dikirim lewat internet ke laptop dosen."
                    : "Presensi hanya bisa dikirim dari jaringan WiFi kelas, langsung ke laptop dosen.");
            kirimHtml(pertukaran, 200, Templat.isi(asetTeks("web/formulir.html"), nilai));
        } catch (PresensiDitolakException e) {
            String ikon = e instanceof KodeKedaluwarsaException ? "jam" : "silang";
            kirimPesan(pertukaran, e instanceof KodeKedaluwarsaException ? 410 : 403, ikon, e.getJudul(), e.getMessage());
        }
    }

    private static Map<String, String> nilaiFormulir(SesiPresensi sesi, TiketFormulir tiket) {
        Pertemuan pertemuan = sesi.getPertemuan();
        Map<String, String> nilai = new HashMap<>();
        nilai.put("kelas", sesi.getKelas().getNama());
        nilai.put("pertemuan", "Pertemuan " + pertemuan.getNomor() + ", " + FormatWaktu.tanggalPanjang(pertemuan.getTanggal()));
        nilai.put("topik", pertemuan.getTopik());
        nilai.put("tiket", tiket.getId());
        nilai.put("detik", String.valueOf(SesiPresensi.LAMA_FORMULIR_MS / 1000));
        nilai.put("modeKetik", semuaNimAngka(sesi) ? "numeric" : "text");
        return nilai;
    }

    /** Jika semua NIM di kelas berupa angka, HP menampilkan papan ketik angka yang lebih cepat. */
    private static boolean semuaNimAngka(SesiPresensi sesi) {
        for (Mahasiswa mahasiswa : sesi.getKelas().salinDaftarMahasiswa()) {
            if (!mahasiswa.getKunci().matches("\\d+")) {
                return false;
            }
        }
        return true;
    }

    private static void kirimPesan(HttpExchange pertukaran, int kode, String ikon, String judul, String isi) throws IOException {
        Map<String, String> nilai = new HashMap<>();
        nilai.put("ikon", ikon);
        nilai.put("judul", judul);
        nilai.put("isi", isi);
        kirimHtml(pertukaran, kode, Templat.isi(asetTeks("web/pesan.html"), nilai));
    }
}
