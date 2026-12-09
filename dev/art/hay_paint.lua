-- Hay sack textures A/B/C from out/hay_<v>_layout.lua. Flat 5-step ramps; patterns, target and faces are placed in
-- model coordinates so they run on across the stacked cubes. Run: aseprite --batch --script hay_paint.lua
local dir = "/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/"
local function hex(s) local r, g, b = s:match("#(%x%x)(%x%x)(%x%x)"); return app.pixelColor.rgba(tonumber(r, 16), tonumber(g, 16), tonumber(b, 16), 255) end
local function ramp(t) local o = {}; for i, s in ipairs(t) do o[i] = hex(s) end; return o end
local R = {
  sack  = ramp{"#a2621f", "#c07e2a", "#da9a39", "#e9b04b", "#f4c463"}, -- saturated warm burlap
  straw = ramp{"#b26411", "#cc8e27", "#f5ba1c", "#fed73a", "#ffe47f"},
  rope  = ramp{"#53290f", "#6d3714", "#87481b", "#a15d27", "#b97436"},
  wood  = ramp{"#7a5128", "#936533", "#ac7c40", "#c29450", "#d4aa63"},
}
local RED, REDL, REDD = hex("#bd2a1f"), hex("#d83a28"), hex("#98201a")
local WHITE, WHITED = hex("#fffaea"), hex("#ebe0c2")
local INK, INK2, GLINT = hex("#3f1f0c"), hex("#6d3714"), hex("#fff6d8")
local TARGET = { a = {cy = 12, r = {2.2, 4.2, 6.0}, top = 23}, b = {cy = 15, r = {1.7, 3.4, 5.0}, top = 20}, c = {cy = 13, r = {2.4, 4.95, 7.0}, top = 23} }
local FACE = { a = {cube = "sack_face_z", kind = "button"}, b = {cube = "sack_head_z", kind = "cross"} }

