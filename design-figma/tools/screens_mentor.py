"""Pementor screens."""
from tokens import C, CW, W
from svgkit import (Frame, text, para, rect, card, card0, divider, page_head,
                    section, mini_stats, progress, button, tabs, pill_at,
                    score_bar, attendance_strip, icon, measure)
from screens_common import note, list_row, row_divider, pill_w, pill_right
import data as D

AKH = D.AKHWAT
SORTED = sorted(AKH, key=lambda p: -p.score)
LAGGING = min(AKH, key=lambda p: p.score)


def bimbingan(f):
    page_head(f, "List Pementoring", f"Akhwat 1 · {len(AKH)} mahasiswa · Pertemuan 7 dari 16")
    f.gap(8)
    para(f, f"{LAGGING.student.name} tertinggal: {LAGGING.hadir} dari {LAGGING.meetingsHeld} "
            f"hadir, {LAGGING.surahPassed} surah lulus, nilai rekomendasi "
            f"{D.fmt1(LAGGING.score)}.", 13, 19, C["text"])
    f.gap(14)
    button(f, "Catat presensi pertemuan 7")
    f.gap(14)

    avg_hadir = sum(p.attendancePct for p in AKH) / len(AKH)
    avg_score = sum(p.score for p in AKH) / len(AKH)
    tugas_done = sum(p.tugasDone for p in AKH)
    mini_stats(f, [("Hadir", f"{D.fmt0(avg_hadir)}%"),
                   ("Tugas", f"{tugas_done}/36"),
                   ("Rata-rata", D.fmt1(avg_score))])

    section(f, "Mahasiswa bimbingan")

    def rows(inner):
        for i, p in enumerate(SORTED):
            if i:
                row_divider(inner)

            def row(r, p=p):
                m, _ = text(r.x, r.y, p.student.name, 14, 19, C["text"], maxlines=1)
                r.add(m)
                m, _ = text(r.x, r.y + 21,
                            f"{p.hadir}/{p.meetingsHeld} hadir · {p.tugasDone}/3 tugas · "
                            f"{p.surahPassed}/25 surah", 11, 15, C["muted"], maxlines=1)
                r.add(m)
                m, _ = text(r.x + r.w, r.y, D.fmt1(p.score), 14, 19, C["text"],
                            mono=True, anchor="end")
                r.add(m)
                m, _ = text(r.x + r.w, r.y + 21, p.letter, 11, 15,
                            C["negInk"] if p.score < 60 else C["muted"], anchor="end")
                r.add(m)
                r.y += 40
            list_row(inner, row, pad_v=11)
    card0(f, rows)
    note(f, "Progres diagregasi otomatis dari presensi, tugas, kuis, dan hafalan. "
            "Nilai mentoring diisi manual.")


def presensi(f):
    page_head(f, "Presensi", "Pertemuan 7 · Rabu, 18 Nov 2026 · Akhwat 1")
    marks = ["izin" if i in (5, 8) else "hadir" for i in range(len(AKH))]
    hadir = marks.count("hadir")
    f.gap(8)
    para(f, f"Topik: Hukum Nun Sukun. {len(AKH)} mahasiswa, {hadir} hadir.",
         13, 19, C["text"])
    f.gap(14)

    def rows(inner):
        for i, p in enumerate(AKH):
            if i:
                row_divider(inner)

            def row(r, i=i, p=p):
                m, _ = text(r.x, r.y, p.student.name, 13, 18, C["text"], maxlines=1)
                r.add(m)
                m, _ = text(r.x, r.y + 20, p.student.nim, 10, 14, C["muted"], mono=True)
                r.add(m)
                bx = r.x + r.w - 4 * 33
                for j, (kind, letter) in enumerate((("hadir", "H"), ("izin", "I"),
                                                    ("sakit", "S"), ("alpa", "A"))):
                    active = marks[i] == kind
                    x = bx + j * 33
                    if active:
                        r.add(rect(x, r.y + 3, 30, 32, "url(#grad-button)", 4))
                    else:
                        r.add(rect(x + 0.5, r.y + 3.5, 29, 31, C["surface"], 4, C["control"]))
                    tw = measure(letter, 12)
                    m, _ = text(x + (30 - tw) / 2, r.y + 10, letter, 12, 18,
                                C["white"] if active else C["muted"])
                    r.add(m)
                r.y += 42
            list_row(inner, row, pad_v=9)
    card0(f, rows)
    note(f, "H hadir · I izin · S sakit · A alpa. Presensi tersambung ke laporan "
            "perkembangan dan dashboard Dosen.")
    f.gap(14)
    button(f, "Simpan presensi")


