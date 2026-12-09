"""out/shots/<v>_*.png -> options_ac_sheet.png (B was dropped at the critic): one row per option (front, three-quarter, back, 10 blocks away at 1080p
FOV 70 = 77 px per block, colour and silhouette) with a player silhouette at the same scale."""
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
BG = (150, 190, 235)
VIEWS = ["front", "three_quarter", "back"]
TITLES = {"a": "A  one round sack, button eyes, stitched smile", "b": "B  head and body sacks, peg arms, X eyes",
          "c": "C  no face: fat bop-bag sack, big straw tuft"}


def font(size):
    for p in ("/usr/share/fonts/TTF/DejaVuSans-Bold.ttf", "/usr/share/fonts/noto/NotoSans-Bold.ttf"):
        if Path(p).exists():
            return ImageFont.truetype(p, size)
    return ImageFont.load_default(size=size)


def cut(v, n):
    im = Image.open(HERE / f"out/shots/{v}_{n}.png").convert("RGBA")
    a = np.array(im)
    m = a[:, :, 3] > 0
    if m.all():
        m = np.abs(a[:, :, :3].astype(int) - a[0, 0, :3].astype(int)).sum(2) > 8
        a[:, :, 3] = np.where(m, 255, 0)
        im = Image.fromarray(a)
    ys, xs = np.where(m)
    return im.crop((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1))


cuts = {v: {n: cut(v, n) for n in VIEWS} for v in "ac"}
# px per model unit from the plinth: 10 units wide on the bottom rows of every front view
row = np.array(cuts["a"]["front"])[-3, :, 3]
unit = (np.where(row > 0)[0].max() - np.where(row > 0)[0].min() + 1) / 10


def player(u):
    ref = Image.new("RGBA", (round(16 * u), round(32 * u)), (0, 0, 0, 0))
    r = ImageDraw.Draw(ref)
    for x, y, w, h in ((4, 0, 8, 8), (4, 8, 8, 12), (0, 8, 4, 12), (12, 8, 4, 12), (4, 20, 8, 12)):
        r.rectangle((round(x * u), round(y * u), round((x + w) * u) - 1, round((y + h) * u) - 1),
                    fill=(78, 98, 118, 255) if y == 0 else (45, 60, 75, 255))
    return ref


big = player(unit)
colw = {n: max(cuts[v][n].width for v in "ac") + 60 for n in VIEWS}
rowh = max(im.height for v in cuts.values() for im in v.values()) + 30
FAR = 660
width = big.width + 60 + sum(colw.values()) + FAR
sheet = Image.new("RGBA", (width, (rowh + 60) * 2), BG + (255,))
d = ImageDraw.Draw(sheet)
for i, v in enumerate("ac"):
    y = i * (rowh + 60)
    ground = y + 60 + rowh - 10
    if i:
        d.line((0, y, width, y), fill=(60, 90, 130), width=4)
    d.text((24, y + 12), TITLES[v], fill=(15, 25, 40), font=font(36))
    sheet.alpha_composite(big, (30, ground - big.height))
    x = big.width + 60
    for n in VIEWS:
        im = cuts[v][n]
        sheet.alpha_composite(im, (x + (colw[n] - im.width) // 2, ground - im.height))
        x += colw[n]
    # game size, 10 blocks
    f = cuts[v]["front"]
    k = (77 / 16) / unit
    x += 20
    d.text((x, ground - 250), "10 blocks away", fill=(15, 25, 40), font=font(24))
    for n in ("front", "three_quarter"):
        s = cuts[v][n]
        s = s.resize((max(1, round(s.width * k)), max(1, round(s.height * k))), Image.BOX)
        sheet.alpha_composite(s, (x, ground - s.height))
        x += s.width + 24
    s = cuts[v]["front"]
    s = s.resize((round(s.width * k), round(s.height * k)), Image.BOX)
    sil = Image.new("RGBA", s.size, (0, 0, 0, 0))
    sil.paste((0, 0, 0, 255), mask=s.getchannel("A").point(lambda a: 255 if a > 127 else 0))
    sheet.alpha_composite(sil, (x, ground - sil.height))
    x += sil.width + 24
    p = player(77 / 16)
    sheet.alpha_composite(p, (x, ground - p.height))
sheet.convert("RGB").save(HERE / "options_ac_sheet.png")
print(HERE / "options_ac_sheet.png", sheet.size)
