"""Dosen screens."""
from tokens import C
from svgkit import (Frame, text, para, rect, card, card0, divider, page_head,
                    section, mini_stats, progress, button, tabs, pill_at,
                    dist_bars, score_bar, icon, measure)
from screens_common import note, list_row, row_divider, pill_w
import data as D

ALL = D.PROGRESS
BELOW = [p for p in ALL if p.score < 60]
BELUM_SYARAT = [p for p in ALL if p.surahPassed < 20]


def ringkasan(f):
    avg = sum(p.score for p in ALL) / len(ALL)
    avg_hadir = sum(p.attendancePct for p in ALL) / len(ALL)
    avg_haf = sum(p.hafalanPct for p in ALL) / len(ALL)
    letters = []
    for l in ["A", "A-", "B+", "B", "B-", "C+", "C", "D", "E"]:
        n = len([p for p in ALL if p.letter == l])
        if n:
            letters.append((l, n))

    page_head(f, "Ringkasan kelas",
              f"{D.CLASS.code} · {len(ALL)} mahasiswa · Pertemuan 7 dari 16")
    f.gap(8)
    para(f, f"{len(BELOW)} mahasiswa di bawah 60; {len(BELUM_SYARAT)} belum memenuhi syarat "
            f"hafalan nilai A (20 surah).", 13, 19, C["text"])
    f.gap(14)
    button(f, "Tinjau rekap nilai")
    f.gap(14)
    mini_stats(f, [("Rata-rata", D.fmt1(avg)), ("Hadir", f"{D.fmt0(avg_hadir)}%"),
                   ("Hafalan", f"{D.fmt0(avg_haf)}%")])

    section(f, "Sebaran nilai rekomendasi")

    def dist(inner):
        dist_bars(inner, letters)
        inner.gap(10)
        para(inner, "Huruf dihitung dari bobot v1: kehadiran 15, tugas 20, kuis 20, "
                    "hafalan 30, mentoring 15.", 11, 16, C["faint"])
    card(f, dist)

    section(f, "Kelompok")
    for g in D.GROUPS:
        members = [p for p in ALL if p.student.gender == g.gender]

        def group(inner, g=g, members=members):
            m, _ = text(inner.x, inner.y, g.name, 16, 22, C["text"])
            inner.add(m)
            m, _ = text(inner.x, inner.y + 24, f"{g.mentor} · PJ {g.pj}", 12, 16, C["muted"])
            inner.add(m)
            m, _ = text(inner.x + inner.w, inner.y, D.fmt1(sum(p.score for p in members) / len(members)),
                        16, 22, C["text"], mono=True, anchor="end")
            inner.add(m)
            m, _ = text(inner.x + inner.w, inner.y + 25, f"{len(members)} mahasiswa", 11, 15,
                        C["muted"], anchor="end")
            inner.add(m)
            inner.y += 46
        card(f, group)
        f.gap(10)

    section(f, "Aktivitas Pementor")

    def act(inner):
        rows = [
            ("Ust. Fadhil Ramadhan", "Ikhwan 1 · Presensi pertemuan 7 belum diisi", "Belum", "warning"),
            ("Usth. Nurul Aisyah", "Akhwat 1 · 3 setoran hafalan menunggu verifikasi", "Menunggu", "neutral"),
            ("Usth. Nurul Aisyah", "Akhwat 1 · Nilai mentoring 12 mahasiswa terisi", "Selesai", "positive"),
        ]
        for i, (name, meta, pill, tone) in enumerate(rows):
            if i:
                row_divider(inner)

            def row(r, name=name, meta=meta, pill=pill, tone=tone):
                m, _ = text(r.x, r.y, name, 13, 18, C["text"])
                r.add(m)
                m, _ = text(r.x, r.y + 20, meta, 11, 15, C["muted"])
                r.add(m)
                w = pill_w(pill)
                pill_at(r, r.x + r.w - w, r.y + 5, pill, tone)
                r.y += 40
            list_row(inner, row, pad_v=11)
    card0(f, act)

    section(f, "Kuis latihan", action="Bank soal")

    def kuis(inner):
        for i, q in enumerate(D.QUIZZES):
            if i:
                inner.gap(10)
                divider(inner)
                inner.gap(10)
            m, _ = text(inner.x, inner.y, q.title, 14, 20, C["text"])
            inner.add(m)
            m, _ = text(inner.x, inner.y + 22, f"{q.window} · {q.questions} soal", 11, 15,
                        C["muted"])
            inner.add(m)
            label = "Selesai" if i == 0 else "Terjadwal"
            w = pill_w(label)
            pill_at(inner, inner.x + inner.w - w, inner.y + 3, label,
                    "positive" if i == 0 else "neutral")
            inner.y += 40
    card(f, kuis)


