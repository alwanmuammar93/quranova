-- QURANOVA 0012: tolak booking slot yang tanggalnya sudah lewat.
-- Menutup celah pada trg_booking_guard (0011) yang hanya memeriksa status, gender, dan jendela waktu.
-- Aman diulang.

create or replace function public.trg_booking_guard() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  v_slot public.mentor_slots;
  v_group public.class_groups;
  v_has_avail boolean;
  v_ok boolean;
begin
  select * into v_slot from public.mentor_slots where id = new.slot_id for update;
  if v_slot.id is null then raise exception 'Slot tidak ditemukan.'; end if;
  if v_slot.status <> 'AVAILABLE' then raise exception 'Slot sudah dipesan kelas lain.'; end if;
  if v_slot.schedule_date < current_date then
    raise exception 'Slot sudah lewat dan tidak dapat dipesan.';
  end if;

  select * into v_group from public.class_groups where id = new.class_group_id;
  if v_group.id is null then raise exception 'Kelompok tidak ditemukan.'; end if;
  if v_slot.gender <> v_group.gender then
    raise exception 'Slot ini untuk kelompok % dan tidak sesuai kelompokmu.', v_slot.gender;
  end if;

  select exists (select 1 from public.class_availability a where a.class_group_id = v_group.id)
    into v_has_avail;
  if v_has_avail then
    select exists (
      select 1 from public.class_availability a
      where a.class_group_id = v_group.id
        and a.day_of_week = extract(isodow from v_slot.schedule_date)::smallint
        and v_slot.start_time >= a.start_time
        and v_slot.end_time <= a.end_time
    ) into v_ok;
    if not v_ok then
      raise exception 'Slot bentrok dengan jadwal kelas. Perbarui waktu kosong atau pilih slot lain.';
    end if;
  end if;

  update public.mentor_slots set status = 'BOOKED', updated_at = now() where id = new.slot_id;
  update public.class_groups set active_mentor_id = v_slot.mentor_id, updated_at = now()
    where id = v_group.id;
  return new;
end $$;

drop trigger if exists trg_booking_guard on public.war_bookings;
create trigger trg_booking_guard before insert on public.war_bookings
  for each row execute function public.trg_booking_guard();
