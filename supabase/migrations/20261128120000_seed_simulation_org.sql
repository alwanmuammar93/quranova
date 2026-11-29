-- QURANOVA 0013: organisasi simulasi penuh.
-- 2 jurusan x 4 kelas, tiap kelas 2 kelompok (IKHWAN/AKHWAT), 1 PJ + 1 Pementor per kelompok.
-- Akun: admin, 2 dosen, 4 pementor, 8 PJ, 4 mahasiswa. Kata sandi sesuai RPP simulasi.
-- Jalankan setelah 0012. Aman diulang.

begin;

-- ---------------------------------------------------------------------------
-- 1) Akun auth + publik.
--    Pola sama dengan 0008: insert minimal, lalu perbaikan kolom nullable,
--    lalu hash ulang lewat pgcrypto agar cocok dengan kata sandi simulasi.
-- ---------------------------------------------------------------------------
do $$
declare
  rec record;
  uid uuid;
begin
  for rec in select * from (values
    ('admin.quranova@pnup.ac.id',   'Admin QURANOVA',      'ADM-SIM',  'ADMIN',    'IKHWAN'),
    ('dosen.a@pnup.ac.id',          'Dr. Aisyah Nurhaliza','DSN-A',    'DOSEN',    'AKHWAT'),
    ('dosen.b@pnup.ac.id',          'Dr. Bahrun Naim',     'DSN-B',    'DOSEN',    'IKHWAN'),
    ('pementor.ikhwan1@pnup.ac.id', 'Ust. Hafizh Arkan',   'MTR-I1',   'PEMENTOR', 'IKHWAN'),
    ('pementor.ikhwan2@pnup.ac.id', 'Ust. Yusuf Al-Fatih', 'MTR-I2',   'PEMENTOR', 'IKHWAN'),
    ('pementor.akhwat1@pnup.ac.id', 'Usth. Zahra Amalia',  'MTR-A1',   'PEMENTOR', 'AKHWAT'),
    ('pementor.akhwat2@pnup.ac.id', 'Usth. Husna Kamila',  'MTR-A2',   'PEMENTOR', 'AKHWAT'),
    ('rizky.pratama@pnup.ac.id',    'Rizky Pratama',       '47124001', 'PJ',       'IKHWAN'),
    ('nabila.putri@pnup.ac.id',     'Nabila Putri',        '47124002', 'PJ',       'AKHWAT'),
    ('dimas.saputra@pnup.ac.id',    'Dimas Saputra',       '47124003', 'MAHASISWA','IKHWAN'),
    ('farhan.hakim@pnup.ac.id',     'Farhan Hakim',        '47124011', 'PJ',       'IKHWAN'),
    ('salma.azzahra@pnup.ac.id',    'Salma Azzahra',       '47124012', 'PJ',       'AKHWAT'),
    ('arif.rahman@pnup.ac.id',      'Arif Rahman',         '47124021', 'PJ',       'IKHWAN'),
    ('citra.lestari@pnup.ac.id',    'Citra Lestari',       '47124022', 'PJ',       'AKHWAT'),
    ('muhammad.hamzah@pnup.ac.id',  'Muhammad Hamzah',     '47124089', 'PJ',       'IKHWAN'),
    ('anastasyah.anjeli@pnup.ac.id','Anastasyah Anjeli',   '47124080', 'PJ',       'AKHWAT'),
    ('muhammad.alwan@pnup.ac.id',   'Muhammad Alwan Muammar','47124079','MAHASISWA','IKHWAN'),
    ('rafaella.paramma@pnup.ac.id', 'Rafaella Nova Paramma','47124084','MAHASISWA','AKHWAT'),
    ('bagus.wijaya@pnup.ac.id',     'Bagus Wijaya',        '47224001', 'PJ',       'IKHWAN'),
    ('dewi.anggraini@pnup.ac.id',   'Dewi Anggraini',      '47224002', 'PJ',       'AKHWAT'),
    ('hendra.kusuma@pnup.ac.id',    'Hendra Kusuma',       '47224011', 'PJ',       'IKHWAN'),
    ('putri.rahmawati@pnup.ac.id',  'Putri Rahmawati',     '47224012', 'PJ',       'AKHWAT'),
    ('yoga.pratama@pnup.ac.id',     'Yoga Pratama',        '47224021', 'PJ',       'IKHWAN'),
    ('intan.permata@pnup.ac.id',    'Intan Permata',       '47224022', 'PJ',       'AKHWAT'),
    ('fikri.ramadhan@pnup.ac.id',   'Fikri Ramadhan',      '47224031', 'PJ',       'IKHWAN'),
    ('maya.salsabila@pnup.ac.id',   'Maya Salsabila',      '47224032', 'PJ',       'AKHWAT')
  ) as t(email, full_name, nim_nip, role, gender)
  loop
    select u.id into uid from auth.users u where u.email = rec.email limit 1;
    if uid is null then
      uid := gen_random_uuid();
      insert into auth.users (
        instance_id, id, aud, role, email, encrypted_password,
        email_confirmed_at, raw_app_meta_data, raw_user_meta_data, created_at, updated_at
      ) values (
        '00000000-0000-0000-0000-000000000000', uid, 'authenticated', 'authenticated',
        rec.email, 'x', now(),
        '{"provider":"email","providers":["email"]}'::jsonb, '{}'::jsonb, now(), now()
      );
    else
      update auth.users
      set email_confirmed_at = coalesce(email_confirmed_at, now()), updated_at = now()
      where id = uid;
    end if;

    insert into public.users (auth_user_id, email, full_name, nim_nip, role, gender)
    values (uid, rec.email, rec.full_name, rec.nim_nip,
            rec.role::public.role_enum, rec.gender::public.gender_enum)
    on conflict (email) do update
      set auth_user_id = excluded.auth_user_id,
          full_name = excluded.full_name,
          nim_nip = excluded.nim_nip,
          role = excluded.role,
          gender = excluded.gender;
  end loop;
