from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
FRAMES = HERE.parents[2] / "tools/ModTest/.work/WhimsyDummy/26.3-fabric-moves/out/frames"
for STYLE in ["storybook", "cartoon"]:
  NAMES = "fist sword axe mace spear pickaxe shovel hoe arrow blast fire magic poison".split()
  LABELS = {"spear": "spear / trident", "blast": "explosion"}
  CROP = (340, 20, 940, 700)
  W, H, BAR, COLS = 300, 340, 28, 5

  clips = {n: [Image.open(f).convert("RGB").crop(CROP).resize((W, H), Image.LANCZOS)
               for f in sorted((FRAMES / f"move_{STYLE}_{n}").glob("f*.png"))] for n in NAMES}
  count = min(len(c) for c in clips.values())
  rows = -(-len(NAMES) // COLS)
  frames = []
  for i in range(count):
      page = Image.new("RGB", (W * COLS, (H + BAR) * rows), (24, 18, 14))
      draw = ImageDraw.Draw(page)
      for k, n in enumerate(NAMES):
          x, y = k % COLS * W, k // COLS * (H + BAR)
          draw.text((x + 10, y + 5), LABELS.get(n, n).upper(), (255, 236, 190), font=ImageFont.load_default(size=16))
          page.paste(clips[n][i], (x, y + BAR))
      frames.append(page)
  durations = [33] * count
  durations[-1] = 600
  out = HERE / f"clips/moves_{STYLE}.webp"
  frames[0].save(out, save_all=True, append_images=frames[1:], duration=durations, loop=0, quality=80, method=4)
  print(out, count, out.stat().st_size // 1024, "KB")
