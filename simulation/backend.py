"""QURANOVA — backend simulasi FastAPI.

Meniru kontrak Supabase (PostgREST + Auth) yang dipakai aplikasi Android, dengan
aturan yang sama seperti migration SQL: whitelist guard, booking atomik dengan
lock, batas 3 slot/pementor/pekan, setoran hafalan MENUNGGU_REVIEW + hapus video
saat disetujui, serta RBAC per dosen/kelompok/gender.

Jalankan:  .venv/Scripts/python.exe -m uvicorn simulation.backend:app --port 8099
"""

from __future__ import annotations

import threading
import uuid
from collections import Counter
from datetime import date, datetime, timezone

from fastapi import Body, FastAPI, Header, HTTPException, Query, Request

from . import state as S

app = FastAPI(title="QURANOVA Simulation Backend", version="1.0")

STATE = S.build_state()
META = STATE.pop("_meta")

DB = {k: v for k, v in STATE.items()}
DB["storage_objects"] = {}          # bucket/path -> {"mime", "bytes", "owner"}
DB["auth_sessions"] = {}            # token -> user_id

LOCK = threading.RLock()            # meniru SELECT ... FOR UPDATE pada slot
COUNTER = Counter()


def now() -> str:
    return datetime.now(timezone.utc).isoformat()


def nid(table: str) -> int:
    COUNTER[table] += 1
    return COUNTER[table]


def weights_row() -> dict:
    return next(w for w in DB["grade_weights"] if w["is_current"])


# --------------------------------------------------------------------------- #
# Autentikasi sederhana: POST /auth/v1/token?grant_type=password
# --------------------------------------------------------------------------- #
PASSWORDS = {}
for u in DB["users"]:
    if u["role"] == "ADMIN":
        PASSWORDS[u["email"]] = S.PASSWORD["ADMIN"]
    elif u["email"] == "dosen.a@pnup.ac.id":
        PASSWORDS[u["email"]] = S.PASSWORD["DOSEN_A"]
    elif u["email"] == "dosen.b@pnup.ac.id":
        PASSWORDS[u["email"]] = S.PASSWORD["DOSEN_B"]
    elif u["role"] == "PEMENTOR":
        PASSWORDS[u["email"]] = S.PASSWORD["PEMENTOR"]
    else:
        PASSWORDS[u["email"]] = S.PASSWORD["DEFAULT"]

USER_BY_EMAIL = {u["email"]: u for u in DB["users"]}
USER_BY_ID = {u["id"]: u for u in DB["users"]}


@app.post("/auth/v1/token")
def token(body=Body(...), grant_type: str = Query("password")):
    email = (body.get("email") or "").strip().lower()
    pw = body.get("password", "")
    user = USER_BY_EMAIL.get(email)
    if not user or PASSWORDS.get(email) != pw:
        raise HTTPException(400, detail={"error_code": "invalid_credentials",
                                         "msg": "Invalid login credentials"})
    tok = f"sim-{uuid.uuid4().hex}"
    DB["auth_sessions"][tok] = user["id"]
    return {"access_token": tok, "token_type": "bearer",
            "user": {"id": user["auth_user_id"], "email": user["email"]}}


def who(req: Request, authorization: str | None) -> dict:
    """Kembalikan user aplikasi dari Bearer token, atau 401."""
    token = (authorization or "").replace("Bearer ", "").strip()
    uid = DB["auth_sessions"].get(token)
    if not uid or uid not in USER_BY_ID:
        raise HTTPException(401, detail="Sesi tidak valid. Silakan masuk.")
    return USER_BY_ID[uid]


# --------------------------------------------------------------------------- #
# Helper RBAC (setara fungsi RLS security definer).
# --------------------------------------------------------------------------- #
def my_group_ids(u: dict) -> list[int]:
    return [w["assigned_group_id"] for w in DB["nim_whitelists"]
            if w["registered_user_id"] == u["id"] and w["assigned_group_id"]]


def pj_group_ids(u: dict) -> list[int]:
    return [g["id"] for g in DB["class_groups"] if g["pj_user_id"] == u["id"]]


def mentored_group_ids(u: dict) -> list[int]:
    return [g["id"] for g in DB["class_groups"] if g["active_mentor_id"] == u["id"]]


def dosen_group_ids(u: dict) -> list[int]:
    cls = {c["id"] for c in DB["classes"] if c["dosen_id"] == u["id"]}
    return [g["id"] for g in DB["class_groups"] if g["class_id"] in cls]


def class_dosen_ids(u: dict) -> set[int]:
    return {c["id"] for c in DB["classes"] if c["dosen_id"] == u["id"]}


