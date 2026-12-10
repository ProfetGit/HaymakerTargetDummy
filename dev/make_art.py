"""dev/icon/render.js frames + lettering.lua -> dist/icon-animated.webp, icon-512.png, banner-animated.webp, banner.png."""
import math
import random
import shutil
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ICON = ROOT / "dev/icon"
DIST = ROOT / "dist"
TEX = ROOT / "src/main/resources/assets/whimsy_dummy/textures"
FPS, HIT = 60, 24
INK = (26, 14, 8, 255)

raw = [Image.open(f).convert("RGBA") for f in sorted((ICON / "frames").glob("f*.png"))]
boxes = [im.getbbox() for im in raw]
union = (min(b[0] for b in boxes), min(b[1] for b in boxes), max(b[2] for b in boxes), max(b[3] for b in boxes))
rest = raw[0].getbbox()


def placed(frame, size, cx, foot, height):
    k = height / (rest[3] - rest[1])
    art = raw[frame].crop(union)
    art = art.resize((round(art.width * k), round(art.height * k)), Image.NEAREST)
    layer = Image.new("RGBA", size)
    x = round(cx - ((rest[0] + rest[2]) / 2 - union[0]) * k)
    y = round(foot - (rest[3] - union[1]) * k)
    layer.paste(art, (x, y), art)
    return layer


DIGITS = {"2": [".###.", "#...#", "....#", "..##.", ".#...", "#...#", "#####"],
          "7": ["#####", "#...#", "....#", "...#.", "..#..", "..#..", "..#.."]}


def number(text, fill):
    """As the game draws a crit (HudPass.digits): the game font, flat colour, a one-pixel outline, no shadow."""
    im = Image.new("RGBA", (6 * len(text) + 1, 9))
    px = im.load()
    on = [(1 + 6 * n + i, 1 + j) for n, c in enumerate(text) for j, row in enumerate(DIGITS[c])
          for i, v in enumerate(row) if v == "#"]
    for i, j in on:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                px[i + dx, j + dy] = INK
    for i, j in on:
        px[i, j] = fill
    return im


NUM = number("27", (255, 216, 61, 255))
SPARK = Image.open(TEX / "gui/burst_spark.png").convert("RGBA")
CHIPS_ART = Image.open(TEX / "entity/straw_chip.png").convert("RGBA")
BLADES = [CHIPS_ART.crop((5 * i, 0, 5 * i + 5, 6)) for i in range(3)]
rng = random.Random(7)
CHIPS = [(rng.uniform(-1, 0.5) if i % 3 else rng.uniform(0.3, 1.1), rng.uniform(-1.4, -0.5), rng.uniform(-500, 500),
          rng.uniform(0, 360), rng.uniform(0.8, 1.2)) for i in range(8)]


def effects(layer, frame, x, y, unit):
    """x, y: where the blow lands; unit: output px per pixel of the effects' art."""
    t = (frame - HIT) / FPS
    if t < 0:
        return
    if t < 1.1:
        for n, (vx, vy, spin, a0, s) in enumerate(CHIPS):
            life = max(0, 1 - t / 1.1)
            k = unit * 2 * s * (1 if life > 0.3 else life / 0.3)
            if k < 1:
                continue
            chip = BLADES[n % 3].resize((round(5 * k), round(6 * k)), Image.NEAREST)
            chip = chip.rotate(a0 + spin * t, Image.NEAREST, expand=True)
            px = x + vx * unit * 55 * (1 - math.exp(-3 * t))
            py = y + vy * unit * 40 * t + unit * 70 * t * t
            layer.alpha_composite(chip, (int(px - chip.width / 2), int(py - chip.height / 2)))
    i = int(t * 20)
    if i < 6:
        s = SPARK.crop((i * 48, 0, i * 48 + 48, 48))
        s = s.resize((round(48 * unit * 0.9), round(48 * unit * 0.9)), Image.NEAREST)
        layer.alpha_composite(s, (int(x - s.width / 2), int(y - s.height / 2)))
    if t < 1.5:
        pop = 1 + 0.8 * max(0, 1 - t / 0.1)
        fly = max(0, (t - 0.8) / 0.7)
        k = unit * 2 * pop * (1 - 0.5 * fly * fly if fly > 0.6 else 1)
        n = NUM.resize((round(NUM.width * k), round(NUM.height * k)), Image.NEAREST)
        if fly > 0:
            n.putalpha(n.getchannel("A").point(lambda a: int(a * max(0, 1 - fly))))
        cx = x + unit * 26 + unit * 10 * min(1, t * 3)
        cy = y - unit * 22 - unit * 8 * (1 - math.exp(-6 * t)) - unit * 16 * fly
        layer.alpha_composite(n, (int(cx - n.width / 2), int(cy - n.height / 2)))


