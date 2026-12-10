"""Explosion icon options, mirror-exact left to right. -> dev/clips/blast/*.png"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parent.parent / "clips/blast"
C = {"o": (26, 14, 8), "W": (255, 255, 255), "Y": (255, 243, 160), "y": (255, 201, 51), "O": (255, 138, 31),
     "F": (226, 70, 27), "k": (94, 78, 74), "K": (160, 146, 138), "R": (255, 106, 92),
     "P": (244, 212, 255), "p": (217, 140, 255), "M": (162, 79, 224)}
SKY = (125, 160, 215)
TEN = ["..W....WWW.", ".WW...W...W", "..W...W..WW", "..W...W.W.W", "..W...WW..W", "..W...W...W", "WWWWW..WWW."]
ART = {
    # eight rays
    "A": ["....F....", ".F..O..F.", "..O.y.O..", "...yYy...", "FOyYWYyOF", "...yYy...", "..O.y.O..", ".F..O..F.",
          "....F...."],
    # spiky fireball
    "B": ["....F....", ".F.FOF.F.", "..FOyOF..", ".FOyYyOF.", "FOyYWYyOF", ".FOyYyOF.", "..FOyOF..", ".F.FOF.F.",
          "....F...."],
    # round bomb with a lit fuse
    "C": ["....Y....", "...yOy...", "....K....", "...kkk...", "..kKKKk..", ".kKkkkKk.", ".kkkkkkk.", "..kkkkk..",
          "...kkk..."],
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


number = outlined(TEN, (255, 90, 74))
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
