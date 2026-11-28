"""QURANOVA design tokens, derived from the six supplied palette colours."""

# Source palette
SOURCE = {
    "ground": "#F2F8EE",
    "tint": "#DBEEE2",
    "surface": "#FAFAFF",
    "soft": "#35AB7C",
    "deep": "#094C2C",
    "emerald": "#0E9C66",
}

# Role mapping. Chrome stays achromatic apart from the ink, which is the
# palette's deep green; the emerald is the single data hue.
C = {
    "ground": "#FAFAFF",
    "surface": "#F2F8EE",
    "raised": "#DBEEE2",
    "border": "#D7E5D6",
    "rule": "#E4EFE2",
    "control": "#BFD5C3",
    "text": "#094C2C",
    "muted": "#4E6E5B",
    "faint": "#57715F",
    "ink": "#094C2C",
    "data": "#0E9C66",
    "soft": "#35AB7C",
    "dataBg": "#DBEEE2",
    "dataInk": "#094C2C",
    "posBg": "#DBEEE2",
    "posInk": "#094C2C",
    "negBg": "#FBEAE9",
    "negInk": "#8A1F1B",
    "warnBg": "#FAF1DC",
    "warnInk": "#7A5310",
    "neutralBg": "#E4EFE2",
    "neutralInk": "#3E5A4A",
    "white": "#FAFAFF",
}

# Gradients, built only from palette stops.
G = {
    "hero": ("#094C2C", "#0B7A4E"),
    "button": ("#094C2C", "#0B6B45"),
    "bar": ("#35AB7C", "#0E9C66", "#094C2C"),
    "cover": ("#094C2C", "#0E9C66"),
}

TONES = {
    "positive": ("posBg", "posInk"),
    "negative": ("negBg", "negInk"),
    "warning": ("warnBg", "warnInk"),
    "neutral": ("neutralBg", "neutralInk"),
    "data": ("dataBg", "dataInk"),
}

W = 393          # frame width, matching the 1080px @ 2.75 device
M = 16           # page margin
CW = W - 2 * M   # 361
RADIUS = 8
