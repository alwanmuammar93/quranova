# Laporan Simulasi QURANOVA

**Hasil: 46/46 pemeriksaan PASS**

## Fase 1 — Provisioning akun & whitelist (11/11)

| Hasil | Pemeriksaan | Detail |
|---|---|---|
| ✅ | Login 26 akun simulasi | 26 akun aktif |
| ✅ | 8 kelas A-3A..B-3D | A-3A, A-3B, A-3C, A-3D, B-3A, B-3B, B-3C, B-3D |
| ✅ | Jurusan A tepat 1 dosen |  |
| ✅ | Jurusan B tepat 1 dosen |  |
| ✅ | 16 kelompok (2 per kelas) |  |
| ✅ | PJ & Pementor tiap kelompok sesuai gender |  |
| ✅ | Whitelist 19 NIM | 19 baris |
| ✅ | Semua whitelist tertaut akun & kelompok |  |
| ✅ | NIM 99999999 tidak ada di whitelist |  |
| ✅ | Slot Pementor ≤ 3/pekan | 12 slot, maks/pekan=2 |
| ✅ | Katalog 25 surah wajib | 25 surah |

## Fase 2 — Registrasi, verifikasi dosen, penolakan NIM (8/8)

| Hasil | Pemeriksaan | Detail |
|---|---|---|
| ✅ | Dosen A hanya melihat whitelist Jurusan A | 11 baris |
| ✅ | Dosen B hanya melihat whitelist Jurusan B | 8 baris |
| ✅ | Whitelist A dan B tidak tumpang tindih |  |
| ✅ | Dosen A diblokir membaca kelompok Jurusan B | 0 baris |
| ✅ | NIM 99999999 ditolak (whitelist guard) | 403 {"detail":"NIM 99999999 tidak terdaftar pada whitelist dosen."} |
| ✅ | Mahasiswa tidak bisa menaikkan role sendiri | role=MAHASISWA |
| ✅ | Mahasiswa sah tertaut ke whitelist & kelompok | NIM 47124079 -> group 7 |
| ✅ | Admin melihat seluruh 19 whitelist |  |

## Fase 3 — War booking & atomic locking (6/6)

| Hasil | Pemeriksaan | Detail |
|---|---|---|
| ✅ | PJ Ikhwan berhasil memesan slot | 200 slot=BOOKED |
| ✅ | PJ Akhwat berhasil memesan slot | 200 |
| ✅ | Slot beda gender ditolak | 400 {"detail":"Slot ini untuk kelompok AKHWAT dan tidak sesuai kelompokmu."} |
| ✅ | Race condition: hanya 1 PJ menang per slot | status={'b': 400, 'c': 200} |
| ✅ | Pembatalan melepas slot (AVAILABLE) | slot=AVAILABLE |
| ✅ | Pementor ditolak saat pekan penuh (3 slot) | 400 {"detail":"Maksimal tiga slot jadwal per Pementor setiap pekan."} |

## Fase 4 — Belajar, hafalan video, auto-deletion (10/10)

| Hasil | Pemeriksaan | Detail |
|---|---|---|
| ✅ | Pementor unggah materi & buat tugas |  |
| ✅ | Pementor catat presensi (HADIR) |  |
| ✅ | Tugas dikumpulkan lalu dinilai Pementor |  |
| ✅ | Mahasiswa setor surah Al-Ikhlas (video) | status=MENUNGGU_REVIEW |
| ✅ | Setoran kedua ditolak selama menunggu review | 400 |
| ✅ | Setoran tanpa video ditolak | 400 |
| ✅ | Pementor setujui -> LULUS | status=LULUS |
| ✅ | Video lama terhapus otomatis saat disetujui | deleted=u10/s23.mp4 |
| ✅ | Surah berikutnya terbuka untuk setoran | 200 |
| ✅ | Mahasiswa dilarang menyetujui setoran sendiri | 403 |

## Fase 5 — Agregasi nilai 20% & RBAC (11/11)

| Hasil | Pemeriksaan | Detail |
|---|---|---|
| ✅ | Pementor hitung ulang nilai kelompoknya | 6 |
| ✅ | Kontribusi SIAKAD = 20% dari nilai mentoring | sistem=82.98 siakad=16.6 |
| ✅ | List Pementoring Dosen A = 8 baris (4 kelas × 2) | 8 |
| ✅ | List Pementoring Dosen B = 8 baris | 8 |
| ✅ | Rekap A hanya kelas Jurusan A |  |
| ✅ | Rekap B hanya kelas Jurusan B |  |
| ✅ | Dosen A diblokir menilai kelompok Jurusan B | 403 |
| ✅ | PJ diblokir menilai kelompok lain | 403 |
| ✅ | PJ diblokir memesan slot kelompok lain | 403 {"detail":"Hanya PJ kelompok ini yang boleh memesan slot."} |
| ✅ | Mahasiswa tidak melihat nilai mahasiswa lain | 0 baris |
| ✅ | Pementor hanya lihat whitelist kelompoknya | 6 baris |