def hafalan(f):
    sel = AKH[0]
    passed = sel.surahPassed
    page_head(f, "Setoran hafalan", "Akhwat 1 · diverifikasi langsung saat bimbingan")
    f.gap(8)
    para(f, f"{sel.student.name} · {passed} dari 25 surah lulus", 13, 18, C["text"])
    f.gap(12)

    x = f.x
    for i, p in enumerate(AKH):
        label = p.student.name.split(" ")[0]
        w = measure(label, 13) + 24
        if x + w > W - 4:
            break
        active = i == 0
        f.add(rect(x + 0.5, f.y + 0.5, w - 1, 39, C["ink"] if active else C["surface"], 6,
                   C["ink"] if active else C["control"]))
        m, _ = text(x + 12, f.y + 11, label, 13, 18,
                    C["white"] if active else C["text"])
        f.add(m)
        x += w + 6
    f.y += 40

    f.gap(14)

    def summary(inner):
        m, _ = text(inner.x, inner.y, str(passed), 24, 28, C["text"], mono=True)
        inner.add(m)
        hw = measure(str(passed), 24, "Geist Mono")
        m, _ = text(inner.x + hw + 6, inner.y + 10, "dari 25 lulus", 12, 16, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y + 6, f"{D.fmt0(passed * 100 / 25)}%", 13, 18,
                    C["text"], mono=True, anchor="end")
        inner.add(m)
        inner.y += 28
        inner.gap(10)
        progress(inner, passed / 25)
        inner.gap(10)
        m, _ = text(inner.x, inner.y, "Catatan evaluasi", 12, 16, C["muted"])
        inner.add(m)
        m, _ = text(inner.x + inner.w, inner.y, "Tambah", 12, 16, C["ink"], anchor="end")
        inner.add(m)
        inner.y += 16
    card(f, summary)

    f.gap(14)
    para(f, "Ketuk surah untuk menandai setoran lulus.", 11, 15, C["muted"])
    f.gap(8)

    def list_card(inner):
        for i, (num, latin, arabic, ayah) in enumerate(D.SURAHS):
            if i:
                row_divider(inner)
            done = i < passed

            def row(r, i=i, num=num, latin=latin, arabic=arabic, ayah=ayah, done=done):
                m, _ = text(r.x, r.y + 13, f"{num:02d}", 11, 15, C["muted"], mono=True)
                r.add(m)
                m, _ = text(r.x + 26, r.y + 3, latin, 14, 19, C["text"], maxlines=1)
                r.add(m)
                sub = f"Lulus · {87 + i % 3}" if done else f"{ayah} ayat · belum setor"
                m, _ = text(r.x + 26, r.y + 24, sub, 11, 15, C["muted"])
                r.add(m)
                m, _ = text(r.x + r.w - 34, r.y + 4, arabic, 16, 22, C["text"],
                            anchor="end", arabic=True)
                r.add(m)
                cx = r.x + r.w - 22
                if done:
                    r.add(rect(cx, r.y + 6, 22, 22, C["data"], 4))
                    r.add(icon("checkmark", cx + 4, r.y + 10, 14, C["white"], 2.2))
                else:
                    r.add(rect(cx + 0.5, r.y + 6.5, 21, 21, C["surface"], 4, C["control"]))
                r.y += 48
            list_row(inner, row, pad_v=10)
    card0(f, list_card)
    f.gap(14)
    button(f, "Simpan setoran")
    note(f, "Status lulus dan skor masuk otomatis ke List Pementoring serta rekap nilai. "
            "Tanpa unggahan audio.", 10)


def forum(f):
    missing = [p for p in AKH if p.student.name in D.MISSING_NAMES]
    submissions = [p for p in AKH if p.student.name not in D.MISSING_NAMES][:6]
    submitted = len(AKH) - len(missing)
    due = D.ASSIGNMENTS[2]

    page_head(f, "Forum & tugas", "Akhwat 1 · Tugas pertemuan 7")
    f.gap(8)
    para(f, f"{submitted} dari {len(AKH)} tugas terkumpul. Belum mengirim: Zahra, Fatimah, "
            f"Salma.", 13, 19, C["text"])
    f.gap(14)

    def task(inner):
        m, _ = text(inner.x, inner.y, "Tugas aktif", 12, 16, C["muted"])
        inner.add(m)
        inner.gap(6)
        para(inner, due.title, 16, 21)
        inner.gap(4)
        para(inner, f"Tenggat {due.due} · {due.dueNote}", 12, 16, C["muted"])
        inner.gap(12)
        progress(inner, submitted / len(AKH), "Terkumpul", f"{submitted} dari {len(AKH)}")
    card(f, task)

    section(f, "Menunggu penilaian")
    stamps = ["17 Nov 2026, 20.14", "17 Nov 2026, 21.02", "18 Nov 2026, 07.41",
              "17 Nov 2026, 22.35", "18 Nov 2026, 06.58", "17 Nov 2026, 19.47"]

    def rows(inner):
        for i, p in enumerate(submissions):
            if i:
                row_divider(inner)

            def row(r, i=i, p=p):
                m, _ = text(r.x, r.y, p.student.name, 14, 19, C["text"], maxlines=1)
                r.add(m)
                version = 2 if i % 3 == 2 else 1
                m, _ = text(r.x, r.y + 21, f"Versi {version} · {stamps[i]}", 11, 15, C["muted"])
                r.add(m)
                m, _ = text(r.x + r.w, r.y + 7, "Beri nilai", 12, 17, C["ink"], anchor="end")
                r.add(m)
                r.y += 40
            list_row(inner, row, pad_v=10)
    card0(f, rows)

    section(f, "Materi kelas", action="Unggah")

    def mats(inner):
        for i, (meeting, title, summary, date, filename) in enumerate(
                list(reversed(D.MATERIALS[-3:]))):
            if i:
                row_divider(inner)

            def row(r, meeting=meeting, title=title, date=date):
                m, _ = text(r.x, r.y, title, 14, 19, C["text"], maxlines=1)
                r.add(m)
                m, _ = text(r.x, r.y + 21, f"Pertemuan {meeting} · {date}", 11, 15, C["muted"])
                r.add(m)
                m, _ = text(r.x + r.w, r.y + 2, "PDF", 10, 14, C["muted"], mono=True,
                            anchor="end")
                r.add(m)
                r.y += 38
            list_row(inner, row, pad_v=11)
    card0(f, mats)
    note(f, "Materi dan tugas dibagikan ke forum kelas setelah diunggah Pementor.")
