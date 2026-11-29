-- QURANOVA 0013: aksi Admin/Dosen yang sebelumnya hanya lokal kini tersimpan di DB.
-- 1) Verifikasi NIM oleh Dosen (kolom baru pada whitelist).
-- 2) RPC: buat akun, buat kelas+kelompok, simpan bobot, tunjuk PJ, verifikasi NIM.
begin;

-- 1) Kolom verifikasi whitelist oleh Dosen Pengampu.
alter table public.nim_whitelists
  add column if not exists is_verified_by_dosen boolean not null default false,
  add column if not exists verified_by_dosen_id bigint references public.users (id),
  add column if not exists verified_at timestamptz;

-- 2a) Admin membuat akun pengelola (Dosen/Pementor/PJ/Admin).
--     Membuat auth.users + auth.identities + public.users sekaligus agar akun bisa login.
create or replace function public.admin_create_account(
  p_email text,
  p_password text,
  p_full_name text,
  p_role text,
  p_nim_nip text default null,
  p_phone text default null,
  p_gender text default null
) returns bigint
language plpgsql security definer set search_path = public, auth, extensions as $$
declare
  v_uid uuid := gen_random_uuid();
  v_id bigint;
  v_role public.role_enum := p_role::public.role_enum;
  v_gender public.gender_enum := nullif(p_gender, '')::public.gender_enum;
  v_hash text;
  v_crypt_sch text;
