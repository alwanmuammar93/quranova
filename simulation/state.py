"""QURANOVA — state organisasi simulasi (sumber tunggal).

Dipakai oleh backend FastAPI lokal, dan diekspor ke JSON + SQL agar identik
dengan migration 20261128120000_seed_simulation_org.sql.
"""

from __future__ import annotations

from datetime import date, timedelta

JUR = {"A": ["A-3A", "A-3B", "A-3C", "A-3D"], "B": ["B-3A", "B-3B", "B-3C", "B-3D"]}

DOSEN = {
    "A": ("dosen.a@pnup.ac.id", "Dr. Aisyah Nurhaliza", "DSN-A", "AKHWAT"),
    "B": ("dosen.b@pnup.ac.id", "Dr. Bahrun Naim", "DSN-B", "IKHWAN"),
}

MENTOR = {
    ("A", "IKHWAN"): ("pementor.ikhwan1@pnup.ac.id", "Ust. Hafizh Arkan", "MTR-I1"),
    ("B", "IKHWAN"): ("pementor.ikhwan2@pnup.ac.id", "Ust. Yusuf Al-Fatih", "MTR-I2"),
    ("A", "AKHWAT"): ("pementor.akhwat1@pnup.ac.id", "Usth. Zahra Amalia", "MTR-A1"),
    ("B", "AKHWAT"): ("pementor.akhwat2@pnup.ac.id", "Usth. Husna Kamila", "MTR-A2"),
}

ADMIN = ("admin.quranova@pnup.ac.id", "Admin QURANOVA", "ADM-SIM")

# nim -> (nama, kelas, gender, adalah_pj, email)
STUDENTS = [
    ("47124001", "Rizky Pratama", "A-3A", "IKHWAN", True, "rizky.pratama@pnup.ac.id"),
    ("47124002", "Nabila Putri", "A-3A", "AKHWAT", True, "nabila.putri@pnup.ac.id"),
    ("47124003", "Dimas Saputra", "A-3A", "IKHWAN", False, "dimas.saputra@pnup.ac.id"),
    ("47124011", "Farhan Hakim", "A-3B", "IKHWAN", True, "farhan.hakim@pnup.ac.id"),
    ("47124012", "Salma Azzahra", "A-3B", "AKHWAT", True, "salma.azzahra@pnup.ac.id"),
    ("47124021", "Arif Rahman", "A-3C", "IKHWAN", True, "arif.rahman@pnup.ac.id"),
    ("47124022", "Citra Lestari", "A-3C", "AKHWAT", True, "citra.lestari@pnup.ac.id"),
    ("47124089", "Muhammad Hamzah", "A-3D", "IKHWAN", True, "muhammad.hamzah@pnup.ac.id"),
    ("47124080", "Anastasyah Anjeli", "A-3D", "AKHWAT", True, "anastasyah.anjeli@pnup.ac.id"),
    ("47124079", "Muhammad Alwan Muammar", "A-3D", "IKHWAN", False, "muhammad.alwan@pnup.ac.id"),
    ("47124084", "Rafaella Nova Paramma", "A-3D", "AKHWAT", False, "rafaella.paramma@pnup.ac.id"),
    ("47224001", "Bagus Wijaya", "B-3A", "IKHWAN", True, "bagus.wijaya@pnup.ac.id"),
    ("47224002", "Dewi Anggraini", "B-3A", "AKHWAT", True, "dewi.anggraini@pnup.ac.id"),
    ("47224011", "Hendra Kusuma", "B-3B", "IKHWAN", True, "hendra.kusuma@pnup.ac.id"),
    ("47224012", "Putri Rahmawati", "B-3B", "AKHWAT", True, "putri.rahmawati@pnup.ac.id"),
    ("47224021", "Yoga Pratama", "B-3C", "IKHWAN", True, "yoga.pratama@pnup.ac.id"),
    ("47224022", "Intan Permata", "B-3C", "AKHWAT", True, "intan.permata@pnup.ac.id"),
    ("47224031", "Fikri Ramadhan", "B-3D", "IKHWAN", True, "fikri.ramadhan@pnup.ac.id"),
    ("47224032", "Maya Salsabila", "B-3D", "AKHWAT", True, "maya.salsabila@pnup.ac.id"),
]

