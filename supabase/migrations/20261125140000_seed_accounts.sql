-- QURANOVA 0008: akun demo terkonfirmasi. Kata sandi semua akun: Quranova123
-- Jalankan setelah 0007. Aman diulang.
begin;

do $$
declare
  rec record;
  uid uuid;
  v_hash text := '$2b$10$6uv8jXq.JnsEtWWtd10ipecp7V9lr0U1bD/PSef.uoYRAVeWkDov2';
begin
  for rec in select * from (values
    ('admin@quranova.id', 'Admin Quranova', 'ADM-01', 'ADMIN', null::text),
    ('dosen@quranova.id', 'Dr. Ahmad Fauzi', 'DSN-01', 'DOSEN', 'IKHWAN'),
    ('mentor.ikhwan@quranova.id', 'Ust. Hilmi Rahman', 'MTR-01', 'PEMENTOR', 'IKHWAN'),
    ('mentor.akhwat@quranova.id', 'Usth. Nurul Aisyah', 'MTR-02', 'PEMENTOR', 'AKHWAT'),
    ('pj.ikhwan@quranova.id', 'Fikri Ramadhan', 'PJ-01', 'PJ', 'IKHWAN'),
    ('mahasiswa@quranova.id', 'Rafaella Putri', '2405011', 'MAHASISWA', 'AKHWAT')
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
        rec.email, v_hash, now(),
        '{"provider":"email","providers":["email"]}'::jsonb, '{}'::jsonb, now(), now()
      );
    else
      update auth.users
      set encrypted_password = v_hash,
          email_confirmed_at = coalesce(email_confirmed_at, now()),
          updated_at = now()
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

-- Perbaikan baris auth.users hasil insert manual: GoTrue memindai kolom non-pointer
-- sebagai string/int/bool/json. NULL di kolom itu membuat login gagal 500
-- "Database error querying schema".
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
where email like '%@quranova.id';

-- Hash ulang lewat pgcrypto agar pasti cocok dengan "Quranova123".
do $$
declare sch text;
begin
  select n.nspname into sch
  from pg_extension e
  join pg_namespace n on n.oid = e.extnamespace
  where e.extname = 'pgcrypto';

  if sch is null then
    create extension if not exists pgcrypto with schema extensions;
    sch := 'extensions';
  end if;

  execute format(
    'update auth.users set encrypted_password = %I.crypt(''Quranova123'', %I.gen_salt(''bf'')), updated_at = now() where email like ''%%@quranova.id''',
    sch, sch);
end $$;

-- Isi semua kolom nullable lain yang bertipe teks/angka/boolean/json.
-- Kolom token diberi nilai acak unik agar tidak bentrok dengan indeks unik.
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
        'raw_app_meta_data', 'raw_user_meta_data'
      )
  loop
    if c.column_name in (
      'confirmation_token', 'recovery_token', 'email_change_token_new',
      'email_change_token_current', 'phone_change_token', 'reauthentication_token'
    ) then
      execute format(
        'update auth.users set %I = md5(random()::text || id::text) where email like ''%%@quranova.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type like 'character%' or c.data_type = 'text' then
      execute format(
        'update auth.users set %I = '''' where email like ''%%@quranova.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type in ('smallint', 'integer', 'bigint', 'numeric', 'real', 'double precision') then
      execute format(
        'update auth.users set %I = 0 where email like ''%%@quranova.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type = 'boolean' then
      execute format(
        'update auth.users set %I = false where email like ''%%@quranova.id'' and %I is null',
        c.column_name, c.column_name);
    elsif c.data_type in ('jsonb', 'json') then
      execute format(
        'update auth.users set %I = ''{}''::%s where email like ''%%@quranova.id'' and %I is null',
        c.column_name, c.data_type, c.column_name);
    end if;
  end loop;
end $$;

-- Identitas email (dipakai beberapa versi GoTrue saat getUser / refresh).
do $$
begin
  insert into auth.identities (user_id, provider_id, identity_data, provider, last_sign_in_at, created_at, updated_at)
  select u.id, u.id::text,
         jsonb_build_object('sub', u.id::text, 'email', u.email, 'email_verified', true),
         'email', now(), now(), now()
  from auth.users u
  where u.email like '%@quranova.id'
    and not exists (
      select 1 from auth.identities i where i.user_id = u.id and i.provider = 'email'
    );
exception when others then
  raise notice 'identity seed dilewati: %', sqlerrm;
end $$;

commit;
