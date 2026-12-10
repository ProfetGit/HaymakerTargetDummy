"""Frames of selftest scene `reactions` -> dev/clips/: the three styles side by side (60 fps WebP) and a contact sheet
per style. Run the scene first: mt.py WhimsyDummy run 26.3 fabric --var scene=reactions"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
FRAMES = HERE.parents[2] / "tools/ModTest/.work/WhimsyDummy/26.3-fabric-reactions/out/frames"
OUT = HERE / "clips"
STYLES = [("storybook", "A: Storybook"), ("cartoon", "B: Cartoon"), ("actions", "C: Actions & Stuff")]
# the dummy and its straw in the 1280x720 frames
CROP = (350, 60, 930, 660)
BAR = 56
REST = 700


def label(text, width):
    small = Image.new("RGB", (width // 3, BAR // 3), (24, 18, 14))
    draw = ImageDraw.Draw(small)
    font = ImageFont.load_default(size=13)
    draw.fontmode = "1"
    draw.text(((small.width - draw.textlength(text, font=font)) / 2, 2), text, (255, 236, 190), font=font)
    return small.resize((width, BAR), Image.NEAREST)


def load(style, kind):
    files = sorted((FRAMES / f"{style}_{kind}").glob("f*.png"))
    assert files, f"no frames for {style}_{kind}"
    return [Image.open(f).convert("RGB").crop(CROP) for f in files]


def clip(kind):
    columns = [load(style, kind) for style, _ in STYLES]
    count = min(len(c) for c in columns)
    w, h = CROP[2] - CROP[0], CROP[3] - CROP[1]
    labels = [label(text, w) for _, text in STYLES]
    frames = []
    for i in range(count):
        page = Image.new("RGB", (w * 3 + 8, h + BAR), (24, 18, 14))
        for n, column in enumerate(columns):
            page.paste(labels[n], (n * (w + 4), 0))
            page.paste(column[i], (n * (w + 4), BAR))
        frames.append(page)
    durations = [17 if i % 3 < 2 else 16 for i in range(count)]
    durations[-1] = REST
    out = OUT / f"reactions_{kind}.webp"
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=durations, loop=0, quality=82, method=4)
    print(out, count, "frames", out.stat().st_size // 1024, "KB")


def sheet(style):
    rows = []
    for kind in ("hit", "crit", "front"):
        frames = load(style, kind)
        picked = [(i, frames[i].resize((232, 240))) for i in range(4, len(frames), 4)]
        rows.append((kind, picked))
    cols = 9
    height = sum((len(p) + cols - 1) // cols * 254 for _, p in rows)
    page = Image.new("RGB", (cols * 232, height), (24, 18, 14))
    draw = ImageDraw.Draw(page)
    y = 0
    for kind, picked in rows:
        for n, (i, frame) in enumerate(picked):
            x, row = n % cols * 232, y + n // cols * 254
            draw.text((x + 4, row + 2), f"{kind} {(i - 6) / 60:+.2f}s", (255, 236, 190))
            page.paste(frame, (x, row + 14))
        y += (len(picked) + cols - 1) // cols * 254
    out = OUT / f"sheet_{style}.png"
    page.save(out)
    print(out)


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    for kind in ("hit", "crit", "front"):
        clip(kind)
    for style, _ in STYLES:
        sheet(style)
