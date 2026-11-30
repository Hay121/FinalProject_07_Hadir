# Hadir

Aplikasi presensi kelas dengan kode QR. Dosen membuka presensi di laptop, proyektor menampilkan kode QR yang berganti setiap 30 detik, lalu mahasiswa memindainya dengan kamera HP dan mengisi NIM. HP langsung menampilkan layar hijau dengan bunyi dan getar jika presensi tercatat, atau layar merah dengan alasannya jika ditolak. Layar proyektor ikut menampilkan siapa yang baru masuk.

<p align="center"><img src="docs/gambar/dosen.png" width="760" alt="Tampilan aplikasi dosen saat presensi berjalan"></p>

Final project Kelompok 7 mata kuliah Pemrograman Berorientasi Objek (Java, Swing). Program Studi Informatika, Fakultas Teknologi Informasi dan Sains Data, Universitas Sebelas Maret, 2026. Dosen: Dr. Afrizal Doewes, S.Kom., M.Sc.

| Nama | NIM |
|---|---|
| Ahmad Fahmi Haykal | L0125001 |
| Fauzan Akbar Navis | L0125041 |
| Panji Afan Ridhani | L0125089 |

Pembagian tugas tiap anggota ada di [kontribusi.txt](kontribusi.txt).

## Kelengkapan project

| Berkas | Isi |
|---|---|
| [kelengkapan/Aplikasi_07_Hadir.jar](kelengkapan/Aplikasi_07_Hadir.jar) | Aplikasi siap jalan. Klik dua kali, atau jalankan `java -jar Aplikasi_07_Hadir.jar`. Butuh Java 17 atau lebih baru. |
| [kelengkapan/Presentasi_07_Hadir.pdf](kelengkapan/Presentasi_07_Hadir.pdf) | Slide presentasi: latar belakang, solusi, fitur utama, challenge dan opportunity. |
| [kelengkapan/Makalah_07_Hadir.pdf](kelengkapan/Makalah_07_Hadir.pdf) | Makalah: latar belakang, solusi, fitur utama dan penjelasan source code, challenge dan opportunity. |
| [docs/MAKALAH.md](docs/MAKALAH.md) | Makalah versi Markdown yang bisa dibaca langsung di GitHub. Potongan kodenya utuh dan bertaut ke berkas sumbernya. |

## Yang dibutuhkan

- JDK 17 atau lebih baru. Periksa dengan `java -version` dan `javac -version`.
- HP mahasiswa cukup memakai kamera dan browser bawaan; tidak perlu memasang aplikasi.
- Mode langsung tidak butuh internet. Mode internet (untuk WiFi kampus) butuh internet di laptop dan HP.

## Cara menjalankan

Paling mudah, tanpa kompilasi: klik dua kali `kelengkapan/Aplikasi_07_Hadir.jar`, atau `kelengkapan/Jalankan Hadir.bat` untuk menjalankannya dengan assertion aktif (`java -ea -jar Aplikasi_07_Hadir.jar`).

Dari kode sumber, Windows: klik dua kali `jalankan.bat`.

Linux dan macOS:

```
sh jalankan.sh
```

Dengan Maven (pertama kali butuh internet untuk mengunduh FlatLaf dan ZXing):

```
mvn compile exec:exec
```

Dari IDE (IntelliJ IDEA, NetBeans, VS Code): buka folder proyek, jalankan `hadir.Aplikasi`, dan tambahkan `-ea` di VM options. Jika assertion aktif, konsol menampilkan `Assertion aktif (-ea).`

## Menyiapkan jaringan

Ada dua cara HP menjangkau laptop. Pilih di isian **Jaringan** pada kartu pertemuan baru.

### Lewat internet (untuk WiFi kampus atau SSO)

Dosen dan mahasiswa cukup tersambung ke WiFi kampus seperti biasa; tidak ada yang perlu pindah jaringan.

WiFi kampus memisahkan setiap perangkat, sehingga HP tidak bisa menghubungi laptop secara langsung. Pada mode ini Hadir menjalankan Cloudflare Tunnel (program `cloudflared`): laptop membuka sambungan keluar ke Cloudflare, lalu HP membuka alamat publik seperti `https://kata-kata-acak.trycloudflare.com`. Tidak perlu akun.

