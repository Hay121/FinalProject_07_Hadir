# Makalah Hadir

<p align="center">
  <b>MAKALAH PROJECT PEMROGRAMAN BERORIENTASI OBJEK</b><br><br>
  <i>Aplikasi Desktop Java dengan Swing</i><br><br>
  <b>Hadir: Aplikasi Presensi Kelas dengan Kode QR Dinamis</b><br><br>
  Diajukan untuk Memenuhi Tugas Mata Kuliah Pemrograman Berorientasi Objek<br>
  <b>Dosen : Dr. Afrizal Doewes, S.Kom., M.Sc.</b><br><br>
  <img src="gambar/logo-uns.png" width="170" alt="Logo Universitas Sebelas Maret"><br><br>
  <b>Oleh Kelompok 7 :</b>
</p>

<div align="center">

| No | Nama | NIM |
| :-: | --- | --- |
| 1 | Ahmad Fahmi Haykal | L0125001 |
| 2 | Fauzan Akbar Navis | L0125041 |
| 3 | Panji Afan Ridhani | L0125089 |

</div>

<p align="center">
  <b>PROGRAM STUDI INFORMATIKA<br>FAKULTAS TEKNOLOGI INFORMASI DAN SAINS DATA<br>UNIVERSITAS SEBELAS MARET<br>2026</b>
</p>

---

> Ini versi Markdown dari makalah, supaya bisa dibaca langsung di repositori. Versi cetaknya ada di
> [Makalah_07_Hadir.pdf](../kelengkapan/Makalah_07_Hadir.pdf). Bedanya, di versi ini potongan kode ditampilkan utuh tanpa dipotong per
> baris, dan setiap potongan diberi tautan ke berkas sumbernya.

## Daftar Isi

