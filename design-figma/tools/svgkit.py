"""SVG primitives for the QURANOVA Figma export.

Coordinates are dp at 1x. Text is measured with the real Geist faces so the
line breaks in the export match the app.
"""
import os
from PIL import ImageFont

from tokens import C, G, TONES, W, M, CW, RADIUS

FONT_DIR = os.path.join(os.path.dirname(__file__), "..", "fonts")

_FILES = {
    ("Geist", 400): "geist_regular.ttf",
    ("Geist", 500): "geist_medium.ttf",
    ("Geist", 700): "geist_bold.ttf",
    ("Geist Mono", 400): "geist_mono_regular.ttf",
    ("Geist Mono", 500): "geist_mono_medium.ttf",
}
_cache = {}


def font(family, weight, size):
    key = (family, weight, size)
    if key not in _cache:
        name = _FILES.get((family, weight)) or _FILES[(family, 400)]
        _cache[key] = ImageFont.truetype(os.path.join(FONT_DIR, name), size)
    return _cache[key]


def esc(s):
    return (str(s).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace('"', "&quot;"))


def measure(s, size, family="Geist", weight=400):
    if not s:
        return 0
    return font(family, weight, size).getlength(s)


def wrap(s, size, width, family="Geist", weight=400):
    if width is None:
        return [s]
    out, line = [], ""
    for word in s.split():
        trial = word if not line else line + " " + word
        if measure(trial, size, family, weight) <= width or not line:
            line = trial
        else:
            out.append(line)
            line = word
    if line:
        out.append(line)
    return out or [""]


def text(x, y, s, size=13, lh=None, color=None, weight=400, mono=False,
         anchor="start", width=None, maxlines=None, opacity=None, arabic=False):
    """Draw a text block whose top-left is (x, y). Returns (markup, height)."""
    color = color or C["text"]
    family = "Geist Mono" if mono else "Geist"
    lh = lh or round(size * 1.45)
    if arabic:
        lines = [s]
        lh = lh or round(size * 1.5)
    else:
        lines = wrap(s, size, width, family, weight)
    truncated = False
    if maxlines and len(lines) > maxlines:
        lines = lines[:maxlines]
        truncated = True
    f = font("Geist", weight, size) if not arabic else None
    asc, desc = f.getmetrics() if f else (size * 0.8, size * 0.25)
    off = (lh - (asc + desc)) / 2
    if anchor == "end":
        tx = x + (width or 0)
    elif anchor == "middle":
        tx = x + (width or 0) / 2
    else:
        tx = x
    attrs = f'font-family="{family}" font-size="{size}" font-weight="{weight}" fill="{color}"'
    if opacity:
        attrs += f' fill-opacity="{opacity}"'
    if arabic:
        attrs += ' direction="rtl" unicode-bidi="isolate"'
        attrs = attrs.replace('font-family="Geist"', 'font-family="Noto Naskh Arabic, Segoe UI"')
    spans = []
    for i, line in enumerate(lines):
        if truncated and i == len(lines) - 1:
            line = line.rstrip() + "\u2026"
        spans.append(f'<tspan x="{tx:g}" y="{y + off + asc + i * lh:g}">{esc(line)}</tspan>')
    return f'<text {attrs} text-anchor="{anchor}">{"".join(spans)}</text>', lh * len(lines)


class Frame:
    def __init__(self, x, y, w):
        self.x, self.y, self.w = x, y, w
        self.y0 = y
        self.out = []

    def add(self, *parts):
        self.out.extend(parts)

    def gap(self, v):
        self.y += v

    @property
    def h(self):
        return self.y - self.y0


def para(f, s, size=13, lh=None, color=None, weight=400, mono=False,
         anchor="start", width=None, maxlines=None, arabic=False):
    markup, h = text(f.x, f.y, s, size, lh, color, weight, mono, anchor,
                     f.w if width is None else width, maxlines, arabic=arabic)
    f.add(markup)
    f.y += h
    return h


