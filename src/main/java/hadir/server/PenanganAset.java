package hadir.server;

import java.io.IOException;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

/**
 * Mengirim berkas pendukung halaman HP: gaya, skrip, dan huruf. Hanya nama yang ada di daftar
 * yang dilayani, jadi alamat seperti /aset/../data tidak bisa membuka berkas lain di laptop.
 */
public class PenanganAset extends PenanganDasar {

    private static final Map<String, String> DAFTAR_ASET = Map.of(
            "gaya.css", "text/css; charset=utf-8",
            "skrip.js", "text/javascript; charset=utf-8",
            "huruf.ttf", "font/ttf",
            "huruf-tebal.ttf", "font/ttf");

    @Override
    protected void layani(HttpExchange pertukaran) throws IOException {
        String nama = pertukaran.getRequestURI().getPath().substring("/aset/".length());
        String jenis = DAFTAR_ASET.get(nama);
        if (jenis == null || !"GET".equals(pertukaran.getRequestMethod())) {
            kirim(pertukaran, 404, "text/plain; charset=utf-8", new byte[0]);
            return;
        }
        byte[] isi = nama.endsWith(".ttf") ? huruf(nama) : aset("web/" + nama);
        kirim(pertukaran, 200, jenis, isi);
    }

    private static byte[] huruf(String nama) throws IOException {
        String berkas = nama.equals("huruf.ttf") ? "AtkinsonHyperlegible-Regular.ttf" : "AtkinsonHyperlegible-Bold.ttf";
        return aset("font/" + berkas);
    }
}
