#!/bin/sh
# make_model.py -> Blockbench tab + scarecrow.bbmodel -> export.py -> Aseprite texture -> Blockbench again -> shots -> sheet.
# Needs Blockbench open with the MCP plugin. The shots step reads the tab uuid printed by bb_build.js.
set -e
cd "$(dirname "$0")"
BB="python3 ../../../../tools/Assets/bb.py"
python3 make_model.py
$BB run "$PWD/bb_build.js" --owner whimsy_dummy --hold 60 >/dev/null
python3 export.py
/home/emppu/.local/share/Steam/steamapps/common/Aseprite/aseprite --batch --script paint.lua
OUT=$($BB run "$PWD/bb_build.js" --owner whimsy_dummy --hold 60)
echo "$OUT"
TAB=$(echo "$OUT" | python3 -c 'import sys,json; d=json.loads(sys.stdin.read()); d=json.loads(d) if isinstance(d,str) else d; print(d["uuid"])')
$BB run "$PWD/bb_shots.js" --owner whimsy_dummy --tab "$TAB" --hold 60
python3 sheet.py "${SHEET:-out/sheet.png}"
mkdir -p ../../src/main/resources/assets/whimsy_dummy/textures/entity
cp out/scarecrow.png ../../src/main/resources/assets/whimsy_dummy/textures/entity/scarecrow.png
python3 sync_mesh.py