def rect(x, y, w, h, fill, rx=0, stroke=None, sw=1, dash=None, opacity=None):
    a = f'<rect x="{x:g}" y="{y:g}" width="{w:g}" height="{h:g}" rx="{rx:g}" fill="{fill}"'
    if stroke:
        a += f' stroke="{stroke}" stroke-width="{sw}"'
    if dash:
        a += f' stroke-dasharray="{dash}"'
    if opacity:
        a += f' fill-opacity="{opacity}"'
    return a + "/>"


def line(x1, y1, x2, y2, color, sw=1):
    return (f'<line x1="{x1:g}" y1="{y1:g}" x2="{x2:g}" y2="{y2:g}" '
            f'stroke="{color}" stroke-width="{sw}"/>')


def divider(f, inset=0):
    f.add(line(f.x + inset, f.y + 0.5, f.x + f.w - inset, f.y + 0.5, C["rule"]))
    f.y += 1


def card(f, fn, pad=16, fill=None, stroke=True, radius=RADIUS):
    """Card whose content flows inside `pad`; fn receives an inner Frame."""
    inner = Frame(f.x + pad, f.y + pad, f.w - 2 * pad)
    fn(inner)
    h = inner.h + pad * 2
    f.add(rect(f.x, f.y, f.w, h, fill or C["surface"], radius,
               C["border"] if stroke else None))
    f.add(*inner.out)
    f.y += h
    return h


def card0(f, fn):
    """Card with no padding, for lists that draw their own 16dp inset."""
    return card(f, fn, pad=0)


def pill(x, y, label, tone="neutral"):
    bg, ink = TONES[tone]
    tw = measure(label, 11, "Geist", 400)
    w = tw + 14
    h = 20
    return rect(x, y, w, h, C[bg], 4) + text(x + 7, y + 3, label, 11, 14, C[ink])[0], w


def pill_at(f, x, y, label, tone="neutral"):
    markup, w = pill(x, y, label, tone)
    f.add(markup)
    return w


def page_head(f, title, sub=None):
    f.gap(16)
    para(f, title, 22, 28, C["text"])
    if sub:
        f.gap(4)
        para(f, sub, 13, 18, C["muted"])
    f.gap(4)


def section(f, title, action=None, action_w=None):
    f.gap(24)
    markup, h = text(f.x, f.y, title, 16, 22, C["text"])
    f.add(markup)
    if action:
        aw = measure(action, 13)
        am, _ = text(f.x + f.w - aw, f.y + 2, action, 13, 18, C["ink"])
        f.add(am)
    f.y += h
    f.gap(10)


def stat_strip(f, items, cols=None):
    cols = cols or len(items)
    rows = [items[i:i + cols] for i in range(0, len(items), cols)]

    def body(inner):
        for ri, row in enumerate(rows):
            rh = 68
            for ci, (label, value, unit) in enumerate(row):
                cw = inner.w / len(row)
                cx = inner.x + ci * cw
                m, _ = text(cx + 14, inner.y + 12, label, 12, 16, C["muted"])
                inner.add(m)
                vm, vh = text(cx + 14, inner.y + 31, value, 24, 28, C["text"], mono=True)
                inner.add(vm)
                if unit:
                    uw = measure(value, 24, "Geist Mono")
                    um, _ = text(cx + 14 + uw + 4, inner.y + 31 + 14, unit, 12, 16, C["muted"])
                    inner.add(um)
                if ci < len(row) - 1:
                    inner.add(rect(cx + cw - 0.5, inner.y + 14, 1, 40, C["rule"]))
            inner.y += rh
            if ri < len(rows) - 1:
                inner.add(rect(inner.x, inner.y - 0.5, inner.w, 1, C["rule"]))
    card(f, body, pad=0)


def mini_stats(f, items):
    def body(inner):
        cw = inner.w / len(items)
        for i, (label, value) in enumerate(items):
            cx = inner.x + i * cw
            m, _ = text(cx + 14, inner.y + 12, label, 11, 15, C["muted"])
            inner.add(m)
            vm, _ = text(cx + 14, inner.y + 29, value, 18, 22, C["text"], mono=True)
            inner.add(vm)
            if i:
                inner.add(rect(cx - 0.5, inner.y + 10, 1, 52, C["rule"]))
        inner.y += 72
    card(f, body, pad=0)


