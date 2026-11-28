"""Builds the Figma-importable SVG set."""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))

from tokens import C, W, M, CW
from svgkit import Frame, top_bar, nav_bar, footer, rect, svg
import screens_mhs as MHS
import screens_pj as PJ
import screens_mentor as MEN
import screens_dosen as DOS
import screens_admin as ADM
import screens_extra as EXT

OUT = os.path.join(os.path.dirname(__file__), "..", "screens")

NAV_MHS = [("beranda", "Beranda", "home"), ("belajar", "Belajar", "list"),
           ("hafalan", "Hafalan", "star"), ("nilai", "Nilai", "check")]
NAV_PJ = [("booking", "Booking", "calendar"), ("riwayat", "Riwayat", "list")]
NAV_MEN = [("bimbingan", "Bimbingan", "list"), ("presensi", "Presensi", "check"),
           ("hafalan", "Hafalan", "star"), ("forum", "Forum", "home")]
NAV_DOS = [("ringkasan", "Ringkasan", "home"), ("nilai", "Nilai", "check"),
           ("soal", "Bank soal", "list")]
NAV_ADM = [("ringkasan", "Ringkasan", "home"), ("whitelist", "Whitelist", "person"),
           ("bobot", "Bobot", "sliders")]

SCREENS = [
    ("01-mahasiswa-beranda", "Mahasiswa · Beranda", MHS.beranda, NAV_MHS, "beranda"),
    ("02-mahasiswa-belajar", "Mahasiswa · Materi & tugas", MHS.belajar, NAV_MHS, "belajar"),
    ("03-mahasiswa-hafalan", "Mahasiswa · Hafalan wajib", MHS.hafalan, NAV_MHS, "hafalan"),
    ("04-mahasiswa-nilai", "Mahasiswa · Nilai saya", MHS.nilai, NAV_MHS, "nilai"),
    ("05-pj-booking", "PJ Kelas · Booking bimbingan", PJ.booking, NAV_PJ, "booking"),
    ("06-pj-riwayat", "PJ Kelas · Riwayat booking", PJ.riwayat, NAV_PJ, "riwayat"),
    ("07-mentor-bimbingan", "Pementor · Bimbingan", MEN.bimbingan, NAV_MEN, "bimbingan"),
    ("08-mentor-presensi", "Pementor · Presensi", MEN.presensi, NAV_MEN, "presensi"),
    ("09-mentor-hafalan", "Pementor · Setoran hafalan", MEN.hafalan, NAV_MEN, "hafalan"),
    ("10-mentor-forum", "Pementor · Forum & tugas", MEN.forum, NAV_MEN, "forum"),
    ("11-dosen-ringkasan", "Dosen · Ringkasan kelas", DOS.ringkasan, NAV_DOS, "ringkasan"),
    ("12-dosen-nilai", "Dosen · Rekap nilai", DOS.nilai, NAV_DOS, "nilai"),
    ("13-dosen-soal", "Dosen · Bank soal", DOS.soal, NAV_DOS, "soal"),
    ("14-admin-ringkasan", "Admin · Ringkasan sistem", ADM.ringkasan, NAV_ADM, "ringkasan"),
    ("15-admin-whitelist", "Admin · Whitelist NIM", ADM.whitelist, NAV_ADM, "whitelist"),
    ("16-admin-bobot", "Admin · Bobot penilaian", ADM.bobot, NAV_ADM, "bobot"),
]


def build(builder, nav, selected, title):
    content = Frame(M, 0, CW)
    builder(content)
    footer(content)
    h = 96 + content.h + 78
    top = Frame(M, 0, CW)
    top_bar(top)
    navf = Frame(M, 96 + content.h, CW)
    nav_bar(navf, nav, selected)
    body = (rect(0, 0, W, h, C["ground"]) + "".join(top.out) +
            f'<g transform="translate(0,96)">' + "".join(content.out) + "</g>" +
            "".join(navf.out))
    return svg(W, h, body, title), h


def build_plain(title, builder, fixed_h=None):
    content = Frame(M, 0, CW)
    builder(content)
    h = fixed_h or (content.y + 24)
    body = rect(0, 0, W, h, C["ground"]) + "".join(content.out)
    return svg(W, h, body, title), h


def main():
    os.makedirs(OUT, exist_ok=True)
    cover_body, cover_h = EXT.cover(W, 852)
    docs = [("00-cover", svg(W, cover_h, cover_body, "QURANOVA · cover"), cover_h)]
    for name, title, builder, nav, selected in SCREENS:
        doc, h = build(builder, nav, selected, title)
        docs.append((name, doc, h))
    doc, h = build_plain("QURANOVA · menu", EXT.menu)
    docs.append(("17-menu", doc, h))
    for name, doc, h in docs:
        path = os.path.join(OUT, name + ".svg")
        with open(path, "w", encoding="utf-8") as fh:
            fh.write(doc)
        print(f"{name}.svg  {W}x{round(h)}")


if __name__ == "__main__":
    main()
