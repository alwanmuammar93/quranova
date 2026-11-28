"""Mahasiswa screens."""
from tokens import C, CW
from svgkit import (Frame, text, para, rect, card, card0, divider, page_head,
                    section, mini_stats, progress, button, tabs, pill_at,
                    attendance_strip, score_bar, icon, measure)
from screens_common import (hero_score, note, list_row, row_divider, pill_right,
                            pill_w)
import data as D

P = D.DEMO_P


def beranda(f):
    page_head(f, "Beranda",
              "Assalamu'alaikum, Rafaella · Akhwat 1 · Pertemuan 7 dari 16")
    f.gap(8)
    para(f, "Hafalan menahan nilaimu: 11 dari 25 surah, syarat nilai A butuh 20.",
         13, 19, C["text"])
    f.gap(16)

    def task(inner):
        m, _ = text(inner.x, inner.y, "Tugas terdekat", 12, 16, C["muted"])
        inner.add(m)
        pill_right(inner, inner.y - 2, "4 hari lagi", "warning")
        inner.gap(8)
        para(inner, "Rangkuman Tajwid: Nun Sukun", 20, 26)
        inner.gap(4)
        para(inner, "Pertemuan 7 · tenggat 22 Nov 2026, 23.59", 13, 18, C["muted"])
        inner.gap(16)
        progress(inner, 2 / 3, "Terkumpul", "2 dari 3 tugas")
        inner.gap(16)
        button(inner, "Kumpulkan tugas")
    card(f, task)

    f.gap(12)
    hero_score(f, "Rekomendasi nilai", D.fmt1(P.score), P.letter,
               "Dihitung dari 5 komponen · belum disahkan Dosen",
               P.score / 100, "Batas A 85,0", f"{D.fmt1(P.score)} dari 100")

    section(f, "Kehadiran")

    def hadir(inner):
        m, _ = text(inner.x, inner.y, str(P.hadir), 24, 28, C["text"], mono=True)
        inner.add(m)
        hw = measure(str(P.hadir), 24, "Geist Mono")
        m, _ = text(inner.x + hw + 6, inner.y + 10, f"dari {P.meetingsHeld} pertemuan",
                    13, 18, C["muted"])
        inner.add(m)
        pct = f"{D.fmt0(P.attendancePct)}%"
        m, _ = text(inner.x + inner.w, inner.y + 6, pct, 13, 18, C["text"],
                    mono=True, anchor="end")
        inner.add(m)
        inner.y += 28
        inner.gap(12)
        attendance_strip(inner, P.attendance)
        inner.gap(10)
        para(inner, "Satu izin tercatat pekan ini. Presensi diisi Pementor setiap pertemuan.",
             11, 16, C["faint"])
    card(f, hadir)

    section(f, "Hafalan wajib", action="Lihat semua")

    def hafalan(inner):
        m, _ = text(inner.x, inner.y, str(P.surahPassed), 24, 28, C["text"], mono=True)
        inner.add(m)
        hw = measure(str(P.surahPassed), 24, "Geist Mono")
        m, _ = text(inner.x + hw + 6, inner.y + 10, "dari 25 surah lulus", 13, 18, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y + 6, f"{D.fmt0(P.hafalanPct)}%", 13, 18,
                    C["text"], mono=True, anchor="end")
        inner.add(m)
        inner.y += 28
        inner.gap(10)
        progress(inner, P.surahPassed / 25)
        inner.gap(10)
        para(inner, "Setoran berikutnya: Al-Qari'ah (11 ayat), Rabu 25 Nov bersama "
                    "Usth. Nurul Aisyah.", 12, 17, C["muted"])
    card(f, hafalan)

    section(f, "Kuis latihan", action="Kerjakan")

    def kuis(inner):
        for i, q in enumerate(D.QUIZZES):
            if i:
                inner.gap(10)
                divider(inner)
                inner.gap(10)
            m, _ = text(inner.x, inner.y, q.title, 14, 20, C["text"])
            inner.add(m)
            m, _ = text(inner.x, inner.y + 23, f"{q.window} · {q.duration} menit · satu kali",
                        12, 16, C["muted"])
            inner.add(m)
            if q.done:
                sc = D.fmt0(q.score)
                m, _ = text(inner.x + inner.w, inner.y + 2, sc, 16, 22, C["text"],
                            mono=True, anchor="end")
                inner.add(m)
                m, _ = text(inner.x + inner.w, inner.y + 24, "nilai", 11, 15,
                            C["muted"], anchor="end")
                inner.add(m)
            else:
                pill_right(inner, inner.y + 4, "Belum", "neutral")
            inner.y += 40
    card(f, kuis)