- Pertama kali dipakai, `cloudflared` (sekitar 55 MB) diunduh dari rilis resminya di GitHub ke folder data. Lakukan ini sebelum hari presentasi.
- Membuka jalur butuh sekitar 10 detik. Alamat publiknya berganti setiap presensi dibuka.
- **Hanya HP dari jaringan kampus yang sama dengan laptop yang diterima, otomatis.** Laptop mencari alamat internetnya sendiri (IPv4 dan IPv6) dan pemilik jaringannya, yaitu nomor AS dari registri internet. Contoh UNS: laptop keluar lewat 103.23.224.x dan HP lewat 203.6.148.x, angkanya berbeda jauh, tetapi keduanya milik AS55684 Universitas Sebelas Maret, jadi diterima. HP dengan data seluler (misalnya Telkomsel, AS23693), VPN, atau WiFi rumah punya pemilik lain dan ditolak. Ini pengganti syarat "harus satu WiFi", supaya tautan yang dikirim ke teman di luar kampus tidak bisa dipakai.
- Pemilik jaringan diperiksa lewat RIPEstat (stat.ripe.net), layanan data publik registri internet, tanpa akun. Alamat internet HP dikirim ke layanan itu. Hasilnya diingat per blok, jadi satu kelas hanya butuh beberapa pemeriksaan, dan pemeriksaan yang lambat tidak menahan HP lain.
- Jika RIPEstat tidak bisa dijangkau, hanya HP dengan alamat yang mirip laptop (blok /16 atau /48 yang sama) yang diterima otomatis. Untuk HP kampus yang tertolak, laptop menampilkan alamat HP dan alamat laptop beserta tombol **Terima jaringan ini**, yang menerima seluruh blok itu sekaligus. Pembatasan juga bisa dimatikan sepenuhnya di Pengaturan → Mode internet.
- Jika jaringan memblokir Cloudflare Tunnel, Hadir memberi tahu dalam 45 detik. Pakai hotspot laptop sebagai gantinya.

### Langsung (hotspot, WiFi rumah, atau router sendiri)

Tanpa internet dan tanpa pihak ketiga. HP dan laptop harus berada di jaringan yang mengizinkan antarperangkat:

- **Hotspot laptop.** Windows: Settings → Network & internet → Mobile hotspot, atau tombol **Buka pengaturan hotspot Windows** di kartu pertemuan baru. Hadir memilih alamat `192.168.137.1`. Menampung 8 perangkat.
- **Hotspot HP**, **WiFi rumah atau kos**, atau **router WiFi sendiri** untuk satu kelas penuh.

**Izin firewall.** Saat presensi langsung pertama kali dibuka, Windows menanyakan izin untuk Java. Centang jaringan Private dan Public, lalu pilih Allow. Mode internet tidak membutuhkan izin ini, karena laptop hanya membuka sambungan keluar.

**Mencoba tanpa HP.** Pilih "127.0.0.1 (hanya laptop ini)", mulai presensi, tekan Salin tautan, lalu tempel di browser laptop sebelum kode berganti.

## Alur pemakaian

1. Pilih kelas di kiri. Pada pemakaian pertama tersedia dua kelas contoh. Menu ⋯ di kanan atas untuk mengubah nama atau kode kelas, atau menghapusnya.
2. Tab Mahasiswa: **Tempel daftar** (dua kolom NIM dan Nama dari Excel), **Impor dari CSV**, atau **Tambah mahasiswa**. Klik ganda sebuah baris untuk mengubah NIM atau nama.
3. Tab Presensi: isi topik, jam mulai, batas terlambat, pilih jaringan, lalu Mulai presensi.
4. Tekan Tampilkan di proyektor. Layar penuh dibuka di layar kedua; tekan Esc untuk menutupnya.
5. Klik kanan nama mahasiswa untuk menandai Hadir, Izin, atau Sakit dari laptop.
6. Tekan Tutup presensi. Yang belum hadir tercatat Alpa.
7. Riwayat pertemuan (di tab Presensi): menu ⋯ di setiap pertemuan untuk **mengubah** tanggal, jam, topik, atau batas terlambat, **membuka lagi** presensi hari ini yang tertutup tidak sengaja, atau **menghapus** pertemuan.
8. Tab Rekap: periksa persentase kehadiran, klik sel untuk mengoreksi status, klik judul kolom P untuk mengubah atau menghapus pertemuan, dan ekspor ke Excel.

## Format daftar mahasiswa

Satu mahasiswa per baris: NIM, lalu nama. Pemisahnya boleh tab (hasil menyalin dari Excel), koma, titik koma, atau spasi. Baris judul boleh ada atau tidak.