def progress(f, ratio, left=None, right=None, h=6, gradient=True):
    if left or right:
        row_h = 17
        if left:
            m, _ = text(f.x, f.y, left, 12, 16, C["muted"])
            f.add(m)
        if right:
            rw = measure(right, 12, "Geist Mono")
            m, _ = text(f.x + f.w - rw, f.y, right, 12, 16, C["text"], mono=True)
            f.add(m)
        f.y += row_h
        f.gap(6)
    f.add(rect(f.x, f.y, f.w, h, C["raised"], h / 2))
    if ratio > 0:
        fill = "url(#grad-bar)" if gradient else C["data"]
        f.add(rect(f.x, f.y, max(h, f.w * min(ratio, 1)), h, fill, h / 2))
    f.y += h


def button(f, label, primary=True, h=44, enabled=True):
    if primary:
        fill = "url(#grad-button)" if enabled else C["raised"]
        ink = C["white"] if enabled else C["faint"]
    else:
        fill = C["raised"]
        ink = C["text"]
    f.add(rect(f.x, f.y, f.w, h, fill, 6))
    tw = measure(label, 14, "Geist", 500)
    m, _ = text(f.x + (f.w - tw) / 2, f.y + (h - 20) / 2, label, 14, 20, ink, 500)
    f.add(m)
    f.y += h


def tabs(f, options, selected):
    x = f.x
    for option in options:
        active = option == selected
        tw = measure(option, 13)
        m, _ = text(x + 14, f.y + 10, option, 13, 18, C["ink"] if active else C["muted"])
        f.add(m)
        if active:
            f.add(rect(x + 14, f.y + 34, tw, 2, C["ink"]))
        x += tw + 28
    f.add(rect(f.x, f.y + 35.5, f.w, 1, C["rule"]))
    f.y += 36


def empty_frame(f, label, h=56):
    f.add(rect(f.x + 0.5, f.y + 0.5, f.w - 1, h - 1, "none", RADIUS,
               C["control"], 1, "6 5"))
    tw = measure(label, 13)
    m, _ = text(f.x + (f.w - tw) / 2, f.y + (h - 20) / 2, label, 13, 20, C["muted"])
    f.add(m)
    f.y += h


ATT = {
    "hadir": (C["data"], None),
    "izin": (C["raised"], None),
    "sakit": (C["warnBg"], C["warnInk"]),
    "alpa": (C["negBg"], C["negInk"]),
    "belum": (C["rule"], None),
}


def attendance_strip(f, kinds, total=16):
    cells = (kinds + ["belum"] * total)[:total]
    gap = 3
    cw = (f.w - gap * (total - 1)) / total
    for i, kind in enumerate(cells):
        fill, stroke = ATT[kind]
        f.add(rect(f.x + i * (cw + gap), f.y, cw, 20, fill, 2, stroke))
    f.y += 20
    f.gap(10)
    legend = [("hadir", "Hadir"), ("izin", "Izin"), ("sakit", "Sakit"),
              ("alpa", "Alpa"), ("belum", "Belum")]
    for row in (legend[:3], legend[3:]):
        x = f.x
        for kind, label in row:
            fill, stroke = ATT[kind]
            f.add(rect(x, f.y + 4, 10, 10, fill, 2, stroke))
            m, _ = text(x + 15, f.y, label, 11, 15, C["muted"])
            f.add(m)
            x += 15 + measure(label, 11) + 16
        f.y += 21


