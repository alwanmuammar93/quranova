-- QURANOVA 0005: fungsi bantu RLS (security definer, melewati RLS).
begin;

create or replace function public.current_app_user_id() returns bigint
language sql stable security definer set search_path = public as $$
  select id from public.users where auth_user_id = auth.uid() limit 1
$$;

create or replace function public.current_role_text() returns text
language sql stable security definer set search_path = public as $$
  select role::text from public.users where auth_user_id = auth.uid() limit 1
$$;

create or replace function public.is_admin() returns boolean
language sql stable security definer set search_path = public as $$
  select coalesce(public.current_role_text() = 'ADMIN', false)
$$;

create or replace function public.my_group_ids() returns bigint[]
language sql stable security definer set search_path = public as $$
  select coalesce(array_agg(distinct assigned_group_id), '{}'::bigint[])
  from public.nim_whitelists
  where registered_user_id = public.current_app_user_id() and assigned_group_id is not null
$$;

create or replace function public.mentored_group_ids() returns bigint[]
language sql stable security definer set search_path = public as $$
  select coalesce(array_agg(id), '{}'::bigint[])
  from public.class_groups where active_mentor_id = public.current_app_user_id()
$$;

create or replace function public.pj_group_ids() returns bigint[]
language sql stable security definer set search_path = public as $$
  select coalesce(array_agg(id), '{}'::bigint[])
  from public.class_groups where pj_user_id = public.current_app_user_id()
$$;

create or replace function public.dosen_group_ids() returns bigint[]
language sql stable security definer set search_path = public as $$
  select coalesce(array_agg(g.id), '{}'::bigint[])
  from public.class_groups g
  join public.classes c on c.id = g.class_id
  where c.dosen_id = public.current_app_user_id()
$$;

create or replace function public.is_group_member(gid bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select gid = any(public.my_group_ids())
$$;

create or replace function public.is_group_pj(gid bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select gid = any(public.pj_group_ids())
$$;

create or replace function public.can_manage_group(gid bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select public.is_admin()
      or gid = any(public.mentored_group_ids())
      or gid = any(public.dosen_group_ids())
$$;

create or replace function public.can_read_group(gid bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select public.can_manage_group(gid)
      or gid = any(public.my_group_ids())
      or gid = any(public.pj_group_ids())
$$;

create or replace function public.is_class_dosen(cid bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select public.is_admin()
      or exists (select 1 from public.classes c where c.id = cid and c.dosen_id = public.current_app_user_id())
$$;

create or replace function public.is_mentor_or_above() returns boolean
language sql stable security definer set search_path = public as $$
  select coalesce(public.current_role_text() in ('ADMIN', 'DOSEN', 'PEMENTOR'), false)
$$;

create or replace function public.can_view_user(target bigint) returns boolean
language sql stable security definer set search_path = public as $$
  select target = public.current_app_user_id()
      or public.is_admin()
      or exists (
        select 1 from public.nim_whitelists w
        where w.registered_user_id = target
          and w.assigned_group_id = any(public.mentored_group_ids() || public.pj_group_ids() || public.dosen_group_ids())
      )
$$;

create or replace function public.group_of_assignment(aid bigint) returns bigint
language sql stable security definer set search_path = public as $$
  select class_group_id from public.assignments where id = aid
$$;

create or replace function public.group_of_quiz(qid bigint) returns bigint
language sql stable security definer set search_path = public as $$
  select class_group_id from public.quizzes where id = qid
$$;

create or replace function public.group_of_session(sid bigint) returns bigint
language sql stable security definer set search_path = public as $$
  select class_group_id from public.attendance_sessions where id = sid
$$;

revoke execute on all functions in schema public from anon;
grant execute on all functions in schema public to authenticated;

commit;
