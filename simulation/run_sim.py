"""QURANOVA — runner 5 fase simulasi terhadap backend FastAPI lokal.

Memakai HTTP murni (httpx) ke server uvicorn, sehingga alur yang diuji sama
dengan yang dipakai aplikasi Android (login, REST, storage).

Jalankan:
  .venv/Scripts/python.exe -m uvicorn simulation.backend:app --port 8099
  .venv/Scripts/python.exe simulation/run_sim.py --base http://127.0.0.1:8099
"""

from __future__ import annotations

import argparse
import json
import random
import threading
from datetime import date
from pathlib import Path

import httpx

from . import state as S

OUT = Path(__file__).resolve().parent
RESULTS: list[dict] = []


def check(phase: str, name: str, ok: bool, detail: str = "") -> bool:
    RESULTS.append({"phase": phase, "test": name, "pass": bool(ok), "detail": str(detail)[:500]})
    print(f"  [{'PASS' if ok else 'FAIL'}] {name}" + (f" — {detail}" if detail else ""))
    return bool(ok)


class Api:
    """Klien satu akun (memegang token)."""

    def __init__(self, base: str, email: str):
        self.base = base.rstrip("/")
        self.email = email
        self.c = httpx.Client(base_url=self.base, timeout=30.0, trust_env=False)
        self.token = None
        self.uid = None
        self.me = None

    def h(self, extra=None):
        h = {"Content-Type": "application/json"}
        if self.token:
            h["Authorization"] = f"Bearer {self.token}"
        h.update(extra or {})
        return h

    def login(self):
        pw = S.PASSWORD["DEFAULT"]
        if self.email == S.ADMIN[0]:
            pw = S.PASSWORD["ADMIN"]
        elif self.email == "dosen.a@pnup.ac.id":
            pw = S.PASSWORD["DOSEN_A"]
        elif self.email == "dosen.b@pnup.ac.id":
            pw = S.PASSWORD["DOSEN_B"]
        elif "pementor" in self.email:
            pw = S.PASSWORD["PEMENTOR"]
        r = self.c.post("/auth/v1/token?grant_type=password",
                        json={"email": self.email, "password": pw}, headers=self.h())
        if r.status_code != 200:
            raise RuntimeError(f"login {self.email}: {r.status_code} {r.text[:200]}")
        self.token = r.json()["access_token"]
        self.uid = r.json()["user"]["id"]
        rows = self.get("users", select="*", auth_user_id=f"eq.{self.uid}")
        self.me = rows[0]
        return self

    def get(self, table, select="*", **filters):
        p = {"select": select, **filters}
        r = self.c.get(f"/rest/v1/{table}", params=p, headers=self.h())
        if r.status_code != 200:
            raise RuntimeError(f"GET {table}: {r.status_code} {r.text[:200]}")
        return r.json()

    def post(self, path, body):
        return self.c.post(path, json=body, headers=self.h({"Prefer": "return=representation"}))

    def patch(self, path, body):
        return self.c.patch(path, json=body, headers=self.h({"Prefer": "return=representation"}))

    def delete(self, path):
        return self.c.delete(path, headers=self.h())

    def upload(self, bucket, path, data=b"x" * 1024, mime="video/mp4"):
        return self.c.post(f"/storage/v1/object/{bucket}/{path}", content=data,
                           headers=self.h({"Content-Type": mime}))

    def objects(self, bucket=None):
        p = {} if bucket is None else {"bucket": bucket}
        r = self.c.get("/storage/v1/objects", params=p, headers=self.h())
        return r.json() if r.status_code == 200 else []


