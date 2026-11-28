"""PJ screens."""
from tokens import C
from svgkit import (Frame, text, para, rect, card, card0, divider, page_head,
                    section, mini_stats, button, empty_frame, pill_at, measure)
from screens_common import note, list_row, row_divider, pill_w, pill_right
import data as D

SLOTS = [s for s in D.SLOTS if s.mentor == D.MENTOR_AKHWAT]


def booking(f):
    page_head(f, "War Booking", "Akhwat 1 · PJ Anastasyah Anjeli")
    f.gap(8)
    free = len([s for s in SLOTS if not s.taken])
    para(f, f"Belum ada slot terkunci. {free} slot Akhwat masih tersedia pekan ini.",
         13, 19, C["text"])
    f.gap(16)
    empty_frame(f, "Belum ada booking aktif")

    section(f, "Slot pekan ini", action="Riwayat")
    f.gap(-6)
    para(f, "Maksimal tiga slot per Pementor. Satu booking aktif per kelompok.",
         11, 15, C["muted"])
    f.gap(10)

    for s in SLOTS:
        def slot(inner, s=s):
            block = 76 if s.taken else 58
            if s.taken:
                w = pill_w("Terisi")
                pill_at(inner, inner.x + inner.w - w, inner.y + block / 2 - 10,
                        "Terisi", "neutral")
            else:
                bw, bh = 78, 40
                inner.add(rect(inner.x + inner.w - bw, inner.y + (block - bh) / 2, bw, bh,
                               "url(#grad-button)", 6))
                tw = measure("Pesan", 13)
                m, _ = text(inner.x + inner.w - bw + (bw - tw) / 2,
                            inner.y + (block - bh) / 2 + 10, "Pesan", 13, 18, C["white"])
                inner.add(m)
            m, _ = text(inner.x, inner.y, s.day, 11, 15, C["muted"])
            inner.add(m)
            if s.subuh:
                pill_at(inner, inner.x + measure(s.day, 11) + 8, inner.y - 2, "Subuh", "data")
            m, _ = text(inner.x, inner.y + 19, s.date, 16, 22, C["text"])
            inner.add(m)
            m, _ = text(inner.x, inner.y + 43, s.time, 13, 18, C["text"], mono=True)
            inner.add(m)
            if s.taken:
                m, _ = text(inner.x, inner.y + 62, f"Dipesan {s.taken}", 11, 15, C["muted"])
                inner.add(m)
            inner.y += block
        card(f, slot)
        f.gap(10)

    note(f, "Slot dikunci dengan transaksi atomik. Jika kelas lain memesan lebih dulu, "
            "sistem menolak dan slot tetap tersedia.", 0)


def riwayat(f):
    page_head(f, "Riwayat booking", "Akhwat 1 · semester 2026/2027 Ganjil")
    mini_stats(f, [("Total", "3"), ("Selesai", "2"), ("Dibatalkan", "1")])

    section(f, "Semua pemesanan")

    def rows(inner):
        for i, b in enumerate(D.BOOKINGS):
            if i:
                row_divider(inner)

            def row(r, b=b):
                m, _ = text(r.x, r.y, b.date, 14, 20, C["text"])
                r.add(m)
                m, _ = text(r.x, r.y + 23, f"{b.time} · {b.mentor}", 11, 15, C["muted"])
                r.add(m)
                color = C["negInk"] if b.status == "Dibatalkan" else C["muted"]
                m, _ = text(r.x, r.y + 40, b.note, 11, 15, color)
                r.add(m)
                w = pill_w(b.status)
                pill_at(r, r.x + r.w - w, r.y + 8, b.status,
                        "positive" if b.status == "Selesai" else "negative")
                r.y += 58
            list_row(inner, row, pad_v=12)
    card0(f, rows)
    note(f, "Pembatalan hanya dapat dilakukan PJ kelompok sebelum batas waktu yang "
            "ditetapkan Admin.")
