-- QURANOVA 0006: policy tabel inti.
begin;

drop policy if exists users_select on public.users;
create policy users_select on public.users for select to authenticated using (public.can_view_user(id));
drop policy if exists users_insert_self on public.users;
create policy users_insert_self on public.users for insert to authenticated with check (auth_user_id = auth.uid() and role = 'MAHASISWA');
drop policy if exists users_insert_admin on public.users;
create policy users_insert_admin on public.users for insert to authenticated with check (public.is_admin());
drop policy if exists users_update on public.users;
create policy users_update on public.users for update to authenticated using (id = public.current_app_user_id() or public.is_admin()) with check (id = public.current_app_user_id() or public.is_admin());
drop policy if exists users_delete on public.users;
create policy users_delete on public.users for delete to authenticated using (public.is_admin());

create or replace function public.guard_users_update() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if auth.uid() is not null and not public.is_admin() then
    new.role := old.role;
    new.is_active := old.is_active;
    new.auth_user_id := old.auth_user_id;
    new.nim_nip := old.nim_nip;
    new.email := old.email;
  end if;
  return new;
end $$;
drop trigger if exists trg_guard_users on public.users;
create trigger trg_guard_users before update on public.users for each row execute function public.guard_users_update();

drop policy if exists classes_select on public.classes;
create policy classes_select on public.classes for select to authenticated using (true);
drop policy if exists classes_write on public.classes;
create policy classes_write on public.classes for insert to authenticated with check (public.is_admin() or dosen_id = public.current_app_user_id());
drop policy if exists classes_update on public.classes;
create policy classes_update on public.classes for update to authenticated using (public.is_admin() or dosen_id = public.current_app_user_id()) with check (public.is_admin() or dosen_id = public.current_app_user_id());
drop policy if exists classes_delete on public.classes;
create policy classes_delete on public.classes for delete to authenticated using (public.is_admin());

drop policy if exists groups_select on public.class_groups;
create policy groups_select on public.class_groups for select to authenticated using (true);
drop policy if exists groups_write on public.class_groups;
create policy groups_write on public.class_groups for insert to authenticated with check (public.is_admin() or public.is_class_dosen(class_id));
drop policy if exists groups_update on public.class_groups;
create policy groups_update on public.class_groups for update to authenticated using (public.is_admin() or public.is_class_dosen(class_id)) with check (public.is_admin() or public.is_class_dosen(class_id));
drop policy if exists groups_delete on public.class_groups;
create policy groups_delete on public.class_groups for delete to authenticated using (public.is_admin());

drop policy if exists whitelist_select on public.nim_whitelists;
create policy whitelist_select on public.nim_whitelists for select to authenticated using (public.is_admin() or public.is_class_dosen(class_id) or registered_user_id = public.current_app_user_id() or public.can_manage_group(assigned_group_id));
drop policy if exists whitelist_insert on public.nim_whitelists;
create policy whitelist_insert on public.nim_whitelists for insert to authenticated with check (public.is_admin() or public.is_class_dosen(class_id));
drop policy if exists whitelist_update on public.nim_whitelists;
create policy whitelist_update on public.nim_whitelists for update to authenticated using (public.is_admin() or public.is_class_dosen(class_id)) with check (public.is_admin() or public.is_class_dosen(class_id));
drop policy if exists whitelist_delete on public.nim_whitelists;
create policy whitelist_delete on public.nim_whitelists for delete to authenticated using (public.is_admin() or public.is_class_dosen(class_id));

drop policy if exists surah_select on public.surah_catalog;
create policy surah_select on public.surah_catalog for select to authenticated using (true);
drop policy if exists surah_write on public.surah_catalog;
create policy surah_write on public.surah_catalog for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists weights_select on public.grade_weights;
create policy weights_select on public.grade_weights for select to authenticated using (true);
drop policy if exists weights_write on public.grade_weights;
create policy weights_write on public.grade_weights for all to authenticated using (public.is_admin()) with check (public.is_admin());

drop policy if exists slots_select on public.mentor_slots;
create policy slots_select on public.mentor_slots for select to authenticated using (true);
drop policy if exists slots_write on public.mentor_slots;
create policy slots_write on public.mentor_slots for all to authenticated using (public.is_admin() or mentor_id = public.current_app_user_id()) with check (public.is_admin() or mentor_id = public.current_app_user_id());

drop policy if exists bookings_select on public.war_bookings;
create policy bookings_select on public.war_bookings for select to authenticated using (public.is_admin() or booked_by_pj_id = public.current_app_user_id() or public.can_read_group(class_group_id));
drop policy if exists bookings_insert on public.war_bookings;
create policy bookings_insert on public.war_bookings for insert to authenticated with check (public.is_group_pj(class_group_id) and booked_by_pj_id = public.current_app_user_id());
drop policy if exists bookings_update on public.war_bookings;
create policy bookings_update on public.war_bookings for update to authenticated using (public.is_admin() or public.is_group_pj(class_group_id)) with check (public.is_admin() or public.is_group_pj(class_group_id));
drop policy if exists bookings_delete on public.war_bookings;
create policy bookings_delete on public.war_bookings for delete to authenticated using (public.is_admin());

commit;
