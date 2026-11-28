"""Sample data mirrored from the app so the Figma frames carry the same figures."""
from types import SimpleNamespace as NS


def fmt1(v):
    return f"{v:.1f}".replace(".", ",")


def fmt0(v):
    return f"{v:.0f}"


def letter_for(s):
    if s >= 85: return "A"
    if s >= 80: return "A-"
    if s >= 75: return "B+"
    if s >= 70: return "B"
    if s >= 65: return "B-"
    if s >= 60: return "C+"
    if s >= 55: return "C"
    if s >= 45: return "D"
    return "E"


CLASS = NS(
    code="AGI101-TI1A", name="Agama Islam 1", year="2026/2027 Ganjil",
    dosen="Dr. Iin Karmila Yusri, S.ST., M.Eng., Ph.D.",
)

WEIGHTS = NS(attendance=15, assignment=20, quiz=20, memorization=30, mentor=15)


def _ikhwan(i, nim, name, pj=False):
    return NS(id=f"i-{i}", nim=nim, name=name, gender="Ikhwan", group="Ikhwan 1", pj=pj)


def _akhwat(i, nim, name, pj=False):
    return NS(id=f"a-{i}", nim=nim, name=name, gender="Akhwat", group="Akhwat 1", pj=pj)


STUDENTS = [
    _ikhwan(1, "47124079", "Muhammad Alwan Muammar", pj=True),
    _ikhwan(2, "47124089", "Muhammad Hamzah"),
    _ikhwan(3, "47124091", "Ahmad Fauzan"),
    _ikhwan(4, "47124092", "Rizky Pratama"),
    _ikhwan(5, "47124093", "Fadhil Akbar"),
    _ikhwan(6, "47124094", "Ilham Maulana"),
    _ikhwan(7, "47124095", "Yusuf Ramadhan"),
    _ikhwan(8, "47124096", "Farhan Abdillah"),
    _ikhwan(9, "47124097", "Zaid Alfarizi"),
    _ikhwan(10, "47124098", "Arif Hidayat"),
    _ikhwan(11, "47124099", "Naufal Hakim"),
    _ikhwan(12, "47124100", "Syahrul Gunawan"),
    _akhwat(1, "47124080", "Anastasyah Anjeli", pj=True),
    _akhwat(2, "47124084", "Rafaella Nova Paramma"),
    _akhwat(3, "47124101", "Nurhaliza Salsabila"),
    _akhwat(4, "47124102", "Aisyah Putri"),
    _akhwat(5, "47124103", "Siti Rahmah"),
    _akhwat(6, "47124104", "Zahra Amelia"),
    _akhwat(7, "47124105", "Fatimah Azzahra"),
    _akhwat(8, "47124106", "Nabila Syafira"),
    _akhwat(9, "47124107", "Dewi Anggraini"),
    _akhwat(10, "47124108", "Intan Permata"),
    _akhwat(11, "47124109", "Salma Haniyah"),
    _akhwat(12, "47124110", "Khusnul Khatimah"),
]

DEMO = next(s for s in STUDENTS if s.nim == "47124084")
MENTOR_AKHWAT = "Usth. Nurul Aisyah"
MENTOR_IKHWAN = "Ust. Fadhil Ramadhan"
PJ_AKHWAT = "Anastasyah Anjeli"


def attendance(hadir, izin=0, sakit=0, alpa=0):
    out = ["hadir"] * hadir + ["izin"] * izin + ["sakit"] * sakit + ["alpa"] * alpa
    return (out + ["belum"] * 16)[:16]


def progress(student, hadir, izin, sakit, alpa, tugas_done, avg_assignment,
             quiz_done, avg_quiz, surah, mentor_score):
    att = attendance(hadir, izin, sakit, alpa)
    held = max(len([k for k in att if k != "belum"]), 1)
    pct = hadir * 100.0 / held
    haf = surah * 100.0 / 25.0
    score = (pct * WEIGHTS.attendance / 100 + avg_assignment * WEIGHTS.assignment / 100 +
             avg_quiz * WEIGHTS.quiz / 100 + haf * WEIGHTS.memorization / 100 +
             mentor_score * WEIGHTS.mentor / 100)
    return NS(student=student, attendance=att, hadir=hadir, meetingsHeld=held,
              attendancePct=pct, tugasDone=tugas_done, tugasTotal=3,
              avgAssignment=avg_assignment, quizDone=quiz_done, avgQuiz=avg_quiz,
              surahPassed=surah, avgHafalan=haf, mentorScore=mentor_score,
              hafalanPct=haf, score=score, letter=letter_for(score))


