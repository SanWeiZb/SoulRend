#!/usr/bin/env python3
"""Generates the pixel-art textures for SoulRend.

Run from the project root with Pillow available:
    python tools/generate_textures.py
The PNG files are committed to the repository, so this script is only needed
when changing the artwork.
"""
from pathlib import Path
import random
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src" / "main" / "resources" / "assets" / "soulrend" / "textures"
PREVIEW = ROOT / "docs" / "preview.png"

T = 16


def rgba(hex_color, alpha=255):
    hex_color = hex_color.lstrip("#")
    return (int(hex_color[0:2], 16), int(hex_color[2:4], 16), int(hex_color[4:6], 16), alpha)


def art(rows, palette):
    if len(rows) != T:
        raise ValueError("expected %d rows, got %d" % (T, len(rows)))
    for i, row in enumerate(rows):
        if len(row) != T:
            raise ValueError("row %d has length %d, expected %d: %r" % (i, len(row), T, row))
    img = Image.new("RGBA", (T, T), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                if ch not in palette:
                    raise KeyError("unknown palette entry %r" % ch)
                px[x, y] = palette[ch]
    return img


def noise(img, amount=4, seed=1):
    rng = random.Random(seed)
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            d = rng.randint(-amount, amount)
            px[x, y] = (max(0, min(255, r + d)), max(0, min(255, g + d)), max(0, min(255, b + d)), a)
    return img


# ---------------------------------------------------------------- item art
shard_palette = {
    "#": rgba("#170a2a"),
    "D": rgba("#4b2377"),
    "P": rgba("#8242c4"),
    "C": rgba("#3d9fd0"),
    "L": rgba("#a8efff"),
    "W": rgba("#ffffff"),
}
shard = art([
    "................",
    ".......##.......",
    "......#LC#......",
    ".....#LCWC#.....",
    ".....#LCWC#.....",
    "....#LCWPPC#....",
    "...#LCWPPPPC#...",
    "...#LCWPPPPP#...",
    "..#LCWPPPDD#....",
    "..#LCWPPP#......",
    "...#LCPPD#......",
    "....#CCD#.......",
    ".....#DD#.......",
    "......##........",
    "................",
    "................",
], shard_palette)

blade_palette = {
    "#": rgba("#160a26"),
    "L": rgba("#b6f7ff"),
    "C": rgba("#4fc6ef"),
    "G": rgba("#be58e8"),
    "g": rgba("#f0a8ff"),
    "h": rgba("#5b3a82"),
    "H": rgba("#8f66bd"),
}
blade = art([
    "................",
    "..............##",
    "............#LC#",
    "...........#LC#.",
    "..........#LC#..",
    ".........#LC#...",
    "........#LC#....",
    ".......#LC#.....",
    "......#LC#......",
    ".....#LC#.......",
    "....#GG#........",
    "...#GgG#........",
    "..#hh#..........",
    ".#hh#...........",
    ".#HH#...........",
    ".####...........",
], blade_palette)

charge_palette = {
    "#": rgba("#160a26"),
    "P": rgba("#7b3fc0"),
    "C": rgba("#4cc5ea"),
    "L": rgba("#b5f4ff"),
    "W": rgba("#ffffff"),
}
charge = art([
    "................",
    "......####......",
    "....##PPPP##....",
    "...#PPCCCCPP#...",
    "..#PCCCLLCCCP#..",
    "..#PCLLWWLLCP#..",
    ".#PCLLWWWWLLCP#.",
    ".#PCLWWWWWWLCP#.",
    ".#PCLWWWWWWLCP#.",
    ".#PCLLWWWWLLCP#.",
    ".#PPCLLWWLLCPP#.",
    "..#PCCLLLLCCP#..",
    "..#PPCCCCCCPP#..",
    "...#PPCCCCPP#...",
    "....##PPPP##....",
    "......####......",
], charge_palette)

# ---------------------------------------------------------------- block art
def make_soul_crystal_block():
    rng = random.Random(20261214)
    img = Image.new("RGBA", (T, T), rgba("#170d29"))
    px = img.load()

    # Tileable dark stone base with a touch of grain.
    for y in range(T):
        for x in range(T):
            v = rng.randint(-5, 6)
            px[x, y] = (24 + v, 13 + v, 43 + v, 255)

    # Four crystal tiles that wrap around the edges, so the texture tiles cleanly.
    centers = [(3, 3), (11, 3), (3, 11), (11, 11)]
    facet = {
        (-1, -1): rgba("#a9f4ff"),
        (1, -1): rgba("#6f5fcb"),
        (-1, 1): rgba("#9a55d8"),
        (1, 1): rgba("#45307f"),
    }
    edge = rgba("#1d1033")
    glint = rgba("#e8fdff")

    for cy in range(0, T, 8):
        for cx in range(0, T, 8):
            # shifted cell center, wrapped into the tile
            center_x = (cx + 3) % T
            center_y = (cy + 3) % T
            for dy in range(-4, 5):
                for dx in range(-4, 5):
                    dist = abs(dx) + abs(dy)
                    if dist > 4:
                        continue
                    x = (center_x + dx) % T
                    y = (center_y + dy) % T
                    if dist == 4:
                        px[x, y] = edge
                    else:
                        sx = -1 if dx < 0 else 1
                        sy = -1 if dy < 0 else 1
                        # blend toward the centre for a faceted highlight
                        col = facet[(sx, sy)]
                        if dist <= 1:
                            col = glint if (dx <= 0 and dy <= 0) else col
                        px[x, y] = col

    # Darker seams framing each 8x8 tile for a blocky, crystalline look.
    for i in range(T):
        for (x, y) in ((i, 7), (7, i)):
            r, g, b, a = px[x, y]
            px[x, y] = (max(0, r - 22), max(0, g - 22), max(0, b - 22), a)
    return noise(img, 3, seed=11)


def make_soul_lamp():
    palette = {
        "#": rgba("#100919"),
        "D": rgba("#4f3a70"),
        "P": rgba("#7a46ba"),
        "C": rgba("#4cc5ea"),
        "L": rgba("#b5f4ff"),
        "W": rgba("#ffffff"),
    }
    rows = [
        "################",
        "#DDDDDDDDDDDDDD#",
        "#D############D#",
        "#D#PCCCCCCCCP#D#",
        "#D#PCCCCCCCCP#D#",
        "#D#PCLLLLLLCP#D#",
        "#D#PCLLLLLLCP#D#",
        "#D#PCLWWWWLCP#D#",
        "#D#PCLWWWWLCP#D#",
        "#D#PCLLLLLLCP#D#",
        "#D#PCLLLLLLCP#D#",
        "#D#PCCCCCCCCP#D#",
        "#D#PCCCCCCCCP#D#",
        "#D############D#",
        "#DDDDDDDDDDDDDD#",
        "################",
    ]
    return art(rows, palette)


soul_crystal_block = make_soul_crystal_block()
soul_lamp = make_soul_lamp()

# ---------------------------------------------------------------- save files
outputs = {
    "items/soul_shard.png": shard,
    "items/soul_blade.png": blade,
    "items/soulfire_charge.png": charge,
    "blocks/soul_crystal_block.png": soul_crystal_block,
    "blocks/soul_lamp.png": soul_lamp,
}
for relative, image in outputs.items():
    target = TEX / relative
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target)
    print("wrote", target.relative_to(ROOT))

