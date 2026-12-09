"""Hay sack pick options A/B/C -> hay_<v>.json (hay_build.js) + out/hay_<v>_layout.lua (hay_paint.lua).
16 units per block, y up from the ground, front = -z. Whole-unit sizes, box UV at 1 px per unit."""
import json
from pathlib import Path

HERE = Path(__file__).parent
TEX = (256, 192)


def cube(name, frm, to, rot=None, at=None):
    c = {"name": name, "from": list(frm), "to": list(to)}
    if rot:
        c["rot"], c["origin"] = list(rot), list(at)
    return c


def box(name, w, y0, y1, d):
    return cube(name, (-w // 2, y0, -d // 2), (w // 2, y1, d // 2))


def stalk(name, x, y, z, length, rz=0, rx=0):
    return cube("straw_" + name, (x - 0.5, y, z - 0.5), (x + 0.5, y + length, z + 0.5), (rx, 0, rz), (x, y, z))


def post(top):
    return [cube("wood_foot_x", (-7, 0, -2), (7, 2, 2)), cube("wood_foot_n", (-2, 0, -7), (2, 2, -2)),
            cube("wood_foot_s", (-2, 0, 2), (2, 2, 7)), cube("wood_post", (-2, 2, -2), (2, top, 2))]


def plinth(top):
    return [cube("wood_plinth", (-5, 0, -5), (5, 2, 5)), cube("wood_post", (-2, 2, -2), (2, top, 2))]


def tuft(y, big=False):
    n = 7 if big else 5
    s = [stalk("t0", 0, y, 0, n), stalk("t1", -1, y, -1, n - 1, 22.5, -22.5), stalk("t2", 1, y, 0, n - 1, -22.5),
         stalk("t3", -2, y, 1, n - 1, 45, 22.5), stalk("t4", 2, y, -1, n - 2, -45, -22.5),
         stalk("t5", 1, y, 1, n - 1, -12, 22.5), stalk("t6", -1, y, 1, n - 2, 10, 30)]
    if big:
        s += [stalk("t7", -3, y, -1, 6, 62, -10), stalk("t8", 3, y, 1, 6, -62, 10), stalk("t9", 0, y, -2, 6, 5, -40),
              stalk("ta", 2, y, 2, 5, -30, 40), stalk("tb", -2, y, -2, 5, 30, -30), stalk("tc", 1, y, -1, 8, -8, -8)]
    return s


def hem(y, x, z):
    """Straw ends poking down out of the bottom hem."""
    return [stalk("h0", -x, y, -2, 4, 140), stalk("h1", x, y, 1, 4, -140), stalk("h2", -3, y, -z, 3, 165, -30),
            stalk("h3", 4, y, -z, 3, -155, -30), stalk("h4", 2, y, z, 3, -165, 30)]


def a():
    return plinth(6) + [
        box("sack_base_x", 16, 6, 8, 10), box("sack_base_z", 12, 5, 8, 14),
        box("sack_belly_x", 20, 8, 16, 14), box("sack_belly_z", 14, 7, 17, 18),
        box("sack_chest_x", 16, 17, 23, 10), box("sack_face_z", 12, 17, 24, 14),
        box("rope_neck", 10, 24, 26, 10), box("rope_knot", 4, 24, 26, 12),
        box("sack_ruffle_x", 12, 26, 28, 8), box("sack_ruffle_z", 8, 26, 29, 12),
        cube("rope_end", (5, 21, -4), (6, 25, -3), (0, 0, 35), (5.5, 25, -3.5)),
        cube("rope_end_b", (5, 22, -1), (6, 25, 0), (0, 0, 60), (5.5, 25, -0.5)),
        *tuft(28), stalk("h0", -7, 6, -2, 2, 145), stalk("h1", 7, 6, 1, 2, -145), stalk("h2", -3, 6, -7, 2, 160, -35),
        stalk("h3", 4, 6, -7, 2, -155, -35), stalk("h4", 2, 6, 7, 2, -160, 35)]


def b():
    arms = []
    for s, n in ((-1, "l"), (1, "r")):
        def x(x0, x1):
            return sorted((s * x0, s * x1))
        at = (s * 8, 17.5, 0)
        for name, (x0, x1), y0, y1, h in (("straw_cuff_" + n, (8, 10), 15, 20, 2), ("wood_peg_" + n, (10, 14), 16, 19, 1),
                                           ("wood_knob_" + n, (14, 16), 15, 20, 2)):
            lo, hi = x(x0, x1)
            half = 1.5 if "peg" in name else 2.5 if "cuff" in name else 2
            if "knob" in name:
                arms.append(cube(name, (lo, 15.5, -2), (hi, 19.5, 2), (0, 0, 12 * s), at))
            else:
                arms.append(cube(name, (lo, 17.5 - half, -half), (hi, 17.5 + half, half), (0, 0, 12 * s), at))
        arms.append(stalk("a_up" + n, s * 9, 19, 1, 4, -45 * s))
        arms.append(stalk("a_dn" + n, s * 9, 15, -1, 3, -130 * s))
    return post(9) + [
        box("sack_base_x", 14, 9, 11, 10), box("sack_base_z", 10, 8, 11, 12),
        box("sack_belly_x", 18, 11, 19, 12), box("sack_belly_z", 12, 10, 20, 16),
        box("sack_shoulder", 12, 20, 22, 10),
        box("rope_neck", 8, 22, 24, 8), box("rope_knot", 4, 22, 24, 10),
        box("sack_head_x", 12, 25, 31, 8), box("sack_head_z", 10, 24, 32, 10),
        box("rope_top", 6, 32, 33, 6), box("sack_topknot", 4, 33, 35, 4),
        cube("rope_end", (4, 19, -2), (5, 23, -1), (0, 0, 35), (4.5, 23, -1.5)),
        stalk("n0", -4, 23, -3, 4, 120, -30), stalk("n1", 4, 23, -3, 4, -125, -30), stalk("n2", -5, 23, 1, 4, 100),
        stalk("n3", 5, 23, 1, 4, -105),
        *arms, *tuft(35)[:5], *hem(10, 6, 5)]


def ring(name, y0, y1, w, d):
    """One 2 px step of a round sack: a middle slab and two side slabs, none overlapping (no coplanar faces)."""
    m = w - 6
    kind, tag = name.split(":")
    return [cube(f"sack_{kind}_z{tag}", (-m // 2, y0, -d // 2), (m // 2, y1, d // 2)),
            cube(f"sack_{kind}_x{tag}l", (-w // 2, y0, -(d - 6) // 2), (-m // 2, y1, (d - 6) // 2)),
            cube(f"sack_{kind}_x{tag}r", (m // 2, y0, -(d - 6) // 2), (w // 2, y1, (d - 6) // 2))]


def c():
    # (name, y0, y1, width, depth): the width tapers in 1 px a side, the front stays flat behind the target
    layers = (("base:a", 4, 6, 18, 14), ("base:b", 6, 8, 22, 18), ("base:c", 8, 11, 24, 18), ("belly:", 11, 17, 22, 18),
              ("upper:a", 17, 19, 20, 18), ("upper:b", 19, 21, 18, 16), ("upper:c", 21, 23, 16, 14),
              ("upper:d", 23, 25, 14, 12), ("upper:e", 25, 26, 12, 10))
    return plinth(4) + [k for layer in layers for k in ring(*layer)] + [
        box("rope_neck", 8, 26, 28, 8), box("rope_knot", 4, 26, 28, 10),
        box("sack_ruffle_x", 12, 28, 30, 8), box("sack_ruffle_z", 8, 28, 31, 12),
        cube("rope_end", (4, 23, -2), (5, 27, -1), (0, 0, 45), (4.5, 27, -1.5)),
        cube("rope_end_b", (4, 24, 1), (5, 27, 2), (0, 0, 70), (4.5, 27, 1.5)),
        *tuft(30, big=True), stalk("h0", -8, 5, -2, 2, 140), stalk("h1", 8, 5, 1, 2, -140),
        stalk("h2", -3, 5, -7, 2, 160, -40), stalk("h3", 4, 5, -7, 2, -155, -40), stalk("h4", 2, 5, 7, 2, -160, 40)]


def pack(cubes):
    for k in cubes:
        w, h, d = (k["to"][i] - k["from"][i] for i in range(3))
        assert all(float(v).is_integer() for v in (w, h, d)), k["name"]
        k["dims"] = [int(w), int(h), int(d)]
        k["fw"], k["fh"] = int(2 * (d + w)), int(d + h)
    x = y = rowh = 0
    for k in sorted(cubes, key=lambda k: -k["fh"]):
        if x + k["fw"] > TEX[0]:
            x, y, rowh = 0, y + rowh, 0
        k["uv"] = [x, y]
        x += k["fw"]
        rowh = max(rowh, k["fh"])
    assert y + rowh <= TEX[1], y + rowh
    return y + rowh


(HERE / "out").mkdir(exist_ok=True)
for v, fn in (("a", a), ("b", b), ("c", c)):
    cubes = fn()
    used = pack(cubes)
    (HERE / f"hay_{v}.json").write_text(json.dumps({"texture": list(TEX), "cubes": cubes}))
    lua = "return {\n" + "".join(
        '{name="%s",u=%d,v=%d,w=%d,h=%d,d=%d,x0=%s,x1=%s,y1=%s,z0=%s},\n' % (
            k["name"], *k["uv"], *k["dims"], k["from"][0], k["to"][0], k["to"][1], k["from"][2]) for k in cubes) + "}\n"
    (HERE / f"out/hay_{v}_layout.lua").write_text(lua)
    print(v, len(cubes), "cubes, rows", used)
