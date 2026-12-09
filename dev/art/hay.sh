#!/bin/sh
# Hay sack options: spec -> Aseprite textures -> Blockbench models + shots -> options_sheet.png
set -e
cd "$(dirname "$0")"
python3 hay_make.py
/home/emppu/.local/share/Steam/steamapps/common/Aseprite/aseprite --batch --script hay_paint.lua
python3 ../../../../tools/Assets/bb.py run "$PWD/hay_build.js" --owner whimsy_dummy --hold 90
python3 hay_sheet.py
