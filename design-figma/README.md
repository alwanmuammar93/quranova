# QURANOVA — Figma import

18 frame SVG, lebar 393 (1× dari layar 1080 @2.75), teks sebagai layer teks asli,
gradien sebagai gradient fill. Semua warna berasal dari palet yang diberikan.

## Isi folder

```
design-figma/
  screens/   18 file SVG (satu file = satu frame)
  fonts/     Geist Regular/Medium/Bold, Geist Mono Regular/Medium
  preview/   PNG hasil render untuk melihat cepat
  tools/     generator (Python) — tidak perlu diimpor ke Figma
```

| File | Frame | Tinggi |
| --- | --- | --- |
| 00-cover.svg | Cover | 852 |
| 01-mahasiswa-beranda.svg | Mahasiswa · Beranda | 1330 |
| 02-mahasiswa-belajar.svg | Mahasiswa · Materi & tugas | 834 |
| 03-mahasiswa-hafalan.svg | Mahasiswa · Hafalan wajib | 2492 |
| 04-mahasiswa-nilai.svg | Mahasiswa · Nilai saya | 1238 |
| 05-pj-booking.svg | PJ Kelas · Booking | 854 |
| 06-pj-riwayat.svg | PJ Kelas · Riwayat | 729 |
| 07-mentor-bimbingan.svg | Pementor · Bimbingan | 1354 |
| 08-mentor-presensi.svg | Pementor · Presensi | 1183 |
| 09-mentor-hafalan.svg | Pementor · Setoran hafalan | 2366 |
| 10-mentor-forum.svg | Pementor · Forum & tugas | 1192 |
| 11-dosen-ringkasan.svg | Dosen · Ringkasan kelas | 1440 |
| 12-dosen-nilai.svg | Dosen · Rekap nilai | 1993 |
| 13-dosen-soal.svg | Dosen · Bank soal | 1242 |
| 14-admin-ringkasan.svg | Admin · Ringkasan sistem | 1169 |
| 15-admin-whitelist.svg | Admin · Whitelist NIM | 1210 |
| 16-admin-bobot.svg | Admin · Bobot penilaian | 1200 |
| 17-menu.svg | Menu · peran & navigasi | 804 |

## Cara impor

1. **Pasang font lebih dulu.** Buka `fonts/`, pilih kelima file TTF → klik dua kali →
   Install. Tanpa langkah ini Figma mengganti font dan pemenggalan baris bergeser.
   Untuk teks Arab, pasang juga **Noto Naskh Arabic** (gratis di Google Fonts);
   cadangannya Segoe UI.
2. Buka <https://figma.com> → **New design file**.
3. Di panel **Layers**, klik kanan halaman → *Rename* → `QURANOVA`.
4. Dari file explorer, **seret semua 18 SVG sekaligus** ke kanvas Figma.
   Setiap SVG masuk sebagai satu **Frame** dengan layer vektor dan teks di dalamnya.
   Jika seret tidak bekerja di browser, gunakan **Main menu → File → Place image**
   lalu pilih SVG (satu per satu).
5. Susun frame berurutan kiri ke kanan: pilih semua frame (Ctrl+A) → panel kanan
   **Auto layout** → *Horizontal*, gap `80`, lalu **Align top**.
6. Perbesar kanvas sampai 15–20% agar seluruh alur terlihat.

Setelah masuk:

- **Teks** tetap teks. Klik dua kali untuk mengedit. Baris sudah dipenggal sesuai
  lebar asli, jadi jangan ubah ukuran frame sebelum mengecek ulang.
- **Gradien** masuk sebagai *Linear gradient fill* (lihat tabel di bawah). Arah dan
  stop-nya sudah benar; jangan diganti ke solid.
- **Tinggi frame** mengikuti isi (bukan tinggi layar). Frame terpanjang 2492
  (hafalan 25 surah). Di Figma, prototype bisa memakai *Vertical overflow → Scroll*.
- Jika teks Arab tampil terbalik, pilih layer tersebut dan ketik ulang dengan
  keyboard Arab, atau aktifkan *Right-to-left* di panel teks. String Arab sumber ada
  di `tools/data.py` (`SURAHS`).

## Palet

Buat colour style sekali, lalu pakai ulang.

| Nama style | Hex | Peran |
| --- | --- | --- |
| Ground | `#FAFAFF` | latar halaman |
| Surface | `#F2F8EE` | kartu, bar bawah |
| Tint | `#DBEEE2` | kontrol terpilih, sel aktif, chip |
| Soft green | `#35AB7C` | stop gradien terang |
| Emerald | `#0E9C66` | hue data tunggal (bar, sel hadir) |
| Deep green | `#094C2C` | teks utama, ink, stop gradien gelap |
| Border | `#D7E5D6` | garis kartu |
| Rule | `#E4EFE2` | pemisah di dalam kartu |
| Muted | `#4E6E5B` | teks sekunder |
| Faint | `#57715F` | catatan kaki |
| Negative | `#8A1F1B` di `#FBEAE9` | status gagal/alpa |
| Warning | `#7A5310` di `#FAF1DC` | tenggat dekat |

Cara membuat style: pilih satu layer yang memakai warna itu → di panel **Fill**,
klik ikon style (empat titik) → **+ Create style** → beri nama sesuai tabel.

## Gradien

Semua gradien hanya memakai stop dari palet. Tidak ada warna di luar palet.

| Nama | Arah | Stop | Dipakai di |
| --- | --- | --- | --- |
| Hero | 135° (kiri-atas → kanan-bawah) | `#094C2C` → `#0B7A4E` | kartu nilai besar (beranda, nilai, menu) |
| Button | atas → bawah 20° | `#094C2C` → `#0B6B45` | tombol utama |
| Bar | kiri → kanan | `#35AB7C` → `#0E9C66` → `#094C2C` | progress, bar komponen, distribusi |
| Hero bar | kiri → kanan | `#DBEEE2` → `#35AB7C` | progress di dalam kartu hero |
| Cover | 120° | `#094C2C` → `#0E9C66` | frame cover |

Untuk membuat gradien yang sama pada layer baru: **Fill → Linear**, isi stop di atas,
lalu simpan sebagai style gradien dengan cara yang sama seperti colour style.

## Prototype (opsional)

1. Pilih frame 01 → tab **Prototype** → *Overflow scrolling: Vertical*.
2. Hubungkan item bar bawah ke frame tujuan (Beranda → 01, Belajar → 02,
   Hafalan → 03, Nilai → 04). Ulangi untuk tiap peran.
3. Tombol menu di kanan atas tiap frame → `17-menu`.
4. **Present** (▶) → pilih perangkat *Android Large*.

## Catatan

- Data di semua frame adalah data contoh yang sama dengan aplikasi: 24 mahasiswa
  (12 Ikhwan, 12 Akhwat), bobot 15/20/20/30/15, 7 dari 16 pertemuan, 25 surah wajib.
- Angka desimal memakai koma (contoh `72,4`) sesuai locale Indonesia.
- Lebar 393 = 1080 px ÷ 2.75. Bila butuh ukuran device penuh, pilih semua frame lalu
  *Scale* 2.75× setelah impor.
- Generator ada di `tools/`; `python build.py` menulis ulang `screens/`,
  `python check.py` memeriksa luapan teks dan render.
