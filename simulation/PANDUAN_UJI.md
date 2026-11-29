# Panduan Pengujian QURANOVA — Akun Simulasi 2 Jurusan

Semua akun di bawah **sudah aktif di Supabase live** dan sudah diverifikasi bisa login
(26/26 akun berhasil, per 2026-11-29).

- Project : `https://lomerpxjjvwhqtyfvtxw.supabase.co`
- Login di aplikasi: tab **Masuk**, isi **email** + **kata sandi** (bukan NIM).
- Mahasiswa baru mendaftar lewat tab **Daftar** (NIM + nama + email + kata sandi).

---

## 1. Akun Pengelola

| Peran | Email | Kata sandi | Catatan |
|---|---|---|---|
| Admin | `admin.quranova@pnup.ac.id` | `Admin@2026` | Akses penuh |
| Dosen Jurusan A | `dosen.a@pnup.ac.id` | `DosenA@2026` | Membina A-3A..A-3D |
| Dosen Jurusan B | `dosen.b@pnup.ac.id` | `DosenB@2026` | Membina B-3A..B-3D |
| Pementor Ikhwan 1 | `pementor.ikhwan1@pnup.ac.id` | `Mentor@2026` | Jurusan A (ikhwan) |
| Pementor Ikhwan 2 | `pementor.ikhwan2@pnup.ac.id` | `Mentor@2026` | Jurusan B (ikhwan) |
| Pementor Akhwat 1 | `pementor.akhwat1@pnup.ac.id` | `Mentor@2026` | Jurusan A (akhwat) |
| Pementor Akhwat 2 | `pementor.akhwat2@pnup.ac.id` | `Mentor@2026` | Jurusan B (akhwat) |

## 2. Akun PJ & Mahasiswa (kata sandi semua: `Mhs@2026`)

### Jurusan A — Dosen A

| Kelas | Kelompok | NIM | Nama | Peran | Email |
|---|---|---|---|---|---|
| A-3A | Ikhwan | 47124001 | Rizky Pratama | PJ | rizky.pratama@pnup.ac.id |
| A-3A | Ikhwan | 47124003 | Dimas Saputra | Mahasiswa | dimas.saputra@pnup.ac.id |
| A-3A | Akhwat | 47124002 | Nabila Putri | PJ | nabila.putri@pnup.ac.id |
| A-3B | Ikhwan | 47124011 | Farhan Hakim | PJ | farhan.hakim@pnup.ac.id |
| A-3B | Akhwat | 47124012 | Salma Azzahra | PJ | salma.azzahra@pnup.ac.id |
| A-3C | Ikhwan | 47124021 | Arif Rahman | PJ | arif.rahman@pnup.ac.id |
| A-3C | Akhwat | 47124022 | Citra Lestari | PJ | citra.lestari@pnup.ac.id |
| A-3D | Ikhwan | 47124089 | Muhammad Hamzah | PJ | muhammad.hamzah@pnup.ac.id |
| A-3D | Ikhwan | 47124079 | Muhammad Alwan Muammar | Mahasiswa | muhammad.alwan@pnup.ac.id |
| A-3D | Akhwat | 47124080 | Anastasyah Anjeli | PJ | anastasyah.anjeli@pnup.ac.id |
| A-3D | Akhwat | 47124084 | Rafaella Nova Paramma | Mahasiswa | rafaella.paramma@pnup.ac.id |

### Jurusan B — Dosen B

| Kelas | Kelompok | NIM | Nama | Peran | Email |
|---|---|---|---|---|---|
| B-3A | Ikhwan | 47224001 | Bagus Wijaya | PJ | bagus.wijaya@pnup.ac.id |
| B-3A | Akhwat | 47224002 | Dewi Anggraini | PJ | dewi.anggraini@pnup.ac.id |
| B-3B | Ikhwan | 47224011 | Hendra Kusuma | PJ | hendra.kusuma@pnup.ac.id |
| B-3B | Akhwat | 47224012 | Putri Rahmawati | PJ | putri.rahmawati@pnup.ac.id |
| B-3C | Ikhwan | 47224021 | Yoga Pratama | PJ | yoga.pratama@pnup.ac.id |
| B-3C | Akhwat | 47224022 | Intan Permata | PJ | intan.permata@pnup.ac.id |
| B-3D | Ikhwan | 47224031 | Fikri Ramadhan | PJ | fikri.ramadhan@pnup.ac.id |
| B-3D | Akhwat | 47224032 | Maya Salsabila | PJ | maya.salsabila@pnup.ac.id |

**NIM yang harus DITOLAK:** `99999999` (tidak ada di whitelist).

### Akun demo lama (jangan dihapus, hanya referensi)

