"""In-game frames of scene `model` (plain run and shader run) -> final_sheet.png, final_faces.png, face_<name>.png."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
RUNS = HERE.parents[3] / "tools/ModTest/.work/WhimsyDummy"
PLAIN, SHADER = RUNS / "26.3-fabric-model/out/frames", RUNS / "26.3-fabric-model-shaders/out/frames"
FONT = ImageFont.load_default(size=30)


def frame(run, name):
    return Image.open(run / name / "f000.png").convert("RGB")


def row(title, run, views):
    tiles = []
    for name, label in views:
        im = frame(run, name)
        if name == "model_ten_blocks":
            im = im.crop((490, 210, 790, 510)).resize((600, 600), Image.NEAREST)
            label += " (2x)"
        else:
            im = im.crop((340, 40, 940, 640))
        ImageDraw.Draw(im).text((14, 10), label, fill=(255, 255, 255), font=FONT, stroke_width=3, stroke_fill=(0, 0, 0))
        tiles.append(im)
    out = Image.new("RGB", (600 * len(tiles), 650), (24, 24, 24))
    ImageDraw.Draw(out).text((14, 8), title, fill=(255, 255, 255), font=FONT)
    for i, t in enumerate(tiles):
        out.paste(t, (600 * i, 50))
    return out


rows = [row("plain (noon)", PLAIN, [("model_front", "front"), ("model_three_quarter", "three quarter"), ("model_side", "side"),
                                    ("model_back", "back"), ("model_ten_blocks", "10 blocks")]),
        row("Complementary shaders, noon", SHADER, [("model_front", "front"), ("model_three_quarter", "three quarter"),
                                                    ("model_side", "side"), ("model_back", "back"), ("model_ten_blocks", "10 blocks")]),
        row("Complementary shaders, golden hour", SHADER, [("model_golden_front", "front"), ("model_golden", "three quarter")])]
sheet = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (24, 24, 24))
y = 0
for r in rows:
    sheet.paste(r, (0, y))
    y += r.height
sheet.save(HERE / "final_sheet.png")

faces = []
for key, label in (("x", "1: X eyes, flat mouth"), ("buttons", "2: button eyes, no mouth"), ("determined", "3: small eyes, flat mouth")):
    im = frame(SHADER, "model_face_" + key).crop((340, 0, 940, 600))
    im.save(HERE / f"face_{key}.png")
    ImageDraw.Draw(im).text((14, 10), label, fill=(255, 255, 255), font=FONT, stroke_width=3, stroke_fill=(0, 0, 0))
    faces.append(im)
out = Image.new("RGB", (1800, 600))
for i, im in enumerate(faces):
    out.paste(im, (600 * i, 0))
out.save(HERE / "final_faces.png")
print("final_sheet.png", sheet.size, "final_faces.png", out.size)
