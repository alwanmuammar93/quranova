"""Admin screens."""
from tokens import C
from svgkit import (Frame, text, para, rect, card, card0, divider, page_head,
                    section, stat_strip, button, tabs, pill_at, icon, measure)
from screens_common import note, list_row, row_divider, pill_w, pill_right
import data as D

ALL = D.WHITELIST
PENDING = len([e for e in ALL if not e[3]])


def ringkasan(f):
    page_head(f, "Ringkasan sistem", "KWU Mentoring · semester 2026/2027 Ganjil")
    f.gap(8)
    para(f, f"{PENDING} NIM whitelist belum registrasi. Backup terakhir 17 Nov 2026, 02.00.",
         13, 19, C["text"])
    f.gap(14)
    stat_strip(f, [
        ("Kelas aktif", "1", None),
        ("Mahasiswa", str(len([e for e in ALL if e[3]])), None),
        ("Pementor", "2", None),
        ("Surah wajib", "25", None),
        ("Belum registrasi", str(PENDING), None),
        ("Bobot aktif", "v1", None),
    ], cols=3)

    section(f, "Periode berjalan")

    def periode(inner):
        rows = [
            ("Kelas", f"{D.CLASS.code} · {D.CLASS.name}"),
            ("Dosen pengampu", "Dr. Iin Karmila Yusri"),
            ("Pertemuan", "7 dari 16"),
            ("Kunci nilai akhir", "18 Des 2026"),
        ]
        for i, (label, value) in enumerate(rows):
            if i:
                inner.gap(6)
                divider(inner)
                inner.gap(6)
            m, _ = text(inner.x, inner.y, label, 13, 18, C["muted"])
            inner.add(m)
            m, _ = text(inner.x + inner.w, inner.y, value, 12, 18, C["text"], anchor="end")
            inner.add(m)
            inner.y += 18
    card(f, periode)

    section(f, "Backup & pemulihan")

    def backup(inner):
        m, _ = text(inner.x, inner.y, "Backup terakhir", 13, 18, C["text"])
        inner.add(m)
        m, _ = text(inner.x, inner.y + 20, "17 Nov 2026, 02.00 · 4,1 MB", 11, 15, C["muted"])
        inner.add(m)
        inner.y += 38
        inner.gap(12)
        button(inner, "Cadangkan sekarang", primary=False, h=40)
    card(f, backup)

    section(f, "Master data")

    def master(inner):
        rows = [
            ("Whitelist NIM", f"{len(ALL)} NIM · {PENDING} belum"),
            ("Bobot penilaian", "v1 · total 100%"),
            ("Surah wajib", "25 surah · urutan 90–114"),
            ("Bank soal", "7 soal · 6 aktif"),
        ]
        for i, (label, meta) in enumerate(rows):
            if i:
                row_divider(inner)

            def row(r, label=label, meta=meta):
                m, _ = text(r.x, r.y, label, 14, 20, C["text"])
                r.add(m)
                m, _ = text(r.x + r.w, r.y + 3, meta, 11, 15, C["muted"], anchor="end")
                r.add(m)
                r.y += 20
            list_row(inner, row, pad_v=13)
    card0(f, master)

    note(f, "Perubahan bobot membuat versi baru. Nilai yang sudah disahkan tetap memakai "
            "versi saat pengesahan.")


def whitelist(f):
    registered = len([e for e in ALL if e[3]])
    pj = len([e for e in ALL if e[4]])
    page_head(f, "Whitelist NIM",
              f"{D.CLASS.code} · {len(ALL)} NIM · {PENDING} belum registrasi")
    f.gap(8)
    para(f, "Gender pada whitelist menentukan kelompok Ikhwan atau Akhwat saat registrasi.",
         13, 19, C["text"])
    f.gap(14)
    stat_strip(f, [("Terdaftar", str(registered), None),
                   ("Belum", str(PENDING), None),
                   ("PJ", str(pj), None)], cols=3)

    f.gap(16)
    tabs(f, ["Semua", "Belum", "Terdaftar"], "Semua")
    f.gap(6)

    def rows(inner):
        for i, (nim, name, gender, is_reg, is_pj) in enumerate(ALL[:10]):
            if i:
                row_divider(inner)

            def row(r, nim=nim, name=name, gender=gender, is_reg=is_reg, is_pj=is_pj):
                m, _ = text(r.x, r.y, name, 13, 18, C["text"], width=r.w - 120, maxlines=1)
                r.add(m)
                if is_pj:
                    nw = measure(name, 13)
                    pill_at(r, r.x + min(nw + 6, r.w - 150), r.y - 1, "PJ", "data")
                m, _ = text(r.x, r.y + 19, nim, 10, 14, C["muted"], mono=True)
                r.add(m)
                m, _ = text(r.x + r.w - 84, r.y + 1, gender, 11, 16, C["muted"], anchor="end")
                r.add(m)
                label = "Terdaftar" if is_reg else "Belum"
                w = pill_w(label)
                pill_at(r, r.x + r.w - w, r.y, label, "positive" if is_reg else "neutral")
                r.y += 38
            list_row(inner, row, pad_v=10)
    card0(f, rows)

    f.gap(8)
    para(f, f"Tampilkan semua {len(ALL)} NIM", 13, 18, C["ink"])
    f.gap(14)
    button(f, "Tambah NIM")
    note(f, "NIM harus 8 digit dan belum terdaftar. Mahasiswa memakai NIM ini untuk "
            "registrasi.", 8)


