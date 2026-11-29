-- QURANOVA 0014: slot Pementor simulasi.
-- Seed 0013 tidak mengisi slot untuk 4 pementor simulasi (hanya 2 pementor demo lama).
-- 3 slot per pementor, tersebar 2 pekan ke depan (maks 3/pekan sesuai trg_slot_limit).
-- Aman diulang.

begin;

insert into public.mentor_slots (
  mentor_id, slot_number, gender, schedule_date, start_time, end_time, is_subuh_session, status
)
select m.id, v.slot, m.gender, v.d, v.st::time, v.en::time,
       v.subuh, 'AVAILABLE'::public.slot_status_enum
from public.users m
cross join (values
  (1, (date_trunc('week', current_date)::date + 7),  '19:30', '21:00', false),
  (2, (date_trunc('week', current_date)::date + 9),  '21:00', '22:00', false),
  -- Slot subuh harus hari Jumat agar masuk jendela waktu kosong kelas (Jumat 04:00-06:00).
  (3, (date_trunc('week', current_date)::date + 18), '04:30', '05:30', true)
) as v(slot, d, st, en, subuh)
where m.email in (
  'pementor.ikhwan1@pnup.ac.id', 'pementor.ikhwan2@pnup.ac.id',
  'pementor.akhwat1@pnup.ac.id', 'pementor.akhwat2@pnup.ac.id'
)
  and not exists (
    select 1 from public.mentor_slots s
    where s.mentor_id = m.id and s.slot_number = v.slot
      and date_trunc('week', s.schedule_date) = date_trunc('week', v.d)
  );

commit;