- [BAB I: Latar Belakang dan Permasalahan](#bab-i-latar-belakang-dan-permasalahan)
  - [1.1 Latar Belakang](#11-latar-belakang)
  - [1.2 Rumusan Masalah](#12-rumusan-masalah)
  - [1.3 Tujuan](#13-tujuan)
  - [1.4 Batasan Masalah](#14-batasan-masalah)
- [BAB II: Solusi dan Penyelesaian](#bab-ii-solusi-dan-penyelesaian)
  - [2.1 Gambaran Umum](#21-gambaran-umum)
  - [2.2 Alur Presensi](#22-alur-presensi)
  - [2.3 Dua Jalur Jaringan](#23-dua-jalur-jaringan)
  - [2.4 Teknologi yang Digunakan](#24-teknologi-yang-digunakan)
  - [2.5 Struktur Program](#25-struktur-program)
- [BAB III: Fitur Utama Aplikasi dan Penjelasan Source Code](#bab-iii-fitur-utama-aplikasi-dan-penjelasan-source-code)
  - [3.1 Kelola Kelas dan Daftar Mahasiswa](#31-kelola-kelas-dan-daftar-mahasiswa)
  - [3.2 Kode QR yang Berganti dan Tidak Bisa Dipalsukan](#32-kode-qr-yang-berganti-dan-tidak-bisa-dipalsukan)
  - [3.3 Presensi dari HP dan Aturan Satu HP Satu NIM](#33-presensi-dari-hp-dan-aturan-satu-hp-satu-nim)
  - [3.4 Alasan Penolakan sebagai Exception](#34-alasan-penolakan-sebagai-exception)
  - [3.5 Banyak HP Sekaligus: Multithreading](#35-banyak-hp-sekaligus-multithreading)
  - [3.6 Layar Proyektor dan Umpan Balik](#36-layar-proyektor-dan-umpan-balik)
  - [3.7 Rekap, Koreksi oleh Dosen, dan Ekspor ke Excel](#37-rekap-koreksi-oleh-dosen-dan-ekspor-ke-excel)
  - [3.8 Penyimpanan Otomatis](#38-penyimpanan-otomatis)
  - [3.9 Mode Internet untuk WiFi Kampus](#39-mode-internet-untuk-wifi-kampus)
  - [3.10 Pengujian](#310-pengujian)
  - [3.11 Peta Materi PBO](#311-peta-materi-pbo)
- [BAB IV: Challenge dan Opportunity](#bab-iv-challenge-dan-opportunity)
  - [4.1 Challenge](#41-challenge)
  - [4.2 Keterbatasan](#42-keterbatasan)
  - [4.3 Opportunity](#43-opportunity)
- [BAB V: Penutup](#bab-v-penutup)
  - [5.1 Kesimpulan](#51-kesimpulan)
  - [5.2 Saran](#52-saran)
- [Daftar Pustaka](#daftar-pustaka)

## BAB I: Latar Belakang dan Permasalahan

### 1.1 Latar Belakang

Presensi adalah bagian kecil dari perkuliahan, tetapi hampir selalu menyita waktu. Cara yang paling sering kami temui ada dua: lembar tanda tangan yang diedarkan dari meja ke meja, atau dosen memanggil nama mahasiswa satu per satu. Untuk kelas berisi 30 sampai 40 orang, memanggil nama saja bisa memakan lima menit lebih di awal kuliah.

Lembar tanda tangan memang lebih cepat, tetapi punya masalah yang sudah jadi rahasia umum, yaitu titip absen. Mahasiswa yang tidak datang cukup meminta temannya menandatangani namanya, dan dosen hampir tidak mungkin memeriksa tanda tangan satu per satu. Setelah kuliah, lembar itu juga masih harus direkap manual ke spreadsheet, dan rekap manual rawan salah ketik.

Sebagian dosen sudah beralih ke presensi dengan kode QR. Masalahnya, kalau kode QR-nya tidak pernah berubah, kode itu bisa difoto lalu dikirim ke grup WhatsApp, sehingga mahasiswa yang tidak hadir tetap bisa presensi dari kos. Titip absennya tidak hilang, hanya pindah bentuk.

Kode QR yang terus berganti memang membuat foto QR cepat basi, tetapi itu belum cukup. Mahasiswa yang ada di kelas masih bisa mengirim kode terbaru ke temannya lewat WhatsApp dalam hitungan detik. Karena itu presensi juga harus dibatasi supaya hanya bisa dikirim dari HP yang benar-benar ada di kelas, yaitu HP yang tersambung ke jaringan yang sama dengan laptop dosen, misalnya sama-sama di WiFi kampus. HP yang memakai data seluler atau WiFi kos otomatis tidak bisa ikut presensi.

Dari situ kami ingin membuat aplikasi presensi yang cepat untuk dosen, mudah untuk mahasiswa, dan lebih sulit dicurangi. Aplikasi ini kami beri nama **Hadir**. Proyek ini sekaligus menjadi tempat kami menerapkan materi Pemrograman Berorientasi Objek yang kami pelajari satu semester, dari class dan object sampai multithreading.

### 1.2 Rumusan Masalah

1. Bagaimana membuat presensi kelas yang selesai dalam beberapa menit tanpa memanggil nama satu per satu?
2. Bagaimana mencegah titip absen, termasuk lewat foto kode QR yang disebarkan ke luar kelas?
3. Bagaimana mahasiswa bisa presensi lewat HP tanpa harus memasang aplikasi tambahan?
4. Bagaimana data kehadiran langsung tersimpan dan bisa direkap tanpa diketik ulang?
5. Bagaimana menerapkan materi PBO dalam satu aplikasi yang benar-benar bisa dipakai, bukan sekadar contoh terpisah?

### 1.3 Tujuan

1. Membuat aplikasi desktop Java untuk dosen yang menampilkan kode QR yang terus berganti di proyektor (bawaan setiap 30 detik).
2. Membuat halaman presensi yang terbuka langsung di browser HP setelah kode QR dipindai.
3. Menerapkan aturan yang mempersulit titip absen: kode yang cepat kedaluwarsa, satu HP untuk satu NIM, dan pembatasan jaringan.
4. Menyimpan kehadiran secara otomatis dan menyediakan rekap yang bisa dikoreksi dosen serta diekspor ke Excel.
5. Menerapkan dua belas materi PBO di bagian aplikasi yang memang membutuhkannya.

### 1.4 Batasan Masalah

1. Aplikasi dijalankan di laptop dosen (Windows, Linux, atau macOS) dengan Java 17 atau lebih baru.
2. Data disimpan dalam berkas teks, bukan database, karena dipakai oleh satu dosen di satu laptop.
3. Presensi hanya bisa dikirim dari HP yang tersambung ke jaringan yang sama dengan laptop dosen, misalnya WiFi kampus. Kami tidak memakai GPS untuk mengecek lokasi mahasiswa.
4. Aplikasi mempersulit titip absen, tetapi tidak menghilangkannya sepenuhnya. Mahasiswa yang sengaja memakai mode penyamaran browser di dalam kelas masih bisa mencatat lebih dari satu NIM.

## BAB II: Solusi dan Penyelesaian

### 2.1 Gambaran Umum

Hadir adalah aplikasi desktop Java untuk dosen. Saat presensi dibuka, laptop menyalakan server web kecil, dan proyektor menampilkan kode QR yang terus berganti. Lama tampil setiap kode bisa diatur dosen dari 10 sampai 120 detik, dengan bawaan 30 detik. Mahasiswa memindai kode itu dengan kamera HP, mengisi NIM, lalu dalam beberapa detik HP-nya menampilkan layar hijau disertai bunyi dan getar.

Syaratnya, HP harus tersambung ke jaringan yang sama dengan laptop dosen, misalnya sama-sama di WiFi kampus. HP yang memakai data seluler atau WiFi lain akan ditolak, jadi kode QR yang dikirim ke grup tidak bisa dipakai dari kos. Cara kerja pembatasan jaringan ini kami jelaskan di subbab 2.3.

Pada saat yang sama, nama mahasiswa itu muncul di layar proyektor dan di tabel laptop dosen. Setelah presensi ditutup, yang belum tercatat otomatis dihitung Alpa, dan rekapnya bisa langsung diekspor ke Excel.

<p align="center"><img src="gambar/dosen.png" width="760" alt="Tampilan aplikasi dosen saat presensi berjalan"><br><em>Gambar 2.1 Tampilan aplikasi dosen saat presensi berjalan</em></p>

Kami sengaja tidak membuat aplikasi Android untuk mahasiswa. Kalau harus dipasang dulu, pasti ada yang memori HP-nya penuh, memakai iPhone, atau lupa memasang sebelum kuliah. Dengan halaman web, yang dibutuhkan hanya kamera dan browser bawaan HP.

<p align="center"><img src="gambar/hp.png" width="620" alt="Tampilan halaman presensi di HP mahasiswa"><br><em>Gambar 2.2 Tampilan halaman presensi di HP mahasiswa</em></p>

### 2.2 Alur Presensi

1. Dosen memilih kelas, lalu mengisi topik, jam mulai, dan batas terlambat.
2. Dosen memilih jaringan: **Lewat internet** jika laptop dan HP mahasiswa memakai WiFi kampus, atau **Langsung** jika memakai hotspot laptop atau WiFi rumah. Setelah itu dosen menekan **Mulai presensi**.
3. Laptop menyalakan server presensi. Pada mode Lewat internet, laptop juga membuka jalur Cloudflare Tunnel. Proyektor lalu menampilkan kode QR beserta garis hitung mundur di tepinya.
4. Mahasiswa yang HP-nya tersambung ke jaringan yang sama memindai kode QR, dan HP membuka halaman presensi.
5. Server memeriksa tiga hal: HP berasal dari jaringan yang sama dengan laptop, kode QR asli buatan aplikasi (bukan diketik atau diubah sendiri), dan kodenya masih berlaku. Kalau lolos, HP mendapat formulir NIM seperti Gambar 2.2 (a).
6. Mahasiswa mengisi NIM. Server memeriksa apakah NIM terdaftar, belum tercatat, dan HP itu belum dipakai untuk NIM lain.
7. HP menampilkan hasilnya: hijau jika tercatat, merah beserta alasannya jika ditolak. Laptop berbunyi dan proyektor menampilkan nama yang baru masuk.
8. Dosen menutup presensi. Mahasiswa yang belum tercatat dihitung Alpa, dan seluruh data tersimpan otomatis.

Pemeriksaan jaringan pada langkah 5 hanya dilakukan aplikasi pada mode Lewat internet. Pada mode Langsung, HP dari jaringan lain memang tidak bisa menjangkau laptop, jadi pembatasannya terjadi dengan sendirinya. Pemeriksaan keaslian kode kami jelaskan di subbab 3.2.

### 2.3 Dua Jalur Jaringan

HP harus bisa menghubungi server yang berjalan di laptop dosen. Di awal kami mengira cukup satu WiFi, tetapi ternyata WiFi kampus memisahkan setiap perangkat, sehingga kami menyediakan dua jalur.

**Tabel 2.1 Jalur jaringan yang disediakan Hadir**

| Jalur | Dipakai saat | Cara kerja |
| --- | --- | --- |
| Langsung | Hotspot laptop, WiFi rumah atau kos, router sendiri | HP membuka alamat IP laptop di jaringan yang sama. Tidak butuh internet. |
| Lewat internet | WiFi kampus (SSO) yang memisahkan antarperangkat | Laptop membuka jalur Cloudflare Tunnel dan HP membuka alamat publiknya. Hanya HP yang sambungan internetnya milik jaringan yang sama dengan laptop yang diterima. |

Bagaimana kami sampai pada jalur kedua kami ceritakan di BAB IV.

### 2.4 Teknologi yang Digunakan

**Tabel 2.2 Teknologi yang digunakan**

| Bagian | Yang dipakai | Alasan |
| --- | --- | --- |
| Bahasa | Java 17 | Versi LTS, dan semua materi PBO kami pelajari dengan Java. |
| Tampilan laptop | Swing dengan FlatLaf 3.7.2 | Swing sudah bawaan Java. FlatLaf membuat tampilannya modern tanpa mengubah cara menulis kode Swing. |
| Kode QR | ZXing core 3.5.3 | Kami hanya memakai bagian pembuat matriks QR-nya, lalu menggambar kotak-kotaknya sendiri. |
| Server web | com.sun.net.httpserver bawaan JDK | Cukup untuk tiga alamat saja, jadi tidak perlu framework besar. |
| Halaman HP | HTML, CSS, dan JavaScript biasa | Bunyi dibuat dengan Web Audio, getar dengan Vibration API. |
| Huruf | Atkinson Hyperlegible | Dirancang supaya mudah dibaca dari jauh, cocok untuk proyektor. |
| Mode internet | cloudflared (Cloudflare Tunnel) dan RIPEstat | Keduanya bisa dipakai tanpa akun. cloudflared diunduh otomatis saat pertama kali dibutuhkan. |
| Penyimpanan | Berkas teks bertab | Bisa dibuka dengan Notepad, jadi mudah diperiksa. |

### 2.5 Struktur Program

Program terdiri dari 88 berkas Java (class, interface, dan enum) dengan total 7.186 baris kode, dibagi ke delapan package sesuai tanggung jawabnya. Setiap class kami awali dengan komentar dua sampai tiga baris yang menjelaskan tugasnya.

**Tabel 2.3 Pembagian package**

| Package | Isi | Contoh class |
| --- | --- | --- |
| model | Data inti perkuliahan | Kelas, Mahasiswa, Pertemuan, Kehadiran, StatusKehadiran |
| presensi | Aturan presensi dan kode QR | SesiPresensi, PembuatKode, TiketFormulir, PenyaringAsal |
| galat | Alasan presensi ditolak | PresensiDitolakException dan delapan turunannya, DataRusakException |
| server | Server web untuk HP dan mode internet | ServerPresensi, PenanganCatat, Terowongan, PemilikJaringan |
| penyimpanan | Berkas data, impor, ekspor | PenyimpanKelas, ImporMahasiswa, EksporRekap, Pengaturan |
| suara | Nada konfirmasi di laptop | PemutarBunyi |
| teks | Olah teks | Nim, Json, Templat, FormatWaktu |
| ui | Semua layar Swing | JendelaUtama, KanvasProyektor, PanelRekap, DialogPertemuan |

## BAB III: Fitur Utama Aplikasi dan Penjelasan Source Code

Bagian ini membahas fitur utama Hadir satu per satu, masing-masing dengan potongan kode aslinya. Potongan kode diambil langsung dari proyek; beberapa hanya kami ambil sebagian supaya tidak terlalu panjang. Di akhir bab ada tabel yang memetakan dua belas materi PBO ke bagian program yang memakainya.

### 3.1 Kelola Kelas dan Daftar Mahasiswa

Dosen bisa membuat kelas, mengubah nama atau kodenya, dan menghapusnya. Daftar mahasiswa bisa diisi dengan tiga cara: menambah satu per satu, mengimpor berkas CSV, atau menempel langsung dua kolom NIM dan Nama yang disalin dari Excel. Semua isian bisa dikoreksi kalau ada yang salah ketik.

Data satu mahasiswa disimpan di class `Mahasiswa`. Semua field-nya `private final` dan tidak ada setter, jadi isi object tidak bisa diubah sembarangan dari class lain. Constructor langsung menolak data yang tidak masuk akal.

```java
public final class Mahasiswa {

    private final String nim;
    private final String kunci;
    private final String nama;

    public Mahasiswa(String nim, String nama) {
        if (nim == null || Nim.baku(nim).isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nim = nim.trim();
        this.kunci = Nim.baku(nim);
        this.nama = nama.trim().replaceAll("\\s+", " ");
    }
```

<sub>Kode lengkap: [`src/main/java/hadir/model/Mahasiswa.java`](../src/main/java/hadir/model/Mahasiswa.java)</sub>

Field `kunci` adalah NIM yang sudah dibakukan oleh method `Nim.baku()`. Method ini membuang semua karakter selain huruf dan angka, lalu mengubahnya ke huruf besar. Hasilnya, NIM yang diketik "23.0512.1004" atau "230512 1004" di HP tetap dikenali sebagai mahasiswa yang sama.

```java
public static String baku(String nim) {
    if (nim == null) {
        return "";
    }
    return nim.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
}
```

<sub>Kode lengkap: [`src/main/java/hadir/teks/Nim.java`](../src/main/java/hadir/teks/Nim.java)</sub>

Karena `Mahasiswa` tidak punya setter, koreksi NIM dilakukan dengan membuat object baru lalu menukarnya lewat `Kelas.gantiMahasiswa()`. Method itu sekaligus memindahkan catatan kehadiran dari NIM lama ke NIM baru di semua pertemuan, jadi riwayat kehadirannya tidak hilang.

### 3.2 Kode QR yang Berganti dan Tidak Bisa Dipalsukan

Kode QR di proyektor berganti secara berkala. Lama tampilnya bisa diatur dosen dari 10 sampai 120 detik, dengan bawaan 30 detik. Waktu dibagi menjadi slot; slot ke berapa saat ini dihitung dari waktu sekarang dibagi lama slot. Isi kode QR adalah nomor slot itu ditambah tanda tangan digital.

```java
public String kodeUntuk(long waktuMilis) {
    long slot = slotUntuk(waktuMilis);
    return Long.toString(slot, 36) + "-" + tanda(slot);
}

private String tanda(long slot) {
    try {
        Mac mac = Mac.getInstance(ALGORITMA);
        mac.init(new SecretKeySpec(rahasia, ALGORITMA));
        byte[] hasil = mac.doFinal((idSesi + ":" + slot).getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(hasil, 12));
    } catch (GeneralSecurityException e) {
        throw new IllegalStateException("HmacSHA256 tidak tersedia di Java ini.", e);
    }
}
```

<sub>Kode lengkap: [`src/main/java/hadir/presensi/PembuatKode.java`](../src/main/java/hadir/presensi/PembuatKode.java)</sub>

Tanda tangan di sini bukan tanda tangan orang, melainkan deretan karakter hasil perhitungan HMAC-SHA256 dari nomor slot dan sebuah kunci rahasia 32 byte. Saat kode dipindai, server menghitung ulang tanda tangan itu dengan kunci yang sama; kalau hasilnya berbeda, berarti kode itu tidak dibuat oleh aplikasi. Kunci ini dibuat acak dengan `SecureRandom` setiap presensi dibuka dan tidak pernah keluar dari laptop. Tanpa kunci itu, orang tidak bisa membuat kode yang sah untuk slot berikutnya, walaupun sudah melihat banyak kode sebelumnya.

Ada beberapa pertimbangan kecil di kode ini. Nomor slot ditulis dalam basis 36 (angka dan huruf) supaya pendek, dan tanda tangan hanya diambil 12 byte. Makin pendek isinya, makin renggang kotak-kotak QR-nya, sehingga lebih mudah dipindai dari bangku belakang.

Kode yang baru saja berganti tidak langsung ditolak, tetapi masih diterima selama 10 detik. Tenggang ini kami tambahkan untuk mahasiswa yang memindai tepat di detik terakhir, misalnya karena kamera HP-nya lambat fokus. Angka 10 detik ini tetap, tidak ikut berubah walaupun lama tampil kode diatur.

Contohnya dengan pengaturan bawaan 30 detik: kode A tampil pukul 07.30.00 dan diganti kode B pukul 07.30.30. Kode A masih diterima sampai 07.30.40, lalu ditolak karena kedaluwarsa. Jadi sebuah kode paling lama bisa dipakai 40 detik sejak muncul.

**Tabel 3.1 Contoh masa berlaku kode QR dengan pengaturan 30 detik**

| Pukul | Kode di layar | Jika kode A dipindai |
| --- | --- | --- |
| 07.30.00 sampai 07.30.29 | A | Diterima |
| 07.30.30 sampai 07.30.39 | B | Masih diterima (tenggang 10 detik) |
| 07.30.40 dan seterusnya | B | Ditolak, kode kedaluwarsa |

Tenggangnya sengaja dibuat pendek. Kalau kode lama diterima satu putaran penuh, kode 30 detik akan berlaku sampai 60 detik, dan foto QR yang dikirim ke grup jadi lebih lama berguna.

### 3.3 Presensi dari HP dan Aturan Satu HP Satu NIM

Server presensi memakai `com.sun.net.httpserver` bawaan JDK dengan delapan thread. Saat HP membuka kode QR yang sah, server memberi formulir NIM yang berlaku dua menit. Lama formulir ini tetap dan tidak bisa diatur, karena dua menit sudah cukup untuk mengetik NIM.

Formulir itu juga hanya berlaku untuk HP yang membukanya. Saat pertama kali membuka halaman, setiap HP mendapat cookie berisi tanda pengenal acak, dan formulir dicatat atas tanda pengenal itu. Kalau isi formulir disalin lalu dikirim dari HP lain, tanda pengenalnya berbeda sehingga kirimannya ditolak. Aturan ini kami uji dua kali: di uji aturan presensi dan lewat server sungguhan.

Setiap kiriman NIM diperiksa oleh method `periksaPermintaan()` di class `SesiPresensi`. Urutan pemeriksaannya terlihat jelas dari kodenya, dan setiap aturan yang dilanggar melempar exception sendiri.

```java
private Mahasiswa periksaPermintaan(String idTiket, String perangkat, String nimMasukan) throws PresensiDitolakException {
    pastikanTerbuka();
    TiketFormulir tiket = idTiket == null ? null : daftarTiket.get(idTiket);
    if (tiket == null || !tiket.isBerlakuUntuk(perangkat, jam.millis())) {
        throw new FormulirKedaluwarsaException();
    }
    Mahasiswa mahasiswa = kelas.cariMahasiswa(nimMasukan);
    if (mahasiswa == null) {
        throw new NimTidakTerdaftarException(nimMasukan == null ? "" : nimMasukan, kelas.getNama());
    }
    Kehadiran sebelumnya = pertemuan.getKehadiran(mahasiswa.getKunci());
    // Izin atau Sakit yang diisi dosen boleh ditimpa jika ternyata mahasiswanya datang
    if (sebelumnya != null && sebelumnya.getStatus().isDihitungHadir()) {
        throw new SudahHadirException(mahasiswa.getNama(), sebelumnya.getWaktu().format(FORMAT_JAM));
    }
    String kunciLain = nimPerPerangkat.get(perangkat);
    if (kunciLain != null && !kunciLain.equals(mahasiswa.getKunci())) {
        throw new PerangkatSudahDipakaiException(kelas.cariMahasiswa(kunciLain).getNama());
    }
    return mahasiswa;
}
```

<sub>Kode lengkap: [`src/main/java/hadir/presensi/SesiPresensi.java`](../src/main/java/hadir/presensi/SesiPresensi.java)</sub>

Pemeriksaan terakhir adalah aturan satu HP satu NIM. Map `nimPerPerangkat` mencatat NIM mana yang sudah dikirim dari setiap HP, sehingga satu HP tidak bisa dipakai untuk mengabsenkan teman. Status kehadiran disimpan sebagai enum `StatusKehadiran`, yang punya penanda `dihitungHadir`. Hadir dan Terlambat bernilai true, sedangkan Izin, Sakit, dan Alpa bernilai false, jadi perhitungan persentase cukup memanggil isDihitungHadir() tanpa deretan if.

### 3.4 Alasan Penolakan sebagai Exception

Presensi bisa ditolak karena banyak alasan, dan mahasiswa perlu tahu alasannya supaya bisa memperbaiki. Semua alasan itu kami buat sebagai turunan dari class abstrak `PresensiDitolakException`. Class induk ini menyimpan judul singkat, penjelasan untuk mahasiswa, dan penanda apakah mahasiswa cukup memperbaiki isian atau harus memindai ulang.

**Tabel 3.2 Turunan PresensiDitolakException**

| Exception | Kapan terjadi |
| --- | --- |
| KodeTidakSahException | Kode QR bukan buatan aplikasi, misalnya alamatnya diketik atau diubah sendiri, atau berasal dari presensi lain |
| KodeKedaluwarsaException | Kode QR sudah diganti lebih dari 10 detik yang lalu (lihat contoh di subbab 3.2) |
| FormulirKedaluwarsaException | Formulir NIM sudah terbuka lebih dari dua menit, atau dikirim dari HP lain yang bukan HP pembukanya |
| NimTidakTerdaftarException | NIM tidak ada di daftar kelas, biasanya salah ketik |
| SudahHadirException | Mahasiswa itu sudah tercatat hadir di pertemuan yang sama |
| PerangkatSudahDipakaiException | HP ini sudah dipakai untuk NIM lain |
| SesiDitutupException | Dosen sudah menutup presensi |
| LuarJaringanException | Pada mode Lewat internet, HP tidak memakai jaringan yang sama dengan laptop |

Setiap turunan cukup mengisi kalimatnya lewat constructor induk, contohnya:

```java
public class SudahHadirException extends PresensiDitolakException {
    public SudahHadirException(String nama, String jam) {
        super("Sudah tercatat", nama + " sudah tercatat hadir pukul " + jam + ". Tidak perlu presensi lagi.", false);
    }
}
```

<sub>Kode lengkap: [`src/main/java/hadir/galat/SudahHadirException.java`](../src/main/java/hadir/galat/SudahHadirException.java)</sub>

Keuntungannya terasa di server. Penangan kiriman NIM tidak perlu tahu ada berapa jenis penolakan; ia cukup menangkap class induknya. Inilah contoh polymorphism yang paling kami sukai di proyek ini, karena menambah alasan penolakan baru tidak mengubah kode server sama sekali.

```java
try {
    sesi.pastikanSejaringan(asalPermintaan(pertukaran));
    HasilPencatatan hasil = sesi.catat(formulir.get("tiket"), perangkat, formulir.getOrDefault("nim", ""));
    kirimJson(pertukaran, 200, berhasil(sesi, hasil));
} catch (PresensiDitolakException e) {
    kirimJson(pertukaran, 200, tolak(e.getJudul(), e.getMessage(), e.isBisaDicobaLagi()));
}
```

<sub>Kode lengkap: [`src/main/java/hadir/server/PenanganCatat.java`](../src/main/java/hadir/server/PenanganCatat.java)</sub>

Saat `LuarJaringanException` ditambahkan untuk mode internet, blok `catch` di atas tidak kami ubah. Halaman HP langsung menampilkan judul dan penjelasan barunya.

### 3.5 Banyak HP Sekaligus: Multithreading

Di kelas, puluhan mahasiswa memindai kode dalam waktu yang hampir bersamaan, jadi server melayani setiap HP di thread yang berbeda. Masalah muncul kalau dua kiriman dengan NIM yang sama datang bersamaan. Tanpa pengaman, keduanya bisa sama-sama lolos pemeriksaan "sudah hadir?" sebelum salah satunya sempat mencatat.

Karena itu method `catat()` kami beri kata kunci `synchronized`, sehingga pemeriksaan dan pencatatan berjalan sebagai satu kesatuan. Di dalamnya juga ada `assert` untuk memastikan setelah tercatat, kehadirannya benar-benar tersimpan dan tiket formulirnya tidak bisa dipakai lagi.

```java
public synchronized HasilPencatatan catat(String idTiket, String perangkat, String nimMasukan) throws PresensiDitolakException {
    try {
        Mahasiswa mahasiswa = periksaPermintaan(idTiket, perangkat, nimMasukan);
        LocalDateTime waktu = LocalDateTime.now(jam).withNano(0);
        Kehadiran kehadiran = new Kehadiran(mahasiswa.getKunci(), pertemuan.statusUntukWaktu(waktu), waktu, CaraPencatatan.QR);
        pertemuan.catat(kehadiran);
        nimPerPerangkat.put(perangkat, mahasiswa.getKunci());
        daftarTiket.remove(idTiket);
        assert pertemuan.getKehadiran(mahasiswa.getKunci()) == kehadiran && !daftarTiket.containsKey(idTiket)
                : "setelah tercatat, kehadiran harus tersimpan dan tiketnya tidak bisa dipakai lagi";
        HasilPencatatan hasil = new HasilPencatatan(mahasiswa, kehadiran, pertemuan.menitTerlambat(waktu));
        for (PendengarSesi pendengar : daftarPendengar) {
            pendengar.kehadiranTercatat(hasil);
        }
        return hasil;
    } catch (PresensiDitolakException e) {
        laporkanPenolakan(e, nimMasukan);
        throw e;
    }
}
```

<sub>Kode lengkap: [`src/main/java/hadir/presensi/SesiPresensi.java`](../src/main/java/hadir/presensi/SesiPresensi.java)</sub>

Kami menguji ini dengan mengirim 200 permintaan dengan NIM yang sama secara bersamaan. Hasilnya tepat satu yang tercatat. Dengan 60 HP berbeda yang mengirim bersamaan, semuanya tercatat.

Aturan kedua yang harus dipegang adalah aturan Swing: komponen tampilan hanya boleh diubah dari Event Dispatch Thread (EDT). Kabar "ada yang baru hadir" datang dari thread server, jadi kami memindahkannya ke EDT dengan `SwingUtilities.invokeLater()`.

```java
@Override
public void kehadiranTercatat(HasilPencatatan hasil) {
    SwingUtilities.invokeLater(() -> {
        if (hasil.getKehadiran().getCara() == CaraPencatatan.QR) {
            bunyi.berhasil();
            tampilanSesi.tambahKabar(kabarDari(hasil));
        }
        setelahDataBerubah();
    });
}
```

<sub>Kode lengkap: [`src/main/java/hadir/ui/JendelaUtama.java`](../src/main/java/hadir/ui/JendelaUtama.java)</sub>

Thread juga kami pakai di tempat lain. Data dimuat dan jalur internet dibuka dengan `SwingWorker` supaya jendela tidak membeku, berkas disimpan oleh satu thread penyimpan khusus, dan nada di laptop diputar di thread sendiri dengan antrean paling banyak tiga bunyi.

### 3.6 Layar Proyektor dan Umpan Balik

Layar proyektor digambar sendiri oleh class `KanvasProyektor`, turunan `JComponent`, dengan meng-override `paintComponent()`. Semua posisi ditulis untuk ukuran 1280 × 720, lalu diskalakan sesuai layar yang dipakai, sehingga tampilannya tetap proporsional di proyektor mana pun. Sebuah `javax.swing.Timer` berdetak setiap 33 milidetik untuk menggerakkan animasinya.

Unsur yang paling terlihat adalah garis biru di tepi kartu QR yang memendek sampai kode berganti, ditambah angka sisa detik di pojoknya. Saat kode baru muncul, kodenya "menyala" dari putih selama seperempat detik, tanda bahwa kodenya sudah berganti.

```java
KodeQr.gambar(g2, pola, 112, 156, 376, Tema.TINTA);
double umurQr = (System.nanoTime() - waktuGantiQr) / 1e9;
if (umurQr < 0.28) {
    // kode baru muncul dari putih dalam seperempat detik, tanda bahwa kodenya berganti
    g2.setColor(new Color(255, 255, 255, (int) (255 * (1 - umurQr / 0.28))));
    g2.fillRect(100, 144, 400, 400);
}
gambarHitungMundur(g2, kartu);
```

<sub>Kode lengkap: [`src/main/java/hadir/ui/KanvasProyektor.java`](../src/main/java/hadir/ui/KanvasProyektor.java)</sub>

Di samping QR, proyektor menampilkan jumlah yang sudah hadir dan nama-nama yang baru masuk. Penolakan juga ditampilkan, tetapi tanpa NIM, supaya mahasiswa yang salah ketik tidak dipermalukan di depan kelas.

<p align="center"><img src="gambar/proyektor.png" width="760" alt="Layar proyektor saat presensi berjalan"><br><em>Gambar 3.1 Layar proyektor saat presensi berjalan</em></p>

Umpan balik di HP dibuat dengan JavaScript: layar hijau dengan bunyi pendek dan getar sekali jika berhasil, layar merah beserta alasannya dan getar dua kali jika ditolak. Getar ini hanya terasa di HP Android. Menurut data kompatibilitas Can I use, Safari di iPhone belum mendukung fitur getar (Vibration API), dan semua browser di iPhone memakai mesin Safari, jadi di iPhone layar dan pesannya tetap muncul tetapi tanpa getar. Di laptop, `PemutarBunyi` membuat nada sinus sendiri lewat `javax.sound.sampled`, jadi tidak ada berkas suara yang perlu disertakan.

### 3.7 Rekap, Koreksi oleh Dosen, dan Ekspor ke Excel

Tab Rekap menampilkan tabel mahasiswa terhadap pertemuan, lengkap dengan persentase kehadiran. Mahasiswa yang kehadirannya di bawah 75% ditandai merah. Sel bisa diklik untuk mengoreksi status, misalnya mengubah Alpa menjadi Izin karena mahasiswanya menyerahkan surat.

<p align="center"><img src="gambar/rekap.png" width="760" alt="Tab Rekap setelah presensi ditutup"><br><em>Gambar 3.2 Tab Rekap setelah presensi ditutup</em></p>

Pertemuan juga bisa dikoreksi: tanggal, jam mulai, topik, dan batas terlambat. Bagian yang paling perlu dipikirkan adalah apa yang terjadi pada status yang sudah tercatat. Kami memutuskan status hasil pindai QR dihitung ulang, karena status itu bergantung pada jam mulai dan batas terlambat, sedangkan status yang diisi dosen (Izin, Sakit) dibiarkan.

```java
public synchronized void ubah(LocalDate tanggalBaru, LocalTime jamBaru, String topikBaru, int batasBaru) {
    isi(tanggalBaru, jamBaru, topikBaru, batasBaru);
    for (Map.Entry<String, Kehadiran> catatan : daftarKehadiran.entrySet()) {
        Kehadiran lama = catatan.getValue();
        LocalDateTime waktu = LocalDateTime.of(tanggal, lama.getWaktu().toLocalTime());
        StatusKehadiran status = lama.getCara() == CaraPencatatan.QR ? statusUntukWaktu(waktu) : lama.getStatus();
        catatan.setValue(new Kehadiran(lama.getKunciNim(), status, waktu, lama.getCara()));
    }
}
```

<sub>Kode lengkap: [`src/main/java/hadir/model/Pertemuan.java`](../src/main/java/hadir/model/Pertemuan.java)</sub>

Rekap diekspor sebagai berkas CSV. Pemisahnya titik koma dan berkasnya diawali penanda UTF-8 (BOM), karena Excel dengan pengaturan bahasa Indonesia memakai titik koma sebagai pemisah kolom. Tanpa dua hal itu, berkas akan terbuka di Excel sebagai satu kolom panjang atau dengan huruf yang rusak.

### 3.8 Penyimpanan Otomatis

Setiap perubahan disimpan otomatis paling lambat 1,5 detik setelah terjadi, dan sekali lagi saat aplikasi ditutup. Data satu kelas disimpan dalam satu berkas teks bertab di folder Hadir di dalam folder pengguna, misalnya `C:\Users\nama\Hadir\kelas\PBO-A.txt`.

```java
public synchronized void simpan(Kelas kelas) throws IOException {
    Files.createDirectories(folder);
    Path tujuan = folder.resolve(kelas.getKode() + ".txt");
    Path sementara = folder.resolve(kelas.getKode() + ".txt.tmp");
    try (BufferedWriter penulis = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
        penulis.write("# Data kelas aplikasi Hadir. Berkas teks bertab; sebaiknya tidak diubah dengan tangan.\n");
        penulis.write(gabung("KELAS", kelas.getKode(), kelas.getNama()));
        for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
            penulis.write(gabung("MAHASISWA", mahasiswa.getNim(), mahasiswa.getNama()));
        }
        for (Pertemuan pertemuan : kelas.salinDaftarPertemuan()) {
            tulisPertemuan(penulis, pertemuan);
        }
    }
    Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
}
```

<sub>Kode lengkap: [`src/main/java/hadir/penyimpanan/PenyimpanKelas.java`](../src/main/java/hadir/penyimpanan/PenyimpanKelas.java)</sub>

Data tidak langsung ditulis ke berkas aslinya. Isinya ditulis dulu ke berkas `.tmp`, lalu berkas itu menggantikan berkas asli sekaligus dengan `ATOMIC_MOVE`. Kalau laptop mati di tengah penyimpanan, yang rusak hanya berkas sementara, sedangkan data lama tetap utuh.

Kalau berkas data ternyata rusak saat dibuka, aplikasi melempar `DataRusakException` yang menyebut nomor barisnya. Berkas itu diganti nama menjadi `.rusak`, dan kelas lain tetap dimuat.

### 3.9 Mode Internet untuk WiFi Kampus

WiFi kampus melarang HP menghubungi laptop secara langsung, jadi kami melewatkan presensi lewat internet. Class `Terowongan` menjalankan program `cloudflared` sebagai proses terpisah dengan `ProcessBuilder`. Sebuah thread membaca keluaran program itu baris per baris untuk menemukan alamat publiknya (berakhiran `trycloudflare.com`) dan tanda bahwa jalurnya sudah tersambung.

Karena alamat publik bisa dibuka dari mana saja, kami perlu pengganti syarat "harus satu WiFi". Class `PenyaringAsal` membandingkan pemilik jaringan internet HP dengan pemilik jaringan laptop. Pemilik jaringan ini berupa nomor AS (Autonomous System) yang tercatat di registri internet; contohnya, jaringan UNS adalah AS55684.

```java
public boolean sejaringan(String alamatHp) {
    String blok = blokJaringan(alamatHp);
    if (blok == null) {
        return false;
    }
    if (daftarBlok.contains(blok)) {
        return true;
    }
    String nomor = pencari.nomorAs(alamatHp.trim());
    if (nomor != null && pemilikLaptop.contains(nomor)) {
        daftarBlok.add(blok);
        return true;
    }
    return false;
}
```

<sub>Kode lengkap: [`src/main/java/hadir/presensi/PenyaringAsal.java`](../src/main/java/hadir/presensi/PenyaringAsal.java)</sub>

Blok alamat yang sudah lolos disimpan di `daftarBlok`, jadi HP berikutnya dari blok yang sama tidak perlu diperiksa lagi. Pemeriksaan pemilik dilakukan lewat interface `PencariPemilik`. Di aplikasi, interface ini diisi class `PemilikJaringan` yang bertanya ke layanan RIPEstat; saat pengujian, diisi pencari tiruan supaya hasilnya bisa diatur.

```java
public interface PencariPemilik {

    /** @return nomor AS pemilik alamat, misalnya "55684"; teks kosong jika tidak ada; null jika gagal diperiksa */
    String nomorAs(String alamat);
}
```

<sub>Kode lengkap: [`src/main/java/hadir/presensi/PencariPemilik.java`](../src/main/java/hadir/presensi/PencariPemilik.java)</sub>

Method `sejaringan()` sengaja tidak dibuat `synchronized`. Pemeriksaan ke RIPEstat bisa makan beberapa detik, dan selama itu HP lain tidak boleh ikut menunggu. Karena itu `daftarBlok` memakai kumpulan dari `ConcurrentHashMap` yang aman dibaca dan ditambah banyak thread sekaligus.

### 3.10 Pengujian

Selain mencoba aplikasinya langsung, kami menulis program uji yang dijalankan dengan assertion aktif (`-ea`).

**Tabel 3.3 Hasil pengujian**

| Uji | Yang diperiksa | Hasil |
| --- | --- | --- |
| Aturan presensi | Kode QR, tenggang 10 detik, formulir dua menit, formulir dikirim dari HP lain, satu HP satu NIM, koreksi data, 200 kiriman serentak dengan NIM sama | 51 dari 51 lolos |
| Server | Halaman HP, cookie, kiriman rusak, berkas di luar daftar, 60 HP serentak | 28 dari 28 lolos |
| Penyimpanan dan impor | Simpan lalu muat ulang, berkas rusak, CSV dari Excel, tempel daftar, pemindahan data lama | 28 dari 28 lolos |
| Mode internet | Pemilik jaringan (termasuk alamat asli UNS lewat RIPEstat), penolakan data seluler, pemeriksaan lambat tidak menahan HP lain | 32 dari 32 lolos |
| Terowongan | Jalur tersambung, macet, gagal, dibatalkan, dan unduhan cloudflared asli | 11 dari 11 lolos |
| Alur tampilan | Presensi lengkap, fitur koreksi, mode internet, menutup aplikasi saat presensi berjalan | Berjalan, tanpa satu pun pelanggaran aturan EDT |

### 3.11 Peta Materi PBO

**Tabel 3.4 Penerapan dua belas materi PBO**

| No | Materi | Penerapan di Hadir |
| --- | --- | --- |
| 1 | Pengantar OOP | Program dipecah menjadi object yang bekerja sama: Kelas berisi Mahasiswa dan Pertemuan, SesiPresensi memegang aturan, ServerPresensi melayani HP. |
| 2 | Class, Object, Constructor | Mahasiswa, Kelas, dan Pertemuan; constructor menolak data yang tidak sah, misalnya NIM kosong. |
| 3 | Tipe Data | long untuk slot waktu, byte[] untuk kunci HMAC, enum StatusKehadiran, LocalDateTime, Map dan List. |
| 4 | Inheritance | Delapan exception turunan PresensiDitolakException; PenanganHalaman, PenanganCatat, dan PenanganAset turunan PenanganDasar; dialog turunan DialogDasar. |
| 5 | Encapsulation | Field private final tanpa setter di Mahasiswa; data Pertemuan hanya diubah lewat method synchronized. |
| 6 | Polymorphism | catch PresensiDitolakException di server; layani() yang diisi tiap penangan; override paintComponent(); PencariPemilik yang bisa diisi class asli atau tiruan. |
| 7 | Operasi String | Nim.baku() dengan regex, pemecahan baris tempelan Excel, Long.toString(slot, 36), pengamanan teks HTML di Templat. |
| 8 | Abstract Class dan Interface | Abstract: PresensiDitolakException, PenanganDasar, DialogDasar. Interface: PendengarSesi, PenyediaSesi, AksiPresensi, PengubahStatus, PencariPemilik. |
| 9 | Exception dan Assertion | Sembilan exception buatan sendiri; assert di SesiPresensi.catat(), Kelas.persenKehadiran(), dan TampilanSesi. |
| 10 | GUI | Swing dengan FlatLaf: tiga tab, dialog, tabel dengan penyaji sel sendiri, grafik riwayat, layar proyektor layar penuh. |
| 11 | File I/O | PenyimpanKelas dengan berkas sementara dan ATOMIC_MOVE, impor CSV, ekspor rekap, berkas pengaturan, pemindahan data lama. |
| 12 | Multithreading | Server delapan thread, method synchronized, invokeLater, SwingWorker, thread penyimpan, pemutar bunyi, pembaca keluaran terowongan. |

## BAB IV: Challenge dan Opportunity

### 4.1 Challenge

#### Presensi di WiFi Kampus

Tantangan terbesar justru datang dari hal yang awalnya kami anggap sepele, yaitu jaringan. Di rumah dan di kos, HP bisa membuka halaman presensi dengan lancar. Tetapi saat kami coba di kampus, dengan laptop dan HP sama-sama tersambung ke WiFi SSO UNS, HP sama sekali tidak bisa membuka halamannya.

Setelah dicari tahu, penyebabnya ternyata bukan program kami. WiFi kampus sengaja memisahkan setiap perangkat demi keamanan: laptop dan HP sama-sama bisa internet, tetapi tidak bisa saling menghubungi. Solusi pertama kami adalah hotspot laptop, tetapi itu tidak realistis karena mahasiswa harus pindah WiFi dulu sebelum presensi.

Solusi kedua adalah mode internet dengan Cloudflare Tunnel. Jalurnya berhasil tersambung, tetapi muncul masalah baru: HP yang jelas-jelas di WiFi UNS malah ditolak dengan alasan "Di luar jaringan kelas". Aturan kami waktu itu menganggap HP dan laptop sejaringan jika alamat internetnya mirip, padahal laptop keluar lewat alamat 103.23.224.198 dan HP lewat 203.6.148.197.

Kami sempat melonggarkan aturannya, tetapi kedua alamat itu memang berbeda jauh. Setelah kami periksa di registri internet, ternyata keduanya sama-sama milik AS55684, yaitu jaringan Universitas Sebelas Maret. Dari situ pembandingnya kami ganti menjadi pemilik jaringan, dan sejak itu HP di WiFi kampus diterima otomatis, sedangkan HP dengan data seluler tetap ditolak.

Pelajaran yang kami ambil: asumsi tentang lingkungan nyata harus dicoba sedini mungkin. Kalau sejak awal kami mencoba di kampus, masalah ini akan ketahuan jauh lebih cepat.

#### Tantangan Lain

**Tabel 4.1 Tantangan lain dan penyelesaiannya**

| Tantangan | Penyebab | Penyelesaian |
| --- | --- | --- |
| Data seolah hilang setelah aplikasi dibuka dari tempat lain | Folder data dibuat di tempat aplikasi dijalankan, sehingga lewat IDE dan lewat jalankan.bat foldernya berbeda | Data dipindah ke folder Hadir di folder pengguna, dan data lama disalin otomatis saat pertama dibuka |
| Dua kiriman NIM yang sama bisa lolos bersamaan | Thread server berjalan bersamaan tanpa pengaman | Method catat() dibuat synchronized dan diuji dengan 200 kiriman serentak |
| Tampilan sempat berisiko macet atau rusak | Kabar dari thread server langsung mengubah komponen Swing | Semua perubahan tampilan dipindah ke EDT dengan invokeLater, lalu diperiksa otomatis saat pengujian |
| CSV hasil ekspor terbuka berantakan di Excel | Excel berbahasa Indonesia memakai titik koma, dan huruf rusak tanpa penanda UTF-8 | Pemisah titik koma dan penanda BOM di awal berkas |
| NIM diketik dengan format berbeda-beda | Ada yang memakai titik atau spasi | NIM dibakukan dengan Nim.baku() sebelum dicocokkan |
| Kode QR berganti saat mahasiswa sedang memindai | Pergantian terjadi tepat di detik terakhir | Tenggang 10 detik setelah kode berganti |
| Method terlalu panjang dan sulit dibaca | Fitur terus bertambah | Method dipecah sampai paling panjang sekitar 30 baris, kode yang tidak terpakai dihapus |

### 4.2 Keterbatasan

1. Aturan satu HP satu NIM masih bisa diakali dengan mode penyamaran browser oleh mahasiswa yang memang berada di dalam kelas.
2. Mode internet bergantung pada layanan pihak ketiga yang gratis dan tanpa jaminan, yaitu Cloudflare Tunnel dan RIPEstat. Kalau keduanya tidak bisa dipakai, dosen harus beralih ke hotspot laptop.
3. Kalau laptop dosen memakai internet dari hotspot HP, pemilik jaringannya menjadi operator seluler, sehingga pembatasan jaringan melemah.
4. Data disimpan di satu laptop, jadi belum bisa dipakai bersama oleh beberapa dosen atau dibuka dari perangkat lain.
5. Aplikasi baru dicoba di HP milik kami sendiri dan di emulasi browser, belum di banyak merek dan versi HP.

### 4.3 Opportunity

1. **Login SSO untuk mahasiswa.** Kalau mahasiswa masuk dengan akun SSO kampus, bukan sekadar mengetik NIM, titip absen lewat mode penyamaran ikut tertutup.
2. **Terhubung dengan sistem akademik.** Daftar mahasiswa bisa diambil langsung dari sistem akademik kampus, dan rekapnya dikirim balik tanpa perlu ekspor manual.
3. **Server kampus dan database.** Dengan server sendiri dan database, banyak dosen bisa memakai aplikasi yang sama, dan alamat presensi tidak lagi berganti setiap sesi seperti alamat Cloudflare Tunnel sekarang.
4. **Peringatan dini kehadiran.** Mahasiswa yang mendekati batas 75% bisa diberi tahu sebelum terlambat, bukan baru ketahuan di akhir semester.
5. **Dipakai di luar perkuliahan.** Alur yang sama cocok untuk seminar, rapat organisasi mahasiswa, atau acara himpunan yang juga butuh daftar hadir cepat.

## BAB V: Penutup

### 5.1 Kesimpulan

1. Hadir membuat presensi cukup dengan memindai kode QR dan mengetik NIM, jadi dosen tidak perlu lagi memanggil nama atau mengedarkan lembar tanda tangan.
2. Titip absen dipersulit oleh beberapa lapis aturan: kode QR yang terus berganti (bawaan setiap 30 detik) dan ditandatangani HMAC-SHA256, formulir yang berlaku dua menit untuk satu HP, aturan satu HP satu NIM, dan pembatasan jaringan. Foto kode QR yang dikirim ke grup tidak bisa dipakai dari luar kampus.
3. Mahasiswa tidak perlu memasang aplikasi apa pun; kamera dan browser bawaan HP sudah cukup.
4. Kehadiran tersimpan otomatis, bisa dikoreksi dosen, dan bisa diekspor ke Excel tanpa diketik ulang.
5. Dua belas materi PBO diterapkan di bagian program yang memang membutuhkannya. Dua yang paling terasa manfaatnya bagi kami adalah hierarki exception untuk alasan penolakan dan `synchronized` untuk menjaga data tetap benar saat banyak HP mengirim bersamaan.

### 5.2 Saran

1. Uji aplikasi di lingkungan aslinya sedini mungkin. Masalah WiFi kampus baru ketahuan setelah sebagian besar aplikasi selesai dibuat.
2. Untuk pengembangan berikutnya, login SSO mahasiswa sebaiknya diprioritaskan, karena itu satu-satunya cara menutup celah mode penyamaran browser.
3. Kalau Hadir dipakai sungguhan oleh banyak dosen, penyimpanan sebaiknya dipindah ke database di server kampus, dan jalur internet memakai alamat tetap, bukan Quick Tunnel.

## Daftar Pustaka

Braille Institute. (t.t.). *Atkinson Hyperlegible font*. Diakses November 2026, dari https://www.brailleinstitute.org/freefont/

Can I use. (t.t.). *Vibration API*. Diakses November 2026, dari https://caniuse.com/vibration

Cloudflare. (t.t.). *Quick Tunnels*. Cloudflare Docs. Diakses November 2026, dari https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/

FormDev Software. (t.t.). *FlatLaf: Flat Look and Feel*. Diakses November 2026, dari https://www.formdev.com/flatlaf/

Krawczyk, H., Bellare, M., & Canetti, R. (1997). *HMAC: Keyed-Hashing for Message Authentication* (RFC 2104). Internet Engineering Task Force. https://www.rfc-editor.org/rfc/rfc2104

MDN Web Docs. (t.t.). *Vibration API*. Diakses November 2026, dari https://developer.mozilla.org/en-US/docs/Web/API/Vibration_API

MDN Web Docs. (t.t.). *Web Audio API*. Diakses November 2026, dari https://developer.mozilla.org/en-US/docs/Web/API/Web_Audio_API

Oracle. (t.t.). *Concurrency in Swing*. The Java Tutorials. Diakses November 2026, dari https://docs.oracle.com/javase/tutorial/uiswing/concurrency/

Oracle. (2021). *Java Platform, Standard Edition 17 API Specification*. Diakses November 2026, dari https://docs.oracle.com/en/java/javase/17/docs/api/

RIPE NCC. (t.t.). *RIPEstat Data API*. Diakses November 2026, dari https://stat.ripe.net/docs/data_api

ZXing Project. (t.t.). *ZXing ("Zebra Crossing") barcode scanning library*. GitHub. Diakses November 2026, dari https://github.com/zxing/zxing