`admin@quranova.id`, `dosen@quranova.id`, `mentor.ikhwan@quranova.id`,
`mentor.akhwat@quranova.id`, `pj.ikhwan@quranova.id`, `mahasiswa@quranova.id`
(kata sandi semua akun demo: `Quranova123`).

---

## 3. Pemetaan Pementor per Kelompok

| Kelompok | Pementor | Kelas |
|---|---|---|
| Ikhwan Jurusan A | pementor.ikhwan1 | A-3A, A-3B, A-3C, A-3D |
| Akhwat Jurusan A | pementor.akhwat1 | A-3A, A-3B, A-3C, A-3D |
| Ikhwan Jurusan B | pementor.ikhwan2 | B-3A, B-3B, B-3C, B-3D |
| Akhwat Jurusan B | pementor.akhwat2 | B-3A, B-3B, B-3C, B-3D |

## 4. Slot Pementor yang Tersedia (12 slot)

| Slot ID | Pementor | Gender | Tanggal | Hari | Jam | Subuh |
|---|---|---|---|---|---|---|
| 13 | ikhwan1 | IKHWAN | 2026-11-30 | Senin | 19:30–21:00 | – |
| 14 | ikhwan1 | IKHWAN | 2026-12-02 | Rabu | 21:00–22:00 | – |
| 15 | ikhwan1 | IKHWAN | 2026-12-11 | Jumat | 04:30–05:30 | Ya |
| 16 | ikhwan2 | IKHWAN | 2026-11-30 | Senin | 19:30–21:00 | – |
| 17 | ikhwan2 | IKHWAN | 2026-12-02 | Rabu | 21:00–22:00 | – |
| 18 | ikhwan2 | IKHWAN | 2026-12-11 | Jumat | 04:30–05:30 | Ya |
| 19 | akhwat1 | AKHWAT | 2026-11-30 | Senin | 19:30–21:00 | – |
| 20 | akhwat1 | AKHWAT | 2026-12-02 | Rabu | 21:00–22:00 | – |
| 21 | akhwat1 | AKHWAT | 2026-12-11 | Jumat | 04:30–05:30 | Ya |
| 22 | akhwat2 | AKHWAT | 2026-11-30 | Senin | 19:30–21:00 | – |
| 23 | akhwat2 | AKHWAT | 2026-12-02 | Rabu | 21:00–22:00 | – |
| 24 | akhwat2 | AKHWAT | 2026-12-11 | Jumat | 04:30–05:30 | Ya |

Jendela waktu kosong semua kelompok: **Senin 19:00–22:00, Rabu 19:00–22:00, Jumat 04:00–06:00**.
Slot di luar jendela ini akan ditolak trigger saat dipesan.

> Catatan: slot subuh sebelumnya sempat jatuh hari Senin 04:30 sehingga **tidak bisa dipesan**
> (bentrok jendela). Sudah diperbaiki ke Jumat 2026-12-11 di DB live dan di file migration.

---

## 5. Tata Cara Pengujian (5 Fase)

### Fase 1 — Verifikasi struktur & akun
1. Login sebagai **admin**. Buka menu kelas/akun.
2. Pastikan ada **8 kelas** A-3A..A-3D dan B-3A..B-3D, tiap kelas **2 kelompok** (Ikhwan/Akhwat).
3. Buka daftar whitelist: harus **19 NIM**, semuanya bertaut akun & kelompok.
4. Buka jadwal Pementor: 12 slot di atas, maksimal 3 slot per Pementor per pekan.

### Fase 2 — Registrasi & verifikasi dosen
1. Login **dosen.a** → daftar whitelist hanya berisi kelas A (11 NIM). Login **dosen.b** → hanya kelas B (8 NIM).
2. **Uji tolak:** buka tab **Daftar**, isi NIM `99999999`, nama apa saja, email baru, kata sandi ≥6.
   Hasil yang benar: akun auth dibuat lalu **ditolak** dengan pesan
   “NIM 99999999 tidak terdaftar pada whitelist dosen.”
   > Jika muncul error `email rate limit exceeded` (GoTrue), tunggu ±1 jam atau naikkan
   > rate limit di Supabase Dashboard → Authentication → Rate Limits.
3. **Uji terima:** daftar dengan NIM yang belum terpakai? Semua 19 NIM sudah tertaut,
   jadi untuk uji daftar-baru yang sah, minta admin menambah 1 baris whitelist baru dulu
   (NIM bebas, mis. `47124099`) lalu daftar memakai NIM itu.
4. **Uji eskalasi:** login sebagai mahasiswa (mis. `dimas.saputra`), coba ubah role sendiri
   lewat API/profil → harus tetap MAHASISWA.

