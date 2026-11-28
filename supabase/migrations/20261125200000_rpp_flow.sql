-- QURANOVA 0011: penyelarasan RPP.
-- War booking atomik + waktu kosong kelas, setoran hafalan video, bucket berkas.
-- Jalankan setelah 0010. Aman diulang (selain ALTER TYPE yang memakai IF NOT EXISTS).

alter type public.memorization_status_enum add value if not exists 'MENUNGGU_REVIEW';

begin;

-- 1) Waktu kosong kelas: dipakai PJ untuk mencocokkan slot Pementor.
create table if not exists public.class_availability (
  id bigint generated always as identity primary key,
  class_group_id bigint not null references public.class_groups (id) on delete cascade,
  day_of_week smallint not null check (day_of_week between 1 and 7),
  start_time time not null,
  end_time time not null,
  created_at timestamptz not null default now(),
  unique (class_group_id, day_of_week, start_time, end_time)
);

alter table public.class_availability enable row level security;

-- Tabel baru tidak ikut lockdown 0004, jadi beri hak akses ke authenticated secara eksplisit.
grant select, insert, update, delete on public.class_availability to authenticated;
grant usage, select on all sequences in schema public to authenticated;

drop policy if exists availability_select on public.class_availability;
create policy availability_select on public.class_availability for select to authenticated
  using (public.can_read_group(class_group_id));

drop policy if exists availability_write on public.class_availability;
create policy availability_write on public.class_availability for all to authenticated
  using (public.is_group_pj(class_group_id) or public.can_manage_group(class_group_id))
  with check (public.is_group_pj(class_group_id) or public.can_manage_group(class_group_id));

-- 2) Kolom video hafalan.
alter table public.memorization_checklists
  add column if not exists video_storage_path text,
  add column if not exists video_storage_url text,
  add column if not exists submitted_at timestamptz,
  add column if not exists reviewed_at timestamptz;

create index if not exists idx_mem_open on public.memorization_checklists (class_group_id)
  where is_passed = false;

-- 3) Anti double-booking: satu booking aktif per kelompok dan per slot.
create unique index if not exists uniq_active_booking_group on public.war_bookings (class_group_id)
  where booking_status = 'ACTIVE';
create unique index if not exists uniq_active_booking_slot on public.war_bookings (slot_id)
  where booking_status = 'ACTIVE';

-- 4) Batas tiga slot per Pementor per pekan (bukan seumur hidup).
create or replace function public.trg_slot_limit() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if (select count(*) from public.mentor_slots
      where mentor_id = new.mentor_id
        and date_trunc('week', schedule_date) = date_trunc('week', new.schedule_date)) >= 3 then
    raise exception 'Maksimal tiga slot jadwal per Pementor setiap pekan.';
  end if;
  return new;
end $$;

drop trigger if exists trg_slot_limit on public.mentor_slots;
create trigger trg_slot_limit before insert on public.mentor_slots
  for each row execute function public.trg_slot_limit();

-- 5) Booking: kunci slot, validasi gender + waktu kosong kelas, tetapkan Pementor kelompok.
create or replace function public.trg_booking_guard() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  v_slot public.mentor_slots;
  v_group public.class_groups;
  v_has_avail boolean;
  v_ok boolean;
begin
  select * into v_slot from public.mentor_slots where id = new.slot_id for update;
  if v_slot.id is null then raise exception 'Slot tidak ditemukan.'; end if;
  if v_slot.status <> 'AVAILABLE' then raise exception 'Slot sudah dipesan kelas lain.'; end if;

  select * into v_group from public.class_groups where id = new.class_group_id;
  if v_group.id is null then raise exception 'Kelompok tidak ditemukan.'; end if;
  if v_slot.gender <> v_group.gender then
    raise exception 'Slot ini untuk kelompok % dan tidak sesuai kelompokmu.', v_slot.gender;
  end if;

  select exists (select 1 from public.class_availability a where a.class_group_id = v_group.id)
    into v_has_avail;
  if v_has_avail then
    select exists (
      select 1 from public.class_availability a
      where a.class_group_id = v_group.id
        and a.day_of_week = extract(isodow from v_slot.schedule_date)::smallint
        and v_slot.start_time >= a.start_time
        and v_slot.end_time <= a.end_time
    ) into v_ok;
    if not v_ok then
      raise exception 'Slot bentrok dengan jadwal kelas. Perbarui waktu kosong atau pilih slot lain.';
    end if;
  end if;

  update public.mentor_slots set status = 'BOOKED', updated_at = now() where id = new.slot_id;
  update public.class_groups set active_mentor_id = v_slot.mentor_id, updated_at = now()
    where id = v_group.id;
  return new;
end $$;

drop trigger if exists trg_booking_guard on public.war_bookings;
create trigger trg_booking_guard before insert on public.war_bookings
  for each row execute function public.trg_booking_guard();

-- 6) Pembatalan melepas slot dan penetapan Pementor.
create or replace function public.trg_booking_release() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if new.booking_status = 'CANCELLED' and old.booking_status <> 'CANCELLED' then
    update public.mentor_slots s set status = 'AVAILABLE', updated_at = now()
      where s.id = new.slot_id
        and not exists (
          select 1 from public.war_bookings b
          where b.slot_id = new.slot_id and b.booking_status = 'ACTIVE'
        );
    update public.class_groups g set active_mentor_id = null, updated_at = now()
      where g.id = new.class_group_id
        and not exists (
          select 1 from public.war_bookings b
          where b.class_group_id = new.class_group_id and b.booking_status = 'ACTIVE'
        );
  end if;
  return new;
end $$;

drop trigger if exists trg_booking_release on public.war_bookings;
create trigger trg_booking_release after update on public.war_bookings
  for each row execute function public.trg_booking_release();

