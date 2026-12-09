"""out/shots/*.png -> v<N>_sheet.png: front, side, back, two 3/4 views, then the 10-block-distance read (game size and
black silhouette). 10 blocks at 1080p, FOV 70: 1 block = 1080 / (2*10*tan 35) = 77 px."""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
OUT = HERE / (sys.argv[1] if len(sys.argv) > 1 else "v1_sheet.png")
VIEWS = ["front", "side", "back", "three_quarter", "three_quarter_back"]
BG = (150, 190, 235)


def cut(name):
    im = Image.open(HERE / f"out/shots/{name}.png").convert("RGBA")
    a = np.array(im)
    m = a[:, :, 3] > 0
    if m.all():
        m = (np.abs(a[:, :, :3].astype(int) - a[0, 0, :3].astype(int)).sum(2) > 8)
        a[:, :, 3] = np.where(m, 255, 0)
        im = Image.fromarray(a)
    ys, xs = np.where(m)
    return im, (xs.min(), ys.min(), xs.max() + 1, ys.max() + 1)


cuts = {v: cut(v) for v in VIEWS}
y0 = min(b[1] for _, b in cuts.values())
y1 = max(b[3] for _, b in cuts.values())
pad = 30
tiles = [(v, im.crop((b[0] - pad, y0 - pad, b[2] + pad, y1 + pad))) for v, (im, b) in cuts.items()]
th = tiles[0][1].height
font = ImageFont.load_default(size=28)

# scale reference at the same px per unit: a 32 px player silhouette and a vanilla hay bale (review sheet only).
# The foot cross is 12 units wide in the front view and its bottom is the ground.
fim, fb = cuts["front"]
row = np.array(fim)[fb[3] - 3, :, 3]
unit = (np.where(row > 0)[0].max() - np.where(row > 0)[0].min() + 1) / 12
ground = tiles[0][1].height - pad - (y1 - fb[3])


def reference(u):
    ref = Image.new("RGBA", (round(36 * u), round(33 * u)), (0, 0, 0, 0))
    r = ImageDraw.Draw(ref)
    for x0, y0_, w, h in ((4, 0, 8, 8), (4, 8, 8, 12), (0, 8, 4, 12), (12, 8, 4, 12), (4, 20, 8, 12)):
        r.rectangle((round(x0 * u), round((y0_ + 1) * u), round((x0 + w) * u) - 1, round((y0_ + h + 1) * u) - 1), fill=(78, 98, 118, 255) if (x0, y0_) == (4, 0) else (45, 60, 75, 255))
    hay = Image.open(Path.home() / ".cache/mcsrc/26.3/res/assets/minecraft/textures/block/hay_block_side.png").convert("RGBA")
    side = round(16 * u)
    ref.alpha_composite(hay.resize((side, side), Image.NEAREST), (round(19 * u), ref.height - side))
    return ref


big = reference(unit)
tile = Image.new("RGBA", (big.width + 2 * pad, tiles[0][1].height), (0, 0, 0, 0))
tile.alpha_composite(big, (pad, ground - big.height))
tiles.append(("player and hay bale, same scale", tile))
width = sum(t.width for _, t in tiles)
# game size: front and 3/4 at the pixel height the entity covers 10 blocks away
small = []
for v in ("front", "three_quarter", "side"):
    im, b = cuts[v]
    c = im.crop(b)
    h = round(31 / 16 * 77)
    s = c.resize((round(c.width * h / c.height), h), Image.BOX)
    small.append(s)
    sil = Image.new("RGBA", s.size, (0, 0, 0, 0))
    sil.paste((0, 0, 0, 255), mask=s.getchannel("A").point(lambda x: 255 if x > 127 else 0))
    small.append(sil)
low = max(s.height for s in small) + 80
sheet = Image.new("RGBA", (width, th + 50 + low), BG + (255,))
d = ImageDraw.Draw(sheet)
x = 0
for v, t in tiles:
    sheet.alpha_composite(t, (x, 0))
    d.text((x + pad, th), v.replace("_", " "), fill=(20, 20, 20), font=font)
    x += t.width
x = pad
d.text((x, th + 50), "10 blocks away (1080p): colour and silhouette", fill=(20, 20, 20), font=font)
for s in small:
    sheet.alpha_composite(s, (x, th + 90))
    x += s.width + 50
ref = reference(77 / 16)
sheet.alpha_composite(ref, (x, th + 90 + (low - 80) - ref.height))
sheet.convert("RGB").save(OUT)
print(OUT, sheet.size)