def nilai(f):
    avg = sum(p.score for p in ALL) / len(ALL)
    hi = max(p.score for p in ALL)
    lo = min(p.score for p in ALL)
    page_head(f, "Rekap nilai", f"{len(ALL)} mahasiswa · bobot v1 · 15/20/20/30/15")
    f.gap(8)
    para(f, f"{len(BELOW)} mahasiswa di bawah 60. 0 dari {len(ALL)} nilai sudah disahkan.",
         13, 19, C["text"])
    f.gap(14)
    mini_stats(f, [("Rata-rata", D.fmt1(avg)), ("Tertinggi", D.fmt1(hi)),
                   ("Terendah", D.fmt1(lo))])
    f.gap(16)
    tabs(f, ["Semua", "Ikhwan", "Akhwat"], "Semua")
    f.gap(4)

    def rows(inner):
        for i, p in enumerate(sorted(ALL, key=lambda x: -x.score)):
            if i:
                row_divider(inner)

            def row(r, p=p):
                m, _ = text(r.x, r.y, p.student.name, 13, 18, C["text"], maxlines=1)
                r.add(m)
                m, _ = text(r.x, r.y + 19,
                            f"{p.student.nim} · {p.hadir}/{p.meetingsHeld} hadir · "
                            f"{p.surahPassed}/25 surah", 10, 14, C["muted"], maxlines=1)
                r.add(m)
                pw = pill_w("Draf")
                m, _ = text(r.x + r.w - pw - 8, r.y + 1, D.fmt1(p.score), 13, 18,
                            C["text"], mono=True, anchor="end")
                r.add(m)
                m, _ = text(r.x + r.w - pw - 40, r.y + 2, p.letter, 12, 17,
                            C["negInk"] if p.score < 60 else C["text"], anchor="end")
                r.add(m)
                pill_at(r, r.x + r.w - pw, r.y, "Draf", "neutral")
                r.y += 38
            list_row(inner, row, pad_v=10)
    card0(f, rows)

    f.gap(14)
    button(f, f"Sahkan {len(ALL)} nilai")
    note(f, "Pengesahan menetapkan nilai akhir. Setelah sah, nilai tidak dapat diubah "
            "Pementor.", 8)


def soal(f):
    active = len([q for q in D.QUESTION_BANK if q[2]])
    page_head(f, "Bank soal", f"{len(D.QUESTION_BANK)} soal · {active} aktif")
    f.gap(8)
    para(f, "Topik terbanyak: Tajwid (3 soal). Kuis disusun dari soal aktif lalu "
            "dikoreksi otomatis.", 13, 19, C["text"])
    f.gap(14)

    def dist(inner):
        dist_bars(inner, D.TOPICS)
    card(f, dist)

    section(f, "Kuis")

    def kuis(inner):
        for i, q in enumerate(D.QUIZZES):
            if i:
                row_divider(inner)

            def row(r, i=i, q=q):
                m, _ = text(r.x, r.y, q.title, 14, 19, C["text"])
                r.add(m)
                m, _ = text(r.x, r.y + 21, f"{q.window} · {q.duration} menit · satu kali",
                            11, 15, C["muted"])
                r.add(m)
                label = "Selesai" if i == 0 else "Terjadwal"
                w = pill_w(label)
                pill_at(r, r.x + r.w - w, r.y + 5, label, "positive" if i == 0 else "neutral")
                r.y += 40
            list_row(inner, row, pad_v=11)
    card0(f, kuis)

    f.gap(18)
    tabs(f, ["Semua", "Tajwid", "Sirah", "Fikih"], "Semua")
    f.gap(6)

    def questions(inner):
        for i, (topic, question, is_active, answer) in enumerate(D.QUESTION_BANK):
            if i:
                row_divider(inner)

            def row(r, topic=topic, question=question, is_active=is_active, answer=answer):
                m, _ = text(r.x, r.y, topic, 11, 15, C["muted"])
                r.add(m)
                m, _ = text(r.x, r.y + 18, question, 13, 18, C["text"],
                            width=r.w - 64, maxlines=2)
                r.add(m)
                m, _ = text(r.x + r.w, r.y, f"Kunci {answer}", 11, 15, C["text"],
                            mono=True, anchor="end")
                r.add(m)
                label = "Aktif" if is_active else "Nonaktif"
                w = pill_w(label)
                pill_at(r, r.x + r.w - w, r.y + 21, label, "neutral" if is_active else "negative")
                r.y += 46
            list_row(inner, row, pad_v=11)
    card0(f, questions)
    note(f, "Soal nonaktif tidak dipakai saat menyusun kuis baru.")
