-- Dummy textures from out/layout.lua: dummy.png (X eyes), dummy_buttons.png, dummy_determined.png. Patterns, seams,
-- target and faces are placed in model coordinates so they run on across the slabs. aseprite --batch --script paint.lua
local dir = "/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/"
local out = "/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/src/main/resources/assets/whimsy_dummy/textures/entity/"
local function hex(s) local r, g, b = s:match("#(%x%x)(%x%x)(%x%x)"); return app.pixelColor.rgba(tonumber(r, 16), tonumber(g, 16), tonumber(b, 16), 255) end
local function ramp(t) local o = {}; for i, s in ipairs(t) do o[i] = hex(s) end; return o end
-- warm and saturated on purpose: Complementary turns pale burlap grey-blue and dark wood near-black in shade
local SACK = ramp{"#95561a", "#b27124", "#d09132", "#dca23f", "#e0b050"}
local WEAVE = {[2] = hex("#a96a21"), [3] = hex("#c6872d"), [4] = hex("#d69a39")}
local STRAW = ramp{"#9c5c22", "#bf7a2c", "#da983c", "#eebc58"}
local ROPE = ramp{"#552808", "#6d3610", "#8a4a1a", "#b06c30"}
local WOOD = ramp{"#9c6430", "#b87d3a", "#d29b4c", "#e9bd6c"}
local DENIM = ramp{"#2f4f86", "#3f69a8", "#5a88c4"}
local OCHRE = ramp{"#5f6b1f", "#7f8a28", "#a3a838"}
local RED, REDD = hex("#c2231a"), hex("#97170f")
local WHITE, WHITED = hex("#fff8e4"), hex("#e6d9b6")
local TWINE, KNOT = hex("#6b4a2a"), hex("#8a6434")
local INK, INK2, GLINT = hex("#3d1d0a"), hex("#6a3512"), hex("#fff8e4")
local L = dofile(dir .. "out/layout.lua")
local CY = 14 -- target centre height; 12 px disc plus a stitched rim, inside the flat 14 px front of the body

local function clamp(k, n) return math.max(1, math.min(n, k)) end

-- face grids on the 10x8 front of the head (columns 0..9, rows 0..7): # ink, o soft ink, * glint
local FACES = {
  dummy = {"..........", "..#....#..", ".###..###.", "..#....#..", "..........", "...o..o...", "..######..", "...o..o..."},
  dummy_x = {"..........", ".#.#..#.#.", "..#....#..", ".#.#..#.#.", "..........", "...o..o...", "..######..", "...o..o..."},
  dummy_lids = {"..........", "..........", ".###..###.", "..##..##..", "..........", "...o..o...", "..######..", "...o..o..."},
}