# --------------------------------------------------------------------------- #
def phase1(api: dict[str, Api]):
    print("\n== FASE 1 — Provisioning akun & whitelist ==")
    admin = api[S.ADMIN[0]]
    users = admin.get("users")
    classes = admin.get("classes")
    groups = admin.get("class_groups")
    wl = admin.get("nim_whitelists")
    slots = admin.get("mentor_slots")
    surahs = admin.get("surah_catalog")

    ok_login = all(a.token for a in api.values())
    check("1", f"Login {len(api)} akun simulasi", ok_login, f"{len(api)} akun aktif")

    check("1", "8 kelas A-3A..B-3D", len(classes) == 8,
          ", ".join(sorted(c["class_code"] for c in classes)))
    check("1", "Jurusan A tepat 1 dosen",
          len({c["dosen_id"] for c in classes if c["class_code"] in S.JUR["A"]}) == 1)
    check("1", "Jurusan B tepat 1 dosen",
          len({c["dosen_id"] for c in classes if c["class_code"] in S.JUR["B"]}) == 1)
    check("1", "16 kelompok (2 per kelas)", len(groups) == 16)

    role_of = {u["id"]: u for u in users}
    bad = []
    for g in groups:
        pj = role_of.get(g["pj_user_id"])
        men = role_of.get(g["active_mentor_id"])
        if not pj or pj["role"] != "PJ" or pj["gender"] != g["gender"]:
            bad.append(f"g{g['id']} PJ")
        if not men or men["gender"] != g["gender"]:
            bad.append(f"g{g['id']} Pementor")
    check("1", "PJ & Pementor tiap kelompok sesuai gender", not bad, ", ".join(bad[:4]))

    check("1", "Whitelist 19 NIM", len(wl) == 19, f"{len(wl)} baris")
    check("1", "Semua whitelist tertaut akun & kelompok",
          all(w["registered_user_id"] and w["assigned_group_id"] for w in wl))
    check("1", "NIM 99999999 tidak ada di whitelist",
          all(w["nim"] != "99999999" for w in wl))

    from collections import Counter
    per_week = Counter()
    for s in slots:
        d = date.fromisoformat(s["schedule_date"])
        per_week[(s["mentor_id"], d.isocalendar()[:2])] += 1
    check("1", "Slot Pementor ≤ 3/pekan", all(v <= 3 for v in per_week.values()),
          f"{len(slots)} slot, maks/pekan={max(per_week.values())}")

    check("1", "Katalog 25 surah wajib", len(surahs) == 25, f"{len(surahs)} surah")

    summary = {
        "users": len(users), "roles": dict(Counter(u["role"] for u in users)),
        "classes": len(classes), "groups": len(groups), "whitelist": len(wl),
        "slots": len(slots), "surahs": len(surahs),
    }
    print("  Ringkasan:", json.dumps(summary, ensure_ascii=False))
    return {"classes": classes, "groups": groups, "wl": wl, "slots": slots,
            "users": users, "surahs": surahs}