def can_manage_group(u: dict, gid: int) -> bool:
    return (u["role"] == "ADMIN" or gid in mentored_group_ids(u)
            or gid in dosen_group_ids(u))


def can_read_group(u: dict, gid: int) -> bool:
    return (can_manage_group(u, gid) or gid in my_group_ids(u) or gid in pj_group_ids(u))


def group(gid: int) -> dict:
    for g in DB["class_groups"]:
        if g["id"] == gid:
            return g
    raise HTTPException(404, "Kelompok tidak ditemukan.")


def class_of(gid: int) -> dict:
    cid = group(gid)["class_id"]
    return next(c for c in DB["classes"] if c["id"] == cid)


def require(cond: bool, status: int, msg: str):
    if not cond:
        raise HTTPException(status, msg)


# --------------------------------------------------------------------------- #
# REST generik (PostgREST-lite) untuk SELECT, dengan filter RLS per tabel.
# --------------------------------------------------------------------------- #
VISIBLE = {
    "users": lambda u, row: (
        row["id"] == u["id"] or u["role"] == "ADMIN"
        or bool(set(my_group_ids(u) + pj_group_ids(u) + mentored_group_ids(u) + dosen_group_ids(u))
                & {w["assigned_group_id"] for w in DB["nim_whitelists"]
                   if w["registered_user_id"] == row["id"]})
    ),
    "classes": lambda u, row: True,
    "class_groups": lambda u, row: True,
    "nim_whitelists": lambda u, row: (
        u["role"] == "ADMIN" or row["class_id"] in class_dosen_ids(u)
        or row["registered_user_id"] == u["id"] or can_manage_group(u, row["assigned_group_id"] or 0)
    ),
    "surah_catalog": lambda u, row: True,
    "grade_weights": lambda u, row: True,
    "mentor_slots": lambda u, row: True,
    "class_availability": lambda u, row: can_read_group(u, row["class_group_id"]),
    "war_bookings": lambda u, row: (
        u["role"] == "ADMIN" or row["booked_by_pj_id"] == u["id"]
        or can_read_group(u, row["class_group_id"])
    ),
    "learning_materials": lambda u, row: can_read_group(u, row["class_group_id"]),
    "assignments": lambda u, row: can_read_group(u, row["class_group_id"]),
    "assignment_submissions": lambda u, row: (
        row["student_id"] == u["id"]
        or can_manage_group(u, next(a["class_group_id"] for a in DB["assignments"]
                                    if a["id"] == row["assignment_id"]))
    ),
    "attendance_sessions": lambda u, row: can_read_group(u, row["class_group_id"]),
    "attendance_records": lambda u, row: (
        row["student_id"] == u["id"]
        or can_manage_group(u, next(s["class_group_id"] for s in DB["attendance_sessions"]
                                    if s["id"] == row["session_id"]))
    ),
    "memorization_checklists": lambda u, row: (
        row["student_id"] == u["id"] or can_manage_group(u, row["class_group_id"])
    ),
    "student_final_grades": lambda u, row: (
        row["student_id"] == u["id"] or can_manage_group(u, row["class_group_id"])
        or row["class_id"] in class_dosen_ids(u)
    ),
    "question_bank": lambda u, row: u["role"] in ("ADMIN", "DOSEN", "PEMENTOR"),
    "quizzes": lambda u, row: can_read_group(u, row["class_group_id"]),
    "quiz_items": lambda u, row: can_read_group(
        u, next(q["class_group_id"] for q in DB["quizzes"] if q["id"] == row["quiz_id"])),
    "quiz_attempts": lambda u, row: (
        row["student_id"] == u["id"]
        or can_manage_group(u, next(q["class_group_id"] for q in DB["quizzes"]
                                    if q["id"] == row["quiz_id"]))
    ),
}


@app.get("/rest/v1/{table}")
def rest_select(table: str, request: Request,
                select: str = "*", order: str | None = None,
                limit: int | None = None,
                authorization: str | None = Header(None)):
    u = who(request, authorization)
    require(table in DB, 404, f"Tabel {table} tidak dikenal.")
    rows = DB[table]
    out = []
    for row in rows:
        # filter kolom: k=v (eq.<v>), kelas_id=eq.X, dst.
        if not matches(row, request.query_params):
            continue
        vis = VISIBLE.get(table, lambda u, r: False)
        if not vis(u, row):
            continue
        out.append(row)
    if order:
        field, _, direction = order.partition(".")
        out.sort(key=lambda r: (r.get(field) is None, r.get(field)), reverse=direction == "desc")
    if limit:
        out = out[:limit]
    return [project(r, select) for r in out]


