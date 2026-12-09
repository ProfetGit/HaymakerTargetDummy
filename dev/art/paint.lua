-- Scarecrow texture from layout.json (export.py). Colours are vanilla ramps, dark -> light; every face gets a ramp and a
-- 1 px light top edge / shaded bottom edge, then its material pattern. Run: aseprite --batch --script paint.lua
local dir = "/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/"
local json = io.open(dir .. "layout.json"):read("*a")
local function hex(s) local r, g, b = s:match("#(%x%x)(%x%x)(%x%x)"); return app.pixelColor.rgba(tonumber(r, 16), tonumber(g, 16), tonumber(b, 16), 255) end
local function ramp(t) local o = {}; for i, s in ipairs(t) do o[i] = hex(s) end; return o end

local R = {
  burlap  = ramp{"#784a26", "#98643a", "#c08c50", "#d6aa6a", "#e0ba7c"}, -- sandy wheat sack, warm so shaders keep it tan
  sack    = ramp{"#784a26", "#98643a", "#c6955a", "#d6aa6a", "#e0ba7c"},
  straw   = ramp{"#b26411", "#cc8e27", "#f5ba1c", "#fed73a", "#ffe47f"}, -- hat and hands: gold block, yellow wool
  wood    = ramp{"#523c22", "#6b5230", "#8a6d40", "#9f844d", "#b8945f"}, -- darker warm oak: post, base, crossbar
  rope    = ramp{"#4f3018", "#684022", "#98643a", "#ae7c46", "#c08c50"},
  leather = ramp{"#3d1c10", "#542716", "#893b25", "#9e492a", "#c65c35"},
  pants   = ramp{"#3d2412", "#4f3018", "#684022", "#7c4e2c", "#8f5c34"}, -- faded umber, two steps under the burlap
  red     = ramp{"#542716", "#8e2020", "#a12722", "#b8342c", "#c65c35"}, -- hat band only
  denim   = ramp{"#34465c", "#47607c", "#5b7896", "#7792ac", "#93abc0"},
  moss    = ramp{"#46501f", "#5d6a28", "#748232", "#8d9a42", "#a5b055"},
}
local WEAVE = {burlap = hex("#ae7c46"), sack = hex("#ae7c46")} -- half a step under the base, so the weave stays quiet
local DARK = hex("#3d1c10")

local W, H = 128, 128
local img = Image(W, H, ColorMode.RGB)