# --------------------------------------------------------------------------- #
def phase2(api: dict[str, Api], org: dict):
    print("\n== FASE 2 — Registrasi, verifikasi dosen, penolakan NIM ==")
    a, b, admin = api["dosen.a@pnup.ac.id"], api["dosen.b@pnup.ac.id"], api[S.ADMIN[0]]
    dimas = api["dimas.saputra@pnup.ac.id"]

    ids_a = {c["id"] for c in org["classes"] if c["class_code"] in S.JUR["A"]}
    ids_b = {c["id"] for c in org["classes"] if c["class_code"] in S.JUR["B"]}
    wl_a = a.get("nim_whitelists")
    wl_b = b.get("nim_whitelists")
    check("2", "Dosen A hanya melihat whitelist Jurusan A",
          bool(wl_a) and all(w["class_id"] in ids_a for w in wl_a), f"{len(wl_a)} baris")
    check("2", "Dosen B hanya melihat whitelist Jurusan B",
          bool(wl_b) and all(w["class_id"] in ids_b for w in wl_b), f"{len(wl_b)} baris")
    check("2", "Whitelist A dan B tidak tumpang tindih",
          not ({w["nim"] for w in wl_a} & {w["nim"] for w in wl_b}))

    g_b = next(g for g in org["groups"] if g["class_id"] in ids_b)
    rows = a.get("class_availability", class_group_id=f"eq.{g_b['id']}")
    check("2", "Dosen A diblokir membaca kelompok Jurusan B", rows == [], f"{len(rows)} baris")

    r = dimas.post("/rest/v1/users", {
        "auth_user_id": dimas.uid, "nim_nip": "99999999",
        "full_name": "Penyusup", "email": "intruder99999999@pnup.ac.id",
        "role": "MAHASISWA"})
    check("2", "NIM 99999999 ditolak (whitelist guard)",
          r.status_code >= 400 and "tidak terdaftar" in r.text, f"{r.status_code} {r.text[:120]}")

    dimas.patch(f"/rest/v1/users?id=eq.{dimas.me['id']}", {"role": "PJ"})
    role_now = admin.get("users", select="role", id=f"eq.{dimas.me['id']}")[0]["role"]
    check("2", "Mahasiswa tidak bisa menaikkan role sendiri", role_now == "MAHASISWA",
          f"role={role_now}")

    # Registrasi sah: mahasiswa lain di A-3D sudah tertaut di whitelist.
    alwan = admin.get("users", select="*", email="eq.muhammad.alwan@pnup.ac.id")[0]
    w = next(x for x in org["wl"] if x["nim"] == "47124079")
    check("2", "Mahasiswa sah tertaut ke whitelist & kelompok",
          w["registered_user_id"] == alwan["id"] and w["assigned_group_id"] is not None,
          f"NIM 47124079 -> group {w['assigned_group_id']}")

    check("2", "Admin melihat seluruh 19 whitelist", len(admin.get("nim_whitelists")) == 19)
    return {"wl_a": wl_a, "wl_b": wl_b}


