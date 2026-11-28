-- QURANOVA 0007: policy tabel pembelajaran dan catatan.
begin;

drop policy if exists materials_select on public.learning_materials;
create policy materials_select on public.learning_materials for select to authenticated using (public.can_read_group(class_group_id));
drop policy if exists materials_write on public.learning_materials;
create policy materials_write on public.learning_materials for all to authenticated using (public.can_manage_group(class_group_id)) with check (public.can_manage_group(class_group_id) and mentor_id = public.current_app_user_id());

drop policy if exists assignments_select on public.assignments;
create policy assignments_select on public.assignments for select to authenticated using (public.can_read_group(class_group_id));
drop policy if exists assignments_write on public.assignments;
create policy assignments_write on public.assignments for all to authenticated using (public.can_manage_group(class_group_id)) with check (public.can_manage_group(class_group_id) and mentor_id = public.current_app_user_id());

drop policy if exists questions_select on public.question_bank;
create policy questions_select on public.question_bank for select to authenticated using (public.is_mentor_or_above() and is_active);
drop policy if exists questions_write on public.question_bank;
create policy questions_write on public.question_bank for all to authenticated using (public.is_admin() or created_by_user_id = public.current_app_user_id()) with check (public.is_admin() or created_by_user_id = public.current_app_user_id());

drop policy if exists quizzes_select on public.quizzes;
create policy quizzes_select on public.quizzes for select to authenticated using (public.can_read_group(class_group_id));
drop policy if exists quizzes_write on public.quizzes;
create policy quizzes_write on public.quizzes for all to authenticated using (public.can_manage_group(class_group_id)) with check (public.can_manage_group(class_group_id) and created_by_user_id = public.current_app_user_id());

drop policy if exists quiz_items_select on public.quiz_items;
create policy quiz_items_select on public.quiz_items for select to authenticated using (public.can_read_group(public.group_of_quiz(quiz_id)));
drop policy if exists quiz_items_write on public.quiz_items;
create policy quiz_items_write on public.quiz_items for all to authenticated using (public.can_manage_group(public.group_of_quiz(quiz_id))) with check (public.can_manage_group(public.group_of_quiz(quiz_id)));

drop policy if exists submissions_select on public.assignment_submissions;
create policy submissions_select on public.assignment_submissions for select to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(public.group_of_assignment(assignment_id)));
drop policy if exists submissions_insert on public.assignment_submissions;
create policy submissions_insert on public.assignment_submissions for insert to authenticated with check (student_id = public.current_app_user_id() and public.is_group_member(public.group_of_assignment(assignment_id)));
drop policy if exists submissions_update on public.assignment_submissions;
create policy submissions_update on public.assignment_submissions for update to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(public.group_of_assignment(assignment_id))) with check (student_id = public.current_app_user_id() or public.can_manage_group(public.group_of_assignment(assignment_id)));
drop policy if exists submissions_delete on public.assignment_submissions;
create policy submissions_delete on public.assignment_submissions for delete to authenticated using (public.is_admin());

drop policy if exists attempts_select on public.quiz_attempts;
create policy attempts_select on public.quiz_attempts for select to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(public.group_of_quiz(quiz_id)));
drop policy if exists attempts_insert on public.quiz_attempts;
create policy attempts_insert on public.quiz_attempts for insert to authenticated with check (student_id = public.current_app_user_id() and public.is_group_member(public.group_of_quiz(quiz_id)));

drop policy if exists memorization_select on public.memorization_checklists;
create policy memorization_select on public.memorization_checklists for select to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(class_group_id));
drop policy if exists memorization_write on public.memorization_checklists;
create policy memorization_write on public.memorization_checklists for all to authenticated using (public.can_manage_group(class_group_id)) with check (public.can_manage_group(class_group_id));

drop policy if exists sessions_select on public.attendance_sessions;
create policy sessions_select on public.attendance_sessions for select to authenticated using (public.can_read_group(class_group_id));
drop policy if exists sessions_write on public.attendance_sessions;
create policy sessions_write on public.attendance_sessions for all to authenticated using (public.can_manage_group(class_group_id)) with check (public.can_manage_group(class_group_id) and mentor_id = public.current_app_user_id());

drop policy if exists records_select on public.attendance_records;
create policy records_select on public.attendance_records for select to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(public.group_of_session(session_id)));
drop policy if exists records_write on public.attendance_records;
create policy records_write on public.attendance_records for all to authenticated using (public.can_manage_group(public.group_of_session(session_id))) with check (public.can_manage_group(public.group_of_session(session_id)));

drop policy if exists grades_select on public.student_final_grades;
create policy grades_select on public.student_final_grades for select to authenticated using (student_id = public.current_app_user_id() or public.can_manage_group(class_group_id) or public.is_class_dosen(class_id));
drop policy if exists grades_write on public.student_final_grades;
create policy grades_write on public.student_final_grades for all to authenticated using (public.can_manage_group(class_group_id) or public.is_class_dosen(class_id)) with check (public.can_manage_group(class_group_id) or public.is_class_dosen(class_id));

commit;
