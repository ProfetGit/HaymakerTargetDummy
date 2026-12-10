"""Writes icons.lua (Aseprite) for the number icons: arrow, flame, star, burst. `python3 icons.py <1|2|3>`; 3 ships.
11x11 cells: up to 9x9 colour art with a 1px outline in the digits' outline colour."""
import subprocess, sys
from pathlib import Path

PAL = {"o": "1a0e08",
       # steel, wood, feather
       "W": "ffffff", "S": "cfd8e6", "s": "8793ab", "B": "c08a4a", "b": "7a4f28", "R": "ff6a5c", "r": "b8323c",
       # fire
       "Y": "fff3a0", "y": "ffc933", "O": "ff8a1f", "F": "e2461b", "f": "9e2314",
       # magic
       "P": "f4d4ff", "p": "d98cff", "M": "a24fe0", "m": "6a2aa8", "C": "9ff4ff",
       # poison
       "G": "5fc846", "g": "348228", "l": "aaf078", "H": "e1ffc8",
       # blast
       "k": "5e4e4a", "K": "a0928a"}

V1 = [  # same 7x7 shapes, colour ramps instead of one tint
    ["..SSSSW", "....SSS", "...BbsS", "R..Bb.s", "rRB....", ".rR....", "rr.r..."],
    ["...y...", "..yy...", "..OOy.O", ".OOyOOO", "OOyYYOO", "FOyYYOF", ".FFFFF."],
    ["...P...", "..PpM..", "PppppMM", ".pppMM.", "..pMm..", ".pM.Mm.", ".M...m."],
    ["...F...", ".F.O.F.", "..OyO..", "FOyWyOF", "..OyO..", ".F.O.F.", "...F..."],
]
V2 = [  # 9x9: real objects with volume
    ["....WWWWW", ".....WSSs", "......SSs", ".....BSss", "....Bb..s", "R..Bb....", "rRBb.....", ".rRR.....", "..rr....."],
    ["....y....", "...yy....", "...Oy..O.", "..OOy.OO.", ".OOyyOOOF", "OOyyYyyOF", "OOyYWYyOF", "FOyYWYOFf", ".FFOOOFf."],
    ["....P....", "...PpM...", "...ppM...", "PPpPWpMMM", ".ppWWpMm.", "..ppppM..", "..ppMMm..", ".pMm.mMm.", ".Mm...mm."],
    ["F...y...F", ".F..y..F.", "..FOyOF..", "..OyYyO..", "yyyYWYyyy", "..OyYyO..", "..FOyOF..", ".F..y..F.", "F...y...F"],
]
V3 = [  # cleaner silhouettes, one light from the top left, a glint each
    [".....WWWW", ".......WW", "......B.W", ".....B..W", "....B....", "...B.....", "RRR......", "..R......", "..R......"],  # picked: U
    ["....O....", "....O....", "...OOO...", ".O.OyO.O.", ".OOOyOOO.", "OOyyyyyOO", "OOyYYYyOO", "FOyYYYyOF", ".FOOOOOF."],  # picked: B
    ["....M....", "....p....", "...pPp...", "..pPWPp..", "MpPWWWPpM", "..pPWPp..", "...pPp...", "....p....", "....M...."],  # picked: A
    ["....Y....", "...yOy...", "....K....", "...kkk...", "..kKKKk..", ".kKkkkKk.", ".kkkkkkk.", "..kkkkk..", "...kkk..."],  # picked: C
    ["..lllll..", ".GGGGGGG.", "GGGGGGGGG", "GooGGGooG", "GooGGGooG", "GGGGoGGGG", ".GGGGGGG.", "..GoGoG..", "..gogog.."],  # picked: poison skull
]

version = int(sys.argv[1])
art = [V1, V2, V3][version - 1]
lines = ["local img = Image(55, 11, ColorMode.RGB)", "local function put(x, y, c) img:drawPixel(x, y, c) end"]
for n, rows in enumerate(art):
    h, w = len(rows), max(map(len, rows))
    ox, oy = n * 11 + (11 - w) // 2, (11 - h) // 2
    filled = {(x, y) for y, row in enumerate(rows) for x, c in enumerate(row) if c != "."}
    edge = {(x + dx, y + dy) for x, y in filled for dx in (-1, 0, 1) for dy in (-1, 0, 1)} - filled
    for x, y, c in [(x, y, "o") for x, y in edge] + [(x, y, rows[y][x]) for x, y in filled]:
        rgb = ",".join(str(int(PAL[c][i:i + 2], 16)) for i in (0, 2, 4))
        lines.append(f"put({ox + x}, {oy + y}, app.pixelColor.rgba({rgb},255))")
out = "../../src/main/resources/assets/whimsy_dummy/textures/gui/number_icons.png"
if len(sys.argv) > 2:
    out = sys.argv[2]
lines.append(f'img:saveAs("{out}")')
Path("icons.lua").write_text("\n".join(lines) + "\n")
subprocess.run(["/home/emppu/.local/share/Steam/steamapps/common/Aseprite/aseprite", "--batch", "--script", "icons.lua"], check=True)