def sky(w, h, cell, cx, cy):
    """Pixel sunburst."""
    small = Image.new("RGBA", (w // cell, h // cell), (45, 92, 138, 255))
    d = ImageDraw.Draw(small)
    for i in range(14):
        a = i * math.tau / 14 + 0.1
        r = (w + h) / cell
        o = (cx / cell, cy / cell)
        d.polygon([o] + [(o[0] + r * math.cos(a + e), o[1] + r * math.sin(a + e)) for e in (0, math.tau / 28)],
                  fill=(55, 108, 157, 255))
    return small.resize((w, h), Image.NEAREST)


def shadow(w, h, cx, foot, rx, cell):
    layer = Image.new("RGBA", (w // cell, h // cell))
    ImageDraw.Draw(layer).ellipse([(cx - rx) / cell, (foot - rx * .22) / cell, (cx + rx) / cell, (foot + rx * .16) / cell],
                                  fill=(14, 30, 52, 150))
    return layer.resize((w, h), Image.NEAREST)


def save(frames, name, size_limit_kib):
    d = [round((i + 1) * 1000 / FPS) - round(i * 1000 / FPS) for i in range(len(frames))]
    out = DIST / name
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=d, loop=0, lossless=True, method=4)
    print(name, out.stat().st_size // 1024, "KiB", "(budget %d)" % size_limit_kib)


DIST.mkdir(exist_ok=True)
icon_bg = sky(512, 512, 8, 240, 300)
icon_bg.alpha_composite(shadow(512, 512, 230, 468, 130, 8))
icons = []
for f in range(len(raw)):
    layer = placed(f, (512, 512), 230, 470, 390)
    effects(layer, f, 262, 280, 4)
    icons.append(Image.alpha_composite(icon_bg, layer).convert("RGB"))
STILL = HIT + 38
icons[STILL].save(DIST / "icon-512.png")
save([f.resize((256, 256), Image.NEAREST) for f in icons], "icon-animated.webp", 1024)


def text(name, scale):
    im = Image.open(ICON / f"{name}.png").convert("RGBA")
    return im.resize((im.width * scale, im.height * scale), Image.NEAREST)


W, H = 1536, 512
t1, t2, tag = text("title1", 11), text("title2", 7), text("tagline", 4)
ban_bg = sky(W, H, 8, 1240, 320)
ban_bg.alpha_composite(shadow(W, H, 1220, 470, 140, 8))
for im, y in ((t1, 100), (t2, 255), (tag, 372)):
    ban_bg.alpha_composite(im, (80, y))
banners = []
for f in range(len(raw)):
    layer = placed(f, (W, H), 1220, 474, 400)
    effects(layer, f, 1252, 278, 4)
    banners.append(Image.alpha_composite(ban_bg, layer).convert("RGB"))
def corners(im):
    """The stepped, see-through corners every banner of ours has: pixels cut per 8 px row from each corner."""
    im = im.convert("RGBA")
    clear = Image.new("RGBA", (8, 8))
    for row, cut in enumerate((4, 2, 1, 1)):
        for col in range(cut):
            for x in (col * 8, W - 8 - col * 8):
                for y in (row * 8, H - 8 - row * 8):
                    im.paste(clear, (x, y))
    return im


banners = [corners(f) for f in banners]
banners[STILL].save(DIST / "banner.png")
save(banners, "banner-animated.webp", 5120)
shutil.copy(DIST / "icon-512.png", ICON / "icon-512.png")
