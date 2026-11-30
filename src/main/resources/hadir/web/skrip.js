// Formulir presensi di HP: hitung mundur masa berlaku, kirim NIM, lalu tampilkan hasil dengan bunyi dan getar.
(function () {
  "use strict";

  var formulir = document.getElementById("formulir");
  if (!formulir) {
    return;
  }
  var isian = document.getElementById("nim");
  var tombol = document.getElementById("kirim");
  var sisa = document.getElementById("sisa");
  var layarBerhasil = document.getElementById("layarBerhasil");
  var layarDitolak = document.getElementById("layarDitolak");
  var tombolUlang = document.getElementById("ulang");
  var batasWaktu = Date.now() + Number(formulir.dataset.detik) * 1000;
  var KUNCI_NIM = "hadir-nim";
  var konteksSuara = null;
  var selesai = false;

  try {
    isian.value = localStorage.getItem(KUNCI_NIM) || "";
  } catch (e) {
    // penyimpanan HP bisa dimatikan pengguna; formulir tetap berjalan tanpa isian otomatis
  }

  function perbaruiSisa() {
    var detik = Math.max(0, Math.round((batasWaktu - Date.now()) / 1000));
    if (detik === 0) {
      clearInterval(pewaktu);
      if (!selesai) {
        tampilkanDitolak({ judul: "Formulir kedaluwarsa", pesan: "Formulir presensi hanya berlaku 2 menit. Pindai ulang kode di layar kelas.", bisaDicobaLagi: false });
      }
      return;
    }
    sisa.textContent = "Sisa waktu " + Math.floor(detik / 60) + ":" + String(detik % 60).padStart(2, "0");
  }
  var pewaktu = setInterval(perbaruiSisa, 1000);
  perbaruiSisa();

  formulir.addEventListener("submit", function (peristiwa) {
    peristiwa.preventDefault();
    var nim = isian.value.trim();
    if (nim === "") {
      isian.focus();
      return;
    }
    // suara hanya boleh disiapkan saat pengguna menekan sesuatu, jadi dibuat di sini
    siapkanSuara();
    tombol.disabled = true;
    tombol.textContent = "Mencatat…";
    fetch("/catat", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: "tiket=" + encodeURIComponent(formulir.dataset.tiket) + "&nim=" + encodeURIComponent(nim)
    }).then(function (jawaban) {
      return jawaban.json();
    }).then(function (hasil) {
      if (hasil.berhasil) {
        simpanNim(nim);
        tampilkanBerhasil(hasil);
      } else {
        tampilkanDitolak(hasil);
      }
    }).catch(function () {
      tampilkanDitolak({ judul: "Tidak tersambung ke laptop dosen", pesan: "Pastikan HP masih tersambung ke jaringan, lalu coba lagi.", bisaDicobaLagi: true });
    });
  });

  tombolUlang.addEventListener("click", function () {
    layarDitolak.classList.remove("tampil");
    tombol.disabled = false;
    tombol.textContent = "Catat kehadiran";
    isian.focus();
    isian.select();
  });

  function tampilkanBerhasil(hasil) {
    selesai = true;
    clearInterval(pewaktu);
    document.getElementById("hasilNama").textContent = hasil.nama;
    document.getElementById("hasilNim").textContent = hasil.nim;
    document.getElementById("hasilJam").textContent = "Pukul " + hasil.jam;
    var status = document.getElementById("hasilStatus");
    status.textContent = hasil.status;
    status.classList.toggle("terlambat", hasil.terlambat);
    document.getElementById("hasilKelas").textContent = hasil.kelas;
    tampilkanLayar(layarBerhasil, true);
  }

  function tampilkanDitolak(hasil) {
    document.getElementById("tolakJudul").textContent = hasil.judul;
    document.getElementById("tolakPesan").textContent = hasil.pesan;
    tombolUlang.hidden = !hasil.bisaDicobaLagi;
    if (!hasil.bisaDicobaLagi) {
      selesai = true;
      clearInterval(pewaktu);
    }
    tampilkanLayar(layarDitolak, false);
  }

  function tampilkanLayar(layar, berhasil) {
    layar.classList.add("tampil");
    layar.focus();
    bunyikan(berhasil);
    if (navigator.vibrate) {
      navigator.vibrate(berhasil ? 70 : [80, 70, 80]);
    }
  }

  function simpanNim(nim) {
    try {
      localStorage.setItem(KUNCI_NIM, nim);
    } catch (e) {
      // tidak apa-apa jika tidak bisa disimpan
    }
  }

  function siapkanSuara() {
    try {
      var Konteks = window.AudioContext || window.webkitAudioContext;
      konteksSuara = konteksSuara || new Konteks();
      if (konteksSuara.state === "suspended") {
        konteksSuara.resume();
      }
    } catch (e) {
      konteksSuara = null;
    }
  }

  // berhasil: dua nada naik yang cerah; ditolak: dua nada rendah yang tegas
  function bunyikan(berhasil) {
    if (!konteksSuara) {
      return;
    }
    var mulai = konteksSuara.currentTime + 0.02;
    if (berhasil) {
      nada(880, mulai, 0.12, "sine");
      nada(1318.5, mulai + 0.11, 0.24, "sine");
    } else {
      nada(196, mulai, 0.16, "triangle");
      nada(185, mulai + 0.21, 0.24, "triangle");
    }
  }

  function nada(frekuensi, mulai, lama, bentuk) {
    var osilator = konteksSuara.createOscillator();
    var penguat = konteksSuara.createGain();
    osilator.type = bentuk;
    osilator.frequency.value = frekuensi;
    penguat.gain.setValueAtTime(0.0001, mulai);
    penguat.gain.exponentialRampToValueAtTime(0.3, mulai + 0.015);
    penguat.gain.exponentialRampToValueAtTime(0.0001, mulai + lama);
    osilator.connect(penguat);
    penguat.connect(konteksSuara.destination);
    osilator.start(mulai);
    osilator.stop(mulai + lama + 0.03);
  }
}());