# --------------------------------------------------------------------------- #
def phase3(api: dict[str, Api], org: dict):
    print("\n== FASE 3 — War booking & atomic locking ==")
    admin = api[S.ADMIN[0]]
    slots = {s["id"]: s for s in org["slots"]}
    groups = {g["id"]: g for g in org["groups"]}

    # PJ A-3A Ikhwan memesan slot ikhwan milik pementor.ikhwan1.
    pj_a_ikh = api["rizky.pratama@pnup.ac.id"]
    g_a_ikh = next(g for g in org["groups"]
                   if g["class_id"] == org["classes"][0]["id"] and g["gender"] == "IKHWAN")
    slot_ikh = next(s for s in org["slots"]
                    if s["gender"] == "IKHWAN" and s["status"] == "AVAILABLE"
                    and s["mentor_id"] == g_a_ikh["active_mentor_id"])
    r = pj_a_ikh.post("/rest/v1/war_bookings", {
        "slot_id": slot_ikh["id"], "class_group_id": g_a_ikh["id"],
        "booked_by_pj_id": pj_a_ikh.me["id"]})
    ok = r.status_code == 200
    slot_now = admin.get("mentor_slots", select="status", id=f"eq.{slot_ikh['id']}")[0]["status"]
    check("3", "PJ Ikhwan berhasil memesan slot", ok and slot_now == "BOOKED",
          f"{r.status_code} slot={slot_now}")

    # PJ Akhwat memesan slot akhwat.
    pj_a_akh = api["nabila.putri@pnup.ac.id"]
    g_a_akh = next(g for g in org["groups"]
                   if g["class_id"] == org["classes"][0]["id"] and g["gender"] == "AKHWAT")
    slot_akh = next(s for s in org["slots"]
                    if s["gender"] == "AKHWAT" and s["status"] == "AVAILABLE"
                    and s["mentor_id"] == g_a_akh["active_mentor_id"])
    r = pj_a_akh.post("/rest/v1/war_bookings", {
        "slot_id": slot_akh["id"], "class_group_id": g_a_akh["id"],
        "booked_by_pj_id": pj_a_akh.me["id"]})
    check("3", "PJ Akhwat berhasil memesan slot", r.status_code == 200, f"{r.status_code}")

    # Gender mismatch: PJ Ikhwan coba slot akhwat yang masih bebas.
    live_slots = admin.get("mentor_slots")
    slot_akh2 = next(s for s in live_slots
                     if s["gender"] == "AKHWAT" and s["status"] == "AVAILABLE")
    r = pj_a_ikh.post("/rest/v1/war_bookings", {
        "slot_id": slot_akh2["id"], "class_group_id": g_a_ikh["id"],
        "booked_by_pj_id": pj_a_ikh.me["id"]})
    check("3", "Slot beda gender ditolak", r.status_code >= 400 and "tidak sesuai" in r.text,
          f"{r.status_code} {r.text[:100]}")

    # Race condition: 2 PJ merebut slot yang sama secara bersamaan.
    live = admin.get("mentor_slots")
    live_groups = admin.get("class_groups")
    g_b = next(g for g in live_groups
               if g["class_id"] == org["classes"][4]["id"] and g["gender"] == "IKHWAN")
    g_c = next(g for g in live_groups
               if g["class_id"] == org["classes"][5]["id"] and g["gender"] == "IKHWAN")
    shared = next(s for s in live
                  if s["gender"] == "IKHWAN" and s["status"] == "AVAILABLE"
                  and s["mentor_id"] == g_b["active_mentor_id"])
    pj_b = api["bagus.wijaya@pnup.ac.id"]
    pj_c = api["hendra.kusuma@pnup.ac.id"]
    results = {}

    def book(tag, cli, gid):
        results[tag] = cli.post("/rest/v1/war_bookings", {
            "slot_id": shared["id"], "class_group_id": gid,
            "booked_by_pj_id": cli.me["id"]}).status_code

    t1 = threading.Thread(target=book, args=("b", pj_b, g_b["id"]))
    t2 = threading.Thread(target=book, args=("c", pj_c, g_c["id"]))
    t1.start(); t2.start(); t1.join(); t2.join()
    winners = [k for k, v in results.items() if v == 200]
    check("3", "Race condition: hanya 1 PJ menang per slot",
          len(winners) == 1, f"status={results}")

    # Pembatalan melepas slot kembali AVAILABLE.
    active = admin.get("war_bookings", booking_status="eq.ACTIVE",
                       slot_id=f"eq.{shared['id']}")
    if active:
        bid = active[0]["id"]
        pj = api["bagus.wijaya@pnup.ac.id"] if winners == ["b"] else api["hendra.kusuma@pnup.ac.id"]
        pj.patch(f"/rest/v1/war_bookings?id=eq.{bid}",
                 {"booking_status": "CANCELLED", "cancel_reason": "uji"})
        st = admin.get("mentor_slots", select="status", id=f"eq.{shared['id']}")[0]["status"]
        check("3", "Pembatalan melepas slot (AVAILABLE)", st == "AVAILABLE", f"slot={st}")

    # Batas 3 slot/pementor/pekan: isi pekan target sampai 3, lalu tolak yang ke-4.
    mentor1 = api["pementor.ikhwan1@pnup.ac.id"]
    d = S.next_weekday(2)                       # Rabu pekan ini
    existing = [s for s in admin.get("mentor_slots", mentor_id=f"eq.{mentor1.me['id']}")
                if date.fromisoformat(s["schedule_date"]).isocalendar()[:2]
                == d.isocalendar()[:2]]
    used_numbers = {s["slot_number"] for s in existing}
    for n in (1, 2, 3):
        if len(existing) >= 3:
            break
        num = next(x for x in (1, 2, 3) if x not in used_numbers)
        rr = mentor1.post("/rest/v1/mentor_slots", {
            "mentor_id": mentor1.me["id"], "slot_number": num, "gender": "IKHWAN",
            "schedule_date": d.isoformat(), "start_time": f"{18+n:02d}:00",
            "end_time": f"{18+n:02d}:45", "is_subuh_session": False})
        if rr.status_code == 200:
            used_numbers.add(num)
            existing.append(rr.json()[0])
    r = mentor1.post("/rest/v1/mentor_slots", {
        "mentor_id": mentor1.me["id"], "slot_number": 1, "gender": "IKHWAN",
        "schedule_date": d.isoformat(), "start_time": "22:00", "end_time": "22:30",
        "is_subuh_session": False})
    check("3", f"Pementor ditolak saat pekan penuh ({len(existing)} slot)",
          r.status_code >= 400 and "Maksimal tiga slot" in r.text,
          f"{r.status_code} {r.text[:100]}")
    return {"slot_ikh": slot_ikh["id"], "slot_akh": slot_akh["id"],
            "g_a_ikh": g_a_ikh["id"], "g_a_akh": g_a_akh["id"]}


