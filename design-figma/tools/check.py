"""Geometry + pixel checks for the exported frames."""
import glob
import os
import re
import sys

sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
from svgkit import measure

ROOT = os.path.join(os.path.dirname(__file__), "..")
TEXT = re.compile(r'<text ([^>]*)>(.*?)</text>', re.S)
SPAN = re.compile(r'<tspan x="([0-9.]+)"[^>]*>(.*?)</tspan>', re.S)
problems = 0

for path in sorted(glob.glob(os.path.join(ROOT, "screens", "*.svg"))):
    name = os.path.basename(path)
    src = open(path, encoding="utf-8").read()
    h = float(re.search(r'height="([0-9.]+)"', src).group(1))
    for attrs, inner in TEXT.findall(src):
        size = float(re.search(r'font-size="([0-9.]+)"', attrs).group(1))
        weight = int(re.search(r'font-weight="([0-9]+)"', attrs).group(1))
        family = "Geist Mono" if 'font-family="Geist Mono"' in attrs else "Geist"
        arabic = "Naskh" in attrs
        anchor = re.search(r'text-anchor="([a-z]+)"', attrs).group(1)
        if arabic:
            continue
        for x, content in SPAN.findall(inner):
            x = float(x)
            w = measure(content.replace("&amp;", "&").replace("&quot;", '"'),
                        size, family, weight)
            right = x + w if anchor == "start" else (x + w / 2 if anchor == "middle" else x)
            if right > 381.5:
                print(f"{name}: text right {right:.1f} > 381  {content[:40]!r}")
                problems += 1
    img = Image.open(os.path.join(ROOT, "preview", name.replace(".svg", ".png"))).convert("RGB")
    if abs(img.height - h) > 3:
        print(f"{name}: png {img.height} != svg {h}")
        problems += 1
    colors = img.getcolors(maxcolors=2_000_000)
    total = img.width * img.height
    top = sorted(colors, reverse=True)[:4]
    print(f"{name}: {img.width}x{img.height}  top={[(c, n * 100 // total) for n, c in top]}")

print("problems:", problems)