def matches(row: dict, params) -> bool:
    for k, v in params.items():
        if k in ("select", "order", "limit"):
            continue
        if k not in row:
            continue
        if v.startswith("eq."):
            if str(row[k]) != v[3:]:
                return False
    return True


def project(row: dict, select: str) -> dict:
    if select == "*":
        return dict(row)
    cols = [c.strip() for c in select.split(",")]
    return {c: row.get(c) for c in cols}


# --------------------------------------------------------------------------- #
# FASE 2 — registrasi mahasiswa (whitelist guard) + update profil.
# --------------------------------------------------------------------------- #
@app.post("/rest/v1/users")
def insert_user(request: Request, body=Body(...),
                authorization: str | None = Header(None)):
    u = who(request, authorization)
    rows = body if isinstance(body, list) else [body]
    created = []
    for r in rows:
        # Trigger whitelist guard: hanya jalur pendaftaran mandiri mahasiswa.
        if r.get("role", "MAHASISWA") == "MAHASISWA":
            w = next((x for x in DB["nim_whitelists"] if x["nim"] == r.get("nim_nip")), None)
            if not w:
                raise HTTPException(403, detail=(
                    f'NIM {r.get("nim_nip")} tidak terdaftar pada whitelist dosen.'))
            if w["registered_user_id"] and w["registered_user_id"] != u["id"]:
                raise HTTPException(403, detail=f'NIM {r["nim_nip"]} sudah dipakai akun lain.')
            w.update(is_registered=True, registered_user_id=u["id"], registered_at=now())
            r["gender"] = w["gender"]
            r["nim_nip"] = w["nim_nip"]
        rid = max((x["id"] for x in DB["users"]), default=0) + 1
        row = {"id": rid, "auth_user_id": r.get("auth_user_id"), "email": r["email"],
               "full_name": r["full_name"], "nim_nip": r.get("nim_nip"),
               "role": r.get("role", "MAHASISWA"), "gender": r.get("gender"),
               "phone_number": None, "is_active": True}
        DB["users"].append(row)
        USER_BY_ID[rid] = row
        created.append(row)
    return created


@app.patch("/rest/v1/users")
def patch_user(request: Request,
               id: str = Query(...), body=Body(...),
               authorization: str | None = Header(None)):
    u = who(request, authorization)
    uid = int(id.replace("eq.", ""))
    target = USER_BY_ID.get(uid)
    require(target is not None, 404, "Pengguna tidak ditemukan.")
    # guard_users_update: non-admin tidak boleh ubah role/nim/email.
    if u["role"] != "ADMIN":
        for k in ("role", "nim_nip", "email", "auth_user_id", "is_active"):
            body.pop(k, None)
    target.update({k: v for k, v in body.items() if k in target})
    return [target]


# --------------------------------------------------------------------------- #
# FASE 3 — war booking: kunci slot, validasi, batas 3 slot/pekan.
# --------------------------------------------------------------------------- #
@app.get("/rest/v1/rpc/slot_slots_per_week")
def slots_per_week(request: Request, mentor_id: int = Query(...),
                   authorization: str | None = Header(None)):
    who(request, authorization)
    weeks = Counter()
    for s in DB["mentor_slots"]:
        if s["mentor_id"] == mentor_id:
            d = date.fromisoformat(s["schedule_date"])
            weeks[d.isocalendar()[:2]] += 1
    return {"max": max(weeks.values(), default=0)}


@app.post("/rest/v1/mentor_slots")
def insert_slot(request: Request, body=Body(...),
                authorization: str | None = Header(None)):
    u = who(request, authorization)
    rows = body if isinstance(body, list) else [body]
    out = []
    for r in rows:
        mid = r["mentor_id"]
        require(u["role"] == "ADMIN" or mid == u["id"], 403, "Hanya Pementor terkait/Admin.")
        d = date.fromisoformat(r["schedule_date"])
        same_week = sum(1 for s in DB["mentor_slots"] if s["mentor_id"] == mid
                        and date.fromisoformat(s["schedule_date"]).isocalendar()[:2]
                        == d.isocalendar()[:2])
        if same_week >= 3:
            raise HTTPException(400, "Maksimal tiga slot jadwal per Pementor setiap pekan.")
        row = {"id": nid("mentor_slots"), "mentor_id": mid,
               "slot_number": r["slot_number"], "gender": r["gender"],
               "schedule_date": r["schedule_date"], "start_time": r["start_time"],
               "end_time": r["end_time"], "is_subuh_session": r.get("is_subuh_session", False),
               "status": "AVAILABLE", "lock_version": 1}
        DB["mentor_slots"].append(row)
        out.append(row)
    return out


