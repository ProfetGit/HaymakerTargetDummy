"""Scarecrow blockout spec -> model_spec.json (dev/art/bb_build.js turns it into scarecrow.bbmodel in Blockbench).

Units: 16 per block, y up, origin at the ground below the post (the entity position), front = -z (north face).
Blockbench space is the game's model space turned 180 deg about z (x and y negated), so the entity's LEFT side is -x here.
Every cube has whole-unit SIZE (positions may sit on half units): box UV at 1 texture px per unit = 16 px per block. Material = name prefix before '_'.
Bones: root > post, body > (head > hat), left_arm, right_arm, left_leg, right_leg. Tilted straw pieces
are cubes with their own z rotation (export.py turns each into a child part). Pivots are the swing points:
root/post at the post base for sway, body at the waist centre for the crit spin, arms at the shoulders, legs at the hips.
"""
import json
from pathlib import Path

HERE = Path(__file__).parent
TEX = (128, 128)


def cube(name, frm, to, rz=0, at=None):
    c = {"name": name, "from": list(frm), "to": list(to)}
    if rz:
        c["rot"], c["origin"] = [0, 0, rz], list(at)
    return c


def side(s):
    """Arm / leg cubes for one side; s = +1 for the entity's right (+x), -1 for its left (-x). x is mirrored and a z
    rotation changes sign with it, so a positive rz always means "toward the sky" on an arm and "outward" on a leg."""
    def box(name, x0, x1, y0, y1, z0, z1, rz=0, at=None):
        lo, hi = sorted((s * x0, s * x1))
        return cube(name, (lo, y0, z0), (hi, y1, z1), rz * s, None if at is None else (s * at[0], at[1], at[2]))
    return box


