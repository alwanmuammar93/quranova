-- QURANOVA 0003: hafalan, presensi, nilai akhir, index, trigger, data awal.
begin;

create table if not exists public.memorization_checklists (
  id bigint generated always as identity primary key,
  student_id bigint not null references public.users (id),
  class_group_id bigint not null references public.class_groups (id),
  surah_id smallint not null references public.surah_catalog (id),
  is_passed boolean not null default false,
  status public.memorization_status_enum not null default 'BELUM_SETOR',
  mentor_score numeric check (mentor_score between 0 and 100),
  mentor_notes text,
  verified_by_mentor_id bigint references public.users (id),
  verified_at timestamptz,
  updated_at timestamptz not null default now(),
  unique (student_id, surah_id)
);

create table if not exists public.attendance_sessions (
  id bigint generated always as identity primary key,
  class_group_id bigint not null references public.class_groups (id),
  mentor_id bigint not null references public.users (id),
  meeting_number smallint not null check (meeting_number between 1 and 16),
  session_date date not null,
  topic varchar not null,
  created_at timestamptz not null default now(),
  unique (class_group_id, meeting_number)
);

create table if not exists public.attendance_records (
  id bigint generated always as identity primary key,
  session_id bigint not null references public.attendance_sessions (id) on delete cascade,
  student_id bigint not null references public.users (id),
  status public.attendance_status_enum not null default 'HADIR',
  notes varchar,
  recorded_at timestamptz not null default now(),
  unique (session_id, student_id)
);

create table if not exists public.student_final_grades (
  id bigint generated always as identity primary key,
  student_id bigint not null unique references public.users (id),
  class_id bigint not null references public.classes (id),
  class_group_id bigint not null references public.class_groups (id),
  meetings_attended_count smallint not null default 0 check (meetings_attended_count between 0 and 16),
  attendance_pct numeric not null default 0.00,
  tasks_completed_count smallint not null default 0,
  avg_assignment_score numeric not null default 0.00,
  quizzes_completed_count smallint not null default 0,
  avg_quiz_score numeric not null default 0.00,
  mandatory_surah_completed smallint not null default 0 check (mandatory_surah_completed between 0 and 25),
  memorization_completion_pct numeric not null default 0.00,
  avg_memorization_score numeric not null default 0.00,
  mentor_progress_score numeric default 0.00 check (mentor_progress_score between 0 and 100),
  system_recommended_score numeric not null default 0.00,
  dosen_formula_score numeric not null default 0.00,
  siakad_20pct_contribution numeric not null default 0.00,
  pre_test_recitation_notes text,
  post_test_recitation_notes text,
  is_eligible_for_grade_a boolean not null default false,
  final_approved_score numeric check (final_approved_score between 0 and 100),
  final_grade_letter varchar,
  applied_weight_version integer not null default 1,
  approval_status public.grade_approval_status_enum not null default 'DRAFT',
  approved_by_dosen_id bigint references public.users (id),
  approved_at timestamptz,
  updated_at timestamptz not null default now()
);

create index if not exists idx_groups_class on public.class_groups (class_id);
create index if not exists idx_groups_mentor on public.class_groups (active_mentor_id);
create index if not exists idx_whitelist_group on public.nim_whitelists (assigned_group_id);
create index if not exists idx_slots_mentor_date on public.mentor_slots (mentor_id, schedule_date);
create index if not exists idx_bookings_group on public.war_bookings (class_group_id);
create index if not exists idx_materials_group on public.learning_materials (class_group_id, meeting_number);
create index if not exists idx_assignments_group_due on public.assignments (class_group_id, due_date);
create index if not exists idx_quizzes_group on public.quizzes (class_group_id, start_time);
create index if not exists idx_submissions_student on public.assignment_submissions (student_id, is_latest);
create index if not exists idx_attempts_student on public.quiz_attempts (student_id, quiz_id);
create index if not exists idx_memorization_group on public.memorization_checklists (class_group_id);
create index if not exists idx_sessions_group on public.attendance_sessions (class_group_id);
create index if not exists idx_records_student on public.attendance_records (student_id);

create or replace function public.touch_updated_at() returns trigger
language plpgsql as $$
begin
  new.updated_at = now();
  return new;
end $$;

do $$ declare t text; begin
  foreach t in array array['users','classes','class_groups','surah_catalog','grade_weights','mentor_slots','learning_materials','question_bank','memorization_checklists','student_final_grades'] loop
    execute format('drop trigger if exists trg_touch_%1$s on public.%1$I', t);
    execute format('create trigger trg_touch_%1$s before update on public.%1$I for each row execute function public.touch_updated_at()', t);
  end loop;
end $$;

insert into public.surah_catalog (surah_number, surah_name_latin, surah_name_arabic, total_ayah) values
  (90, 'Al-Balad', 'البلد', 20),
  (91, 'Asy-Syams', 'الشمس', 15),
  (92, 'Al-Lail', 'الليل', 21),
  (93, 'Ad-Dhuha', 'الضحى', 11),
  (94, 'Asy-Syarh', 'الشرح', 8),
  (95, 'At-Tin', 'التين', 8),
  (96, 'Al-''Alaq', 'العلق', 19),
  (97, 'Al-Qadr', 'القدر', 5),
  (98, 'Al-Bayyinah', 'البينة', 8),
  (99, 'Az-Zalzalah', 'الزلزلة', 8),
  (100, 'Al-''Adiyat', 'العاديات', 11),
  (101, 'Al-Qari''ah', 'القارعة', 11),
  (102, 'At-Takatsur', 'التكاثر', 8),
  (103, 'Al-''Ashr', 'العصر', 3),
  (104, 'Al-Humazah', 'الهمزة', 9),
  (105, 'Al-Fil', 'الفيل', 5),
  (106, 'Quraisy', 'قريش', 4),
  (107, 'Al-Ma''un', 'الماعون', 7),
  (108, 'Al-Kautsar', 'الكوثر', 3),
  (109, 'Al-Kafirun', 'الكافرون', 6),
  (110, 'An-Nashr', 'النصر', 3),
  (111, 'Al-Lahab', 'المسد', 5),
  (112, 'Al-Ikhlas', 'الإخلاص', 4),
  (113, 'Al-Falaq', 'الفلق', 5),
  (114, 'An-Nas', 'الناس', 6)
on conflict (surah_number) do nothing;

insert into public.grade_weights (config_version) values (1) on conflict (config_version) do nothing;

commit;