PASSWORD = {"ADMIN": "Admin@2026", "DOSEN_A": "DosenA@2026", "DOSEN_B": "DosenB@2026",
            "PEMENTOR": "Mentor@2026", "DEFAULT": "Mhs@2026"}

SURAH = [
    (90, "Al-Balad", "البلد", 20), (91, "Asy-Syams", "الشمس", 15), (92, "Al-Lail", "الليل", 21),
    (93, "Ad-Dhuha", "الضحى", 11), (94, "Asy-Syarh", "الشرح", 8), (95, "At-Tin", "التين", 8),
    (96, "Al-'Alaq", "العلق", 19), (97, "Al-Qadr", "القدر", 5), (98, "Al-Bayyinah", "البينة", 8),
    (99, "Az-Zalzalah", "الزلزلة", 8), (100, "Al-'Adiyat", "العاديات", 11),
    (101, "Al-Qari'ah", "القارعة", 11), (102, "At-Takatsur", "التكاثر", 8),
    (103, "Al-'Ashr", "العصر", 3), (104, "Al-Humazah", "الهمزة", 9), (105, "Al-Fil", "الفيل", 5),
    (106, "Quraisy", "قريش", 4), (107, "Al-Ma'un", "الماعون", 7), (108, "Al-Kautsar", "الكوثر", 3),
    (109, "Al-Kafirun", "الكافرون", 6), (110, "An-Nashr", "النصر", 3), (111, "Al-Lahab", "المسد", 5),
    (112, "Al-Ikhlas", "الإخلاص", 4), (113, "Al-Falaq", "الفلق", 5), (114, "An-Nas", "الناس", 6),
]

WEIGHTS = {
    "weight_attendance": 15.0, "weight_assignment": 20.0, "weight_quiz": 20.0,
    "weight_memorization": 30.0, "weight_mentor_progress": 15.0,
    "min_surah_for_grade_a": 20, "mentoring_siakad_percentage": 20.0, "config_version": 1,
}


def jurusan_of(code: str) -> str:
    return "A" if code.startswith("A-") else "B"


def next_weekday(weekday: int, weeks_ahead: int = 0) -> date:
    """weekday: 1=Senin..7=Minggu; hasil selalu di masa depan."""
    today = date.today() + timedelta(days=7 * weeks_ahead)
    delta = (weekday - today.isoweekday()) % 7
    if delta == 0:
        delta = 7
    return today + timedelta(days=delta)