for _, v in ipairs({"a", "b", "c"}) do
  local cubes = dofile(dir .. "out/hay_" .. v .. "_layout.lua")
  local img = Image(256, 192, ColorMode.RGB)
  local T = TARGET[v]
  for _, c in ipairs(cubes) do
    local m = c.name:match("^%a+")
    local r = R[m]
    local u, vv, w, h, d = c.u, c.v, c.w, c.h, c.d
    local faces = { top = {u + d, vv, w, d}, bottom = {u + d + w, vv, w, d}, east = {u, vv + d, d, h},
                    front = {u + d, vv + d, w, h}, west = {u + d + w, vv + d, d, h}, back = {u + 2 * d + w, vv + d, w, h} }
    for face, f in pairs(faces) do
      for j = 0, f[4] - 1 do for i = 0, f[3] - 1 do
        local fw, fh = f[3], f[4]
        local k = face == "top" and 4 or face == "bottom" and 2 or 3
        -- model position of the pixel
        local X, Y = i, j
        if face == "front" then X, Y = math.floor(c.x1 - i - 0.5), math.floor(c.y1 - j - 0.5)
        elseif face == "back" then X, Y = math.floor(c.x0 + i + 0.5), math.floor(c.y1 - j - 0.5)
        elseif face == "east" or face == "west" then X, Y = math.floor(c.z0 + i + 0.5), math.floor(c.y1 - j - 0.5) end
        local col
        if m == "sack" then
          local side = face ~= "top" and face ~= "bottom"
          -- quiet basket weave: one step down in short staggered dashes
          local onface = FACE[v] and c.name == FACE[v].cube and face == "front"
          if not onface and (X % 4 < 2 and (Y + (X // 4) * 2) % 4 == 0) then k = k - 1 end
          -- gathered cloth: short creases running down from the neck
          if side and not onface and c.y1 >= T.top and j < 4 and (X % 5 == 2) then k = k - 1 end
          if v == "c" and not c.name:find("ruffle") then
            -- one shading run down the whole sack instead of an edge on every step: light shoulder, sag over a dark foot
            if face == "top" then k = (X % 5 == 0) and 1 or 2
            elseif side then
              if Y >= 21 and X % 3 ~= 0 then k = k + 1 elseif Y == 10 and X % 3 ~= 0 then k = k + 1
              elseif Y == 7 or Y <= 4 then k = k - 1 end
            end
          elseif side then
            if j == 0 and X % 3 ~= 0 then k = k + 1 elseif j == fh - 1 then k = k - 1 end
          elseif face == "top" and (i == 0 or j == 0 or i == fw - 1 or j == fh - 1) then k = 5 end
        elseif m == "rope" then
          local t = (X + Y) % 3
          k = k + (t == 0 and -1 or t == 1 and 1 or 0)
        elseif m == "straw" then
          if h > w and h > d then k = j < fh // 3 and 5 or j < 2 * fh // 3 and 4 or 3
          else k = ((i + j * 2) % 4 == 0) and 2 or (j % 2 == 0 and 4 or 3) end
          if face == "east" or face == "west" then k = k - 1 end
          if face == "top" then k = 5 end
        elseif m == "wood" then
          if face == "east" or face == "west" then k = 2 end
          if c.name == "wood_post" then k = k + ((i % 4 == 1) and -1 or (i % 4 == 3) and 1 or 0)
          elseif j == 0 then k = k + 1 elseif j % 3 == 2 then k = k - 1 end
          if c.name:find("knob") and face ~= "top" and face ~= "bottom" and fw > 2 and fh > 2 then
            k = (i > 0 and j > 0 and i < fw - 1 and j < fh - 1) and 3 or 5
          end
        end
        col = r[math.max(1, math.min(5, k))]
        -- target on every forward face of the body, projected straight on
        if face == "front" and (c.name:find("belly") or c.name:find("base") or c.name:find("chest") or c.name:find("shoulder") or c.name:find("upper")) then
          local px, py = c.x1 - i - 0.5, c.y1 - j - 0.5
          local q = math.sqrt(px * px + (py - T.cy) * (py - T.cy))
          local lit = (py - T.cy) > math.abs(px)
          if q <= T.r[1] then col = RED
          elseif q <= T.r[2] then col = (py - T.cy < -math.abs(px)) and WHITED or WHITE
          elseif q <= T.r[3] then col = lit and REDL or (py - T.cy < -math.abs(px)) and REDD or RED
          elseif q <= T.r[3] + 1 then col = R.sack[2] end
        end
        img:putPixel(f[1] + i, f[2] + j, col)
      end end
    end
    local function put(f, x, y, col) if x >= 0 and y >= 0 and x < f[3] and y < f[4] then img:putPixel(f[1] + x, f[2] + y, col) end end
    -- face
    local F = FACE[v]
    if F and c.name == F.cube then
      local f = faces.front
      if F.kind == "button" then
        -- two sewn buttons (dark ring, thread, glint) and a stitched smile with small cross threads
        for _, x in ipairs({2, 7}) do
          for jj = 0, 2 do for ii = 0, 2 do put(f, x + ii, 1 + jj, INK) end end
          put(f, x, 1, GLINT)
        end
        for _, p in ipairs({{3, 4}, {4, 5}, {5, 5}, {6, 5}, {7, 5}, {8, 4}}) do put(f, p[1], p[2], INK) end
      else
        -- two X stitches and one straight sewn mouth
        for _, x in ipairs({1, 6}) do
          for k = 0, 2 do put(f, x + k, 1 + k, INK); put(f, x + 2 - k, 1 + k, INK) end
        end
        for x = 2, 7 do put(f, x, 6, INK) end
        for _, x in ipairs({3, 6}) do put(f, x, 5, INK); put(f, x, 7, INK) end
      end
    end
    -- side seams and a patch on the back, so no side is blank
    if m == "sack" then
      if (c.name:find("belly_x") or c.name:find("chest_x") or (v ~= "c" and c.name:find("upper_x"))) then
        for _, s in ipairs({faces.east, faces.west}) do
          for y = 0, s[4] - 1 do if y % 3 ~= 2 then put(s, s[3] // 2, y, INK2); put(s, s[3] // 2 - 1, y, R.sack[4]) end end
        end
      end
      if c.name:find("belly_z") then
        local f = faces.back
        local px, py = 2, math.max(0, f[4] - 7)
        for jj = 0, 4 do for ii = 0, 4 do
          local edge = ii == 0 or jj == 0 or ii == 4 or jj == 4
          put(f, px + ii, py + jj, edge and ((ii + jj) % 2 == 0 and INK2 or R.sack[5]) or R.rope[((ii + jj) % 2 == 0) and 4 or 5])
        end end
        for y = 0, py - 2 do if y % 3 ~= 2 then put(f, f[3] - 4, y, INK2); put(f, f[3] - 5, y, R.sack[4]) end end
      end
    end
  end
  local spr = Sprite(256, 192, ColorMode.RGB)
  local cel = spr.cels[1] or spr:newCel(spr.layers[1], 1)
  cel.image = img
  spr:saveAs(dir .. "hay_" .. v .. ".aseprite")
  spr:saveCopyAs(dir .. "out/hay_" .. v .. ".png")
  spr:close()
  print("painted", v, #cubes)
end