-- 7) Mahasiswa boleh menyetor hafalan sendiri (dijaga trigger).
drop policy if exists memorization_student_insert on public.memorization_checklists;
create policy memorization_student_insert on public.memorization_checklists for insert to authenticated
  with check (
    student_id = public.current_app_user_id()
    and class_group_id = any(public.my_group_ids())
  );

drop policy if exists memorization_student_update on public.memorization_checklists;
create policy memorization_student_update on public.memorization_checklists for update to authenticated
  using (student_id = public.current_app_user_id())
  with check (student_id = public.current_app_user_id());

create or replace function public.trg_mem_guard() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  v_group public.class_groups;
begin
  -- Hanya jalur mahasiswa pemilik yang dijaga; jalur Pementor/Dosen lewat apa adanya.
  if new.student_id is distinct from public.current_app_user_id() then
    return new;
  end if;

  if new.video_storage_path is null or new.video_storage_path = '' then
    raise exception 'Berkas video hafalan wajib diunggah.';
  end if;

  select g.* into v_group
  from public.nim_whitelists w
  join public.class_groups g on g.id = w.assigned_group_id
  where w.registered_user_id = new.student_id
  limit 1;

  if v_group.id is null then raise exception 'Kamu belum terdaftar pada kelompok mentoring.'; end if;
  if v_group.active_mentor_id is null then
    raise exception 'Kelompokmu belum punya Pementor. Tunggu hasil War Booking PJ.';
  end if;

  if tg_op = 'UPDATE' and old.is_passed then raise exception 'Surah ini sudah lulus.'; end if;
  if exists (
    select 1 from public.memorization_checklists m
    where m.student_id = new.student_id and m.surah_id = new.surah_id and m.is_passed
  ) then
    raise exception 'Surah ini sudah lulus.';
  end if;
  if exists (
    select 1 from public.memorization_checklists m
    where m.student_id = new.student_id
      and m.status = 'MENUNGGU_REVIEW'
      and m.id <> coalesce(new.id, -1)
  ) then
    raise exception 'Masih ada setoran yang menunggu review Pementor.';
  end if;

  new.class_group_id := v_group.id;
  new.status := 'MENUNGGU_REVIEW';
  new.is_passed := false;
  new.mentor_score := null;
  new.mentor_notes := null;
  new.verified_by_mentor_id := null;
  new.verified_at := null;
  new.reviewed_at := null;
  new.submitted_at := now();
  return new;
end $$;

drop trigger if exists trg_mem_guard on public.memorization_checklists;
create trigger trg_mem_guard before insert or update on public.memorization_checklists
  for each row execute function public.trg_mem_guard();

-- 8) Storage: materi menambah ppt/xls; bucket berkas submission & video hafalan.
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values (
  'materials', 'materials', true, 52428800,
  array['application/pdf','image/png','image/jpeg','image/webp','text/plain',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'application/vnd.ms-powerpoint',
        'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        'application/vnd.ms-excel',
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet']
)
on conflict (id) do update
  set public = excluded.public,
      file_size_limit = excluded.file_size_limit,
      allowed_mime_types = excluded.allowed_mime_types;

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values (
  'submissions', 'submissions', true, 52428800,
  array['application/pdf','image/png','image/jpeg','text/plain',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'application/vnd.ms-powerpoint',
        'application/vnd.openxmlformats-officedocument.presentationml.presentation']
)
on conflict (id) do update
  set public = excluded.public,
      file_size_limit = excluded.file_size_limit,
      allowed_mime_types = excluded.allowed_mime_types;

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('hafalan', 'hafalan', true, 104857600, null)
on conflict (id) do update
  set public = excluded.public,
      file_size_limit = excluded.file_size_limit;

do $$
begin
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='submissions_read') then
    create policy submissions_read on storage.objects for select using (bucket_id = 'submissions');
  end if;
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='submissions_write') then
    create policy submissions_write on storage.objects for insert to authenticated
      with check (bucket_id = 'submissions');
  end if;
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='submissions_delete') then
    create policy submissions_delete on storage.objects for delete to authenticated
      using (bucket_id = 'submissions' and public.current_role_text() in ('PEMENTOR','DOSEN','ADMIN'));
  end if;
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='hafalan_read') then
    create policy hafalan_read on storage.objects for select using (bucket_id = 'hafalan');
  end if;
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='hafalan_write') then
    create policy hafalan_write on storage.objects for insert to authenticated
      with check (bucket_id = 'hafalan');
  end if;
  if not exists (select 1 from pg_policies where schemaname='storage' and tablename='objects' and policyname='hafalan_delete') then
    create policy hafalan_delete on storage.objects for delete to authenticated
      using (bucket_id = 'hafalan' and public.current_role_text() in ('PEMENTOR','DOSEN','ADMIN'));
  end if;
end $$;

-- 9) Data contoh: slot Pementor Ikhwan agar War Booking PJ Ikhwan bisa langsung diuji.
insert into public.mentor_slots (mentor_id, slot_number, gender, schedule_date, start_time, end_time, is_subuh_session, status)
select m.id, v.slot, 'IKHWAN', current_date + v.days, v.start_time::time, v.end_time::time,
       v.subuh, 'AVAILABLE'::public.slot_status_enum
from public.users m
cross join (values
  (1, 1, '19:30', '21:00', false),
  (2, 2, '21:00', '22:00', false),
  (3, 9, '04:30', '05:30', true)
) as v(slot, days, start_time, end_time, subuh)
where m.email = 'mentor.ikhwan@quranova.id'
  and not exists (
    select 1 from public.mentor_slots s
    where s.mentor_id = m.id and s.slot_number = v.slot and s.schedule_date = current_date + v.days
  );

commit;