# --------------------------------------------------------------------------- #
def phase4(api: dict[str, Api], org: dict, p3: dict):
    print("\n== FASE 4 — Belajar, hafalan video, auto-deletion ==")
    admin = api[S.ADMIN[0]]
    mentor = api["pementor.ikhwan1@pnup.ac.id"]
    dimas = api["dimas.saputra@pnup.ac.id"]           # mahasiswa A-3A Ikhwan
    gid = p3["g_a_ikh"]

    # Materi + tugas oleh Pementor.
    r = mentor.post("/rest/v1/learning_materials", {
        "class_group_id": gid, "mentor_id": mentor.me["id"], "meeting_number": 1,
        "title": "Hukum Nun Sukun", "content_text": "Idgham, iqlab, ikhfa, izhar."})
    mat_ok = r.status_code == 200
    r = mentor.post("/rest/v1/assignments", {
        "class_group_id": gid, "mentor_id": mentor.me["id"],
        "title": "Rangkuman Tajwid", "instructions": "Ringkas hukum nun sukun.",
        "due_date": "2026-12-31T23:59:00Z"})
    asg_ok = r.status_code == 200
    asg_id = r.json()[0]["id"] if asg_ok else None
    check("4", "Pementor unggah materi & buat tugas", mat_ok and asg_ok)

    # Presensi.
    r = mentor.post("/rest/v1/attendance_sessions", {
        "class_group_id": gid, "mentor_id": mentor.me["id"], "meeting_number": 1,
        "session_date": date.today().isoformat(), "topic": "Nun Sukun"})
    sess_ok = r.status_code == 200
    sess_id = r.json()[0]["id"] if sess_ok else None
    if sess_ok:
        r = mentor.post("/rest/v1/attendance_records", {
            "session_id": sess_id, "student_id": dimas.me["id"], "status": "HADIR"})
        sess_ok = r.status_code == 200
    check("4", "Pementor catat presensi (HADIR)", sess_ok)

    # Tugas dikumpulkan mahasiswa lalu dinilai.
    sub_ok = False
    if asg_id:
        r = dimas.post("/rest/v1/assignment_submissions", {
            "assignment_id": asg_id, "student_id": dimas.me["id"],
            "summary_text": "Rangkuman nun sukun.", "file_storage_url": "http://x/f.pdf"})
        sub_ok = r.status_code == 200
        if sub_ok:
            sid = r.json()[0]["id"]
            r = mentor.patch(f"/rest/v1/assignment_submissions?id=eq.{sid}",
                             {"score": 88, "mentor_feedback": "Bagus"})
            sub_ok = r.status_code == 200 and r.json()[0]["score"] == 88
    check("4", "Tugas dikumpulkan lalu dinilai Pementor", sub_ok)

    # Setoran hafalan: 1 surah acak dari 25 wajib.
    surah = random.choice(org["surahs"])
    up = dimas.upload("hafalan", f"u{dimas.me['id']}/s{surah['id']}.mp4")
    up_ok = up.status_code == 200
    r = dimas.post("/rest/v1/memorization_checklists", {
        "student_id": dimas.me["id"], "surah_id": surah["id"],
        "video_storage_path": f"u{dimas.me['id']}/s{surah['id']}.mp4",
        "video_storage_url": "http://x/v.mp4"})
    submit_ok = r.status_code == 200
    mem = r.json()[0] if submit_ok else {}
    check("4", f"Mahasiswa setor surah {surah['surah_name_latin']} (video)",
          up_ok and submit_ok and mem.get("status") == "MENUNGGU_REVIEW",
          f"status={mem.get('status')}")

    # Setoran ganda saat masih menunggu review ditolak.
    r = dimas.post("/rest/v1/memorization_checklists", {
        "student_id": dimas.me["id"], "surah_id": org["surahs"][1]["id"],
        "video_storage_path": "u/x/s.mp4", "video_storage_url": "http://x/v.mp4"})
    check("4", "Setoran kedua ditolak selama menunggu review",
          r.status_code >= 400 and "menunggu review" in r.text, f"{r.status_code}")

    # Tanpa video ditolak.
    r = dimas.post("/rest/v1/memorization_checklists", {
        "student_id": dimas.me["id"], "surah_id": org["surahs"][2]["id"]})
    check("4", "Setoran tanpa video ditolak",
          r.status_code >= 400 and "video" in r.text.lower(), f"{r.status_code}")

    # Pementor menyetujui -> LULUS, video terhapus otomatis.
    vid_path = f"hafalan/u{dimas.me['id']}/s{surah['id']}.mp4"
    keys_before = {o["key"] for o in admin.objects("hafalan")}
    had_video = vid_path in keys_before
    r = mentor.patch(f"/rest/v1/memorization_checklists?id=eq.{mem['id']}",
                     {"is_passed": True, "mentor_score": 92, "mentor_notes": "Tartil"})
    ok = r.status_code == 200 and r.json()[0]["status"] == "LULUS"
    deleted = r.json()[0].get("_deleted_video") if ok else None
    keys_after = {o["key"] for o in admin.objects("hafalan")}
    check("4", "Pementor setujui -> LULUS", ok, f"status={r.json()[0].get('status') if ok else '-'}")
    check("4", "Video lama terhapus otomatis saat disetujui",
          had_video and deleted and vid_path not in keys_after, f"deleted={deleted}")

    # Surah berikutnya kini terbuka (boleh disetor).
    nxt = next(s for s in org["surahs"] if s["id"] != surah["id"])
    dimas.upload("hafalan", f"u{dimas.me['id']}/s{nxt['id']}.mp4")
    r = dimas.post("/rest/v1/memorization_checklists", {
        "student_id": dimas.me["id"], "surah_id": nxt["id"],
        "video_storage_path": f"u{dimas.me['id']}/s{nxt['id']}.mp4",
        "video_storage_url": "http://x/v.mp4"})
    check("4", "Surah berikutnya terbuka untuk setoran", r.status_code == 200,
          f"{r.status_code}")

    # Mahasiswa tidak boleh menyetujui setorannya sendiri.
    if r.status_code == 200:
        mid = r.json()[0]["id"]
        rr = dimas.patch(f"/rest/v1/memorization_checklists?id=eq.{mid}", {"is_passed": True})
        check("4", "Mahasiswa dilarang menyetujui setoran sendiri", rr.status_code >= 400,
              f"{rr.status_code}")
        mentor.patch(f"/rest/v1/memorization_checklists?id=eq.{mid}",
                     {"is_passed": True, "mentor_score": 85})
    return {"asg_id": asg_id}