```
NIM;Nama
2305121001;Rina Aprilia Sari
2305121002;Dimas Pratama
```

## Aturan presensi

- Kode QR berganti setiap 30 detik (bisa diatur 10 sampai 120 detik di Pengaturan). Kode lama masih diterima 10 detik setelah berganti, untuk yang memindai di detik terakhir.
- Kode ditandatangani dengan HMAC-SHA256 memakai kunci rahasia per sesi, jadi tidak bisa dipalsukan.
- Formulir NIM berlaku 2 menit setelah dibuka, dan hanya dari HP yang membukanya.
- Satu HP hanya bisa mencatat satu NIM per pertemuan. Aturan ini mengurangi titip absen, tetapi tidak menghilangkannya sepenuhnya: orang yang sengaja memakai mode penyamaran browser masih bisa mengakalinya.
- Mode langsung: hanya HP di jaringan yang sama yang bisa mengakses halaman presensi. Mode internet: hanya HP dari jaringan internet yang sama dengan laptop yang diterima. Pada keduanya, titip absen dari luar kampus ditolak, berapa pun lama kode QR tampil.
- Lewat batas terlambat (bawaan 15 menit), status menjadi Terlambat. Jika dosen mengoreksi jam mulai atau batasnya, status hasil pindai QR dihitung ulang.
- Hadir dan Terlambat dihitung hadir. Di bawah 75% ditandai merah di rekap.

## Penyimpanan data

Data disimpan otomatis paling lambat 1,5 detik setelah berubah dan saat aplikasi ditutup; sidebar menampilkan jam penyimpanan terakhir. Lokasinya tetap, dari mana pun aplikasi dijalankan:

| Sistem | Folder data |
|---|---|
| Windows | `C:\Users\<nama pengguna>\Hadir` |
| Linux, macOS | `~/Hadir` |

| File | Isi |
|---|---|
| `kelas/KODE.txt` | Peserta, pertemuan, dan kehadiran satu kelas, dalam teks bertab. |
| `pengaturan.properties` | Lama kode QR, batas terlambat bawaan, port server, bunyi, jaringan terakhir, pembatasan mode internet. |
| `alat/cloudflared` | Program Cloudflare Tunnel, diunduh saat mode internet pertama kali dipakai. |

Pengaturan → Buka folder membuka lokasinya. Untuk kembali ke data contoh, tutup aplikasi lalu hapus folder itu. Versi awal menyimpan di folder `data/` di tempat aplikasi dijalankan; isinya disalin otomatis ke folder baru saat pertama kali dibuka. Untuk keperluan khusus, lokasinya bisa diganti dengan `-Dhadir.data=jalur`.

## Struktur folder

```
hadir/
├── pom.xml, README.md, jalankan.sh, jalankan.bat
├── kontribusi.txt       pembagian tugas anggota kelompok
├── kelengkapan/         aplikasi (.jar), slide presentasi, dan makalah
├── docs/                makalah versi Markdown dan gambarnya
├── lib/flatlaf-3.7.2.jar, lib/zxing-core-3.5.3.jar
└── src/main/
    ├── java/hadir/
    │   ├── Aplikasi.java    titik masuk program
    │   ├── model/           kelas, mahasiswa, pertemuan, kehadiran
    │   ├── presensi/        sesi presensi, kode QR, tiket formulir
    │   ├── galat/           alasan presensi ditolak dan data rusak
    │   ├── server/          server web untuk HP mahasiswa, terowongan internet
    │   ├── penyimpanan/     berkas data, impor, ekspor rekap, pengaturan
    │   ├── suara/           nada konfirmasi di laptop
    │   ├── teks/            NIM, JSON, templat HTML, format waktu
    │   └── ui/              semua layar Swing
    └── resources/hadir/
        ├── web/             halaman HP: formulir, pesan, gaya, skrip
        └── font/            Atkinson Hyperlegible
```

## Lisensi pihak ketiga

- FlatLaf 3.7.2: Apache License 2.0.
- ZXing core 3.5.3: Apache License 2.0.
- Atkinson Hyperlegible: SIL Open Font License 1.1 (`src/main/resources/hadir/font/OFL.txt`).
- cloudflared (diunduh saat dibutuhkan, tidak disertakan): Apache License 2.0. Layanan Cloudflare Tunnel tanpa akun disediakan Cloudflare untuk percobaan, tanpa jaminan ketersediaan.
