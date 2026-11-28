"""Cover sheet and the menu overlay."""
from tokens import C, M, CW, W, SOURCE
from svgkit import (Frame, text, para, rect, card, divider, button, icon,
                    qmark, measure, status_bar)

ROLES = [
    ("Admin", "Whitelist NIM, bobot, bank soal, backup"),
    ("Dosen Pengampu", "Rekap kelas dan pengesahan nilai akhir"),
    ("Pementor", "Presensi, verifikasi hafalan, forum"),
    ("PJ Kelas", "Jadwal bimbingan dan riwayat sesi"),
    ("Mahasiswa", "Materi, tugas, hafalan, nilai"),
]


def cover(w, h):
    out = [rect(0, 0, w, h, "url(#grad-cover)")]
    out.append(qmark(M, 56, 26, C["white"]))
    m, _ = text(M + 38, 62, "QURANOVA", 13, 18, C["white"], 500)
    out.append(m)

    f = Frame(M, 132, CW)
    para(f, "Satu aplikasi untuk seluruh rantai mentoring.", 40, 46, C["white"], 500)
    f.gap(14)
    para(f, "Agama Islam 1 · TI 1A · 2026/2027 Ganjil", 13, 18, "rgba(250,250,255,0.72)")
    f.gap(40)

    for i, (role, meta) in enumerate(ROLES):
        if i:
            f.add(rect(f.x, f.y, f.w, 1, "rgba(250,250,255,0.20)"))
            f.y += 1
        m, _ = text(f.x, f.y + 13, role, 15, 20, C["white"], 500)
        f.add(m)
        m, _ = text(f.x, f.y + 34, meta, 11, 15, "rgba(250,250,255,0.66)")
        f.add(m)
        f.y += 52
    out.extend(f.out)

    py = 470
    m, _ = text(M, py, "Palet", 11, 15, "rgba(250,250,255,0.66)")
    out.append(m)
    sw = (CW - 5 * 6) / 6
    labels = [("Ground", "ground"), ("Tint", "tint"), ("Surface", "surface"),
              ("Soft", "soft"), ("Emerald", "emerald"), ("Deep", "deep")]
    for i, (name, key) in enumerate(labels):
        x = M + i * (sw + 6)
        out.append(rect(x, py + 22, sw, 54, SOURCE[key], 6,
                        "rgba(250,250,255,0.24)" if key in ("ground", "surface") else None))
        m, _ = text(x, py + 86, SOURCE[key], 9, 12, "rgba(250,250,255,0.80)", mono=True)
        out.append(m)
        m, _ = text(x, py + 100, name, 9, 12, "rgba(250,250,255,0.60)")
        out.append(m)

    m, _ = text(M, h - 54, "18 frame · 393 lebar · gradien dari palet", 11, 15,
                "rgba(250,250,255,0.66)")
    out.append(m)
    return "".join(out), h


def menu(f):
    status_bar(f)
    f.gap(44)
    f.add(qmark(f.x, f.y + 16, 20))
    m, _ = text(f.x + 30, f.y + 10, "QURANOVA", 20, 26, C["text"])
    f.add(m)
    f.add(icon("close", f.x + f.w - 38, f.y + 14, 20))
    f.y += 52
    para(f, "Mata kuliah Agama Islam · Kelas TI 1A", 13, 18, C["muted"])
    f.gap(16)

    def user(inner):
        m, _ = text(inner.x, inner.y, "Rafaella Nova Paramma", 16, 21, C["text"])
        inner.add(m)
        m, _ = text(inner.x, inner.y + 23, "Akhwat 1 · NIM 47124084", 12, 16, C["muted"])
        inner.add(m)
        inner.y += 40
    card(f, user, pad=14)

    f.gap(20)
    items = [("Beranda", "home", True), ("Belajar", "list", False),
             ("Hafalan", "star", False), ("Nilai", "check", False)]
    for label, ic, selected in items:
        f.add(rect(f.x, f.y, f.w, 44, C["raised"] if selected else C["ground"], 6))
        f.add(icon(ic, f.x + 12, f.y + 13, 18, C["ink"] if selected else C["muted"]))
        m, _ = text(f.x + 42, f.y + 12, label, 15, 20,
                    C["ink"] if selected else C["muted"])
        f.add(m)
        if selected:
            f.add(icon("checkmark", f.x + f.w - 30, f.y + 14, 16))
        f.y += 44

    f.gap(24)
    para(f, "Peran demo", 12, 16, C["muted"])
    f.gap(6)
    for i, (role, _) in enumerate(ROLES):
        selected = role == "Mahasiswa"
        f.add(rect(f.x, f.y, f.w, 44, C["raised"] if selected else C["ground"], 6))
        m, _ = text(f.x + 12, f.y + 12, role, 15, 20, C["ink"] if selected else C["muted"])
        f.add(m)
        if selected:
            f.add(icon("checkmark", f.x + f.w - 30, f.y + 14, 16))
        f.y += 44

    f.gap(24)
    m, _ = text(f.x, f.y + 12, "Keluar", 14, 20, C["negInk"])
    f.add(m)
    f.y += 44
    f.gap(12)
    para(f, "Prototipe UI · data contoh", 12, 16, C["faint"])
    f.gap(24)
