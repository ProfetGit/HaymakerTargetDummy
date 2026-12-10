local root = "/home/emppu/Projects/Minecraft Datapacks/"
local PA = dofile(root .. ".claude/skills/pack-icon-animation/assets/pixel_art.lua")
local out = root .. "mods/WhimsyDummy/dev/icon/"
local gold = {"#FFF3A0","#FFF3A0","#FFE36B","#FFD83D","#FFD83D","#FFD83D","#FFC12E","#FFAA22","#F59018","#E87A12"}
local white = {"#FFFFFF","#FFFFFF","#FFFFFF","#F6F1E6","#F6F1E6","#F6F1E6","#EAE0CC","#E0D2B6","#D6C4A2","#CBB690"}
PA.title_sprite(out .. "title1", "HAYMAKER", {bands = gold, extrude = {"#9E4A14","#6E2C10"}, outline = "#1A0E08"})
PA.title_sprite(out .. "title2", "TARGET DUMMY", {bands = white, extrude = {"#8A6A45","#5E4326"}, outline = "#1A0E08"})
PA.label_sprite(out .. "tagline", "HIT IT AS HARD AS YOU LIKE", function() return "#FFFFFF" end, "#1A0E08")
