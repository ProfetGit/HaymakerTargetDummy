#!/bin/sh
# make_model.py -> Aseprite textures (into resources) -> Blockbench dummy.bbmodel -> export.py -> client/DummyMesh.java.
# Needs Blockbench open with the MCP plugin.
set -e
cd "$(dirname "$0")"
python3 make_model.py
/home/emppu/.local/share/Steam/steamapps/common/Aseprite/aseprite --batch --script paint.lua
python3 ../../../../tools/Assets/bb.py run "$PWD/bb_build.js" --owner whimsy_dummy --hold 60
python3 export.py
python3 sync_mesh.py
