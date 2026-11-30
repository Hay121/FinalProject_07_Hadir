package hadir.server;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Mencari alamat laptop yang bisa dijangkau HP di jaringan yang sama. Laptop sering punya beberapa
 * alamat (Wi-Fi, hotspot, adaptor VirtualBox), jadi alamat diurutkan dari yang paling mungkin benar.
 */
public final class PencariAlamat {

    /** Alamat bawaan Windows Mobile Hotspot; jika ada, hampir pasti inilah yang dipakai HP. */
    private static final String ALAMAT_HOTSPOT_WINDOWS = "192.168.137.1";
    private static final String[] TANDA_VIRTUAL = {"virtual", "vmware", "vbox", "hyper-v", "vethernet", "docker", "wsl", "loopback"};

    private PencariAlamat() {
    }

    public static List<AlamatLokal> cari() {
        List<AlamatLokal> hasil = new ArrayList<>();
        try {
            for (NetworkInterface adaptor : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (adaptor.isUp() && !adaptor.isLoopback()) {
                    tambahAlamat(adaptor, hasil);
                }
            }
        } catch (SocketException e) {
            // daftar adaptor tidak bisa dibaca; hasil kosong ditangani tampilan dengan pesan yang jelas
        }
        hasil.sort(Comparator.comparingInt(AlamatLokal::getPeringkat).thenComparing(AlamatLokal::getAlamat));
        return hasil;
    }

    private static void tambahAlamat(NetworkInterface adaptor, List<AlamatLokal> hasil) {
        String nama = adaptor.getDisplayName() == null ? adaptor.getName() : adaptor.getDisplayName();
        for (InetAddress alamat : Collections.list(adaptor.getInetAddresses())) {
            // hanya alamat IPv4 jaringan lokal; 169.254.x.x berarti adaptor tidak mendapat alamat sungguhan
            if (alamat instanceof Inet4Address && alamat.isSiteLocalAddress()) {
                hasil.add(new AlamatLokal(alamat.getHostAddress(), nama, peringkat(alamat.getHostAddress(), nama)));
            }
        }
    }

    static int peringkat(String alamat, String namaAdaptor) {
        String nama = namaAdaptor.toLowerCase(Locale.ROOT);
        if (alamat.equals(ALAMAT_HOTSPOT_WINDOWS)) {
            return 0;
        }
        for (String tanda : TANDA_VIRTUAL) {
            if (nama.contains(tanda)) {
                return 3;
            }
        }
        boolean nirkabel = nama.contains("wi-fi") || nama.contains("wifi") || nama.contains("wireless") || nama.contains("wlan");
        return nirkabel ? 1 : 2;
    }
}
