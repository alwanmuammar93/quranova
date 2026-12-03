-- QURANOVA: izinkan mahasiswa membaca soal yang terhubung ke kuis terpublikasi di kelompoknya.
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

commit;
