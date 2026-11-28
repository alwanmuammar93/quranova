-- QURANOVA 0001: tipe enum, pengguna, kelas, kelompok, whitelist, katalog.
-- Jalankan di Supabase SQL Editor sebelum migrasi berikutnya.
begin;

create extension if not exists pgcrypto;

do $$ begin
  if not exists (select 1 from pg_type where typname = 'role_enum') then
    create type public.role_enum as enum ('ADMIN', 'DOSEN', 'PEMENTOR', 'PJ', 'MAHASISWA');
  end if;
  if not exists (select 1 from pg_type where typname = 'gender_enum') then
    create type public.gender_enum as enum ('IKHWAN', 'AKHWAT');
  end if;
  if not exists (select 1 from pg_type where typname = 'slot_status_enum') then
    create type public.slot_status_enum as enum ('AVAILABLE', 'BOOKED', 'CANCELLED');
  end if;
  if not exists (select 1 from pg_type where typname = 'booking_status_enum') then
    create type public.booking_status_enum as enum ('ACTIVE', 'CANCELLED');
  end if;
  if not exists (select 1 from pg_type where typname = 'submission_type_enum') then
    create type public.submission_type_enum as enum ('TEXT', 'FILE', 'BOTH');
  end if;
  if not exists (select 1 from pg_type where typname = 'memorization_status_enum') then
    create type public.memorization_status_enum as enum ('BELUM_SETOR', 'PERLU_PERBAIKAN', 'LULUS');
  end if;
  if not exists (select 1 from pg_type where typname = 'attendance_status_enum') then
    create type public.attendance_status_enum as enum ('HADIR', 'IZIN', 'SAKIT', 'ALPA');
  end if;
  if not exists (select 1 from pg_type where typname = 'grade_approval_status_enum') then
    create type public.grade_approval_status_enum as enum ('DRAFT', 'APPROVED');
  end if;
end $$;

create table if not exists public.users (
  id bigint generated always as identity primary key,
  auth_user_id uuid unique references auth.users (id) on delete set null,
  nim_nip varchar unique,
  full_name varchar not null,
  email varchar not null unique,
  phone_number varchar,
  password_hash varchar,
  role public.role_enum not null,
  gender public.gender_enum,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.classes (
  id bigint generated always as identity primary key,
  class_code varchar not null unique,
  class_name varchar not null,
  department_name varchar,
  academic_year varchar not null,
  dosen_id bigint not null references public.users (id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.class_groups (
  id bigint generated always as identity primary key,
  class_id bigint references public.classes (id),
  gender public.gender_enum not null,
  group_name varchar not null,
  is_combined_group boolean not null default false,
  pj_user_id bigint unique references public.users (id),
  active_mentor_id bigint references public.users (id),
  target_meetings smallint not null default 16 check (target_meetings > 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.nim_whitelists (
  nim varchar primary key,
  student_name varchar not null,
  class_id bigint not null references public.classes (id),
  assigned_group_id bigint references public.class_groups (id),
  gender public.gender_enum not null,
  is_pj_designated boolean not null default false,
  is_registered boolean not null default false,
  registered_user_id bigint unique references public.users (id),
  added_by_user_id bigint not null references public.users (id),
  created_at timestamptz not null default now(),
  registered_at timestamptz
);

create table if not exists public.surah_catalog (
  id smallint generated always as identity primary key,
  surah_number smallint not null unique check (surah_number between 1 and 114),
  surah_name_latin varchar not null,
  surah_name_arabic varchar not null,
  total_ayah smallint not null check (total_ayah > 0),
  is_mandatory_25 boolean not null default true,
  configured_by_id bigint references public.users (id),
  updated_at timestamptz not null default now()
);

create table if not exists public.grade_weights (
  id smallint generated always as identity primary key,
  weight_attendance numeric not null default 15.00 check (weight_attendance >= 0),
  weight_assignment numeric not null default 20.00 check (weight_assignment >= 0),
  weight_quiz numeric not null default 20.00 check (weight_quiz >= 0),
  weight_memorization numeric not null default 30.00 check (weight_memorization >= 0),
  weight_mentor_progress numeric not null default 15.00 check (weight_mentor_progress >= 0),
  min_surah_for_grade_a smallint not null default 20,
  mentoring_siakad_percentage numeric not null default 20.00,
  config_version integer not null default 1 unique,
  is_current boolean not null default true,
  updated_by_admin_id bigint references public.users (id),
  updated_at timestamptz not null default now()
);

commit;