AKHWAT_SEEDS = [
    (7, 0, 0, 0, 3, 90.0, 2, 88.0, 16, 90.0),
    (6, 1, 0, 0, 2, 86.5, 1, 80.0, 11, 85.0),
    (5, 1, 0, 1, 1, 70.0, 1, 72.0, 8, 78.0),
    (6, 1, 0, 0, 2, 82.0, 1, 76.0, 12, 84.0),
    (7, 0, 0, 0, 3, 88.0, 2, 84.0, 15, 88.0),
    (4, 2, 1, 0, 1, 65.0, 0, 0.0, 5, 70.0),
    (6, 0, 0, 1, 2, 84.0, 1, 80.0, 10, 82.0),
    (7, 0, 0, 0, 2, 78.0, 2, 86.0, 13, 85.0),
    (5, 1, 1, 0, 2, 80.0, 1, 78.0, 9, 80.0),
    (6, 1, 0, 0, 3, 86.0, 2, 82.0, 14, 86.0),
    (5, 0, 0, 2, 1, 68.0, 1, 70.0, 7, 75.0),
    (7, 0, 0, 0, 3, 92.0, 2, 90.0, 17, 90.0),
]


def _ikhwan_seed(i):
    izin = 1 if i % 5 == 0 else 0
    alpa = 1 if i % 7 == 6 else 0
    hadir = 7 - (2 if i % 4 == 3 else 0) - izin - alpa
    return (hadir, izin, 0, alpa, 3 - i % 3, float(70 + (i * 3) % 25),
            2 - (1 if i % 3 == 0 else 0), float(68 + (i * 5) % 30),
            6 + (i * 2) % 14, float(75 + (i * 2) % 18))


PROGRESS = [progress(STUDENTS[i], *_ikhwan_seed(i)) for i in range(12)]
PROGRESS += [progress(STUDENTS[12 + i], *seed) for i, seed in enumerate(AKHWAT_SEEDS)]
AKHWAT = [p for p in PROGRESS if p.student.gender == "Akhwat"]
DEMO_P = next(p for p in PROGRESS if p.student.id == DEMO.id)

SURAHS = [
    (90, "Al-Balad", "البلد", 20), (91, "Asy-Syams", "الشمس", 15),
    (92, "Al-Lail", "الليل", 21), (93, "Ad-Dhuha", "الضحى", 11),
    (94, "Asy-Syarh", "الشرح", 8), (95, "At-Tin", "التين", 8),
    (96, "Al-'Alaq", "العلق", 19), (97, "Al-Qadr", "القدر", 5),
    (98, "Al-Bayyinah", "البينة", 8), (99, "Az-Zalzalah", "الزلزلة", 8),
    (100, "Al-'Adiyat", "العاديات", 11), (101, "Al-Qari'ah", "القارعة", 11),
    (102, "At-Takatsur", "التكاثر", 8), (103, "Al-'Ashr", "العصر", 3),
    (104, "Al-Humazah", "الهمزة", 9), (105, "Al-Fil", "الفيل", 5),
    (106, "Quraisy", "قريش", 4), (107, "Al-Ma'un", "الماعون", 7),
    (108, "Al-Kautsar", "الكوثر", 3), (109, "Al-Kafirun", "الكافرون", 6),
    (110, "An-Nashr", "النصر", 3), (111, "Al-Lahab", "المسد", 5),
    (112, "Al-Ikhlas", "الإخلاص", 4), (113, "Al-Falaq", "الفلق", 5),
    (114, "An-Nas", "الناس", 6),
]

MATERIALS = [
    (4, "Adab Tilawah", "Adab sebelum dan saat membaca Al-Qur'an.", "21 Okt 2026", "adab-tilawah.pdf"),
    (5, "Makhraj & Sifat Huruf", "Latihan makhraj huruf hijaiyah.", "28 Okt 2026", "makhraj-huruf.pdf"),
    (6, "Sirah: Periode Makkah", "Dakwah Rasulullah saw. sebelum hijrah.", "4 Nov 2026", "sirah-makkah.pdf"),
    (7, "Hukum Nun Sukun", "Idgham, iqlab, ikhfa, dan izhar.", "11 Nov 2026", "nun-sukun.pdf"),
    (8, "Akhlak: Birrul Walidain", "Berbakti kepada orang tua.", "18 Nov 2026", "birrul-walidain.pdf"),
]

