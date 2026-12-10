"""Arrow icon options, 9x9, mirror-exact along the arrow's own axis. -> dev/clips/arrow/*.png"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parent.parent / "clips/arrow"
C = {"o": (26, 14, 8), "W": (255, 255, 255), "S": (186, 198, 220), "B": (192, 138, 74), "b": (122, 79, 40),
     "R": (255, 106, 92), "r": (184, 50, 60)}
SKY = (125, 160, 215)
SEVEN = ["WWWWW", "....W", "....W", "...W.", "..W..", "..W..", "..W.."]


def mirror(p):
    return 8 - p[1], 8 - p[0]


def shape(head, shaft, fletch):
    art = {}
    for part in (shaft, fletch, head):
        for p, c in part.items():
            art[p] = art[mirror(p)] = c
    assert all(art[mirror(p)] == c for p, c in art.items())
    return art


line = {(x, 8 - x): "B" for x in range(0, 8)}
thick = {**line, **{(x, 7 - x): "b" for x in range(1, 7)}}
# G: bold two-pixel head, thick shaft, no feathers
G = shape({**{(x, y): "W" for x in range(2, 9) for y in (0, 1) if x - y >= 2},
           **{(x, y): "W" for x in (7, 8) for y in range(7)}}, thick, {})
# the tail is a small copy of the head: a red chevron around the shaft's end
tail = {(0, 6): "R", (1, 6): "R", (2, 6): "R"}
# L: open head, thin shaft, red chevron tail
L = shape({**{(x, 0): "W" for x in range(4, 9)}, (7, 1): "W"}, {(x, 8 - x): "B" for x in range(1, 8)}, tail)
# M: solid head, thin shaft, red chevron tail
M = shape({(x, y): "W" for x in range(9) for y in range(9) if x - y >= 4}, {(x, 8 - x): "B" for x in range(1, 8)}, tail)


# L shortened: same open head, a shorter stick, quieter tails
head = {**{(x, 0): "W" for x in range(4, 9)}, (7, 1): "W"}


def stick(start):
    return {(x, 8 - x): "B" for x in range(start, 8)}


N = shape(head, stick(2), {})
O = shape(head, stick(2), {(2, 5): "S", (3, 5): "S"})
P = shape(head, stick(1), {(1, 6): "S", (2, 6): "S"})


# red tails on L with nothing sticking out past them
Q = shape(head, stick(2), tail)
R = shape(head, stick(2), {**tail, (1, 7): "R"})
T = shape(head, stick(3), {(1, 6): "R", (2, 6): "R"})


# Q with a shorter-armed point: one or two pixels off each side
U = shape({**{(x, 0): "W" for x in range(5, 9)}, (7, 1): "W"}, stick(2), tail)
V = shape({**{(x, 0): "W" for x in range(6, 9)}, (7, 1): "W"}, stick(2), tail)


def outlined(art, w, h):
    im = Image.new("RGBA", (w + 2, h + 2))
    for x, y in art:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                im.putpixel((x + dx + 1, y + dy + 1), C["o"] + (255,))
    for (x, y), c in art.items():
        im.putpixel((x + 1, y + 1), C[c] + (255,))
    return im


seven = outlined({(x, y): "W" for y, r in enumerate(SEVEN) for x, c in enumerate(r) if c == "W"}, 5, 7)
for name, art in (("Q", Q), ("U", U), ("V", V)):
    left, top = min(x for x, _ in art), min(y for _, y in art)
    art = {(x - left, y - top): c for (x, y), c in art.items()}
    w, h = max(x for x, _ in art) + 1, max(y for _, y in art) + 1
    icon = outlined(art, w, h)
    sheet = Image.new("RGB", (30, 15), SKY)
    sheet.paste(icon, (11 - icon.width, (15 - icon.height) // 2), icon)
    sheet.paste(seven, (13, 3), seven)
    big = sheet.resize((720, 360), Image.NEAREST)
    small = sheet.resize((120, 60), Image.NEAREST)
    full = Image.new("RGB", (720, 440), SKY)
    full.paste(big, (0, 0))
    full.paste(small, (300, 370))
    full.save(OUT / f"{name}.png")