# --------------------------------------------------------------------------- #
def phase5(api: dict[str, Api], org: dict):
    print("\n== FASE 5 — Agregasi nilai 20% & RBAC ==")
    a, b, admin = api["dosen.a@pnup.ac.id"], api["dosen.b@pnup.ac.id"], api[S.ADMIN[0]]
    mentor = api["pementor.ikhwan1@pnup.ac.id"]

    r = mentor.post("/rest/v1/rpc/recompute_final_grades", {})
    check("5", "Pementor hitung ulang nilai kelompoknya", r.status_code == 200,
          f"{len(r.json()) if r.status_code == 200 else r.text[:100]}")
    grades = r.json() if r.status_code == 200 else []
    dimas_grade = next((g for g in grades
                        if g["student_id"] == api["dimas.saputra@pnup.ac.id"].me["id"]), None)
    if dimas_grade:
        w = S.WEIGHTS
        expect = round(dimas_grade["system_recommended_score"]
                       * w["mentoring_siakad_percentage"] / 100, 2)
        check("5", "Kontribusi SIAKAD = 20% dari nilai mentoring",
              abs(dimas_grade["siakad_20pct_contribution"] - expect) < 0.02,
              f"sistem={dimas_grade['system_recommended_score']} "
              f"siakad={dimas_grade['siakad_20pct_contribution']}")
        print("  Nilai Dimas:", json.dumps({
            "presensi": dimas_grade["attendance_pct"],
            "tugas": dimas_grade["avg_assignment_score"],
            "hafalan_selesai": dimas_grade["mandatory_surah_completed"],
            "nilai_sistem": dimas_grade["system_recommended_score"],
            "kontribusi_20": dimas_grade["siakad_20pct_contribution"],
        }, ensure_ascii=False))
    else:
        check("5", "Kontribusi SIAKAD 20%", False, "nilai Dimas tidak ditemukan")

    # List Pementoring per dosen.
    lp_a = a.get("rpc/list_pementoring")
    lp_b = b.get("rpc/list_pementoring")
    check("5", "List Pementoring Dosen A = 8 baris (4 kelas × 2)",
          len(lp_a) == 8, f"{len(lp_a)}")
    check("5", "List Pementoring Dosen B = 8 baris",
          len(lp_b) == 8, f"{len(lp_b)}")
    check("5", "Rekap A hanya kelas Jurusan A",
          all(r["class_code"].startswith("A-") for r in lp_a))
    check("5", "Rekap B hanya kelas Jurusan B",
          all(r["class_code"].startswith("B-") for r in lp_b))

    # RBAC lintas jurusan.
    ids_b = {c["id"] for c in org["classes"] if c["class_code"] in S.JUR["B"]}
    g_b = next(g for g in org["groups"] if g["class_id"] in ids_b)
    r = a.post("/rest/v1/rpc/recompute_final_grades", {"group_id": g_b["id"]})
    check("5", "Dosen A diblokir menilai kelompok Jurusan B", r.status_code == 403,
          f"{r.status_code}")

    # RBAC lintas gender/kelompok: PJ A-3A Ikhwan menilai kelompok Akhwat.
    pj_ikh = api["rizky.pratama@pnup.ac.id"]
    g_a_akh = next(g for g in org["groups"]
                   if g["class_id"] == org["classes"][0]["id"] and g["gender"] == "AKHWAT")
    r = pj_ikh.post("/rest/v1/rpc/recompute_final_grades", {"group_id": g_a_akh["id"]})
    check("5", "PJ diblokir menilai kelompok lain", r.status_code == 403, f"{r.status_code}")

    # Pelanggaran hak akses PJ: memesan slot kelompok lain.
    pj_b = api["bagus.wijaya@pnup.ac.id"]
    g_a_ikh = next(g for g in org["groups"]
                   if g["class_id"] == org["classes"][0]["id"] and g["gender"] == "IKHWAN")
    free = next((s for s in org["slots"] if s["status"] == "AVAILABLE"
                 and s["gender"] == "IKHWAN"), None)
    if free:
        r = pj_b.post("/rest/v1/war_bookings", {
            "slot_id": free["id"], "class_group_id": g_a_ikh["id"],
            "booked_by_pj_id": pj_b.me["id"]})
        check("5", "PJ diblokir memesan slot kelompok lain", r.status_code == 403,
              f"{r.status_code} {r.text[:80]}")

    # Mahasiswa tidak bisa membaca nilai mahasiswa lain.
    dimas = api["dimas.saputra@pnup.ac.id"]
    other = admin.get("users", select="id", email="eq.muhammad.alwan@pnup.ac.id")[0]["id"]
    rows = dimas.get("student_final_grades", student_id=f"eq.{other}")
    check("5", "Mahasiswa tidak melihat nilai mahasiswa lain", rows == [], f"{len(rows)} baris")

    # Pementor tidak boleh membaca whitelist dosen (bukan kelasnya).
    mentor = api["pementor.ikhwan1@pnup.ac.id"]
    ids_a = {c["id"] for c in org["classes"] if c["class_code"] in S.JUR["A"]}
    wl_mentor = mentor.get("nim_whitelists")
    check("5", "Pementor hanya lihat whitelist kelompoknya",
          all(w["assigned_group_id"] in [g["id"] for g in org["groups"]
                                         if g["active_mentor_id"] == mentor.me["id"]]
              for w in wl_mentor), f"{len(wl_mentor)} baris")