ASSIGNMENTS = [
    NS(title="Rangkuman Adab Tilawah", meeting=4, due="25 Okt 2026, 23.59", dueNote="Selesai",
       submitted=True, version=2, score=86.0,
       feedback="Rapi dan lengkap. Tambahkan rujukan hadis pada bagian adab mendengarkan."),
    NS(title="Rangkuman Sirah: Periode Makkah", meeting=6, due="15 Nov 2026, 23.59", dueNote="Terlambat",
       submitted=True, version=1, score=87.0,
       feedback="Isi baik. Perbaiki penulisan tahun dan urutan peristiwa."),
    NS(title="Rangkuman Tajwid: Nun Sukun", meeting=7, due="22 Nov 2026, 23.59", dueNote="4 hari lagi",
       submitted=False, version=0, score=None, feedback=None),
    NS(title="Rangkuman Akhlak: Birrul Walidain", meeting=8, due="29 Nov 2026, 23.59", dueNote="11 hari lagi",
       submitted=False, version=0, score=None, feedback=None),
]

QUIZZES = [
    NS(title="Kuis Tajwid — Hukum Nun Sukun", window="17–21 Nov 2026", duration=15,
       done=True, score=80.0, questions=5),
    NS(title="Kuis Sirah — Periode Makkah", window="24–28 Nov 2026", duration=20,
       done=False, score=None, questions=5),
]

SLOTS = [
    NS(id="s-1", mentor=MENTOR_AKHWAT, day="Senin", date="23 Nov 2026", time="07.00–08.30", subuh=True, taken=None),
    NS(id="s-2", mentor=MENTOR_AKHWAT, day="Selasa", date="24 Nov 2026", time="16.00–17.30", subuh=False, taken=None),
    NS(id="s-3", mentor=MENTOR_AKHWAT, day="Rabu", date="25 Nov 2026", time="19.30–21.00", subuh=False, taken="TI 1B · Akhwat"),
    NS(id="s-4", mentor=MENTOR_IKHWAN, day="Senin", date="23 Nov 2026", time="16.00–17.30", subuh=False, taken=None),
    NS(id="s-5", mentor=MENTOR_IKHWAN, day="Kamis", date="26 Nov 2026", time="07.00–08.30", subuh=True, taken=None),
    NS(id="s-6", mentor=MENTOR_IKHWAN, day="Jumat", date="27 Nov 2026", time="16.00–17.30", subuh=False, taken="TI 1C · Ikhwan"),
]

BOOKINGS = [
    NS(mentor=MENTOR_AKHWAT, date="27 Okt 2026", time="07.00–08.30", status="Selesai", note="Pertemuan ke-5"),
    NS(mentor=MENTOR_AKHWAT, date="10 Nov 2026", time="16.00–17.30", status="Selesai", note="Pertemuan ke-7"),
    NS(mentor=MENTOR_AKHWAT, date="3 Nov 2026", time="19.30–21.00", status="Dibatalkan", note="Bentrok jadwal kelas"),
]

QUESTION_BANK = [
    ("Tajwid", "Idgham bighunnah terjadi ketika nun sukun bertemu huruf…", True, "B"),
    ("Tajwid", "Iqlab terjadi ketika nun sukun bertemu huruf…", True, "B"),
    ("Tajwid", "Panjang bacaan mad thabi'i adalah…", True, "A"),
    ("Sirah", "Peristiwa hijrah terjadi pada tahun…", True, "A"),
    ("Fikih", "Syarat sah puasa Ramadan adalah…", True, "C"),
    ("Akhlak", "Birrul walidain berarti…", True, "B"),
    ("Tauhid", "Rukun iman berjumlah…", False, "D"),
]

TOPICS = [("Tajwid", 3), ("Sirah", 1), ("Fikih", 1), ("Akhlak", 1), ("Tauhid", 1)]

WHITELIST = [(s.nim, s.name, s.gender, True, s.pj) for s in STUDENTS] + [
    ("47124111", "Muhammad Rafi Alfarizi", "Ikhwan", False, False),
    ("47124112", "Aisyah Nur Fadilah", "Akhwat", False, False),
    ("47124113", "Hafizh Arkan Nabil", "Ikhwan", False, False),
]

GROUPS = [
    NS(name="Ikhwan 1", mentor=MENTOR_IKHWAN, pj="Muhammad Alwan Muammar", gender="Ikhwan"),
    NS(name="Akhwat 1", mentor=MENTOR_AKHWAT, pj=PJ_AKHWAT, gender="Akhwat"),
]

MISSING_NAMES = ["Zahra Amelia", "Fatimah Azzahra", "Salma Haniyah"]
