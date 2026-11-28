-- QURANOVA 0009: data contoh relasional. Jalankan setelah 0008. Aman diulang.
begin;

insert into public.classes (class_code, class_name, department_name, academic_year, dosen_id)
select 'TI-1A', 'Agama Islam 1 · TI 1A', 'Teknik Informatika', '2026/2027', id
from public.users where email = 'dosen@quranova.id'
on conflict (class_code) do nothing;

insert into public.class_groups (class_id, gender, group_name, pj_user_id, active_mentor_id)
select c.id, 'IKHWAN', 'Ikhwan 1', p.id, m.id
from public.classes c, public.users p, public.users m
where c.class_code = 'TI-1A' and p.email = 'pj.ikhwan@quranova.id' and m.email = 'mentor.ikhwan@quranova.id'
  and not exists (select 1 from public.class_groups g where g.class_id = c.id and g.group_name = 'Ikhwan 1');

insert into public.class_groups (class_id, gender, group_name, active_mentor_id)
select c.id, 'AKHWAT', 'Akhwat 1', m.id
from public.classes c, public.users m
where c.class_code = 'TI-1A' and m.email = 'mentor.akhwat@quranova.id'
  and not exists (select 1 from public.class_groups g where g.class_id = c.id and g.group_name = 'Akhwat 1');

insert into public.nim_whitelists (
  nim, student_name, class_id, assigned_group_id, gender,
  is_registered, registered_user_id, added_by_user_id, registered_at
)
select u.nim_nip, u.full_name, c.id, g.id, 'AKHWAT', true, u.id, d.id, now()
from public.users u
join public.classes c on c.class_code = 'TI-1A'
join public.class_groups g on g.class_id = c.id and g.group_name = 'Akhwat 1'
join public.users d on d.email = 'dosen@quranova.id'
where u.email = 'mahasiswa@quranova.id'
on conflict (nim) do update
  set assigned_group_id = excluded.assigned_group_id,
      registered_user_id = excluded.registered_user_id,
      is_registered = true;

insert into public.learning_materials (class_group_id, mentor_id, meeting_number, title, content_text)
select g.id, m.id, v.meeting, v.title, v.body
from public.class_groups g
join public.users m on m.email = 'mentor.akhwat@quranova.id'
cross join (values
  (6, 'Hukum Nun Sukun', 'Idgham, iqlab, ikhfa, dan izhar beserta contohnya.'),
  (7, 'Akhlak: Birrul Walidain', 'Adab berbakti kepada orang tua dalam kehidupan mahasiswa.')
) as v(meeting, title, body)
where g.group_name = 'Akhwat 1'
  and not exists (
    select 1 from public.learning_materials x
    where x.class_group_id = g.id and x.meeting_number = v.meeting
  );

insert into public.assignments (material_id, class_group_id, mentor_id, title, instructions, due_date)
select lm.id, g.id, m.id, 'Rangkuman Tajwid: Nun Sukun',
       'Buat tabel hukum nun sukun beserta satu contoh dari surah 90–114.', now() + interval '7 days'
from public.class_groups g
join public.users m on m.email = 'mentor.akhwat@quranova.id'
left join public.learning_materials lm on lm.class_group_id = g.id and lm.meeting_number = 6
where g.group_name = 'Akhwat 1'
  and not exists (
    select 1 from public.assignments a
    where a.class_group_id = g.id and a.title = 'Rangkuman Tajwid: Nun Sukun'
  );

insert into public.mentor_slots (
  mentor_id, slot_number, gender, schedule_date, start_time, end_time, is_subuh_session, status
)
select m.id, v.slot, 'AKHWAT', current_date + v.days, v.start_time::time, v.end_time::time,
       v.subuh, 'AVAILABLE'::public.slot_status_enum
from public.users m
cross join (values
  (1, 1, '19:30', '21:00', false),
  (2, 2, '21:00', '22:00', false),
  (3, 8, '04:30', '05:30', true)
) as v(slot, days, start_time, end_time, subuh)
where m.email = 'mentor.akhwat@quranova.id'
  and not exists (
    select 1 from public.mentor_slots s
    where s.mentor_id = m.id and s.slot_number = v.slot and s.schedule_date = current_date + v.days
  );

insert into public.attendance_sessions (class_group_id, mentor_id, meeting_number, session_date, topic)
select g.id, m.id, 7, current_date, 'Hukum Nun Sukun'
from public.class_groups g
join public.users m on m.email = 'mentor.akhwat@quranova.id'
where g.group_name = 'Akhwat 1'
  and not exists (
    select 1 from public.attendance_sessions s
    where s.class_group_id = g.id and s.meeting_number = 7
  );

insert into public.attendance_records (session_id, student_id, status)
select s.id, u.id, 'HADIR'::public.attendance_status_enum
from public.attendance_sessions s
join public.class_groups g on g.id = s.class_group_id and g.group_name = 'Akhwat 1'
join public.users u on u.email = 'mahasiswa@quranova.id'
where s.meeting_number = 7
on conflict (session_id, student_id) do nothing;

insert into public.memorization_checklists (
  student_id, class_group_id, surah_id, is_passed, status, mentor_score, verified_by_mentor_id, verified_at
)
select u.id, g.id, sc.id,
       sc.rn <= 11,
       case
         when sc.rn <= 11 then 'LULUS'::public.memorization_status_enum
         when sc.rn = 12 then 'PERLU_PERBAIKAN'::public.memorization_status_enum
         else 'BELUM_SETOR'::public.memorization_status_enum
       end,
       case when sc.rn <= 11 then 88 when sc.rn = 12 then 74 else null end,
       m.id, now()
from public.users u
join public.class_groups g on g.group_name = 'Akhwat 1'
join public.users m on m.email = 'mentor.akhwat@quranova.id'
cross join lateral (
  select id, row_number() over (order by surah_number) as rn
  from public.surah_catalog
  where surah_number between 90 and 114
) sc
where u.email = 'mahasiswa@quranova.id'
on conflict (student_id, surah_id) do nothing;

commit;