### Fase 3 — War Booking
1. Login **PJ Ikhwan A-3A** (`rizky.pratama`). Buka menu War Booking.
   Daftar slot yang tampil: hanya slot **IKHWAN** yang masuk jendela waktu kelas.
2. Pesan **slot 13 (Senin 19:30)** → slot berubah **BOOKED**, Pementor `pementor.ikhwan1`
   terkunci jadi pembimbing A-3A Ikhwan.
3. Login **PJ Akhwat A-3A** (`nabila.putri`). Pesan **slot 19** → sukses, terkunci ke `akhwat1`.
4. **Uji gender:** sebagai PJ Ikhwan, coba pesan slot AKHWAT → harus **ditolak**
   (“Slot ini untuk kelompok AKHWAT…”).
5. **Uji race:** dua PJ (mis. `bagus.wijaya` dan `hendra.kusuma`) pesan slot yang sama
   hampir bersamaan → hanya **1** yang berhasil, yang lain ditolak.
6. **Uji batal:** batalkan booking → slot kembali **AVAILABLE** dan Pementor kelompok dilepas.
7. **Uji batas 3/pekan:** tambah slot ke-4 pada pekan yang sudah berisi 3 slot → ditolak
   (“Maksimal tiga slot jadwal per Pementor setiap pekan.”).
8. **Uji slot lewat:** coba pesan slot bertanggal kemarin → ditolak (“Slot sudah lewat…”).

### Fase 4 — Alur belajar & hafalan video
1. Login **pementor.ikhwan1**. Buat **materi** (pertemuan 1) + **tugas** untuk A-3A Ikhwan.
2. Buat **sesi presensi**, tandai `dimas.saputra` **HADIR**.
3. Login **dimas.saputra**. Buka tugas → kumpulkan (teks/berkas).
4. Login Pementor → beri **nilai** tugas Dimas.
5. Login **dimas.saputra** → menu Hafalan → pilih **1 surah acak** dari 25 surah wajib
   (Al-Balad s/d An-Nas) → rekam/unggah video → status jadi **MENUNGGU_REVIEW**.
6. **Uji tolak setoran ganda:** setor surah lain saat masih ada yang menunggu → ditolak.
7. **Uji tanpa video:** setor tanpa berkas video → ditolak (“Berkas video hafalan wajib diunggah.”).
8. Login Pementor → setujui setoran (skor, catatan) → status **LULUS**, **video lama terhapus
   otomatis** dari bucket `hafalan`.
9. Login Dimas → surah **berikutnya** kini terbuka untuk disetor.
10. **Uji tolak self-approve:** mahasiswa coba ubah setorannya jadi LULUS sendiri → ditolak.

### Fase 5 — Agregasi nilai & RBAC
> Di DB live **tidak ada** RPC `recompute_final_grades`/`list_pementoring`
> (keduanya hanya ada di harness lokal). Aplikasi menghitung nilai di sisi klien dari
> tabel mentah. Jadi uji ini lewat **tampilan nilai** aplikasi.

1. Login **dosen.a** → buka List Pementoring: **8 baris** (4 kelas × 2 kelompok), hanya kelas A.
   Login **dosen.b** → 8 baris, hanya kelas B.
2. Buka nilai mahasiswa (mis. Dimas) → cek **Kontribusi SIAKAD = 20%** dari nilai mentoring.
   Rumus: `presensi×15% + tugas×20% + kuis×20% + hafalan×30% + progres_mentor×15%`,
   lalu ×20% untuk kontribusi SIAKAD. Syarat nilai A: ≥20 surah lulus & mentoring > C.
3. **RBAC lintas jurusan:** Dosen A membuka kelas B → data kosong/ditolak.
4. **RBAC lintas kelompok:** PJ A-3A Ikhwan menilai kelompok Akhwat → ditolak.
5. **RBAC baca nilai:** Dimas membuka nilai mahasiswa lain → kosong.
6. **RBAC whitelist:** Pementor hanya melihat whitelist kelompok yang ia ampu.

---

## 6. Temuan Pengujian (perlu tindak lanjut)

1. **Celah booking lintas jurusan.** PJ A-3B (`farhan.hakim`) berhasil memesan **slot 16**
   milik `pementor.ikhwan2` (Pementor Jurusan B) — status **201 OK**. Trigger
   `trg_booking_guard` hanya memeriksa **gender** dan **jendela waktu**, bukan
   **jurusan/dosen**. Di aplikasi slot disaring per gender + jendela, tetapi lewat REST
   celah ini terbuka. Saran: tambah validasi di trigger bahwa
   `slot.mentor` berada di jurusan yang sama dengan `class_group.class` (atau Pementor
   harus `active_mentor_id` dari kelompok itu).
   > State uji sudah dipulihkan: booking dibatalkan, `active_mentor_id` A-3B Ikhwan
   > dikembalikan ke 64, slot 16 kembali AVAILABLE.