local cubes, by = {}, {}
for name, mat, u, v, w, h, d in json:gmatch('"name": "([^"]+)",%s*"mat": "([^"]+)",%s*"uv": %[%s*(%d+),%s*(%d+)%s*%],%s*"w": (%d+),%s*"h": (%d+),%s*"d": (%d+)') do
  local c = {name = name, mat = mat, u = tonumber(u), v = tonumber(v), w = tonumber(w), h = tonumber(h), d = tonumber(d)}
  cubes[#cubes + 1] = c; by[name] = c
end

-- face rectangles of box UV: {x, y, w, h}
local function faces(c)
  local u, v, w, h, d = c.u, c.v, c.w, c.h, c.d
  return {top = {u + d, v, w, d}, bottom = {u + d + w, v, w, d}, west = {u, v + d, d, h}, front = {u + d, v + d, w, h},
          east = {u + d + w, v + d, d, h}, back = {u + 2 * d + w, v + d, w, h}}
end
local function put(f, i, j, col) if i >= 0 and j >= 0 and i < f[3] and j < f[4] then img:putPixel(f[1] + i, f[2] + j, col) end end
local function each(f, fn) for j = 0, f[4] - 1 do for i = 0, f[3] - 1 do local col = fn(i, j, f[3], f[4]); if col then put(f, i, j, col) end end end end
local SIDES = {"west", "front", "east", "back"}

-- base shading: pattern(i, j) returns a ramp step offset, or "weave" for the ramp's in-between thread colour
local function shade(c, r, pattern, weave)
  local fs = faces(c)
  for name, f in pairs(fs) do
    each(f, function(i, j, fw, fh)
      local k = 3
      if name == "top" then k = 4 elseif name == "bottom" then k = 2 end
      local off = pattern and pattern(i, j, fw, fh, name) or 0
      if off == "weave" then
        if k == 3 and j > 0 and j < fh - 1 then return weave end
        off = 0
      end
      k = k + off
      if name ~= "top" and name ~= "bottom" then
        if j == 0 and fh > 1 then k = k + 1 elseif j == fh - 1 and fh > 1 then k = k - 1 end
      elseif name == "top" and fw > 3 and fh > 3 and (i == 0 or j == 0) then k = k + 1 end
      return r[math.max(1, math.min(5, k))]
    end)
  end
end

local function basket(i, j) return (j % 3 == 1 and (i + (j // 3) * 2) % 4 < 2) and "weave" or 0 end
local function sackweave(i, j) return (i % 3 == 1 and (j + i // 3) % 4 == 1) and "weave" or 0 end
local function twist(i, j) local m = (i + j) % 3; return m == 0 and -1 or (m == 1 and 1 or 0) end
local function strand(i, j, fw, fh)
  if fw >= fh then return i >= fw // 2 and 1 or -1 end
  return j >= fh // 2 and 1 or -1
end
local function bundle(i, j, fw, fh, face)
  if face == "west" or face == "east" then return ((i + j * 2) % 4 == 0) and -1 or 0 end
  local m = j % 3
  return m == 0 and 1 or (m == 1 and 0 or ((i + j) % 4 == 0 and 0 or -1))
end
local function grain_v(i, j) if (i * 7 + j) % 13 == 0 then return -2 end; local m = i % 4; return m == 1 and -1 or (m == 3 and 1 or 0) end
local function grain_h(i, j) if (i + j * 5) % 11 == 0 then return -2 end; return j % 2 == 1 and -1 or ((i % 9 < 5) and 1 or 0) end

for _, c in ipairs(cubes) do
  local n, m = c.name, c.mat
  if n == "burlap_head" then shade(c, R.sack, sackweave, WEAVE.sack)
  elseif n == "burlap_nose" then shade(c, R.leather, nil)
  elseif m == "burlap" then shade(c, R.burlap, basket, WEAVE.burlap)
  elseif m == "pants" then shade(c, R.pants, nil)
  elseif m == "leather" then shade(c, R.leather, nil)
  elseif m == "rope" then shade(c, R.rope, twist)
  elseif n == "wood_post" then shade(c, R.wood, grain_v)
  elseif m == "wood" then shade(c, R.wood, grain_h)
  elseif n:find("flare") or n:find("wrist") then shade(c, R.straw, bundle)
  elseif n:find("straw_neck") or n:find("straw_bib") then
    -- gold straw, darker toward the root (the collar end); the olive hay ramp goes green in shader shade
    for name, f in pairs(faces(c)) do
      each(f, function(i, j, fw, fh)
        local t = n:find("bib") and j / math.max(1, fh - 1) or i / math.max(1, fw - 1)
        if n == "straw_neck_r" then t = 1 - t end
        local k = 2 + math.floor(t * 3 + 0.5)
        if name == "bottom" then k = k - 1 end
        return R.straw[math.max(1, math.min(5, k - 1))]
      end)
    end
  elseif m == "straw" then shade(c, R.straw, strand)
  end
end

-- dashed stitch line: dark thread with a light pixel beside it
local function stitch(f, x, y, dx, dy, len, thread, lit)
  for k = 0, len - 1 do
    if k % 2 == 0 then put(f, x + dx * k, y + dy * k, thread) end
  end
end
-- a cloth patch with a 1 px running stitch around it; check = second colour in a 2x2 check
local function patch(f, x, y, w, h, r, check)
  for j = 0, h - 1 do for i = 0, w - 1 do
    local col = j == 0 and r[4] or r[3]
    if check and (i + j) % 2 == 1 then col = check end
    put(f, x + i, y + j, col)
  end end
  for i = -1, w do local col = (i % 2 == 0) and R.burlap[5] or R.burlap[1]; put(f, x + i, y - 1, col); put(f, x + i, y + h, col) end
  for j = 0, h - 1 do local col = (j % 2 == 1) and R.burlap[5] or R.burlap[1]; put(f, x - 1, y + j, col); put(f, x + w, y + j, col) end
end

-- head: button eyes (dark ring, thread hole, shine), cross-stitched smile, side and back seams
local hf = faces(by["burlap_head"])
local f = hf.front
-- round button eyes: 3x3 thread-dark with soft corners and one glint
local SOFT, BLUSH, GLINT = R.leather[2], R.leather[5], hex("#edebcb")
for _, x in ipairs({1, 5}) do
  for j = 0, 2 do for i = 0, 2 do put(f, x + i, 1 + j, (i ~= 1 and j ~= 1) and SOFT or DARK) end end
  put(f, x + 1, 2, GLINT)
end
-- blush, then a stitched U smile: 1 px dark thread, light ticks under it
put(f, 1, 4, BLUSH); put(f, 7, 4, BLUSH)
put(f, 2, 5, DARK); put(f, 6, 5, DARK)
for i = 3, 5 do put(f, i, 6, DARK) end
for _, x in ipairs({3, 5}) do put(f, x, 5, R.sack[2]); put(f, x, 7, R.sack[2]) end
for _, s in ipairs({hf.west, hf.east}) do stitch(s, 4, 0, 0, 1, 8, R.rope[3], R.sack[4]) end
stitch(hf.back, 4, 0, 0, 1, 8, R.rope[3], R.sack[4])
for _, s in ipairs({"west", "east", "back"}) do for i = 0, hf[s][3] - 1 do put(hf[s], i, 7, (i % 3 == 0) and R.sack[1] or R.sack[2]) end end
-- chest: shoulder seams, belly seam, two stitched red patches
local cf = faces(by["burlap_chest"])
stitch(cf.top, 2, 0, 0, 1, 8, R.rope[3], R.burlap[5]); stitch(cf.top, 9, 0, 0, 1, 8, R.rope[3], R.burlap[5])
stitch(cf.front, 6, 0, 0, 1, 5, R.rope[3], R.burlap[5])
patch(cf.front, 1, 1, 3, 3, R.denim)
patch(cf.back, 8, 1, 3, 3, R.moss, R.straw[2])
-- sleeves: seam at the shoulder
for _, side in ipairs({"left", "right"}) do
  local s = faces(by["burlap_" .. side .. "_sleeve"])
  local near = side == "left" and 1 or 4
  stitch(s.front, near, 0, 0, 1, 4, R.rope[3], R.burlap[5])
  local near_b = side == "left" and 4 or 1
  stitch(s.back, near_b, 0, 0, 1, 4, R.rope[3], R.burlap[5])
end
-- trousers: rope cuff tie, one knee patch
for _, side in ipairs({"left", "right"}) do
  local p = faces(by["pants_" .. side .. "_leg"])
  for _, s in ipairs(SIDES) do for i = 0, p[s][3] - 1 do put(p[s], i, p[s][4] - 1, i % 2 == 0 and R.rope[5] or R.rope[2]) end end
end
local knee = faces(by["pants_right_leg"]).front
put(knee, 0, 2, R.moss[4]); put(knee, 1, 2, R.straw[2]); put(knee, 0, 3, R.straw[2]); put(knee, 1, 3, R.moss[3])
put(knee, 2, 2, R.burlap[5]); put(knee, 0, 1, R.burlap[5]); put(knee, 2, 4, R.burlap[5])
-- boots: toe cap, laces, dark sole
for _, side in ipairs({"left", "right"}) do
  local b = faces(by["leather_" .. side .. "_boot"])
  for _, s in ipairs(SIDES) do for i = 0, b[s][3] - 1 do put(b[s], i, b[s][4] - 1, R.leather[1]) end end
  put(b.front, 1, 0, R.leather[5]); put(b.front, 2, 0, R.leather[5])
  put(b.top, 1, 1, R.rope[5]); put(b.top, 2, 2, R.rope[5]); put(b.top, 1, 3, R.rope[5])
  each(b.bottom, function() return R.leather[1] end)
end
-- post and crossbar end grain
for _, n in ipairs({"wood_crossbar", "wood_post"}) do
  local w = faces(by[n])
  local ends = n == "wood_post" and {w.top} or {w.west, w.east}
  for _, e in ipairs(ends) do each(e, function(i, j) return (i + j) % 2 == 0 and R.wood[4] or R.wood[2] end) end
end
-- hat: woven brim with light rim and shaded underside, crown weave, red band
local br = faces(by["straw_brim"])
-- straw laid front to back in two-tone strips, with a few cross stitches and a bright rim
each(br.top, function(i, j, w, h)
  if math.min(i, j, w - 1 - i, h - 1 - j) == 0 then return R.straw[(i + j) % 4 == 0 and 3 or 5] end
  if j == 3 or j == h - 4 then return R.straw[i % 2 == 0 and 2 or 4] end
  return R.straw[i % 3 == 0 and 3 or 4]
end)
each(br.bottom, function(i, j, w, h)
  local e = math.min(i, j, w - 1 - i, h - 1 - j)
  if e == 0 then return R.straw[3] end
  return R.straw[(e % 3 == 0 or (i + j) % 7 == 0) and 1 or 2]
end)
for _, s in ipairs(SIDES) do each(br[s], function(i, j) if j == 0 then return R.straw[i % 4 == 0 and 4 or 5] end; return R.straw[i % 3 == 0 and 2 or 3] end) end
local cr = faces(by["straw_crown"])
for _, s in ipairs(SIDES) do
  each(cr[s], function(i, j, w, h)
    if j == h - 2 then return R.red[4] end
    if j == h - 1 then return R.red[3] end
    local k = (i % 2 == 0) and 4 or 3
    if j == 0 then k = 5 end
    return R.straw[k]
  end)
end
each(cr.top, function(i, j, w, h)
  if i == 0 or j == 0 then return R.straw[5] end
  return R.straw[i % 3 == 0 and 3 or 4]
end)

local spr = Sprite(W, H, ColorMode.RGB)
local cel = spr.cels[1] or spr:newCel(spr.layers[1], 1)
cel.image = img
spr:saveAs(dir .. "scarecrow.aseprite")
spr:saveCopyAs(dir .. "out/scarecrow.png")
print("painted", #cubes, "cubes")