begin
  if not public.is_admin() then
    raise exception 'Hanya Admin yang dapat membuat akun.' using errcode = '42501';
  end if;
  if p_email is null or position('@' in p_email) = 0 then
    raise exception 'Email tidak valid.';
  end if;
  if length(coalesce(p_password, '')) < 6 then
    raise exception 'Kata sandi minimal 6 karakter.';
  end if;
  if exists (select 1 from auth.users where lower(email) = lower(p_email)) then
    raise exception 'Email % sudah terpakai.', p_email;
  end if;

  -- Resolusi skema pgcrypto (biasanya "extensions" di Supabase).
  select n.nspname into v_crypt_sch
  from pg_extension e join pg_namespace n on n.oid = e.extnamespace
  where e.extname = 'pgcrypto';
  if v_crypt_sch is null then
    raise exception 'Ekstensi pgcrypto belum aktif.';
  end if;
  execute format('select %I.crypt($1, %I.gen_salt(''bf''))', v_crypt_sch, v_crypt_sch)
    into v_hash using p_password;

  insert into auth.users (
    instance_id, id, aud, role, email, encrypted_password, email_confirmed_at,
    raw_app_meta_data, raw_user_meta_data, created_at, updated_at
  ) values (
    '00000000-0000-0000-0000-000000000000', v_uid, 'authenticated', 'authenticated',
    lower(p_email), v_hash, now(),
    '{"provider":"email","providers":["email"]}'::jsonb, '{}'::jsonb, now(), now()
  );

  -- GoTrue memindai kolom teks non-pointer sebagai string; NULL membuat login 500.
  -- Token standar diisi string kosong (artinya "tidak ada token tertunda").
  update auth.users
  set confirmation_token = coalesce(confirmation_token, ''),
      recovery_token = coalesce(recovery_token, ''),
      email_change_token_new = coalesce(email_change_token_new, ''),
      email_change_token_current = coalesce(email_change_token_current, ''),
      email_change = coalesce(email_change, ''),
      phone_change = coalesce(phone_change, ''),
      phone_change_token = coalesce(phone_change_token, ''),
      reauthentication_token = coalesce(reauthentication_token, '')
  where id = v_uid;

  -- Sisa kolom lain yang masih NULL (versi GoTrue berbeda-beda) diisi nilai netral.
  declare
    c record;
  begin
    for c in
      select column_name, data_type from information_schema.columns
      where table_schema = 'auth' and table_name = 'users'
        and is_generated = 'NEVER'
        and column_name not in ('id', 'instance_id', 'aud', 'role', 'email',
                                'encrypted_password', 'email_confirmed_at',
                                'raw_app_meta_data', 'raw_user_meta_data',
                                'created_at', 'updated_at')
    loop
      if c.data_type like 'character%' or c.data_type = 'text' then
        execute format('update auth.users set %I = '''' where id = $1 and %I is null', c.column_name, c.column_name) using v_uid;
      elsif c.data_type in ('smallint', 'integer', 'bigint', 'numeric', 'real', 'double precision') then
        execute format('update auth.users set %I = 0 where id = $1 and %I is null', c.column_name, c.column_name) using v_uid;
      elsif c.data_type = 'boolean' then
        execute format('update auth.users set %I = false where id = $1 and %I is null', c.column_name, c.column_name) using v_uid;
      elsif c.data_type in ('jsonb', 'json') then
        execute format('update auth.users set %I = ''{}''::%s where id = $1 and %I is null', c.column_name, c.data_type, c.column_name) using v_uid;
      end if;
    end loop;
  end;

  insert into auth.identities (user_id, provider_id, identity_data, provider, last_sign_in_at, created_at, updated_at)
  values (
    v_uid, v_uid::text,
    jsonb_build_object('sub', v_uid::text, 'email', lower(p_email), 'email_verified', true),
    'email', now(), now(), now()
  );

  insert into public.users (auth_user_id, nim_nip, full_name, email, phone_number, role, gender)
  values (v_uid, nullif(p_nim_nip, ''), p_full_name, lower(p_email), nullif(p_phone, ''), v_role, v_gender)
  returning id into v_id;

  return v_id;
end $$;

-- 2b) Admin membuat kelas beserta dua kelompok bimbingan (Ikhwan & Akhwat).
create or replace function public.admin_create_class(
  p_code text,
  p_name text,
  p_department text,
  p_year text,
  p_dosen_id bigint,
  p_combined boolean default false
) returns bigint
language plpgsql security definer set search_path = public as $$
declare
  v_id bigint;
begin
  if not public.is_admin() then
    raise exception 'Hanya Admin yang dapat menambah kelas.' using errcode = '42501';
  end if;
  if exists (select 1 from public.classes where class_code = p_code) then
    raise exception 'Kode kelas % sudah dipakai.', p_code;
  end if;

  insert into public.classes (class_code, class_name, department_name, academic_year, dosen_id)
  values (p_code, p_name, nullif(p_department, ''), p_year, p_dosen_id)
  returning id into v_id;

  insert into public.class_groups (class_id, gender, group_name, is_combined_group)
  values
    (v_id, 'IKHWAN', p_code || ' · Ikhwan', p_combined),
    (v_id, 'AKHWAT', p_code || ' · Akhwat', p_combined);

  return v_id;
end $$;

-- 2c) Admin menyimpan bobot penilaian sebagai versi baru.
create or replace function public.admin_save_weights(
  p_attendance numeric,
  p_assignment numeric,
  p_quiz numeric,
  p_memorization numeric,
  p_mentor numeric,
  p_min_surah integer,
  p_siakad numeric
) returns integer
language plpgsql security definer set search_path = public as $$
declare
  v_next integer;
begin
  if not public.is_admin() then
    raise exception 'Hanya Admin yang dapat mengubah bobot.' using errcode = '42501';
  end if;
  if (p_attendance + p_assignment + p_quiz + p_memorization + p_mentor) <> 100 then
    raise exception 'Total bobot harus tepat 100%%.';
  end if;

  select coalesce(max(config_version), 0) + 1 into v_next from public.grade_weights;

  update public.grade_weights set is_current = false where is_current;

  insert into public.grade_weights (
    weight_attendance, weight_assignment, weight_quiz, weight_memorization, weight_mentor_progress,
    min_surah_for_grade_a, mentoring_siakad_percentage, config_version, is_current, updated_by_admin_id
  ) values (
    p_attendance, p_assignment, p_quiz, p_memorization, p_mentor,
    p_min_surah, p_siakad, v_next, true, public.current_app_user_id()
  );

  return v_next;
end $$;

-- 2c-bis) Izinkan RPC tertentu (dosen_set_pj) mengubah peran secara terkendali.
--          Tanpa flag ini, guard_users_update membatalkan perubahan role non-Admin.
create or replace function public.guard_users_update() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if auth.uid() is not null and not public.is_admin()
     and coalesce(current_setting('quranova.bypass_role_guard', true), 'off') <> 'on' then
    new.role := old.role;
    new.is_active := old.is_active;
    new.auth_user_id := old.auth_user_id;
    new.nim_nip := old.nim_nip;
    new.email := old.email;
  end if;
  return new;
end $$;

-- 2d) Dosen menunjuk PJ kelompok (menyesuaikan peran pengguna & whitelist).
create or replace function public.dosen_set_pj(p_group_id bigint, p_user_id bigint)
returns void
language plpgsql security definer set search_path = public as $$
declare
  v_class bigint;
  v_gender public.gender_enum;
  v_old_pj bigint;
begin
  select class_id, gender, pj_user_id into v_class, v_gender, v_old_pj
  from public.class_groups where id = p_group_id;
  if v_class is null then raise exception 'Kelompok tidak ditemukan.'; end if;
  if not public.is_class_dosen(v_class) then
    raise exception 'Hanya Dosen pengampu kelas ini yang dapat menunjuk PJ.' using errcode = '42501';
  end if;
  if not exists (
    select 1 from public.nim_whitelists
    where registered_user_id = p_user_id and assigned_group_id = p_group_id
  ) then
    raise exception 'Pengguna bukan anggota kelompok ini.';
  end if;

  -- guard_users_update menolak perubahan role untuk pemanggil non-Admin;
  -- beri izin terbatas selama transaksi RPC ini agar promosi/demosi PJ berlaku.
  perform set_config('quranova.bypass_role_guard', 'on', true);

  if v_old_pj is not null and v_old_pj <> p_user_id then
    update public.users set role = 'MAHASISWA', updated_at = now() where id = v_old_pj;
    update public.nim_whitelists set is_pj_designated = false
      where registered_user_id = v_old_pj;
  end if;

  update public.class_groups set pj_user_id = p_user_id, updated_at = now() where id = p_group_id;
  update public.users set role = 'PJ', updated_at = now() where id = p_user_id;
  update public.nim_whitelists set is_pj_designated = true
    where registered_user_id = p_user_id and assigned_group_id = p_group_id;

  perform set_config('quranova.bypass_role_guard', 'off', true);
end $$;

-- 2e) Dosen memverifikasi NIM pada kelasnya.
create or replace function public.dosen_verify_whitelist(p_nim text)
returns void
language plpgsql security definer set search_path = public as $$
declare
  v_class bigint;
begin
  select class_id into v_class from public.nim_whitelists where nim = p_nim;
  if v_class is null then raise exception 'NIM tidak ada pada whitelist.'; end if;
  if not public.is_class_dosen(v_class) then
    raise exception 'Hanya Dosen pengampu kelas ini yang dapat memverifikasi.' using errcode = '42501';
  end if;

  update public.nim_whitelists
  set is_verified_by_dosen = true,
      verified_by_dosen_id = public.current_app_user_id(),
      verified_at = now()
  where nim = p_nim;
end $$;

-- 2f) Admin menambah NIM ke whitelist (kode kelas & nama kelompok diselesaikan di server).
create or replace function public.admin_add_whitelist(
  p_nim text,
  p_name text,
  p_class_code text,
  p_gender text,
  p_group_name text default null
) returns void
language plpgsql security definer set search_path = public as $$
declare
  v_class bigint;
  v_group bigint;
begin
  if not public.is_admin() then
    raise exception 'Hanya Admin yang dapat menambah whitelist.' using errcode = '42501';
  end if;
  if length(coalesce(p_nim, '')) <> 8 or p_nim !~ '^[0-9]+$' then
    raise exception 'NIM harus 8 digit angka.';
  end if;
  if exists (select 1 from public.nim_whitelists where nim = p_nim) then
    raise exception 'NIM % sudah ada di whitelist.', p_nim;
  end if;

  select id into v_class from public.classes where class_code = p_class_code;
  if v_class is null then raise exception 'Kelas % tidak ditemukan.', p_class_code; end if;

  if p_group_name is not null and p_group_name <> '' then
    select id into v_group from public.class_groups
    where class_id = v_class and group_name = p_group_name limit 1;
    if v_group is null then
      raise exception 'Kelompok % tidak ada pada kelas %.', p_group_name, p_class_code;
    end if;
  end if;

  insert into public.nim_whitelists (
    nim, student_name, class_id, assigned_group_id, gender, added_by_user_id
  ) values (
    p_nim, p_name, v_class, v_group, p_gender::public.gender_enum, public.current_app_user_id()
  );
end $$;

-- 2g) Dosen mengesahkan nilai akhir sekaligus (jsonb array baris).
--     Setiap baris: {student_id, group_id, score, letter, weight_version, pre_notes, post_notes}.
create or replace function public.dosen_approve_grades(p_rows jsonb)
returns integer
language plpgsql security definer set search_path = public as $$
declare
  r jsonb;
  v_class bigint;
  v_count integer := 0;
  v_siakad numeric;
begin
  select coalesce(mentoring_siakad_percentage, 20) into v_siakad
  from public.grade_weights where is_current order by config_version desc limit 1;
  v_siakad := coalesce(v_siakad, 20);

  for r in select * from jsonb_array_elements(p_rows) loop
    select class_id into v_class from public.class_groups where id = (r->>'group_id')::bigint;
    if v_class is null then raise exception 'Kelompok tidak ditemukan.'; end if;
    if not public.is_class_dosen(v_class) then
      raise exception 'Hanya Dosen pengampu kelas ini yang dapat mengesahkan nilai.' using errcode = '42501';
    end if;

    insert into public.student_final_grades (
      student_id, class_id, class_group_id,
      system_recommended_score, dosen_formula_score, final_approved_score, final_grade_letter,
      siakad_20pct_contribution, applied_weight_version,
      pre_test_recitation_notes, post_test_recitation_notes,
      approval_status, approved_by_dosen_id, approved_at, updated_at
    ) values (
      (r->>'student_id')::bigint, v_class, (r->>'group_id')::bigint,
      coalesce((r->>'score')::numeric, 0), coalesce((r->>'score')::numeric, 0),
      coalesce((r->>'score')::numeric, 0), r->>'letter',
      coalesce((r->>'score')::numeric, 0) * v_siakad / 100.0,
      coalesce((r->>'weight_version')::int, 1),
      nullif(r->>'pre_notes', ''), nullif(r->>'post_notes', ''),
      'APPROVED', public.current_app_user_id(), now(), now()
    )
    on conflict (student_id) do update set
      class_id = excluded.class_id,
      class_group_id = excluded.class_group_id,
      system_recommended_score = excluded.system_recommended_score,
      dosen_formula_score = excluded.dosen_formula_score,
      final_approved_score = excluded.final_approved_score,
      final_grade_letter = excluded.final_grade_letter,
      siakad_20pct_contribution = excluded.siakad_20pct_contribution,
      applied_weight_version = excluded.applied_weight_version,
      pre_test_recitation_notes = excluded.pre_test_recitation_notes,
      post_test_recitation_notes = excluded.post_test_recitation_notes,
      approval_status = 'APPROVED',
      approved_by_dosen_id = excluded.approved_by_dosen_id,
      approved_at = now(),
      updated_at = now();

    v_count := v_count + 1;
  end loop;
  return v_count;
end $$;

revoke execute on function public.admin_create_account(text, text, text, text, text, text, text) from anon;
revoke execute on function public.admin_create_class(text, text, text, text, bigint, boolean) from anon;
revoke execute on function public.admin_save_weights(numeric, numeric, numeric, numeric, numeric, integer, numeric) from anon;
revoke execute on function public.dosen_set_pj(bigint, bigint) from anon;
revoke execute on function public.dosen_verify_whitelist(text) from anon;
revoke execute on function public.admin_add_whitelist(text, text, text, text, text) from anon;
revoke execute on function public.dosen_approve_grades(jsonb) from anon;

grant execute on function public.admin_create_account(text, text, text, text, text, text, text) to authenticated;
grant execute on function public.admin_create_class(text, text, text, text, bigint, boolean) to authenticated;
grant execute on function public.admin_save_weights(numeric, numeric, numeric, numeric, numeric, integer, numeric) to authenticated;
grant execute on function public.dosen_set_pj(bigint, bigint) to authenticated;
grant execute on function public.dosen_verify_whitelist(text) to authenticated;
grant execute on function public.admin_add_whitelist(text, text, text, text, text) to authenticated;
grant execute on function public.dosen_approve_grades(jsonb) to authenticated;

commit;