2. **Rate limit signup GoTrue.** Pendaftaran akun baru dibatasi email (429). Untuk uji
   registrasi massal, naikkan rate limit sementara di dashboard.
3. **Slot subuh hari Senin** sudah diperbaiki ke Jumat (lihat bagian 4).

## 7. Aksi yang Kini Tersimpan ke DB (migrasi 0013)

Sebelumnya aksi Admin & Dosen hanya tersimpan di memori layar (hilang saat keluar).
Migrasi `supabase/migrations/20261129100000_persist_actions.sql` menambah kolom +
RPC agar semua aksi berikut benar-benar masuk ke Supabase. **Jalankan migrasi ini
di SQL Editor sebelum menguji**, lalu build ulang aplikasi.

| Layar | Aksi | Tersimpan ke |
|---|---|---|
| Admin · Manajemen akun | Tambah akun (Dosen/Pementor/PJ/Admin) | `auth.users` + `public.users` via `admin_create_account` |
| Admin · Manajemen kelas | Tambah kelas + 2 kelompok | `classes` + `class_groups` via `admin_create_class` |
| Admin · Bobot penilaian | Simpan bobot | `grade_weights` (versi baru) via `admin_save_weights` |
| Admin · Whitelist NIM | Tambah NIM | `nim_whitelists` via `admin_add_whitelist` |
| Dosen · Kelas & PJ | Verifikasi NIM | `nim_whitelists.is_verified_by_dosen` via `dosen_verify_whitelist` |
| Dosen · Kelas & PJ | Tunjuk PJ | `class_groups.pj_user_id` + peran user via `dosen_set_pj` |
| Dosen · Rekap nilai | Sahkan nilai (1 / semua) | `student_final_grades` via `dosen_approve_grades` |
| Dosen · Bank soal | Tambah soal | `question_bank` |
| Dosen · Bank soal | Buat kuis | `quizzes` |
| Pementor · Forum | Buat tugas | `assignments` |

Semua RPC memeriksa peran di server (security definer + cek `is_admin()` /
`is_class_dosen()`), jadi RBAC tetap terjaga meski dipanggil langsung.

Catatan saat menguji:
- **Tambah NIM whitelist**: pilih kelompok yang memang milik kelas yang dipilih.
  Daftar kelompok kini difilter per kelas; bila tidak cocok server menolak dengan pesan.
- **Tunjuk PJ**: hanya anggota kelompok itu yang bisa ditunjuk; PJ lama otomatis
  turun menjadi MAHASISWA. Perubahan peran ini diizinkan lewat flag internal
  `quranova.bypass_role_guard` di dalam RPC (trigger `guard_users_update` tetap
  memblokir perubahan peran dari luar RPC).
- **Tambah akun**: akun baru langsung bisa login dengan email & kata sandi yang
  diisi (auth.users + auth.identities dibuat sekaligus).

## 8. Mengembalikan Data Setelah Uji
Jika pengujian meninggalkan booking aktif / Pementor terkunci, jalankan di SQL Editor:

```sql
-- Batalkan semua booking aktif
update public.war_bookings
set booking_status = 'CANCELLED', cancelled_at = now(), cancel_reason = 'reset uji'
where booking_status = 'ACTIVE';

-- Kembalikan slot ke AVAILABLE
update public.mentor_slots set status = 'AVAILABLE' where status = 'BOOKED';

-- Kembalikan Pementor default per kelompok (A→ikhwan1/akhwat1, B→ikhwan2/akhwat2)
update public.class_groups g
set active_mentor_id = m.id
from public.classes c
join public.users m
  on m.email = case
       when c.class_code like 'A-%' and g.gender = 'IKHWAN' then 'pementor.ikhwan1@pnup.ac.id'
       when c.class_code like 'A-%' and g.gender = 'AKHWAT' then 'pementor.akhwat1@pnup.ac.id'
       when c.class_code like 'B-%' and g.gender = 'IKHWAN' then 'pementor.ikhwan2@pnup.ac.id'
       else 'pementor.akhwat2@pnup.ac.id'
     end
where g.class_id = c.id
  and c.class_code like '_-3%';
```

Hapus juga materi/tugas/presensi/setoran hasil uji bila perlu:
`learning_materials`, `assignments`, `attendance_sessions`, `assignment_submissions`,
`memorization_checklists` (filter per `class_group_id` / `student_id` yang dipakai).
