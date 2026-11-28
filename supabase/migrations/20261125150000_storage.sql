-- QURANOVA 0010: bucket penyimpanan materi + kebijakan akses.
-- Jalankan setelah 0009. Aman diulang.
begin;

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values (
  'materials', 'materials', true, 26214400,
  array['application/pdf','image/png','image/jpeg','image/webp','text/plain',
        'application/msword','application/vnd.openxmlformats-officedocument.wordprocessingml.document']
)
on conflict (id) do update
  set public = excluded.public,
      file_size_limit = excluded.file_size_limit,
      allowed_mime_types = excluded.allowed_mime_types;

do $$
begin
  if not exists (
    select 1 from pg_policies
    where schemaname = 'storage' and tablename = 'objects'
      and policyname = 'materials_read_all'
  ) then
    create policy materials_read_all on storage.objects
      for select using (bucket_id = 'materials');
  end if;

  if not exists (
    select 1 from pg_policies
    where schemaname = 'storage' and tablename = 'objects'
      and policyname = 'materials_write_staff'
  ) then
    create policy materials_write_staff on storage.objects
      for insert to authenticated
      with check (
        bucket_id = 'materials'
        and public.current_role_text() in ('PEMENTOR', 'DOSEN', 'ADMIN')
      );
  end if;

  if not exists (
    select 1 from pg_policies
    where schemaname = 'storage' and tablename = 'objects'
      and policyname = 'materials_update_staff'
  ) then
    create policy materials_update_staff on storage.objects
      for update to authenticated
      using (
        bucket_id = 'materials'
        and public.current_role_text() in ('PEMENTOR', 'DOSEN', 'ADMIN')
      );
  end if;

  if not exists (
    select 1 from pg_policies
    where schemaname = 'storage' and tablename = 'objects'
      and policyname = 'materials_delete_staff'
  ) then
    create policy materials_delete_staff on storage.objects
      for delete to authenticated
      using (
        bucket_id = 'materials'
        and public.current_role_text() in ('PEMENTOR', 'DOSEN', 'ADMIN')
      );
  end if;
end $$;

commit;
