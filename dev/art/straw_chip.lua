-- Straw texture for the knocked-off chips, in the dummy's own hay colours: stalks running down, lit edge and shadow.
local out = app.params["out"]
local s = Sprite(16, 16, ColorMode.RGB)
local img = s.cels[1].image
local function c(hex) return app.pixelColor.rgba(hex >> 16 & 255, hex >> 8 & 255, hex & 255, 255) end
local stalks = { {0xeebc58, 0xd6993a}, {0xdca23f, 0xb27124}, {0xe9bd6c, 0xd19132}, {0xd29b4c, 0x956a30} }
math.randomseed(7)
for x = 0, 15 do
  local stalk = stalks[(x % 4) + 1]
  for y = 0, 15 do
    local shade = (math.random() < 0.22) and stalk[2] or stalk[1]
    if (y + x * 5) % 11 == 0 then shade = 0xb27124 end
    img:drawPixel(x, y, c(shade))
  end
end
s:saveCopyAs(out)