def score_bar(f, label, weight, value):
    f.gap(7)
    m, _ = text(f.x, f.y, label, 13, 18, C["muted"])
    f.add(m)
    bm, _ = text(f.x + f.w - measure(f"{value:.1f}".replace(".", ","), 13, "Geist Mono") - 10 - measure(f"bobot {weight}%", 11),
                 f.y + 2, f"bobot {weight}%", 11, 15, C["faint"])
    f.add(bm)
    vm, _ = text(f.x + f.w - measure(f"{value:.1f}".replace(".", ","), 13, "Geist Mono"),
                 f.y, f"{value:.1f}".replace(".", ","), 13, 18, C["text"], mono=True)
    f.add(vm)
    f.y += 18
    f.gap(5)
    f.add(rect(f.x, f.y, f.w, 4, C["raised"], 2))
    ratio = max(0.0, min(value / 100.0, 1.0))
    if ratio > 0:
        fill = C["negInk"] if value < 60 else "url(#grad-bar)"
        f.add(rect(f.x, f.y, max(4, f.w * ratio), 4, fill, 2))
    f.y += 4
    f.gap(7)


def dist_bars(f, items):
    mx = max([n for _, n in items] + [1])
    for label, count in items:
        m, _ = text(f.x, f.y, label, 12, 16, C["muted"], mono=True)
        f.add(m)
        bx = f.x + 18
        bw = f.w - 18 - 32
        f.add(rect(bx, f.y + 3, bw, 10, C["raised"], 2))
        if count:
            fill = "url(#grad-bar)" if count == mx else C["ink"]
            f.add(rect(bx, f.y + 3, max(4, bw * count / mx), 10, fill, 2))
        cm, _ = text(bx + bw + 10, f.y, str(count), 12, 16, C["text"], mono=True)
        f.add(cm)
        f.y += 18


ICONS = {
    "home": '<path d="M3 10.4 12 3.4l9 7v9.1a1 1 0 0 1-1 1h-5v-6h-6v6H4a1 1 0 0 1-1-1z"/>',
    "list": '<path d="M4 6.5h16M4 12h16M4 17.5h16"/>',
    "star": '<path d="m12 3.4 2.6 5.5 6 .8-4.4 4.1 1.1 5.9-5.3-3-5.3 3 1.1-5.9-4.4-4.1 6-.8z"/>',
    "check": '<circle cx="12" cy="12" r="8.4"/><path d="m8.2 12.3 2.6 2.6 5-5.3"/>',
    "calendar": '<rect x="3.5" y="5" width="17" height="15.5" rx="2"/><path d="M3.5 9.6h17M8 3.2v3.4M16 3.2v3.4"/>',
    "person": '<circle cx="12" cy="8.2" r="3.6"/><path d="M5.2 20.2c0-3.6 3.1-5.6 6.8-5.6s6.8 2 6.8 5.6"/>',
    "sliders": '<path d="M4 7.2h16M4 12h16M4 16.8h16"/><circle cx="9.4" cy="7.2" r="1.9"/><circle cx="15" cy="12" r="1.9"/><circle cx="10.6" cy="16.8" r="1.9"/>',
    "menu": '<path d="M4 7h16M4 12h16M4 17h16"/>',
    "close": '<path d="M6 6l12 12M18 6 6 18"/>',
    "checkmark": '<path d="m5 12.5 4.2 4.2L19 7"/>',
}


def icon(name, x, y, size=20, color=None, sw=1.7):
    color = color or C["ink"]
    s = size / 24.0
    return (f'<g transform="translate({x:g},{y:g}) scale({s:.4f})" fill="none" '
            f'stroke="{color}" stroke-width="{sw / s:.2f}" stroke-linecap="round" '
            f'stroke-linejoin="round">{ICONS[name]}</g>')


def qmark(x, y, size=20, color=None):
    color = color or C["ink"]
    s = size / 20.0
    return (f'<g transform="translate({x:g},{y:g}) scale({s:.4f})" fill="none" '
            f'stroke="{color}" stroke-width="{1.7 / s:.2f}" stroke-linecap="round">'
            '<path d="M3.6 19.2V9.2C3.6 3.2 6.8 0.6 10 0.6s6.4 2.6 6.4 8.6v10"/>'
            '<path d="M1.2 19.2h17.6"/></g>')


