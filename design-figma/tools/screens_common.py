"""Shared screen helpers."""
from tokens import C, M, CW, W
from svgkit import (Frame, text, para, rect, card, divider, pill_at,
                    page_head, section, measure, progress)

RIGHT = M + CW


def pill_w(label):
    return measure(label, 11) + 14


def pill_right(f, y, label, tone="neutral"):
    w = pill_w(label)
    pill_at(f, f.x + f.w - w, y, label, tone)
    return w


def note(f, s, gap=10, color=None):
    f.gap(gap)
    para(f, s, 11, 16, color or C["faint"])


def hero_score(f, label, score, letter, note_text, ratio, left, right,
               trailing="Rincian", pill=None):
    pad = 16
    inner = Frame(f.x + pad, f.y + pad, f.w - 2 * pad)
    m, _ = text(inner.x, inner.y, label, 12, 16, C["dataBg"])
    inner.add(m)
    inner.gap(6)
    sm, _ = text(inner.x, inner.y, score, 40, 44, C["white"], mono=True)
    inner.add(sm)
    sw = measure(score, 40, "Geist Mono")
    lm, _ = text(inner.x + sw + 8, inner.y + 18, letter, 20, 26, C["white"])
    inner.add(lm)
    if trailing:
        tw = measure(trailing, 13)
        inner.add(rect(inner.x + inner.w - tw - 20, inner.y + 8, tw + 20, 28,
                       "rgba(250,250,255,0.14)", 5))
        tm, _ = text(inner.x + inner.w - tw - 10, inner.y + 12, trailing, 13, 18, C["white"])
        inner.add(tm)
    if pill:
        pw = pill_w(pill)
        inner.add(rect(inner.x + inner.w - pw, inner.y + 8, pw, 20,
                       "rgba(250,250,255,0.16)", 4))
        pm, _ = text(inner.x + inner.w - pw + 7, inner.y + 11, pill, 11, 14, C["white"])
        inner.add(pm)
    inner.y += 44
    inner.gap(4)
    nm, nh = text(inner.x, inner.y, note_text, 12, 17, C["dataBg"], width=inner.w)
    inner.add(nm)
    inner.y += nh
    inner.gap(14)
    inner.add(rect(inner.x, inner.y, inner.w, 6, "rgba(250,250,255,0.22)", 3))
    if ratio > 0:
        inner.add(rect(inner.x, inner.y, max(6, inner.w * min(ratio, 1)), 6,
                       "url(#grad-hero-bar)", 3))
    inner.y += 6
    inner.gap(7)
    lm2, _ = text(inner.x, inner.y, left, 11, 15, C["dataBg"])
    inner.add(lm2)
    rw = measure(right, 11, "Geist Mono")
    rm2, _ = text(inner.x + inner.w - rw, inner.y, right, 11, 15, C["white"], mono=True)
    inner.add(rm2)
    inner.y += 15
    h = inner.h + pad * 2
    f.add(rect(f.x, f.y, f.w, h, "url(#grad-hero)", 8))
    f.add(*inner.out)
    f.y += h


def hero_pill(f, label, y=None):
    w = pill_w(label)
    y = f.y if y is None else y
    pill_at(f, f.x + f.w - w, y, label, "neutral")
    return w


def list_row(f, draw, pad_v=10, inset=16):
    """One row inside a card0 list; draw(row_frame) and advance."""
    row = Frame(f.x + inset, f.y + pad_v, f.w - 2 * inset)
    draw(row)
    h = row.h + pad_v * 2
    f.add(*row.out)
    f.y += h


def row_divider(f, inset=16):
    f.add(rect(f.x + inset, f.y, f.w - 2 * inset, 1, C["rule"]))
    f.y += 1
