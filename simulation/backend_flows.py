"""QURANOVA — endpoint fase 4 & 5 untuk backend simulasi.

Dimuat oleh backend.py setelah semua helper didefinisikan.
"""

from __future__ import annotations

import asyncio
from datetime import date

from fastapi import Body, Header, HTTPException, Query, Request

from . import backend as B


def register(app):

    @app.get("/storage/v1/objects")
    def list_objects(request: Request, bucket: str | None = Query(None),
                     authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        B.require(u["role"] in ("ADMIN", "DOSEN", "PEMENTOR"), 403, "Tidak diizinkan.")
        return [{"key": k, **v} for k, v in B.DB["storage_objects"].items()
                if bucket is None or v["bucket"] == bucket]

    @app.post("/storage/v1/object/{bucket}/{path:path}")
    async def upload_object(bucket: str, path: str, request: Request,
                            authorization: str | None = Header(None),
                            content_type: str | None = Query(None)):
        u = B.who(request, authorization)
        B.require(bucket in ("materials", "submissions", "hafalan"), 404, "Bucket tidak ada.")
        raw = await request.body()
        key = f"{bucket}/{path}"
        B.DB["storage_objects"][key] = {
            "bucket": bucket, "path": path, "mime": content_type,
            "bytes": len(raw), "owner": u["id"], "uploaded_at": B.now(),
        }
        return {"Key": key, "bucket": bucket, "size": len(raw)}

    @app.delete("/storage/v1/object/{bucket}/{path:path}")
    def delete_object(bucket: str, path: str,
                      authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        key = f"{bucket}/{path}"
        if key not in B.DB["storage_objects"]:
            raise HTTPException(404, "Objek tidak ditemukan.")
        if bucket in ("hafalan", "submissions") and u["role"] not in (
                "PEMENTOR", "DOSEN", "ADMIN"):
            raise HTTPException(403, "Hanya Pementor/Dosen/Admin yang boleh menghapus berkas ini.")
        del B.DB["storage_objects"][key]
        return {"deleted": key}

    # ------------------------- fase 4: materi & tugas ---------------------- #
    @app.post("/rest/v1/learning_materials")
    def insert_material(request: Request, body=Body(...),
                        authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            gid, mid = r["class_group_id"], int(r["mentor_id"])
            B.require(B.can_manage_group(u, gid) and mid == u["id"], 403,
                      "Hanya Pementor kelompok ini yang boleh mengunggah materi.")
            row = {"id": B.nid("learning_materials"), **r,
                   "created_at": B.now(), "updated_at": B.now()}
            B.DB["learning_materials"].append(row)
            out.append(row)
        return out

    @app.post("/rest/v1/assignments")
    def insert_assignment(request: Request, body=Body(...),
                          authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            gid, mid = r["class_group_id"], int(r["mentor_id"])
            B.require(B.can_manage_group(u, gid) and mid == u["id"], 403,
                      "Hanya Pementor kelompok ini yang boleh membuat tugas.")
            row = {"id": B.nid("assignments"), "material_id": r.get("material_id"),
                   "submission_type": r.get("submission_type", "BOTH"), **r,
                   "created_at": B.now()}
            B.DB["assignments"].append(row)
            out.append(row)
        return out

    @app.post("/rest/v1/attendance_sessions")
    def insert_session(request: Request, body=Body(...),
                       authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            gid, mid = r["class_group_id"], int(r["mentor_id"])
            B.require(B.can_manage_group(u, gid) and mid == u["id"], 403,
                      "Hanya Pementor kelompok ini yang boleh membuat sesi presensi.")
            if any(s["class_group_id"] == gid and s["meeting_number"] == r["meeting_number"]
                   for s in B.DB["attendance_sessions"]):
                raise HTTPException(409, "Sesi pertemuan ini sudah ada.")
            row = {"id": B.nid("attendance_sessions"), **r, "created_at": B.now()}
            B.DB["attendance_sessions"].append(row)
            out.append(row)
        return out

    @app.post("/rest/v1/attendance_records")
    def upsert_attendance(request: Request, body=Body(...),
                          authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            sess = next((s for s in B.DB["attendance_sessions"]
                         if s["id"] == r["session_id"]), None)
            B.require(sess is not None, 404, "Sesi tidak ditemukan.")
            B.require(B.can_manage_group(u, sess["class_group_id"]), 403,
                      "Hanya Pementor kelompok ini yang boleh mencatat presensi.")
            existing = next((x for x in B.DB["attendance_records"]
                             if x["session_id"] == r["session_id"]
                             and x["student_id"] == r["student_id"]), None)
            if existing:
                existing.update(status=r["status"], notes=r.get("notes"))
                out.append(existing)
            else:
                row = {"id": B.nid("attendance_records"), **r, "recorded_at": B.now()}
                B.DB["attendance_records"].append(row)
                out.append(row)
        return out

    @app.post("/rest/v1/assignment_submissions")
    def insert_submission(request: Request, body=Body(...),
                          authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            a = next((x for x in B.DB["assignments"]
                      if x["id"] == r["assignment_id"]), None)
            B.require(a is not None, 404, "Tugas tidak ditemukan.")
            B.require(int(r["student_id"]) == u["id"], 403,
                      "Hanya kamu yang boleh mengumpulkan.")
            B.require(a["class_group_id"] in B.my_group_ids(u), 403,
                      "Kamu bukan anggota kelompok tugas ini.")
            mine = [x for x in B.DB["assignment_submissions"]
                    if x["assignment_id"] == a["id"] and x["student_id"] == u["id"]]
            for m in mine:
                m["is_latest"] = False
            row = {"id": B.nid("assignment_submissions"), **r,
                   "version_no": len(mine) + 1, "is_latest": True, "submitted_at": B.now()}
            B.DB["assignment_submissions"].append(row)
            out.append(row)
        return out

    @app.patch("/rest/v1/assignment_submissions")
    def grade_submission(request: Request, id: str = Query(...), body=Body(...),
                         authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        sid = int(id.replace("eq.", ""))
        sub = next((x for x in B.DB["assignment_submissions"] if x["id"] == sid), None)
        B.require(sub is not None, 404, "Pengumpulan tidak ditemukan.")
        a = next(x for x in B.DB["assignments"] if x["id"] == sub["assignment_id"])
        B.require(B.can_manage_group(u, a["class_group_id"]), 403,
                  "Hanya Pementor kelompok ini yang boleh menilai.")
        sub.update(score=body.get("score"), mentor_feedback=body.get("mentor_feedback"),
                   graded_by_mentor_id=u["id"], graded_at=B.now())
        return [sub]

    # --------------------- fase 4: setoran hafalan video ------------------- #
    @app.post("/rest/v1/memorization_checklists")
    def insert_memorization(request: Request, body=Body(...),
                            authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        rows = body if isinstance(body, list) else [body]
        out = []
        for r in rows:
            sid = int(r["student_id"])
            if sid != u["id"]:
                B.require(u["role"] in ("ADMIN", "DOSEN", "PEMENTOR"), 403, "Tidak diizinkan.")
                row = {"id": B.nid("memorization_checklists"), "is_passed": False,
                       "status": "BELUM_SETOR", "mentor_score": None, "mentor_notes": None,
                       "verified_by_mentor_id": None, "verified_at": None,
                       "reviewed_at": None, "submitted_at": None, "updated_at": B.now(),
                       "video_storage_path": None, "video_storage_url": None, **r}
                B.DB["memorization_checklists"].append(row)
                out.append(row)
                continue

            B.require(bool(r.get("video_storage_path")), 400,
                      "Berkas video hafalan wajib diunggah.")
            w = next((x for x in B.DB["nim_whitelists"]
                      if x["registered_user_id"] == sid), None)
            B.require(w is not None and w["assigned_group_id"], 400,
                      "Kamu belum terdaftar pada kelompok mentoring.")
            g = B.group(w["assigned_group_id"])
            B.require(g["active_mentor_id"] is not None, 400,
                      "Kelompokmu belum punya Pementor. Tunggu hasil War Booking PJ.")
            if any(m["student_id"] == sid and m["surah_id"] == r["surah_id"] and m["is_passed"]
                   for m in B.DB["memorization_checklists"]):
                raise HTTPException(400, "Surah ini sudah lulus.")
            if any(m["student_id"] == sid and m["status"] == "MENUNGGU_REVIEW"
                   for m in B.DB["memorization_checklists"]):
                raise HTTPException(400, "Masih ada setoran yang menunggu review Pementor.")

            row = {"id": B.nid("memorization_checklists"), "student_id": sid,
                   "class_group_id": g["id"], "surah_id": r["surah_id"], "is_passed": False,
                   "status": "MENUNGGU_REVIEW", "mentor_score": None, "mentor_notes": None,
                   "verified_by_mentor_id": None, "verified_at": None, "reviewed_at": None,
                   "video_storage_path": r["video_storage_path"],
                   "video_storage_url": r.get("video_storage_url"),
                   "submitted_at": B.now(), "updated_at": B.now()}
            B.DB["memorization_checklists"].append(row)
            out.append(row)
        return out

    @app.patch("/rest/v1/memorization_checklists")
    def review_memorization(request: Request, id: str = Query(...), body=Body(...),
                            authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        mid = int(id.replace("eq.", ""))
        m = next((x for x in B.DB["memorization_checklists"] if x["id"] == mid), None)
        B.require(m is not None, 404, "Setoran tidak ditemukan.")
        if u["id"] == m["student_id"]:
            raise HTTPException(403, "Mahasiswa tidak boleh menyetujui setorannya sendiri.")
        B.require(B.can_manage_group(u, m["class_group_id"]), 403,
                  "Hanya Pementor kelompok ini yang boleh mereview.")
        B.require(m["status"] == "MENUNGGU_REVIEW", 400, "Setoran ini tidak menunggu review.")

        approve = body.get("is_passed", body.get("status") == "LULUS")
        m["status"] = "LULUS" if approve else "PERLU_PERBAIKAN"
        m["is_passed"] = bool(approve)
        m["mentor_score"] = body.get("mentor_score")
        m["mentor_notes"] = body.get("mentor_notes")
        m["verified_by_mentor_id"] = u["id"]
        m["verified_at"] = B.now()
        m["reviewed_at"] = B.now()
        deleted = None
        if approve and m.get("video_storage_path"):
            deleted = m["video_storage_path"]
            B.DB["storage_objects"].pop(f"hafalan/{deleted}", None)
            m["video_storage_path"] = None
            m["video_storage_url"] = None
        m["updated_at"] = B.now()
        return [dict(m, _deleted_video=deleted)]

    # ---------------------- fase 5: agregasi & rekap ---------------------- #
    @app.post("/rest/v1/rpc/recompute_final_grades")
    def recompute(request: Request, body=Body(default={}),
                  authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        B.require(u["role"] in ("ADMIN", "DOSEN", "PEMENTOR"), 403, "Tidak diizinkan.")
        gid = body.get("group_id")
        if gid is not None:
            g = next((x for x in B.DB["class_groups"] if x["id"] == int(gid)), None)
            B.require(g is not None, 404, "Kelompok tidak ditemukan.")
            if not B.can_manage_group(u, g["id"]):
                raise HTTPException(403, "Bukan kelompok yang kamu ampu.")
            targets = [g]
        else:
            targets = [g for g in B.DB["class_groups"] if B.can_manage_group(u, g["id"])]
        w = B.weights_row()
        total_w = (w["weight_attendance"] + w["weight_assignment"]
                   + w["weight_memorization"] + w["weight_mentor_progress"])
        out = []
        for g in targets:
            sessions = [s for s in B.DB["attendance_sessions"]
                        if s["class_group_id"] == g["id"]]
            sess_ids = {s["id"] for s in sessions}
            for mem in [x for x in B.DB["nim_whitelists"]
                        if x["assigned_group_id"] == g["id"]]:
                sid = mem["registered_user_id"]
                if not sid:
                    continue
                recs = [r for r in B.DB["attendance_records"]
                        if r["student_id"] == sid and r["session_id"] in sess_ids]
                hadir = sum(1 for r in recs if r["status"] == "HADIR")
                att_pct = (hadir / len(sessions) * 100) if sessions else 0.0

                subs = [s for s in B.DB["assignment_submissions"]
                        if s["student_id"] == sid and s["is_latest"]
                        and s["score"] is not None]
                avg_task = sum(s["score"] for s in subs) / len(subs) if subs else 0.0

                mems = [m for m in B.DB["memorization_checklists"]
                        if m["student_id"] == sid]
                passed = [m for m in mems if m["is_passed"]]
                mem_pct = len(passed) / 25 * 100
                scores = [m["mentor_score"] for m in passed
                          if m["mentor_score"] is not None]
                avg_mem = sum(scores) / len(scores) if scores else 0.0
                mentor_progress = avg_mem * 0.5 + mem_pct * 0.5

                sys_score = (
                    w["weight_attendance"] * att_pct
                    + w["weight_assignment"] * avg_task
                    + w["weight_memorization"] * avg_mem
                    + w["weight_mentor_progress"] * mentor_progress
                ) / (100 * total_w) * 100
                siakad = round(sys_score * w["mentoring_siakad_percentage"] / 100, 2)
                eligible = (len(passed) >= w["min_surah_for_grade_a"]
                            and avg_mem >= 85)

                data = {
                    "student_id": sid, "class_id": g["class_id"], "class_group_id": g["id"],
                    "meetings_attended_count": hadir, "attendance_pct": round(att_pct, 2),
                    "tasks_completed_count": len(subs),
                    "avg_assignment_score": round(avg_task, 2),
                    "quizzes_completed_count": 0, "avg_quiz_score": 0.0,
                    "mandatory_surah_completed": len(passed),
                    "memorization_completion_pct": round(mem_pct, 2),
                    "avg_memorization_score": round(avg_mem, 2),
                    "mentor_progress_score": round(mentor_progress, 2),
                    "system_recommended_score": round(sys_score, 2),
                    "dosen_formula_score": round(sys_score, 2),
                    "siakad_20pct_contribution": siakad,
                    "is_eligible_for_grade_a": eligible,
                    "applied_weight_version": w["config_version"],
                    "approval_status": "DRAFT", "updated_at": B.now(),
                }
                existing = next((x for x in B.DB["student_final_grades"]
                                 if x["student_id"] == sid), None)
                if existing:
                    existing.update(data)
                    out.append(existing)
                else:
                    row = {"id": B.nid("student_final_grades"), **data}
                    B.DB["student_final_grades"].append(row)
                    out.append(row)
        return out

    @app.get("/rest/v1/rpc/list_pementoring")
    def list_pementoring(request: Request,
                         authorization: str | None = Header(None)):
        u = B.who(request, authorization)
        B.require(u["role"] in ("ADMIN", "DOSEN"), 403, "Hanya Dosen/Admin.")
        scope = {c["id"] for c in B.DB["classes"]
                 if u["role"] == "ADMIN" or c["dosen_id"] == u["id"]}
        out = []
        for c in B.DB["classes"]:
            if c["id"] not in scope:
                continue
            for g in B.DB["class_groups"]:
                if g["class_id"] != c["id"]:
                    continue
                members = [x for x in B.DB["nim_whitelists"]
                           if x["assigned_group_id"] == g["id"]]
                out.append({
                    "class_code": c["class_code"], "department": c["department_name"],
                    "group": g["group_name"], "gender": g["gender"],
                    "pj": next((x["full_name"] for x in B.DB["users"]
                                if x["id"] == g["pj_user_id"]), None),
                    "mentor": next((x["full_name"] for x in B.DB["users"]
                                    if x["id"] == g["active_mentor_id"]), None),
                    "students": len(members),
                    "has_active_booking": any(
                        b["class_group_id"] == g["id"] and b["booking_status"] == "ACTIVE"
                        for b in B.DB["war_bookings"]),
                })
        return out
