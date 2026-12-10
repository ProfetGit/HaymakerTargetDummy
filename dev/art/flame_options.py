"""Flame icon options, mirror-exact left to right. -> dev/clips/flame/*.png"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parent.parent / "clips/flame"
C = {"o": (26, 14, 8), "W": (255, 255, 255), "Y": (255, 243, 160), "y": (255, 201, 51), "O": (255, 138, 31),
     "F": (226, 70, 27)}
SKY = (125, 160, 215)
TEN = ["..W....WWW.", ".WW...W...W", "..W...W..WW", "..W...W.W.W", "..W...WW..W", "..W...W...W", "WWWWW..WWW."]
ART = {
    "A": ["....O....", "...OOO...", "...OyO...", "..OOyOO..", ".OOyyyOO.", ".OyyYyyO.", ".OyYYYyO.", ".OOyYyOO.",
          "..FOOOF.."],
    "B": ["....O....", "....O....", "...OOO...", ".O.OyO.O.", ".OOOyOOO.", "OOyyyyyOO", "OOyYYYyOO", "FOyYYYyOF",
          ".FOOOOOF."],
    "C": ["...O...", "..OOO..", "..OOO..", ".OOyOO.", "OOyyyOO", "OyyYyyO", "OyYYYyO", ".OyyyO.", "..OOO.."],
}


def outlined(art, colour):
    h, w = len(art), len(art[0])
    filled = {(x, y): c for y, r in enumerate(art) for x, c in enumerate(r) if c != "."}
    im = Image.new("RGBA", (w + 2, h + 2))
    for x, y in filled:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                im.putpixel((x + dx + 1, y + dy + 1), C["o"] + (255,))
    for (x, y), c in filled.items():
        im.putpixel((x + 1, y + 1), (colour or C[c]) + (255,))
    return im


number = outlined(TEN, (255, 154, 46))
sheet_all = Image.new("RGB", (720 * 3, 440), SKY)
for i, (name, art) in enumerate(ART.items()):
    assert all(r == r[::-1] for r in art), name
    icon = outlined(art, None)
    sheet = Image.new("RGB", (30, 15), SKY)
    sheet.paste(icon, (12 - icon.width, (15 - icon.height) // 2), icon)
    sheet.paste(number, (14, 3), number)
    full = Image.new("RGB", (720, 440), SKY)
    full.paste(sheet.resize((720, 360), Image.NEAREST), (0, 0))
    full.paste(sheet.resize((120, 60), Image.NEAREST), (300, 370))
    full.save(OUT / f"{name}.png")
    sheet_all.paste(full, (i * 720, 0))
sheet_all.save(OUT / "all.png")
