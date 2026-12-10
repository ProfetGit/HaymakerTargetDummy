"""Every straw stick in the exported mesh becomes two crossed flat blade fans (painted by paint.lua)."""
import re

STICK = re.compile(r"texOffs\(\d+, \d+\)\.addBox\(-0\.5F, -(\d), -0\.5F, 1, \1, 1\)")


def _flat(m):
    n = int(m[1])
    h = n + 1
    return f"texOffs({16 * n}, 64).addBox(-2.5F, -{h}, 0, 5, {h}, 0, EnumSet.of(Direction.NORTH)).texOffs({16 * n}, 59).addBox(0, -{h}, -2.5F, 0, {h}, 5, EnumSet.of(Direction.EAST))"


def flatten(java):
    return STICK.sub(_flat, java)
