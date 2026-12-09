"""Dummy (option B: head sack on body sack, peg arms) -> model_spec.json (bb_build.js) + out/layout.lua (paint.lua).

16 units per block, y up from the ground, front = -z; the entity's left is -x. Whole-unit cube sizes (positions may sit
on halves), box UV at 1 px per unit. Material = name prefix. The sacks are rounded by chamfer slabs that never overlap
(a full-depth middle, then side slabs that get shorter and shallower), so no two faces share a plane.
Bones: post (static plinth); root (pivot on the ground: sway and spin) > stick, body > (head > tuft), arms."""
import json
from pathlib import Path

HERE = Path(__file__).parent
TEX = (256, 128)


def cube(name, frm, to, rot=None, at=None):
    c = {"name": name, "from": list(frm), "to": list(to)}
    if rot:
        c["rot"], c["origin"] = list(rot), list(at)
    return c


def box(name, hw, y0, y1, hd):
    return cube(name, (-hw, y0, -hd), (hw, y1, hd))


def pair(name, x0, x1, y0, y1, hd):
    return [cube(name + "_l", (-x1, y0, -hd), (-x0, y1, hd)), cube(name + "_r", (x0, y0, -hd), (x1, y1, hd))]


def stalk(name, x, y, z, length, rz=0, rx=0):
    return cube("straw_" + name, (x - 0.5, y, z - 0.5), (x + 0.5, y + length, z + 0.5), (rx, 0, rz), (x, y, z))


def groups():
    g = []

    def bone(name, pivot, parent, cubes, rot=None):
        g.append({"name": name, "pivot": pivot, "parent": parent, "cubes": cubes, **({"rot": rot} if rot else {})})

    bone("post", [0, 0, 0], None, [box("wood_plinth", 5, 0, 2, 5)])
    bone("root", [0, 0, 0], None, [box("wood_post", 2, 2, 8, 2)])
    bone("body", [0, 8, 0], "root", [
        box("sack_foot", 5, 7, 8, 5),
        # flat front for the target; the back and both flanks round off in 1-2 px steps
        cube("sack_mid", (-7, 8, -8), (7, 20, 7)),
        cube("sack_back", (-6, 9, 7), (6, 19, 8)), cube("sack_backb", (-4, 11, 8), (4, 17, 9)),
        *pair("sack_side", 7, 8, 9, 19, 7), *pair("sack_flank", 8, 9, 10, 18, 6), *pair("sack_bulge", 9, 10, 11, 17, 4),
        stalk("s0", -9.5, 13, 3, 4, 65, 25), stalk("s1", 9.5, 15, -2, 3, -75, -20), stalk("s2", 3, 17.5, 8, 4, -15, 65),
        box("sack_shoulder", 5, 20, 21, 6),
        box("rope_neck", 4, 21, 23, 4),
        # knot at the front of the neck, its one short end hanging beside the target
        cube("rope_knot", (2, 21, -5), (5, 23, -4)),
        cube("rope_end", (4, 19, -7), (5, 22, -6)),
        # straw: out of the collar and out of the bottom hem
        stalk("n0", -4, 21.5, -2, 4, 70, -25), stalk("n1", 4, 21.5, -2, 4, -75, -20), stalk("n2", -4, 21.5, 2, 4, 80, 25),
        stalk("n3", 4, 21.5, 2, 4, -65, 20), stalk("n4", 2, 22, -4, 3, -35, -70),
        stalk("h0", -6, 8.5, -4, 3, 140, -15), stalk("h1", 6, 8.5, 3, 3, -140, 15), stalk("h2", -2, 8, -6, 2, 160, -40),
        stalk("h3", 4, 8, -6, 2, -150, -40), stalk("h4", 2, 8, 6, 2, -160, 40)])
    bone("head", [0, 22, 0], "body", [
        box("sack_chin", 4, 23, 24, 4),
        box("sack_head", 5, 24, 32, 5), *pair("sack_cheek", 5, 6, 25, 31, 4),
        box("sack_crown", 4, 32, 33, 4),
        box("rope_top", 3, 33, 34, 3),
        box("sack_topknot", 2, 34, 35, 2)])
    bone("tuft", [0, 35, 0], "head", [
        # messy and low: seven sticks splayed to about 60 degrees, two of them flopped over the side
        stalk("t0", 0, 35, 0, 4, -9, 12), stalk("t1", -1, 35, -1, 4, 38, -18), stalk("t2", 1, 35, 0, 3, -55, 6),
        stalk("t3", -1, 35, 1, 3, 58, 24), stalk("t4", 1, 35, -1, 3, -26, -42),
        stalk("t5", -1.5, 34.5, 0, 4, 108, 14), stalk("t6", 1.5, 34.5, 1, 3, -118, 20)])
    # arms: straw cuff, wooden peg, turned knob; the whole bone is raised 12 degrees at the shoulder
    for name, s in (("left", -1), ("right", 1)):
        def at(x0, x1, y0, y1, hd):
            lo, hi = sorted((s * x0, s * x1))
            return (lo, y0, -hd), (hi, y1, hd)
        bone(name + "_arm", [8 * s, 17, 0], "body", [
            cube(f"straw_{name}_cuff", *at(9, 11, 15, 19, 2)),
            cube(f"wood_{name}_peg", *at(11, 15, 15.5, 18.5, 1.5)),
            cube(f"wood_{name}_knob", *at(15, 17, 15, 19, 2)),
            stalk(name + "_up", 10 * s, 18.5, 1, 5, -50 * s), stalk(name + "_dn", 10 * s, 15.5, -1, 4, -128 * s)], [0, 0, 12 * s])
    return g


def pack(cubes):
    for k in cubes:
        dims = [k["to"][i] - k["from"][i] for i in range(3)]
        assert all(float(v).is_integer() and v > 0 for v in dims), (k["name"], dims)
        k["dims"] = [int(v) for v in dims]
    x = y = rowh = 0
    for k in sorted(cubes, key=lambda k: (-(k["dims"][1] + k["dims"][2]), -k["dims"][0])):
        w, h, d = k["dims"]
        fw, fh = 2 * (d + w), d + h
        if x + fw > TEX[0]:
            x, y, rowh = 0, y + rowh, 0
        k["uv"] = [x, y]
        x += fw
        rowh = max(rowh, fh)
    assert y + rowh <= TEX[1], y + rowh
    return y + rowh


if __name__ == "__main__":
    gs = groups()
    cubes = [c for g in gs for c in g["cubes"]]
    used = pack(cubes)
    (HERE / "model_spec.json").write_text(json.dumps({"texture": list(TEX), "groups": gs}, indent=1))
    (HERE / "out").mkdir(exist_ok=True)
    (HERE / "out/layout.lua").write_text("return {w=%d, h=%d,\n" % TEX + "".join(
        '{name="%s",u=%d,v=%d,w=%d,h=%d,d=%d,x0=%s,x1=%s,y1=%s,z0=%s},\n' % (
            k["name"], *k["uv"], *k["dims"], k["from"][0], k["to"][0], k["to"][1], k["from"][2]) for k in cubes) + "}\n")
    top = max(c["to"][1] for c in cubes if c["name"].startswith("sack"))
    print("cubes", len(cubes), "rows", used, "of", TEX[1], "sack top", top)