# ---------------------------------------------------------------- preview sheet
scale = 12
pad = 24
label_h = 34
items = [
    ("soul_shard", shard),
    ("soul_blade", blade),
    ("soulfire_charge", charge),
    ("soul_crystal_block", soul_crystal_block),
    ("soul_lamp", soul_lamp),
]
cell = T * scale
width = pad + len(items) * (cell + pad)
height = pad + cell + label_h + pad
sheet = Image.new("RGBA", (width, height), rgba("#100d18"))
draw = ImageDraw.Draw(sheet)
try:
    font = ImageFont.truetype("C:/Windows/Fonts/segoeui.ttf", 16)
except Exception:
    font = ImageFont.load_default()
for i, (name, image) in enumerate(items):
    x = pad + i * (cell + pad)
    y = pad
    # subtle checker panel for transparent item textures
    for cy in range(0, cell, scale * 2):
        for cx in range(0, cell, scale * 2):
            shade = rgba("#1a1624") if ((cx // (scale * 2) + cy // (scale * 2)) % 2 == 0) else rgba("#211b2e")
            draw.rectangle([x + cx, y + cy, x + cx + scale * 2 - 1, y + cy + scale * 2 - 1], fill=shade)
    large = image.resize((cell, cell), Image.NEAREST)
    sheet.alpha_composite(large, (x, y))
    bbox = draw.textbbox((0, 0), name, font=font)
    draw.text((x + (cell - (bbox[2] - bbox[0])) / 2, y + cell + 10), name, font=font, fill=rgba("#d8d2e8"))
PREVIEW.parent.mkdir(parents=True, exist_ok=True)
sheet.save(PREVIEW)
print("wrote", PREVIEW.relative_to(ROOT))
