-- QURANOVA 0012: registrasi mahasiswa wajib lewat whitelist + penautan otomatis.
-- Dipakai simulasi RBAC: NIM di luar whitelist (mis. 99999999) harus ditolak.
begin;

-- a) Saat mahasiswa mendaftar sendiri, NIM & email harus cocok dengan whitelist kelas.
--    Baris whitelist kemudian ditandai terdaftar dan ditautkan ke akunnya.
create or replace function public.trg_users_whitelist_guard() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  v_w public.nim_whitelists;
begin
  -- Hanya jalur pendaftaran mandiri mahasiswa yang dijaga.
  if new.role <> 'MAHASISWA' then
    return new;
  end if;
  if auth.uid() is null or new.auth_user_id is distinct from auth.uid() then
    return new;
  end if;

  select * into v_w from public.nim_whitelists where nim = new.nim_nip;
  if v_w.nim is null then
    raise exception 'NIM % tidak terdaftar pada whitelist dosen.', new.nim_nip
      using errcode = '42501';
  end if;

  if v_w.is_registered and v_w.registered_user_id is not null
     and v_w.registered_user_id <> new.id then
    raise exception 'NIM % sudah dipakai akun lain.', new.nim_nip
      using errcode = '42501';
  end if;

  update public.nim_whitelists
  set is_registered = true,
      registered_user_id = new.id,
      registered_at = now()
  where nim = new.nim_nip;

  new.gender := v_w.gender;
  return new;
end $$;

drop trigger if exists trg_users_whitelist_guard on public.users;
create trigger trg_users_whitelist_guard
  before insert on public.users
  for each row execute function public.trg_users_whitelist_guard();

-- b) Jalur admin (service-side insert / is_admin) tetap boleh tanpa whitelist,
--    karena trigger di atas hanya aktif untuk auth.uid() = pendaftar.

-- c) Index bantu pencarian whitelist per kelas.
create index if not exists idx_whitelist_class on public.nim_whitelists (class_id);

commit;
