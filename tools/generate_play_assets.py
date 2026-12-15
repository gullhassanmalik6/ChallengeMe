#!/usr/bin/env python3
"""Generate Play Store graphics for ChallengeMe (icon 512, feature 1024x500).

Usage: python3 tools/generate_play_assets.py [output-dir]
Defaults to ./play-assets. Requires Pillow. The generated PNGs are store
assets, not app resources; the in-app icon is the adaptive icon in res/.
"""
import math
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

VIOLET_DARK = (46, 16, 101)
VIOLET = (76, 29, 149)
VIOLET_LIGHT = (124, 58, 237)
AMBER = (251, 191, 36)
WHITE = (255, 255, 255)
LAVENDER = (237, 233, 254)


def gradient(size, start, end, diagonal=True):
    w, h = size
    img = Image.new("RGB", size, start)
    px = img.load()
    for y in range(h):
        for x in range(w):
            t = (x + y) / (w + h) if diagonal else y / h
            px[x, y] = tuple(int(start[i] + (end[i] - start[i]) * t) for i in range(3))
    return img


def draw_mark(draw, cx, cy, r, ring_width):
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=WHITE, width=ring_width)
    # amber check inside the ring
    pts = [(cx - r * 0.45, cy + r * 0.02), (cx - r * 0.12, cy + r * 0.38),
           (cx + r * 0.55, cy - r * 0.42)]
    draw.line(pts, fill=AMBER, width=int(ring_width * 1.15), joint="curve")
    for x, y in (pts[0], pts[-1]):
        rr = ring_width * 0.57
        draw.ellipse([x - rr, y - rr, x + rr, y + rr], fill=AMBER)


def font(size, bold=True):
    names = [
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold
        else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf" if bold
        else "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf",
    ]
    for name in names:
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            continue
    return ImageFont.load_default()


def icon(path):
    img = gradient((512, 512), VIOLET, VIOLET_LIGHT)
    d = ImageDraw.Draw(img)
    d.ellipse([56, 56, 456, 456], fill=(91, 33, 182))
    draw_mark(d, 256, 256, 128, 34)
    img.save(path)


def feature_graphic(path):
    img = gradient((1024, 500), VIOLET_DARK, VIOLET_LIGHT)
    d = ImageDraw.Draw(img)
    # soft decorative rings, right side
    for r, alpha in [(300, 40), (230, 55), (165, 70)]:
        overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
        od = ImageDraw.Draw(overlay)
        od.ellipse([800 - r, 250 - r, 800 + r, 250 + r],
                   outline=(255, 255, 255, alpha), width=26)
        img.paste(Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB"), (0, 0))
        d = ImageDraw.Draw(img)
    draw_mark(d, 800, 250, 105, 28)
    d.text((64, 120), "ChallengeMe", font=font(84), fill=WHITE)
    d.text((66, 226), "One day. One challenge.", font=font(42, bold=False), fill=LAVENDER)
    d.text((66, 282), "A better you.", font=font(42, bold=False), fill=LAVENDER)
    d.rounded_rectangle([64, 362, 64 + 540, 362 + 58], radius=29, fill=AMBER)
    d.text((64 + 28, 362 + 12), "Daily challenges · XP · Streaks",
           font=font(28), fill=VIOLET_DARK)
    img.save(path)


if __name__ == "__main__":
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("play-assets")
    out.mkdir(parents=True, exist_ok=True)
    icon(out / "play-icon-512.png")
    feature_graphic(out / "feature-graphic-1024x500.png")
    print(f"Wrote {out}/play-icon-512.png and {out}/feature-graphic-1024x500.png")