def groups():
    g = []

    def bone(name, pivot, parent, cubes, rot=None):
        g.append({"name": name, "pivot": pivot, "parent": parent, "cubes": cubes, **({"rot": rot} if rot else {})})

    bone("root", [0, 0, 0], None, [])
    bone("post", [0, 0, 0], "root", [
        cube("wood_foot_x", (-6, 0, -2), (6, 2, 2)),
        cube("wood_foot_n", (-2, 0, -6), (2, 2, -2)),
        cube("wood_foot_s", (-2, 0, 2), (2, 2, 6)),
        cube("wood_post", (-2, 2, -2), (2, 24, 2)),
        cube("rope_post", (-2.5, 11, -2.5), (2.5, 13, 2.5)),
    ])
    bone("body", [0, 13, 0], "root", [
        cube("burlap_hips", (-6, 13, -3), (6, 14, 3)),
        cube("rope_belt", (-5.5, 14, -3.5), (5.5, 15, 3.5)),
        cube("burlap_chest", (-6, 15, -4), (6, 20, 4)),
        cube("rope_neck", (-3.5, 20, -3.5), (3.5, 21, 3.5)),
        # one rigid crossbar through chest and sleeves, rope lashed at both ends and crossed on the back
        cube("wood_crossbar", (-20, 15.5, -1), (20, 17.5, 1)),
        cube("rope_barend_l", (-18, 15, -1.5), (-17, 18, 1.5)),
        cube("rope_barend_r", (17, 15, -1.5), (18, 18, 1.5)),
        cube("rope_x_a", (-4, 16.5, 3.5), (4, 17.5, 4.5), 35, (0, 17, 4)),
        cube("rope_x_b", (-4, 16.5, 3.25), (4, 17.5, 4.25), -35, (0, 17, 3.75)),
        # neck straw: one strand over each shoulder, two down the chest
        cube("straw_neck_l", (-7.5, 20, -1.5), (-3.5, 21, -0.5), 22.5, (-3.5, 20.5, -1)),
        cube("straw_neck_r", (3.5, 20, -1.5), (7.5, 21, -0.5), -22.5, (3.5, 20.5, -1)),
        cube("straw_bib_l", (-2.5, 17, -5), (-1.5, 20, -4), -22.5, (-2, 20, -4.5)),
        cube("straw_bib_r", (2, 17, -5), (3, 20, -4), 22.5, (2.5, 20, -4.5)),
    ])
    bone("head", [0, 21, 0], "body", [
        cube("burlap_head", (-4.5, 21, -4.5), (4.5, 29, 4.5)),
        cube("burlap_nose", (-0.5, 23, -5.5), (0.5, 25, -4.5)),
    ], [0, 0, 5])
    bone("hat", [0, 28.5, 0], "head", [
        cube("straw_brim", (-8, 28, -8), (8, 30, 8)),
        cube("straw_crown", (-4, 30, -4), (4, 34, 4)),
        cube("straw_sprig", (4, 30.5, -1), (6, 31.5, 0), 22.5, (4, 31, -0.5)),
        # ragged brim: short straw ends of different lengths poking out of the edge
        cube("straw_tab_a", (-9, 28, -6), (-8, 29, -4)),
        cube("straw_tab_b", (-9, 29, 2), (-8, 30, 3)),
        cube("straw_tab_c", (8, 28, -3), (9, 29, -2)),
        cube("straw_tab_d", (8, 28, 3), (10, 29, 5)),
        cube("straw_tab_e", (-5, 28, -9), (-3, 29, -8)),
        cube("straw_tab_f", (3, 29, -9), (4, 30, -8)),
        cube("straw_tab_g", (-2, 28, 8), (0, 29, 10)),
        cube("straw_tab_h", (5, 29, 8), (6, 30, 9)),
    ], [0, 0, -10])
    # arms: sleeve 6, narrow wrist 3x3, straw flaring to 5x4, crossbar end 5 px past it; straw strands fan off the flare
    droop = {"left": -8, "right": -5}
    strands = {
        "left": lambda b: [b("straw_left_up", 14.5, 17.5, 18.5, 19.5, -1, 0, 22.5, (15, 19, -0.5)),
                           b("straw_left_down", 14.5, 17.5, 14.5, 15.5, 0, 1, -22.5, (15, 15, 0.5)),
                           b("straw_left_front", 14.5, 16.5, 16, 17, -2.5, -1.5, -22.5, (15, 16.5, -2))],
        "right": lambda b: [b("straw_right_up", 14.5, 16.5, 18.5, 19.5, 0, 1, 45, (15, 19, 0.5)),
                            b("straw_right_down", 14.5, 17.5, 14.5, 15.5, -1, 0, -22.5, (15, 15, -0.5)),
                            b("straw_right_front", 14.5, 17.5, 17, 18, -2.5, -1.5, 22.5, (15, 17.5, -2))],
    }
    for name, s in (("left", -1), ("right", 1)):
        b = side(s)
        bone(f"{name}_arm", [6 * s, 17, 0], "body", [
            b(f"burlap_{name}_sleeve", 6, 12, 15, 19, -2, 2),
            b(f"straw_{name}_wrist", 12, 13, 15.5, 18.5, -1.5, 1.5),
            b(f"straw_{name}_flare", 13, 16, 14.5, 19.5, -2, 2),
            *strands[name](b),
        ], [0, 0, droop[name] * s])
    for name, s in (("left", -1), ("right", 1)):
        b = side(s)
        bone(f"{name}_leg", [5.5 * s, 13, 0], "body", [
            b(f"pants_{name}_leg", 4, 7, 7, 13, -2, 2),
            b(f"leather_{name}_boot", 4, 8, 4, 7, -4, 2),
            b(f"straw_{name}_ankle", 6.25, 7.25, 6.5, 8.5, -1, 0, 22.5, (6.75, 8.5, -0.5)),
            b(f"straw_{name}_shin", 4.5, 5.5, 6.5, 8.5, -2.5, -1.5, -22.5, (5, 8.5, -2)),
        ], [0, 0, (5 if name == "right" else 6) * s])
    return g


def pack(groups):
    cubes = [c for g in groups for c in g["cubes"]]
    for c in cubes:
        w, h, d = (c["to"][i] - c["from"][i] for i in range(3))
        c["dims"] = [w, h, d]
        c["fw"], c["fh"] = 2 * (d + w), d + h
    cubes.sort(key=lambda c: -c["fh"])
    x = y = rowh = 0
    for c in cubes:
        if x + c["fw"] > TEX[0]:
            x, y, rowh = 0, y + rowh, 0
        c["uv"] = [x, y]
        x += c["fw"]
        rowh = max(rowh, c["fh"])
    assert y + rowh <= TEX[1], (y, rowh)
    return y + rowh


if __name__ == "__main__":
    gs = groups()
    used = pack(gs)
    for g in gs:
        for c in g["cubes"]:
            assert all(float(v).is_integer() for v in c["dims"]), c["name"]
    (HERE / "model_spec.json").write_text(json.dumps({"texture": list(TEX), "groups": gs}, indent=1))
    print("cubes", sum(len(g["cubes"]) for g in gs), "texture rows used", used, "of", TEX[1])