# --------------------------------------------------------------------------- #
def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--base", default="http://127.0.0.1:8099")
    args = ap.parse_args()

    emails = [S.ADMIN[0], "dosen.a@pnup.ac.id", "dosen.b@pnup.ac.id",
              "pementor.ikhwan1@pnup.ac.id", "pementor.ikhwan2@pnup.ac.id",
              "pementor.akhwat1@pnup.ac.id", "pementor.akhwat2@pnup.ac.id"]
    emails += [s[5] for s in S.STUDENTS]
    api = {e: Api(args.base, e) for e in emails}
    for a in api.values():
        a.login()

    org = phase1(api)
    phase2(api, org)
    p3 = phase3(api, org)
    phase4(api, org, p3)
    phase5(api, org)

    total = len(RESULTS)
    passed = sum(1 for r in RESULTS if r["pass"])
    print(f"\n=== HASIL: {passed}/{total} PASS ===")
    (OUT / "results.json").write_text(
        json.dumps({"summary": {"passed": passed, "total": total, "results": RESULTS}},
                   indent=2, ensure_ascii=False), encoding="utf-8")
    write_report(passed, total)


def write_report(passed: int, total: int):
    by_phase: dict[str, list] = {}
    for r in RESULTS:
        by_phase.setdefault(r["phase"], []).append(r)
    lines = ["# Laporan Simulasi QURANOVA", "",
             f"**Hasil: {passed}/{total} pemeriksaan PASS**", ""]
    titles = {"1": "Provisioning akun & whitelist",
              "2": "Registrasi, verifikasi dosen, penolakan NIM",
              "3": "War booking & atomic locking",
              "4": "Belajar, hafalan video, auto-deletion",
              "5": "Agregasi nilai 20% & RBAC"}
    for ph in sorted(by_phase):
        rows = by_phase[ph]
        ok = sum(1 for r in rows if r["pass"])
        lines.append(f"## Fase {ph} — {titles.get(ph, '')} ({ok}/{len(rows)})")
        lines.append("")
        lines.append("| Hasil | Pemeriksaan | Detail |")
        lines.append("|---|---|---|")
        for r in rows:
            lines.append(f"| {'✅' if r['pass'] else '❌'} | {r['test']} | "
                         f"{r['detail'].replace('|', '/')} |")
        lines.append("")
    (OUT / "REPORT.md").write_text("\n".join(lines), encoding="utf-8")
    print(f"Laporan: {OUT / 'REPORT.md'}")


if __name__ == "__main__":
    main()
