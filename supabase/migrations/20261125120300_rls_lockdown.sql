-- QURANOVA 0004: aktifkan RLS dan cabut akses anon.
-- Policy per peran ditambahkan bersamaan dengan integrasi Supabase Auth.
begin;

do $$ declare t text; begin
  foreach t in array array[
    'users','classes','class_groups','nim_whitelists','surah_catalog','grade_weights',
    'mentor_slots','war_bookings','learning_materials','assignments','question_bank',
    'quizzes','quiz_items','assignment_submissions','quiz_attempts',
    'memorization_checklists','attendance_sessions','attendance_records','student_final_grades'
  ] loop
    execute format('alter table public.%I enable row level security', t);
    execute format('revoke all on public.%I from anon', t);
    execute format('grant select, insert, update, delete on public.%I to authenticated', t);
  end loop;
end $$;

grant usage, select on all sequences in schema public to authenticated;

commit;