end $$;

-- Perbaikan baris auth.users hasil insert manual (kolom non-pointer NULL bikin
-- login gagal 500 "Database error querying schema").
update auth.users
set aud = coalesce(nullif(aud, ''), 'authenticated'),
    role = coalesce(nullif(role, ''), 'authenticated'),
    instance_id = coalesce(
      instance_id,
      (select u2.instance_id from auth.users u2 where u2.instance_id is not null limit 1),
      '00000000-0000-0000-0000-000000000000'::uuid
    ),
    raw_app_meta_data = coalesce(raw_app_meta_data, '{"provider":"email","providers":["email"]}'::jsonb),
    raw_user_meta_data = coalesce(raw_user_meta_data, '{}'::jsonb),
    email_confirmed_at = coalesce(email_confirmed_at, now()),
    updated_at = now()
where email like '%@pnup.ac.id';

-- Isi semua kolom nullable bertipe teks/angka/boolean/json yang tersisa.
-- Kolom `phone` dikecualikan: punya unique constraint, jadi diisi nomor unik terpisah.
do $$
declare c record;
begin
  for c in
    select column_name, data_type
    from information_schema.columns
    where table_schema = 'auth' and table_name = 'users' and is_nullable = 'YES'
      and data_type not in ('timestamp with time zone', 'timestamp without time zone', 'date')
      and column_name not in (
        'email', 'encrypted_password', 'aud', 'role', 'instance_id',
        'raw_app_meta_data', 'raw_user_meta_data', 'phone'
      )
  loop
    if c.column_name in (
      'confirmation_token', 'recovery_token', 'email_change_token_new',
      'email_change_token_current', 'phone_change_token', 'reauthentication_token'
    ) then
      execute format(
        'update auth.users set %I = md5(random()::text || id::text) where email like ''%%@pnup.ac.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type like 'character%' or c.data_type = 'text' then
      execute format(
        'update auth.users set %I = md5(random()::text || id::text) where email like ''%%@pnup.ac.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type in ('smallint', 'integer', 'bigint', 'numeric', 'real', 'double precision') then
      execute format(
        'update auth.users set %I = 0 where email like ''%%@pnup.ac.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type = 'boolean' then
      execute format(
        'update auth.users set %I = false where email like ''%%@pnup.ac.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type in ('jsonb', 'json') then
      execute format(
        'update auth.users set %I = ''{}''::%s where email like ''%%@pnup.ac.id'' and %I is null',
        c.column_name, c.data_type, c.column_name);
    end if;
  end loop;
end $$;

-- Kolom `phone` sengaja dibiarkan NULL (sama seperti 0008): kalau diisi '' akan
-- melanggar unique constraint users_phone_key. Login email tetap jalan tanpa phone.

-- Hash kata sandi per akun lewat pgcrypto.
do $$
declare
  sch text;
  rec record;
begin
  select n.nspname into sch
  from pg_extension e join pg_namespace n on n.oid = e.extnamespace
  where e.extname = 'pgcrypto';
  if sch is null then
    create extension if not exists pgcrypto with schema extensions;
    sch := 'extensions';
  end if;

  for rec in select * from (values
    ('admin.quranova@pnup.ac.id', 'Admin@2026'),
    ('dosen.a@pnup.ac.id', 'DosenA@2026'),
    ('dosen.b@pnup.ac.id', 'DosenB@2026'),
    ('pementor.ikhwan1@pnup.ac.id', 'Mentor@2026'),
    ('pementor.ikhwan2@pnup.ac.id', 'Mentor@2026'),
    ('pementor.akhwat1@pnup.ac.id', 'Mentor@2026'),
    ('pementor.akhwat2@pnup.ac.id', 'Mentor@2026'),
    ('rizky.pratama@pnup.ac.id', 'Mhs@2026'),
    ('nabila.putri@pnup.ac.id', 'Mhs@2026'),
    ('dimas.saputra@pnup.ac.id', 'Mhs@2026'),
    ('farhan.hakim@pnup.ac.id', 'Mhs@2026'),
    ('salma.azzahra@pnup.ac.id', 'Mhs@2026'),
    ('arif.rahman@pnup.ac.id', 'Mhs@2026'),
    ('citra.lestari@pnup.ac.id', 'Mhs@2026'),
    ('muhammad.hamzah@pnup.ac.id', 'Mhs@2026'),
    ('anastasyah.anjeli@pnup.ac.id', 'Mhs@2026'),
    ('muhammad.alwan@pnup.ac.id', 'Mhs@2026'),
    ('rafaella.paramma@pnup.ac.id', 'Mhs@2026'),
    ('bagus.wijaya@pnup.ac.id', 'Mhs@2026'),
    ('dewi.anggraini@pnup.ac.id', 'Mhs@2026'),
    ('hendra.kusuma@pnup.ac.id', 'Mhs@2026'),
    ('putri.rahmawati@pnup.ac.id', 'Mhs@2026'),
    ('yoga.pratama@pnup.ac.id', 'Mhs@2026'),
    ('intan.permata@pnup.ac.id', 'Mhs@2026'),
    ('fikri.ramadhan@pnup.ac.id', 'Mhs@2026'),
    ('maya.salsabila@pnup.ac.id', 'Mhs@2026')
  ) as t(email, pw)
  loop
    execute format(
      'update auth.users set encrypted_password = %I.crypt($1, %I.gen_salt(''bf'')), updated_at = now() where email = $2',
      sch, sch) using rec.pw, rec.email;
  end loop;
end $$;

-- Identitas email (dipakai GoTrue saat getUser / refresh).
do $$
begin
  insert into auth.identities (user_id, provider_id, identity_data, provider, last_sign_in_at, created_at, updated_at)
  select u.id, u.id::text,
         jsonb_build_object('sub', u.id::text, 'email', u.email, 'email_verified', true),
         'email', now(), now(), now()
  from auth.users u
  where u.email like '%@pnup.ac.id'
    and not exists (
      select 1 from auth.identities i where i.user_id = u.id and i.provider = 'email'
    );
exception when others then
  raise notice 'identity seed dilewati: %', sqlerrm;
end $$;

-- ---------------------------------------------------------------------------
-- 2) Kelas: Jurusan A (dosen.a) & Jurusan B (dosen.b).
-- ---------------------------------------------------------------------------
insert into public.classes (class_code, class_name, department_name, academic_year, dosen_id)
select v.code, v.name, v.dept, '2026/2027', u.id
from (values
  ('A-3A', 'Agama Islam · A-3A', 'Jurusan A', 'dosen.a@pnup.ac.id'),
  ('A-3B', 'Agama Islam · A-3B', 'Jurusan A', 'dosen.a@pnup.ac.id'),
  ('A-3C', 'Agama Islam · A-3C', 'Jurusan A', 'dosen.a@pnup.ac.id'),
  ('A-3D', 'Agama Islam · A-3D', 'Jurusan A', 'dosen.a@pnup.ac.id'),
  ('B-3A', 'Agama Islam · B-3A', 'Jurusan B', 'dosen.b@pnup.ac.id'),
  ('B-3B', 'Agama Islam · B-3B', 'Jurusan B', 'dosen.b@pnup.ac.id'),
  ('B-3C', 'Agama Islam · B-3C', 'Jurusan B', 'dosen.b@pnup.ac.id'),
  ('B-3D', 'Agama Islam · B-3D', 'Jurusan B', 'dosen.b@pnup.ac.id')
) as v(code, name, dept, dosen_email)
join public.users u on u.email = v.dosen_email
on conflict (class_code) do update
  set class_name = excluded.class_name,
      department_name = excluded.department_name,
      dosen_id = excluded.dosen_id;

-- ---------------------------------------------------------------------------
-- 3) Kelompok IKHWAN & AKHWAT per kelas + penetapan Pementor.
-- ---------------------------------------------------------------------------
insert into public.class_groups (class_id, gender, group_name, active_mentor_id)
select c.id, v.gender::public.gender_enum, v.gender || ' 1', m.id
from public.classes c
cross join (values ('IKHWAN'), ('AKHWAT')) as v(gender)
join public.users m on m.email = case
  when c.class_code like 'A-%' and v.gender = 'IKHWAN' then 'pementor.ikhwan1@pnup.ac.id'
  when c.class_code like 'B-%' and v.gender = 'IKHWAN' then 'pementor.ikhwan2@pnup.ac.id'
  when c.class_code like 'A-%' and v.gender = 'AKHWAT' then 'pementor.akhwat1@pnup.ac.id'
  else 'pementor.akhwat2@pnup.ac.id' end
where c.class_code in ('A-3A','A-3B','A-3C','A-3D','B-3A','B-3B','B-3C','B-3D')
  and not exists (
    select 1 from public.class_groups g
    where g.class_id = c.id and g.group_name = v.gender || ' 1'
  );

-- ---------------------------------------------------------------------------
-- 4) Whitelist semua mahasiswa/PJ, lalu tautkan akun & tandai terdaftar.
-- ---------------------------------------------------------------------------
insert into public.nim_whitelists (nim, student_name, class_id, gender, is_pj_designated, added_by_user_id)
select v.nim, v.name, c.id, v.gender::public.gender_enum, v.is_pj, d.id
from (values
  ('47124001', 'Rizky Pratama',           'A-3A', 'IKHWAN', true),
  ('47124002', 'Nabila Putri',            'A-3A', 'AKHWAT', true),
  ('47124003', 'Dimas Saputra',           'A-3A', 'IKHWAN', false),
  ('47124011', 'Farhan Hakim',            'A-3B', 'IKHWAN', true),
  ('47124012', 'Salma Azzahra',           'A-3B', 'AKHWAT', true),
  ('47124021', 'Arif Rahman',             'A-3C', 'IKHWAN', true),
  ('47124022', 'Citra Lestari',           'A-3C', 'AKHWAT', true),
  ('47124089', 'Muhammad Hamzah',         'A-3D', 'IKHWAN', true),
  ('47124080', 'Anastasyah Anjeli',       'A-3D', 'AKHWAT', true),
  ('47124079', 'Muhammad Alwan Muammar',  'A-3D', 'IKHWAN', false),
  ('47124084', 'Rafaella Nova Paramma',   'A-3D', 'AKHWAT', false),
  ('47224001', 'Bagus Wijaya',            'B-3A', 'IKHWAN', true),
  ('47224002', 'Dewi Anggraini',          'B-3A', 'AKHWAT', true),
  ('47224011', 'Hendra Kusuma',           'B-3B', 'IKHWAN', true),
  ('47224012', 'Putri Rahmawati',         'B-3B', 'AKHWAT', true),
  ('47224021', 'Yoga Pratama',            'B-3C', 'IKHWAN', true),
  ('47224022', 'Intan Permata',           'B-3C', 'AKHWAT', true),
  ('47224031', 'Fikri Ramadhan',          'B-3D', 'IKHWAN', true),
  ('47224032', 'Maya Salsabila',          'B-3D', 'AKHWAT', true)
) as v(nim, name, code, gender, is_pj)
join public.classes c on c.class_code = v.code
join public.users d on d.id = c.dosen_id
on conflict (nim) do update
  set student_name = excluded.student_name,
      class_id = excluded.class_id,
      gender = excluded.gender,
      is_pj_designated = excluded.is_pj_designated,
      added_by_user_id = excluded.added_by_user_id;

update public.nim_whitelists w
set assigned_group_id = g.id,
    registered_user_id = u.id,
    is_registered = true,
    registered_at = coalesce(w.registered_at, now())
from public.users u, public.classes c, public.class_groups g
where u.nim_nip = w.nim
  and c.id = w.class_id
  and g.class_id = c.id
  and g.gender = w.gender
  and w.class_id is not null;

-- PJ Kelas ditetapkan pada kelompok sesuai gender.
update public.class_groups g
set pj_user_id = u.id
from public.classes c, public.nim_whitelists w, public.users u
where g.class_id = c.id
  and w.class_id = c.id
  and u.nim_nip = w.nim
  and w.is_pj_designated
  and w.gender = g.gender
  and g.group_name = g.gender || ' 1';

-- ---------------------------------------------------------------------------
-- 5) Waktu kosong kelas (jendela war booking) untuk tiap kelompok.
-- ---------------------------------------------------------------------------
insert into public.class_availability (class_group_id, day_of_week, start_time, end_time)
select g.id, v.dow, v.st::time, v.en::time
from public.class_groups g
cross join (values
  (1, '19:00', '22:00'),
  (3, '19:00', '22:00'),
  (5, '04:00', '06:00')
) as v(dow, st, en)
where g.group_name in ('IKHWAN 1', 'AKHWAT 1')
  and not exists (
    select 1 from public.class_availability a
    where a.class_group_id = g.id and a.day_of_week = v.dow
  );