def status_bar(f, dark=False):
    ink = C["ink"] if not dark else C["white"]
    m, _ = text(24, 12, "09.41", 12, 16, ink, 500)
    f.add(m)
    # signal
    bx = 316
    for i, h in enumerate((4, 6, 8, 10)):
        f.add(rect(bx + i * 4.5, 22 - h, 3, h, ink, 1))
    # wifi
    f.add(f'<g transform="translate(339,12)" fill="none" stroke="{ink}" stroke-width="1.6" stroke-linecap="round">'
          '<path d="M0 6.4a10 10 0 0 1 14 0"/><path d="M3 9.2a5.6 5.6 0 0 1 8 0"/><circle cx="7" cy="12.2" r="1.1" fill="' + ink + '"/></g>')
    # battery
    f.add(rect(359, 12.5, 21, 10, "none", 2.5, ink, 1.3))
    f.add(rect(361.6, 15, 14, 5, ink, 1.2))
    f.add(rect(381, 15.4, 1.8, 4.2, ink, 0.8))


def top_bar(f):
    status_bar(f)
    f.y += 44
    f.add(qmark(f.x, f.y + 16, 20))
    m, _ = text(f.x + 30, f.y + 11, "QURANOVA", 13, 16, C["text"])
    f.add(m)
    m, _ = text(f.x + 30, f.y + 28, "Agama Islam 1 · TI 1A", 11, 14, C["muted"])
    f.add(m)
    f.add(icon("menu", f.x + f.w - 38, f.y + 16, 20))
    f.y += 52


def nav_bar(f, items, selected):
    f.add(rect(f.x - M, f.y, W, 1, C["rule"]))
    f.y += 1
    f.add(rect(f.x - M, f.y, W, 78, C["surface"]))
    cw = W / len(items)
    for i, (key, label, ic) in enumerate(items):
        cx = i * cw
        active = key == selected
        if active:
            f.add(rect(cx + cw / 2 - 22, f.y + 9, 44, 26, C["raised"], 6))
        f.add(icon(ic, cx + cw / 2 - 10, f.y + 12, 20, C["ink"] if active else C["muted"]))
        tw = measure(label, 11)
        m, _ = text(cx + (cw - tw) / 2, f.y + 40, label, 11, 15,
                    C["ink"] if active else C["muted"])
        f.add(m)
    f.y += 78


def footer(f):
    f.gap(28)
    para(f, "Data contoh · QURANOVA 0.1", 11, 15, C["faint"])
    f.gap(24)


def svg(width, height, body, title=""):
    defs = (
        '<defs>'
        '<linearGradient id="grad-hero" x1="0" y1="0" x2="1" y2="1">'
        f'<stop offset="0" stop-color="{G["hero"][0]}"/>'
        f'<stop offset="1" stop-color="{G["hero"][1]}"/></linearGradient>'
        '<linearGradient id="grad-button" x1="0" y1="0" x2="0.35" y2="1">'
        f'<stop offset="0" stop-color="{G["button"][0]}"/>'
        f'<stop offset="1" stop-color="{G["button"][1]}"/></linearGradient>'
        '<linearGradient id="grad-bar" x1="0" y1="0" x2="1" y2="0">'
        f'<stop offset="0" stop-color="{G["bar"][0]}"/>'
        f'<stop offset="0.55" stop-color="{G["bar"][1]}"/>'
        f'<stop offset="1" stop-color="{G["bar"][2]}"/></linearGradient>'
        '<linearGradient id="grad-hero-bar" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0" stop-color="#DBEEE2"/>'
        '<stop offset="1" stop-color="#35AB7C"/></linearGradient>'
        '<linearGradient id="grad-cover" x1="0" y1="0" x2="0.9" y2="1">'
        f'<stop offset="0" stop-color="{G["cover"][0]}"/>'
        f'<stop offset="1" stop-color="{G["cover"][1]}"/></linearGradient>'
        '</defs>'
    )
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{width:g}" height="{height:g}" '
            f'viewBox="0 0 {width:g} {height:g}" role="img" aria-label="{esc(title)}">'
            f'{defs}{body}</svg>')
