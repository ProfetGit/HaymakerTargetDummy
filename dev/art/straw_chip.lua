-- Flying straw: three flat blades (5 x 6 each, side by side) in the dummy's own hay colours.
local out = app.params["out"]
local s = Sprite(16, 16, ColorMode.RGB)
local img = s.cels[1].image
local function c(hex) return app.pixelColor.rgba(hex >> 16 & 255, hex >> 8 & 255, hex & 255, 255) end
local tone = { ["2"] = c(0xbf7a2c), ["3"] = c(0xda983c), ["4"] = c(0xeebc58) }
local blades = {
  { "...4.", "...4.", "..33.", "..3..", ".33..", ".2..." },
  { ".4...", ".3...", ".3...", ".33..", "..3..", "..2.." },
  { "4...4", "3...3", "33.33", ".333.", "..3..", "..2.." } }
for b, rows in ipairs(blades) do
  for y, row in ipairs(rows) do
    for x = 1, 5 do
      local t = tone[row:sub(x, x)]
      if t then img:drawPixel((b - 1) * 5 + x - 1, y - 1, t) end
    end
  end
end
s:saveCopyAs(out)
