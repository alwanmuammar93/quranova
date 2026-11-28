-- QURANOVA 0002: jadwal bimbingan, materi, tugas, bank soal, kuis, pengumpulan.
begin;

create table if not exists public.mentor_slots (
  id bigint generated always as identity primary key,
  mentor_id bigint not null references public.users (id),
  slot_number smallint not null check (slot_number between 1 and 3),
  gender public.gender_enum not null,
  schedule_date date not null,
  start_time time not null,
  end_time time not null,
  is_subuh_session boolean not null default false,
  status public.slot_status_enum not null default 'AVAILABLE',
  lock_version integer not null default 1,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (mentor_id, schedule_date, slot_number)
);

create table if not exists public.war_bookings (
  id bigint generated always as identity primary key,
  slot_id bigint not null references public.mentor_slots (id),
  class_group_id bigint not null references public.class_groups (id),
  booked_by_pj_id bigint not null references public.users (id),
  booking_status public.booking_status_enum not null default 'ACTIVE',
  booked_at_server timestamptz not null default clock_timestamp(),
  cancelled_at timestamptz,
  cancel_reason text
);

create table if not exists public.learning_materials (
  id bigint generated always as identity primary key,
  class_group_id bigint not null references public.class_groups (id),
  mentor_id bigint not null references public.users (id),
  meeting_number smallint not null check (meeting_number between 1 and 16),
  title varchar not null,
  content_text text,
  file_storage_url varchar,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.assignments (
  id bigint generated always as identity primary key,
  material_id bigint references public.learning_materials (id),
  class_group_id bigint not null references public.class_groups (id),
  mentor_id bigint not null references public.users (id),
  title varchar not null,
  instructions text not null,
  submission_type public.submission_type_enum not null default 'BOTH',
  due_date timestamptz not null,
  created_at timestamptz not null default now()
);

create table if not exists public.question_bank (
  id bigint generated always as identity primary key,
  created_by_user_id bigint not null references public.users (id),
  topic_category varchar not null,
  question_text text not null,
  option_a text not null,
  option_b text not null,
  option_c text not null,
  option_d text not null,
  correct_option char(1) not null check (correct_option in ('A', 'B', 'C', 'D')),
  explanation text,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.quizzes (
  id bigint generated always as identity primary key,
  class_group_id bigint not null references public.class_groups (id),
  created_by_user_id bigint not null references public.users (id),
  title varchar not null,
  description text,
  duration_minutes smallint not null check (duration_minutes > 0),
  start_time timestamptz not null,
  end_time timestamptz not null,
  is_published boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.quiz_items (
  id bigint generated always as identity primary key,
  quiz_id bigint not null references public.quizzes (id) on delete cascade,
  question_id bigint not null references public.question_bank (id),
  order_no smallint not null check (order_no >= 1),
  point_weight numeric not null default 1.00 check (point_weight > 0),
  unique (quiz_id, order_no)
);

create table if not exists public.assignment_submissions (
  id bigint generated always as identity primary key,
  assignment_id bigint not null references public.assignments (id) on delete cascade,
  student_id bigint not null references public.users (id),
  version_no smallint not null default 1 check (version_no >= 1),
  is_latest boolean not null default true,
  summary_text text,
  file_storage_url varchar,
  submitted_at timestamptz not null default now(),
  score numeric check (score between 0 and 100),
  mentor_feedback text,
  graded_by_mentor_id bigint references public.users (id),
  graded_at timestamptz,
  unique (assignment_id, student_id, version_no)
);

create table if not exists public.quiz_attempts (
  id bigint generated always as identity primary key,
  quiz_id bigint not null references public.quizzes (id) on delete cascade,
  student_id bigint not null references public.users (id),
  answers_json jsonb not null default '[]'::jsonb,
  correct_count smallint not null default 0,
  total_questions smallint not null default 0,
  auto_score numeric not null default 0.00 check (auto_score between 0 and 100),
  started_at timestamptz not null default now(),
  submitted_at timestamptz not null default now()
);

commit;