def _stepper(f, y, value, suffix="", disabled=False):
    bw = 36
    x = f.x + f.w - (bw * 2 + 52 + 12)
    for i, sign in enumerate(("−", "+")):
        bx = x if i == 0 else x + bw + 52 + 12
        f.add(rect(bx, y, bw, 32, C["surface"], 6, C["control"]))
        m, _ = text(bx + bw / 2, y + 7, sign, 16, 20, C["text"], anchor="middle")
        f.add(m)
    m, _ = text(x + bw + 6, y + 7, f"{value}{suffix}", 15, 20, C["text"], mono=True,
                anchor="middle")
    f.add(m)


def _count_stepper(f, y, value, suffix=""):
    bw = 36
    x = f.x + f.w - (bw * 2 + 52 + 12)
    for i, sign in enumerate(("−", "+")):
        bx = x if i == 0 else x + bw + 52 + 12
        f.add(rect(bx, y, bw, 32, C["surface"], 6, C["control"]))
        m, _ = text(bx + bw / 2, y + 7, sign, 16, 20, C["text"], anchor="middle")
        f.add(m)
    m, _ = text(x + bw + 6, y + 7, f"{value}{suffix}", 14, 20, C["text"], mono=True,
                anchor="middle")
    f.add(m)


def bobot(f):
    page_head(f, "Bobot penilaian", "Konfigurasi v1 · berlaku 2026/2027 Ganjil")
    f.gap(8)
    para(f, "Total bobot 100%. Perubahan membuat versi baru tanpa mengubah nilai yang "
            "sudah disahkan.", 13, 19, C["text"])
    f.gap(16)

    def weights(inner):
        rows = [
            ("Kehadiran", 15), ("Tugas rangkuman", 20), ("Kuis latihan", 20),
            ("Capaian hafalan", 30), ("Progres mentoring", 15),
        ]
        for i, (label, value) in enumerate(rows):
            if i:
                inner.gap(9)
                divider(inner)
                inner.gap(9)
            m, _ = text(inner.x, inner.y + 6, label, 14, 20, C["text"])
            inner.add(m)
            _stepper(inner, inner.y, value, "%")
            inner.y += 32
        inner.gap(12)
        divider(inner)
        inner.gap(12)
        m, _ = text(inner.x, inner.y + 2, "Total", 14, 20, C["text"])
        inner.add(m)
        m, _ = text(inner.x + inner.w - 78, inner.y, "100%", 20, 26, C["text"], mono=True)
        inner.add(m)
        pill_at(inner, inner.x + inner.w - pill_w("Pas 100%"), inner.y + 3, "Pas 100%",
                "positive")
        inner.y += 26
    card(f, weights)

    section(f, "Syarat & kontribusi")

    def syarat(inner):
        rows = [("Surah minimum untuk nilai A", 20, ""),
                ("Kontribusi mentoring ke SIAKAD", 20, "%")]
        for i, (label, value, suffix) in enumerate(rows):
            if i:
                inner.gap(6)
                divider(inner)
                inner.gap(6)
            m, _ = text(inner.x, inner.y + 6, label, 13, 18, C["text"], width=190)
            inner.add(m)
            _count_stepper(inner, inner.y, value, suffix)
            inner.y += 32
        inner.gap(10)
        para(inner, "Syarat A: 20 dari 25 surah wajib lulus. Kontribusi 20% dihitung dari "
                    "nilai akhir yang disahkan Dosen.", 11, 16, C["faint"])
    card(f, syarat)

    section(f, "Dampak perubahan")

    def impact(inner):
        rows = [
            ("Versi berlaku", "v1"),
            ("Versi baru", "v2"),
            ("Nilai disahkan", "tetap memakai v1"),
            ("Rekap mahasiswa", "dihitung ulang otomatis"),
        ]
        for i, (label, value) in enumerate(rows):
            if i:
                inner.gap(6)
                divider(inner)
                inner.gap(6)
            m, _ = text(inner.x, inner.y, label, 13, 18, C["muted"])
            inner.add(m)
            m, _ = text(inner.x + inner.w, inner.y, value, 12, 18, C["text"], anchor="end")
            inner.add(m)
            inner.y += 18
    card(f, impact)

    f.gap(18)
    button(f, "Simpan sebagai v2")
    note(f, "Admin hanya dapat mengubah bobot. Pengesahan nilai tetap milik Dosen "
            "Pengampu.", 8)