local function paint(face)
  local img = Image(L.w, L.h, ColorMode.RGB)
  for _, c in ipairs(L) do
    local m = c.name:match("^%a+")
    local u, v, w, h, d = c.u, c.v, c.w, c.h, c.d
    local faces = { top = {u + d, v, w, d}, bottom = {u + d + w, v, w, d}, east = {u, v + d, d, h},
                    front = {u + d, v + d, w, h}, west = {u + d + w, v + d, d, h}, back = {u + 2 * d + w, v + d, w, h} }
    local function put(f, x, y, col) if x >= 0 and y >= 0 and x < f[3] and y < f[4] then img:putPixel(f[1] + x, f[2] + y, col) end end
    for fname, f in pairs(faces) do
      local fw, fh = f[3], f[4]
      local side = fname ~= "top" and fname ~= "bottom"
      for j = 0, fh - 1 do for i = 0, fw - 1 do
        local X, Y, Z = 0, 0, 0
        if fname == "front" then X, Y = math.floor(c.x1 - i - 0.5), math.floor(c.y1 - j - 0.5)
        elseif fname == "back" then X, Y = math.floor(c.x0 + i + 0.5), math.floor(c.y1 - j - 0.5)
        elseif side then Z, Y = math.floor(c.z0 + i + 0.5), math.floor(c.y1 - j - 0.5); X = Z
        else X, Y = math.floor(c.x0 + i + 0.5), math.floor(c.z0 + j + 0.5) end
        local col
        if m == "sack" then
          local k = fname == "bottom" and 2 or fname == "top" and 4 or 3
          if side then
            if Y <= 9 then k = 2 end                        -- the sack's belly turns under
            if j == 0 then k = k + 1                        -- crisp light edge on every exposed top
            elseif j == fh - 1 then k = k - 1 end
            -- contact shade: under the neck rope, on the head's chin, under the top rope, under the arm cuffs
            if Y == 20 or Y == 23 then k = 2 end
            -- flanks of the body a step lighter, so the side does not sit in the dark
            if (fname == "east" or fname == "west") and Y >= 10 and Y <= 19 and c.y1 <= 20 and j > 0 and j < fh - 1 then k = 4 end
            if (fname == "east" or fname == "west") and (c.name:find("side") or c.name:find("flank") or c.name:find("bulge")) and math.abs(Z) < 2 and Y >= 13 and Y <= 14 then k = 2 end
          elseif fname == "top" then
            if j == fh - 1 then k = 5 end                   -- front edge of the unfolded top
            if c.name == "sack_shoulder" or (c.name == "sack_mid" and (i == 0 or i == fw - 1)) then k = 4 end
          end
          k = clamp(k, 5)
          col = SACK[k]
          if (X + Y) % 2 == 0 and WEAVE[k] then col = WEAVE[k] end
          if c.name == "sack_head" and fname == "front" then
            -- coarse burlap on the face: darker pulled threads and a few lighter ones
            if (i * 3 + j * 5) % 7 == 0 then col = SACK[clamp(k - 1, 5)]
            elseif (i * 5 + j * 2) % 11 == 3 then col = SACK[clamp(k + 1, 5)]
            elseif (i == 0 or i == fw - 1) and j % 2 == 1 then col = SACK[clamp(k - 1, 5)] end
          end
          -- a lighter band of straw showing through near the top, on the flanks and back
          if side and fname ~= "front" and c.y1 <= 20 and (Y == 17) then col = SACK[5] end
          if side and fname ~= "front" and c.y1 <= 20 and (Y == 16) and (X % 3 ~= 0) then col = STRAW[3] end
          -- gathered cloth: short creases into the neck
          if side and not (c.name == "sack_head" and fname == "front") and ((Y >= 18 and Y <= 19) or (Y >= 24 and Y <= 25)) and (X % 4 == 1) then col = SACK[2] end
        elseif c.name == "rope_top" then
          -- a single thread of twine round the top, with a knot on the front
          col = side and TWINE or SACK[4]
          if fname == "front" and (i == 2 or i == 3) then col = KNOT end
        elseif m == "rope" then
          local t = (X + Y + i + j) % 4
          local k = (t == 0) and 1 or (t == 1) and 3 or 2
          if side and j == 0 then k = k + 1 end
          if fname == "top" then k = k + 1 end
          col = ROPE[clamp(k, 4)]
        elseif m == "straw" then
          local k
          if h >= w and h >= d and h > 1 and w == 1 then k = (j == 0) and 4 or 3
            if fname == "top" then k = 4 elseif fname == "bottom" then k = 1 end
          else -- the arm cuffs: a few long straws lying along the arm
            k = (j % 3 == 0) and 4 or (j % 3 == 1) and 3 or 2
            if fname == "bottom" then k = 1 end
          end
          col = STRAW[clamp(k, 4)]
        elseif m == "wood" then
          local k = 2
          if fname == "top" then k = 3 elseif fname == "bottom" then k = 1 end
          if c.name == "wood_post" then k = 4 - ((i % 4 == 1) and 1 or 0)
          else
            if (j % 2 == 1 and (i + j * 3) % 7 < 4) then k = k - 1 end
            if side and j == 0 then k = k + 1 end
            if fname == "top" and j == fh - 1 then k = 4 end
          end
          col = WOOD[clamp(k, 4)]
          -- turned end of the knob: a growth ring on the outer face (and the plinth gets a bevel)
          local outer = c.name:find("knob") and ((c.name:find("left") and fname == "west") or (c.name:find("right") and fname == "east"))
          if c.name:find("knob") and (fname == "east" or fname == "west") then
            local e = math.min(i, j, fw - 1 - i, fh - 1 - j)
            col = (e == 0) and WOOD[4] or WOOD[2]
          end
          if c.name == "wood_plinth" and fname == "top" then
            local e = math.min(i, j, fw - 1 - i, fh - 1 - j)
            col = (e == 0) and WOOD[4] or (e == 2) and WOOD[2] or WOOD[3]
          end
        end
        put(f, i, j, col)
      end end
    end
    if m == "sack" then
      -- the target: even rings in front-projected coordinates, a stitched rim around them
      if c.y1 <= 21 then
        local f = faces.front
        for j = 0, f[4] - 1 do for i = 0, f[3] - 1 do
          local px, py = c.x1 - i - 0.5, c.y1 - j - 0.5
          local q = math.sqrt(px * px + (py - CY) * (py - CY))
          local low = (py - CY) < -math.abs(px) * 1.2
          if q <= 2.0 then put(f, i, j, RED)
          elseif q <= 4.2 then put(f, i, j, low and q > 3.2 and WHITED or WHITE)
          elseif q <= 6.0 then put(f, i, j, low and q > 5.0 and REDD or RED)
          elseif q <= 7.05 then
            put(f, i, j, ((math.abs(px) < 1 or math.abs(py - CY) < 1) and SACK[5]) or INK2)
          end
        end end
      end
      -- stitched seams: down the centre back, and where the front panel meets the sides
      local function seam(f, x, y0, y1) for y = y0, y1 do if y % 3 ~= 2 then put(f, x, y, INK2); put(f, x - 1, y, SACK[5]) end end end
      if c.name == "sack_back" then seam(faces.back, 9, 0, 9) end
      if c.name == "sack_backb" then seam(faces.back, 7, 0, 5) end
      if c.name:find("side_") or c.name:find("flank") or c.name:find("bulge") then
        for _, s in ipairs({faces.east, faces.west}) do seam(s, s[3] // 2, 0, s[4] - 1) end
      end
      if c.name:find("cheek") then for _, s in ipairs({faces.east, faces.west}) do seam(s, s[3] // 2 + 1, 0, s[4] - 1) end end
      if c.name == "sack_head" then seam(faces.back, 5, 0, 7) end
      local function patch(f, x, y, pw, ph, r)
        for jj = 0, ph - 1 do for ii = 0, pw - 1 do
          local col = jj == 0 and r[3] or (ii + jj) % 2 == 0 and r[2] or (jj == ph - 1) and r[1] or r[2]
          put(f, x + ii, y + jj, col)
        end end
        for ii = -1, pw do local s = (ii % 2 == 0) and SACK[5] or SACK[1]; put(f, x + ii, y - 1, s); put(f, x + ii, y + ph, s) end
        for jj = 0, ph - 1 do local s = (jj % 2 == 1) and SACK[5] or SACK[1]; put(f, x - 1, y + jj, s); put(f, x + pw, y + jj, s) end
      end
      if c.name == "sack_backb" then patch(faces.back, 1, 2, 3, 3, DENIM) end
      if c.name == "sack_cheek_l" then patch(faces.west, 2, 2, 3, 3, DENIM) end
      if c.name == "sack_cheek_r" then patch(faces.east, 3, 2, 3, 3, OCHRE) end
      if c.name == "sack_head" then patch(faces.back, 1, 2, 3, 2, OCHRE) end
      -- the face
      if c.name == "sack_head" then
        for j, row in ipairs(FACES[face]) do
          for i = 1, #row do
            local ch = row:sub(i, i)
            local col = ch == "#" and INK or ch == "o" and INK2 or ch == "*" and GLINT or ch == "d" and DENIM[1] or ch == "D" and DENIM[2] or ch == "l" and DENIM[3] or nil
            if col then put(faces.front, i - 1, j - 1, col) end
          end
        end
      end
    end
  end
  -- flat straw: a fan of 1 px blades (5 wide) per stalk length n, n + 1 tall, at (16 * n, 64) and mirrored beside it
  local BLADES = {
    [2] = {"4.4.4", "3.3.3", ".333."},
    [3] = {"..4..", "4.3.4", "3.3.3", ".333."},
    [4] = {"..4..", "4.3..", "3.3.4", ".333.", "..3.."},
    [5] = {".4...", ".3..4", "43..3", ".3.33", ".333.", "..2.."} }
  for n, rows in pairs(BLADES) do
    for j, row in ipairs(rows) do
      for i = 1, 5 do
        local k = tonumber(row:sub(i, i))
        if k then img:putPixel(16 * n + i - 1, 63 + j, STRAW[k]); img:putPixel(16 * n + 10 - i, 63 + j, STRAW[k]) end
      end
    end
  end
  local spr = Sprite(L.w, L.h, ColorMode.RGB)
  local cel = spr.cels[1] or spr:newCel(spr.layers[1], 1)
  cel.image = img
  if face == "dummy" then spr:saveAs(dir .. "dummy.aseprite") end
  spr:saveCopyAs(out .. face .. ".png")
  spr:close()
end
for _, face in ipairs({"dummy", "dummy_x", "dummy_lids"}) do paint(face) end
print("painted", #L, "cubes")