def build_state() -> dict:
    """Hasilkan state awal lengkap (deterministik) untuk backend simulasi."""
    users, classes, groups, whitelist, availability, slots = [], [], [], [], [], []
    surahs, weights = [], []

    uid = 0

    def add_user(email, name, nip, role, gender):
        nonlocal uid
        uid += 1
        users.append({
            "id": uid, "auth_user_id": f"00000000-0000-4000-8000-{uid:012d}",
            "email": email, "full_name": name, "nim_nip": nip, "role": role,
            "gender": gender, "phone_number": None, "is_active": True,
        })
        return uid

    add_user(*ADMIN, "ADMIN", "IKHWAN")
    dosen_id = {}
    for j, (email, name, nip, gender) in DOSEN.items():
        dosen_id[j] = add_user(email, name, nip, "DOSEN", gender)

    mentor_id = {}
    for (j, g), (email, name, nip) in MENTOR.items():
        mentor_id[(j, g)] = add_user(email, name, nip, "PEMENTOR", g)

    cid = 0
    classes_by_code = {}
    for j, codes in JUR.items():
        for code in codes:
            cid += 1
            classes_by_code[code] = cid
            classes.append({
                "id": cid, "class_code": code, "class_name": f"Agama Islam · {code}",
                "department_name": f"Jurusan {j}", "academic_year": "2026/2027",
                "dosen_id": dosen_id[j],
            })

    gid = 0
    group_by = {}
    for code, c_id in classes_by_code.items():
        for gender in ("IKHWAN", "AKHWAT"):
            gid += 1
            key = (code, gender)
            group_by[key] = gid
            groups.append({
                "id": gid, "class_id": c_id, "gender": gender,
                "group_name": f"{gender} 1", "is_combined_group": False,
                "pj_user_id": None, "active_mentor_id": mentor_id[(jurusan_of(code), gender)],
                "target_meetings": 16,
            })

    student_id = {}
    for nim, name, code, gender, is_pj, email in STUDENTS:
        sid = add_user(email, name, nim, "PJ" if is_pj else "MAHASISWA", gender)
        student_id[nim] = sid
        whitelist.append({
            "nim": nim, "student_name": name, "class_id": classes_by_code[code],
            "assigned_group_id": group_by[(code, gender)], "gender": gender,
            "is_pj_designated": is_pj, "is_registered": True,
            "registered_user_id": sid, "added_by_user_id": dosen_id[jurusan_of(code)],
            "registered_at": "2026-11-20T08:00:00Z",
        })
        if is_pj:
            next(g for g in groups if g["id"] == group_by[(code, gender)])["pj_user_id"] = sid

    # Waktu kosong kelas: Senin & Rabu malam, Jumat subuh.
    aid = 0
    for g in groups:
        for dow, st, en in ((1, "19:00", "22:00"), (3, "19:00", "22:00"), (5, "04:00", "06:00")):
            aid += 1
            availability.append({
                "id": aid, "class_group_id": g["id"], "day_of_week": dow,
                "start_time": st, "end_time": en,
            })

    # 3 slot per pementor, tersebar di 2 pekan ke depan (maks 3/pekan).
    sid_ = 0
    for (j, g), m_id in mentor_id.items():
        plan = [
            (1, next_weekday(1), "19:30", "21:00", False),   # slot pekan ini
            (2, next_weekday(3), "21:00", "22:00", False),
            (3, next_weekday(5, 1), "04:30", "05:30", True),  # pekan depan
        ]
        for num, d, st, en, subuh in plan:
            sid_ += 1
            slots.append({
                "id": sid_, "mentor_id": m_id, "slot_number": num, "gender": g,
                "schedule_date": d.isoformat(), "start_time": st, "end_time": en,
                "is_subuh_session": subuh, "status": "AVAILABLE", "lock_version": 1,
            })

    for i, (num, latin, arabic, ayah) in enumerate(SURAH, start=1):
        surahs.append({
            "id": i, "surah_number": num, "surah_name_latin": latin,
            "surah_name_arabic": arabic, "total_ayah": ayah, "is_mandatory_25": True,
        })
    weights.append({"id": 1, "is_current": True, "updated_by_admin_id": None, **WEIGHTS})

    return {
        "users": users, "classes": classes, "class_groups": groups,
        "nim_whitelists": whitelist, "class_availability": availability,
        "mentor_slots": slots, "surah_catalog": surahs, "grade_weights": weights,
        "war_bookings": [], "learning_materials": [], "assignments": [],
        "assignment_submissions": [], "attendance_sessions": [], "attendance_records": [],
        "memorization_checklists": [], "student_final_grades": [], "question_bank": [],
        "quizzes": [], "quiz_items": [], "quiz_attempts": [],
        "_meta": {"students": student_id, "classes_by_code": classes_by_code,
                  "group_by": group_by, "dosen_id": dosen_id, "mentor_id": mentor_id},
    }


def export_json(path) -> None:
    import json
    st = build_state()
    st.pop("_meta", None)
    path.write_text(json.dumps(st, indent=2, ensure_ascii=False), encoding="utf-8")