@app.post("/rest/v1/class_availability")
def insert_availability(request: Request, body=Body(...),
                        authorization: str | None = Header(None)):
    u = who(request, authorization)
    rows = body if isinstance(body, list) else [body]
    out = []
    for r in rows:
        gid = r["class_group_id"]
        require(u["role"] == "ADMIN" or gid in pj_group_ids(u) or can_manage_group(u, gid),
                403, "Hanya PJ/Pementor/Admin kelompok ini.")
        row = {"id": nid("class_availability"), **r}
        DB["class_availability"].append(row)
        out.append(row)
    return out


@app.post("/rest/v1/war_bookings")
def insert_booking(request: Request, body=Body(...),
                   authorization: str | None = Header(None)):
    """Trigger trg_booking_guard: lock slot, validasi gender/waktu, set BOOKED."""
    u = who(request, authorization)
    rows = body if isinstance(body, list) else [body]
    out = []
    for r in rows:
        gid, slot_id = r["class_group_id"], r["slot_id"]
        with LOCK:                                   # SELECT ... FOR UPDATE
            require(gid in pj_group_ids(u) or u["role"] == "ADMIN", 403,
                    "Hanya PJ kelompok ini yang boleh memesan slot.")
            require(int(r["booked_by_pj_id"]) == u["id"] or u["role"] == "ADMIN", 403,
                    "booked_by_pj_id harus dirimu.")
            slot = next((s for s in DB["mentor_slots"] if s["id"] == slot_id), None)
            require(slot is not None, 404, "Slot tidak ditemukan.")
            if slot["status"] != "AVAILABLE":
                raise HTTPException(400, "Slot sudah dipesan kelas lain.")
            g = group(gid)
            if slot["gender"] != g["gender"]:
                raise HTTPException(400, f'Slot ini untuk kelompok {slot["gender"]} '
                                         f'dan tidak sesuai kelompokmu.')
            if date.fromisoformat(slot["schedule_date"]) < date.today():
                raise HTTPException(400, "Slot sudah lewat dan tidak dapat dipesan.")
            # Jendela waktu kosong kelas.
            av = [a for a in DB["class_availability"] if a["class_group_id"] == gid]
            if av:
                dow = date.fromisoformat(slot["schedule_date"]).isoweekday()
                ok = any(a["day_of_week"] == dow and a["start_time"] <= slot["start_time"]
                         and slot["end_time"] <= a["end_time"] for a in av)
                if not ok:
                    raise HTTPException(400, "Slot bentrok dengan jadwal kelas. "
                                             "Perbarui waktu kosong atau pilih slot lain.")
            # Satu booking aktif per kelompok & per slot.
            if any(b["class_group_id"] == gid and b["booking_status"] == "ACTIVE"
                   for b in DB["war_bookings"]):
                raise HTTPException(409, "Kelompok ini sudah punya booking aktif.")
            slot["status"] = "BOOKED"
            g["active_mentor_id"] = slot["mentor_id"]
            row = {"id": nid("war_bookings"), "slot_id": slot_id, "class_group_id": gid,
                   "booked_by_pj_id": int(r["booked_by_pj_id"]),
                   "booking_status": "ACTIVE", "booked_at_server": now(),
                   "cancelled_at": None, "cancel_reason": None}
            DB["war_bookings"].append(row)
            out.append(row)
    return out


@app.patch("/rest/v1/war_bookings")
def cancel_booking(request: Request, id: str = Query(...), body=Body(...),
                   authorization: str | None = Header(None)):
    """Trigger trg_booking_release: lepas slot & pementor saat CANCELLED."""
    u = who(request, authorization)
    bid = int(id.replace("eq.", ""))
    b = next((x for x in DB["war_bookings"] if x["id"] == bid), None)
    require(b is not None, 404, "Booking tidak ditemukan.")
    require(u["role"] == "ADMIN" or b["class_group_id"] in pj_group_ids(u), 403,
            "Hanya PJ kelompok ini yang boleh membatalkan.")
    if body.get("booking_status") == "CANCELLED" and b["booking_status"] != "CANCELLED":
        b["booking_status"] = "CANCELLED"
        b["cancelled_at"] = now()
        b["cancel_reason"] = body.get("cancel_reason")
        slot = next(s for s in DB["mentor_slots"] if s["id"] == b["slot_id"])
        if not any(x["slot_id"] == slot["id"] and x["booking_status"] == "ACTIVE"
                   for x in DB["war_bookings"]):
            slot["status"] = "AVAILABLE"
        g = group(b["class_group_id"])
        if not any(x["class_group_id"] == g["id"] and x["booking_status"] == "ACTIVE"
                   for x in DB["war_bookings"]):
            g["active_mentor_id"] = None
    return [b]

from .backend_flows import register as _register_flows  # noqa: E402

_register_flows(app)
