# Simulasi QURANOVA — akun & alur kerja (RPP)

Menyiapkan seluruh akun/whitelist simulasi dan menjalankan 5 fase alur kerja.
Dua jalur disediakan: **Supabase live** (migration SQL) dan **backend FastAPI lokal**
(JSON/mock state, dipakai untuk menjalankan simulasi penuh tanpa service_role).

## Struktur

- 2 jurusan × 4 kelas: `A-3A..A-3D` (Jurusan A, 1 dosen) & `B-3A..B-3D` (Jurusan B, 1 dosen).
- Tiap kelas 2 kelompok `IKHWAN`/`AKHWAT`; tiap kelompok 1 PJ + 1 Pementor sesuai gender.
- Pementor dibatasi maksimal 3 slot per pekan.

## Akun

| Peran | Email | Sandi |
|---|---|---|
| Admin | admin.quranova@pnup.ac.id | Admin@2026 |
| Dosen A | dosen.a@pnup.ac.id | DosenA@2026 |
| Dosen B | dosen.b@pnup.ac.id | DosenB@2026 |
| Pementor Ikhwan 1/2 | pementor.ikhwan1@ / ikhwan2@pnup.ac.id | Mentor@2026 |
| Pementor Akhwat 1/2 | pementor.akhwat1@ / akhwat2@pnup.ac.id | Mentor@2026 |
| PJ & Mahasiswa | `<nama>@pnup.ac.id` (lihat `state.py`) | Mhs@2026 |

Whitelist (19 NIM): A-3A 47124001/47124002/47124003 · A-3B 47124011/47124012 ·
A-3C 47124021/47124022 · A-3D 47124089/47124080/47124079/47124084 ·
B-3A 47224001/47224002 · B-3B 47224011/47224012 · B-3C 47224021/47224022 ·
B-3D 47224031/47224032. NIM `99999999` sengaja di luar whitelist (kasus ditolak).

## Jalur Supabase live

1. Jalankan `supabase/migrations/20261128110000_whitelist_guard.sql`
   (registrasi mahasiswa wajib NIM whitelist; NIM asing ditolak).
2. Jalankan `supabase/migrations/20261128120000_seed_simulation_org.sql`
   (26 akun auth, 8 kelas, 16 kelompok, 19 whitelist, waktu kosong kelas).
   Kata sandi di-hash lewat pgcrypto sesuai tabel di atas.

## Jalur backend FastAPI lokal (dipakai simulasi)

```bash
.venv/Scripts/python.exe -m uvicorn simulation.backend:app --port 8099
.venv/Scripts/python.exe -m simulation.run_sim --base http://127.0.0.1:8099
```

Keluaran: `simulation/results.json` dan `simulation/REPORT.md`.
State awal lengkap dapat diekspor ke `simulation/seed_state.json`
(`python -c "from pathlib import Path; from simulation import state; state.export_json(Path('simulation/seed_state.json'))"`).

## Fase yang diuji

1. Provisioning: login 26 akun, struktur 8 kelas/16 kelompok, PJ & Pementor sesuai
   gender, 19 whitelist tertaut, slot ≤3/pekan, katalog 25 surah.
2. Registrasi & verifikasi: Dosen A/B hanya melihat whitelist jurusannya, tolak NIM
   99999999, mahasiswa tak bisa naikkan role.
3. War booking: booking PJ Ikhwan/Akhwat, tolak beda gender, race condition (1 pemenang),
   pembatalan melepas slot, batas 3 slot/pekan.
4. Belajar & hafalan: materi/tugas, presensi, setor video 1 surah → MENUNGGU_REVIEW →
   approval Pementor → video terhapus otomatis → surah berikutnya terbuka.
5. Agregasi & RBAC: rekap List Pementoring per dosen, kontribusi SIAKAD 20%, blokir
   lintas jurusan/gender/kelompok dan pelanggaran hak akses PJ.