-- ---------------------------------------------------------------------------
-- 6) Slot Pementor simulasi: 3 slot per pementor, tersebar 2 pekan ke depan
--    (maks 3/pekan, sesuai trigger trg_slot_limit).
-- ---------------------------------------------------------------------------
insert into public.mentor_slots (
  mentor_id, slot_number, gender, schedule_date, start_time, end_time, is_subuh_session, status
)
select m.id, v.slot, m.gender::public.gender_enum, v.d, v.st::time, v.en::time,
       v.subuh, 'AVAILABLE'::public.slot_status_enum
from public.users m
cross join (values
  (1, (date_trunc('week', current_date)::date + 7),  '19:30', '21:00', false),
  (2, (date_trunc('week', current_date)::date + 9),  '21:00', '22:00', false),
  (3, (date_trunc('week', current_date)::date + 18), '04:30', '05:30', true)
) as v(slot, d, st, en, subuh)
where m.email in (
  'pementor.ikhwan1@pnup.ac.id', 'pementor.ikhwan2@pnup.ac.id',
  'pementor.akhwat1@pnup.ac.id', 'pementor.akhwat2@pnup.ac.id'
)
  and not exists (
    select 1 from public.mentor_slots s
    where s.mentor_id = m.id and s.slot_number = v.slot
      and date_trunc('week', s.schedule_date) = date_trunc('week', v.d)
  );

commit;