def belajar(f):
    page_head(f, "Materi & tugas",
              f"Agama Islam 1 · Akhwat 1 · {P.tugasDone} dari {P.tugasTotal} tugas terkumpul")
    tabs(f, ["Tugas", "Materi", "Kuis"], "Tugas")
    f.gap(14)
    for a in D.ASSIGNMENTS:
        def item(inner, a=a):
            m, _ = text(inner.x, inner.y, f"Pertemuan {a.meeting}", 11, 15, C["muted"])
            inner.add(m)
            if a.score is not None:
                pill_right(inner, inner.y - 3, f"Dinilai {D.fmt0(a.score)}", "positive")
            elif a.submitted:
                pill_right(inner, inner.y - 3, "Terkumpul", "neutral")
            else:
                pill_right(inner, inner.y - 3, a.dueNote, "warning")
            inner.gap(6)
            para(inner, a.title, 16, 21)
            inner.gap(4)
            para(inner, f"Tenggat {a.due}", 12, 16, C["muted"])
            if a.feedback:
                inner.gap(8)
                para(inner, f"Catatan Pementor: {a.feedback}", 12, 17, C["muted"], maxlines=2)
        card(f, item)
        f.gap(10)
    note(f, "Pengumpulan ulang menyimpan versi terakhir sebagai bahan penilaian.", 1)


def hafalan(f):
    page_head(f, "Hafalan wajib", "25 surah wajib · diverifikasi langsung oleh Pementor")

    def summary(inner):
        m, _ = text(inner.x, inner.y, str(P.surahPassed), 40, 44, C["text"], mono=True)
        inner.add(m)
        hw = measure(str(P.surahPassed), 40, "Geist Mono")
        m, _ = text(inner.x + hw + 6, inner.y + 26, "dari 25 lulus", 13, 18, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y + 14, f"{D.fmt0(P.hafalanPct)}%", 20, 26,
                    C["text"], mono=True, anchor="end")
        inner.add(m)
        inner.y += 44
        inner.gap(10)
        progress(inner, P.surahPassed / 25)
        inner.gap(8)
        para(inner, "14 surah lagi. Syarat nilai A: 20 surah (9 lagi).", 12, 17, C["muted"])
    card(f, summary)

    f.gap(12)
    nxt = D.SURAHS[P.surahPassed]

    def next_card(inner):
        m, _ = text(inner.x, inner.y, "Setoran berikutnya", 12, 16, C["muted"])
        inner.add(m)
        inner.gap(6)
        m, _ = text(inner.x, inner.y, f"{nxt[1]} · {nxt[3]} ayat", 16, 22, C["text"])
        inner.add(m)
        m, _ = text(inner.x, inner.y + 24, "Bimbingan Rabu, 25 Nov · Usth. Nurul Aisyah",
                    12, 16, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y - 4, nxt[2], 20, 28, C["text"],
                    anchor="end", arabic=True)
        inner.add(m)
        inner.y += 42
    card(f, next_card)

    f.gap(16)
    tabs(f, ["Semua", "Lulus", "Belum"], "Semua")
    f.gap(4)

    def list_card(inner):
        for i, (num, latin, arabic, ayah) in enumerate(D.SURAHS):
            if i:
                row_divider(inner)
            passed = i < P.surahPassed

            def row(r, i=i, num=num, latin=latin, arabic=arabic, ayah=ayah, passed=passed):
                m, _ = text(r.x, r.y + 18, f"{num:02d}", 12, 16, C["muted"], mono=True)
                r.add(m)
                m, _ = text(r.x + 26, r.y + 10, latin, 14, 20, C["text"])
                r.add(m)
                sub = f"{ayah} ayat" + (f"  ·  {87 + i % 3}" if passed else "")
                m, _ = text(r.x + 26, r.y + 32, sub, 12, 16, C["muted"])
                r.add(m)
                m, _ = text(r.x + r.w, r.y + 2, arabic, 17, 24, C["text"],
                            anchor="end", arabic=True)
                r.add(m)
                w = pill_w("Lulus")
                pill_at(r, r.x + r.w - w, r.y + 27, "Lulus" if passed else "Belum",
                        "positive" if passed else "neutral")
                r.y += 58
            list_row(inner, row, pad_v=8, inset=16)
    card0(f, list_card)
    note(f, "Setoran dibacakan pada sesi bimbingan, lalu dicentang Pementor. "
            "Tidak ada unggahan audio.")


