-- Torn seams, drawn over the sack as it frays: two stages on the dummy's own UV layout.
-- aseprite --batch --script dev/art/fray.lua   (run from the mod folder)
local c = app.pixelColor.rgba
local gap, edge = c(74, 38, 14, 255), c(120, 68, 24, 255)
local straw, tip = c(240, 196, 84, 255), c(255, 224, 128, 255)

-- x, y, length, step across per pixel down; the first number of each is the stage it opens in
local tears = {
  {1, 47, 17, 7, 1}, {2, 54, 18, 6, -1}, {1, 15, 20, 6, 0}, {2, 27, 17, 7, 0},
  {1, 138, 29, 8, -1}, {2, 142, 31, 6, 1},
  {1, 212, 8, 6, 1}, {2, 223, 8, 6, -1}, {2, 121, 12, 8, 1}, {2, 135, 13, 6, -1},
  {1, 3, 35, 6, 1}, {2, 12, 35, 5, -1}, {1, 203, 10, 6, 1}, {2, 207, 13, 5, -1},
}

for stage = 1, 2 do
  local img = Image(256, 128, ColorMode.RGB)
  for _, t in ipairs(tears) do
    if t[1] <= stage then
      local x = t[2]
      for i = 0, t[4] - 1 do
        local y = t[3] + i
        local mid = i > 0 and i < t[4] - 1
        img:drawPixel(x, y, mid and gap or edge)
        if mid and stage == 2 then img:drawPixel(x + 1, y, gap) end
        if i % 2 == 1 then img:drawPixel(x - 1, y, straw) end
        if i % 3 == 2 then img:drawPixel(x + (stage == 2 and 2 or 1), y, tip) end
        if i % 2 == 0 then x = x + t[5] end
      end
    end
  end
  img:saveAs("src/main/resources/assets/whimsy_dummy/textures/entity/fray" .. stage .. ".png")
end
