-- QURANOVA: izinkan mahasiswa membaca soal yang terhubung ke kuis terpublikasi di kelompoknya,
-- sekaligus perketat policy tulis question_bank khusus Pementor/Dosen/Admin.
begin;

drop policy if exists questions_select on public.question_bank;
create policy questions_select on public.question_bank
  for select to authenticated
  using (
    (public.is_mentor_or_above() and is_active)
    or exists (
      select 1
      from public.quiz_items qi
      join public.quizzes q on q.id = qi.quiz_id
      where qi.question_id = question_bank.id
        and q.is_published
        and public.can_read_group(q.class_group_id)
    )
  );

drop policy if exists questions_write on public.question_bank;
create policy questions_write on public.question_bank
  for all to authenticated
  using (public.is_admin() or (public.is_mentor_or_above() and created_by_user_id = public.current_app_user_id()))
  with check (public.is_admin() or (public.is_mentor_or_above() and created_by_user_id = public.current_app_user_id()));

-- Izinkan seluruh akun terautentikasi membaca nama Dosen & Pementor (untuk War Booking & Pengesahan Nilai)
-- tanpa membuka data pribadi sesama mahasiswa.
create or replace function public.can_view_user(target bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select target = public.current_app_user_id()
      or public.is_admin()
      or exists (
        select 1 from public.users u
        where u.id = target and u.role in ('DOSEN', 'PEMENTOR')
      )
      or exists (
        select 1 from public.nim_whitelists w
        where w.registered_user_id = target
          and w.assigned_group_id = any(public.mentored_group_ids() || public.pj_group_ids() || public.dosen_group_ids())
      )
$$;

commit;