def nilai(f):
    page_head(f, "Nilai saya",
              "Rekomendasi sistem untuk AGI101-TI1A · belum disahkan")
    hero_score(f, "Rekomendasi sistem", D.fmt1(P.score), P.letter,
               "Rekomendasi sementara · pengesahan oleh Dosen Pengampu setelah pertemuan 16.",
               P.score / 100, "Batas A 85,0", f"{D.fmt1(P.score)} dari 100",
               trailing=None, pill="Draf")

    section(f, "Komponen nilai")

    def komponen(inner):
        score_bar(inner, "Kehadiran", 15, P.attendancePct)
        score_bar(inner, "Tugas rangkuman", 20, P.avgAssignment)
        score_bar(inner, "Kuis latihan", 20, P.avgQuiz)
        score_bar(inner, "Capaian hafalan", 30, P.hafalanPct)
        score_bar(inner, "Progres mentoring", 15, P.mentorScore)
        inner.gap(3)
        divider(inner)
        inner.gap(12)
        m, _ = text(inner.x, inner.y, "Nilai rekomendasi", 14, 20, C["text"])
        inner.add(m)
        m, _ = text(inner.x, inner.y + 22, "Total bobot 100%", 11, 15, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y + 3, D.fmt1(P.score), 20, 26,
                    C["text"], mono=True, anchor="end")
        inner.add(m)
        inner.y += 40
    card(f, komponen)

    section(f, "Syarat nilai A")

    def syarat(inner):
        rows = [
            ("Surah wajib lulus", "20 surah", f"{P.surahPassed} surah", P.surahPassed >= 20),
            ("Kehadiran", "14 pertemuan", f"{P.hadir} pertemuan", P.hadir >= 14),
            ("Nilai rekomendasi", "85,0", D.fmt1(P.score), P.score >= 85),
        ]
        for i, (label, target, actual, met) in enumerate(rows):
            if i:
                inner.gap(10)
                divider(inner)
                inner.gap(10)
            m, _ = text(inner.x, inner.y, label, 13, 18, C["text"])
            inner.add(m)
            m, _ = text(inner.x, inner.y + 20, f"Target {target}", 11, 15, C["muted"])
            inner.add(m)
            pw = pill_w("Terpenuhi")
            m, _ = text(inner.x + inner.w - pw - 10, inner.y + 1, actual, 13, 18,
                        C["text"], mono=True, anchor="end")
            inner.add(m)
            pill_at(inner, inner.x + inner.w - pw, inner.y, "Terpenuhi" if met else "Belum",
                    "positive" if met else "negative")
            inner.y += 38
        inner.gap(12)
        para(inner, "Syarat A ditetapkan Admin pada konfigurasi bobot. Nilai akhir tetap "
                    "disahkan Dosen.", 11, 16, C["faint"])
    card(f, syarat)

    section(f, "Pengesahan")

    def sah(inner):
        inner.add(rect(inner.x, inner.y + 2, 3, 36, C["control"], 2))
        m, _ = text(inner.x + 15, inner.y, "Menunggu Dosen Pengampu", 14, 20, C["text"])
        inner.add(m)
        m, _ = text(inner.x + 15, inner.y + 22, "Dr. Iin Karmila Yusri, S.ST., M.Eng., Ph.D.",
                    12, 16, C["muted"])
        inner.add(m)
        inner.y += 40
    card(f, sah)
