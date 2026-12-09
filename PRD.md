# Whimsy Dummy — PRD

Status: draft (2026-12-09). Mod id `whimsy_dummy`, package `io.github.profetgit.whimsydummy`. Tracker: `STATUS.md`.

## 1. Summary
**Promise:** a goofy scarecrow you can hit as hard as you like: it wobbles, spins and pops back up, and every hit pops out a number you can trust.

**The moment (muted, 5 s):** a sword swing sends the scarecrow swaying away, a chunky white number punches out and flies off, then a falling crit spins it all the way round in a puff of straw with a big golden number, and the small tally above its hat reads the damage per second.

**Edge:** other dummy mods (MmmMmmMmmMmm, Damage Tester) are plain stands that shout numbers. This one is a character: the model is the hero (Actions & Stuff feel, Minecraft-trailer look), authored cartoon motion, straw chips, drawn digits, and strictly honest numbers (the damage a real mob with the same gear would take).

**Platform:** Minecraft 26.3, Fabric + Fabric API. Mod needed on client and server (it adds an entity). 26.4 port after 1.0 is good.

## 2. Changes from the draft
The draft (`docs/draft-v1.md`) was one line. What it left open, and the fix:
- "Whimsical" had no look or motion: scarecrow (straw body, wooden post, sack head, stitched smile, little hat), cartoon sway, spin on crits. The user's note after the plan: the model is the only art of the mod and must look excellent, so it is built first, in three iterations.
- "Damage numbers" need the real damage, and Juicy Numbers (the user's own mod, in the test profile) already draws numbers on any mob: the dummy refills its health after each hit, so a health-reading mod sees no change and does not double up; the dummy shows its own numbers from the server's true value.
- A dummy that can die defeats the point: it never dies, every hit counts (no invulnerability frames by default), a hit bigger than its health pool still reports in full.
- Dressed armour would bring side effects (Thorns hurting attackers, armour wearing out): both off.
- Fire, poison and wither tick every game tick and would spam numbers: summed into one number per second.
- A redstone signal would need a custom block: use the vanilla Target block instead (section 5.10).

## 3. Decisions
| Topic | Choice | Date |
|---|---|---|
| Variant | Wobbly pal: cartoon motion, own chunky numbers, honest damage | 2026-12-09 |
| Look | Scarecrow | 2026-12-09 |
| Extras in 1.0 | DPS tally, dress-up, redstone signal | 2026-12-09 |
| Plan | Build it; model first in Blockbench, 3 iterations, each more polished; Actions & Stuff vibe, Minecraft trailer look | 2026-12-09 |

My calls, open to veto:
- Name Whimsy Dummy (id `whimsy_dummy`). Shortlist: Hay Fella, Scarecrow Dummy. Slug not yet checked on CurseForge.
- 26.3 Fabric only until 1.0 is good, then a 26.4 port. 1.21.1 and 1.20.1 only if asked.
- Numbers are drawn by this mod with a copy of the Juicy Numbers Chunky digits (same author, same look), not a dependency.
- Hits never knock the dummy back or hurt it; it only sways.
- Environment damage (fall, cactus, suffocation, drowning) shows no number; weapon fire, poison and wither do.
- Craft: leather, hay bale, 2 sticks (all early overworld). Shape (guess, tune at FC1).
- Pickup: sneak + empty-hand right click returns the item; gear goes to the inventory, else drops at the feet.
- Everything the dummy wears or holds is cosmetic and never wears out.
- Redstone is the first thing cut if the Target block hook is not clean (section 5.10).

## 4. Pillars
1. **True:** the shown number equals the damage the server dealt (within 0.05) for 100% of hits, with and without dressed armour. Scene `truth`.
2. **Instant:** a number appears at most 2 ticks after the hit reaches the client. Scene `latency`.
3. **Readable at speed:** a 10-hits-per-second source keeps every digit readable: numbers fan out, none overlap by more than 25% (guess, tune at FC1), at most 24 alive per dummy. Scene `rapid`.
4. **Cheap:** an idle dummy costs no tick work; 10 dummies with 100 numbers alive stay under 0.3 ms per frame (guess, tune at M4). Scene `perf`.
5. **Great to look at and fun to hit:** the critic passes the model against the taste canon, and the user hits it again unprompted. Measured by the critic verdict, the user's pick of the final model and the FC1/FC2 verdicts.

## 5. Features (1.0)

### 5.1 The dummy
1. A living entity `whimsy_dummy:scarecrow`, 0.6 x 1.9 blocks (guess, tune at FC1), named in lang files, `/summon`-able.
2. It never dies. Before every hit its health is refilled; the number is the final damage after armour, enchantments, effects, crit and absorption. A hit bigger than the pool (`/damage @e 100000`) still shows its full number and does not kill.
3. No invulnerability frames by default: two hits in one tick both show. Config `iframes` (default off) gives vanilla's 10-tick window.
4. No knockback, no pushing by players, mobs or water. A piston can move it. It has gravity; falling shows nothing.
5. Mobs never target it and it never attacks or retaliates. A creeper blast damages it (number shows) and breaks nothing extra.
6. Void and `/kill` remove it. Its gear drops as items, except in the void.
7. Fire, lava, cactus, drowning, suffocation and falling do no damage, show no number and play no burning animation.
8. Placing: item right-click on a block face, dispenser, `/summon`. Placed inside blocks or under a tree: nudged to the nearest free spot, or the item stays in the hand with a "no room" shake and sound.
9. Placed facing the player; yaw snaps to 22.5-degree steps.
10. Name tag works as vanilla; the name floats above the tally.
11. Spectator sees it, cannot hit it. Adventure and creative can hit it; punching never breaks it.
12. Tracking range 64 blocks; everyone in range sees the same numbers and wobbles.

### 5.2 The model (first job, three iterations)
1. Built in the shared Blockbench through `tools/Assets/bb.py`, texture in Aseprite, by the `asset-artist` agent. Vanilla look: 16 px per block texel density, no stretched UVs, vanilla palette ramps sampled from vanilla textures, no downscaled pixel art.
2. Look: wooden post and crossbar, straw-stuffed burlap body with stitched patches, sack head with a stitched smile and button-like eyes, a little straw hat, straw sticking out of the sleeves, boots. Rigid blocky limbs, a chunky confident silhouette readable from 10 blocks. Actions & Stuff vibe, Minecraft trailer look: clean bright colour, a crisp light edge, nothing muddy.
3. Iteration 1 (blockout): proportions, silhouette, pose, rig bones (body, head, arms, hat, post). Iteration 2 (detail): texture, patches, stitches, straw tufts, face. Iteration 3 (hero polish): colour ramps, lighting read, small details, final face. Each iteration is shown as an in-game render sheet and goes past the `critic` before the user sees it; fix what it rejects first.
4. Face: two or three face variants at iteration 3 (smile, goofy, smug); the user picks one. Hat is a separate bone so it can pop off.
5. Bones are named and pivoted for the sway (post-base pivot), the crit spin, the hat pop and the dress-up slots.
6. Works with Fresh Animations Player, EMF/ETF and Iris + Complementary; nothing goes black.

### 5.3 Hit reaction (the whimsy)
1. A hit sways the body away from the attacker around a pivot at the post's base: quick lean (about 4 ticks), overshoot, two damped wobbles (about 1 s total). Lean angle grows with damage up to a cap (guess, tune at FC1).
2. A critical hit does one full spin of the body round the post (about 0.5 s) with a puff of straw chips.
3. Squash and stretch is small (at most 8% height, guess, tune at FC1); the canon says rubbery squash reads cheap.
4. Straw chips: solid-texel hay-coloured pieces, 4-8 per hit, never dot clouds, never scaled-down copies of the dummy.
5. A new hit mid-wobble blends from the current angle; no pops. The spring uses the game's frame time, never wall-clock.
6. A very large hit (over 100 damage, guess) tips the head and pops the hat off and back on (about 1.5 s).
7. Sound: vanilla grass/hay hit and break sounds, pitch rising with damage tier; crit adds the vanilla crit sound. No new sounds in 1.0. Subtitles use vanilla keys.
8. Idle: no ambient animation; nothing runs when nobody is looking.

### 5.4 Numbers
1. Each hit pops one number at the hit spot (projectiles: the impact point; melee: chest height facing the attacker). It punches out, hangs about 0.4 s, flies up and away and fades (about 1.2 s total, guess, tune at FC1).
2. Digits: drawn Chunky pixel digits (outlined, rounded), copied from Juicy Numbers. Whole numbers; under 1 shows one decimal. Option: hearts (2 points = 1 heart).
3. Size grows with damage in tiers (guess, tune at FC1); the largest number stays under 25% of screen height at 4 blocks.
4. Kinds by colour and a small pixel icon beside the digits, so it never relies on colour alone: hit (white), projectile (white + arrow), fire (orange + flame), poison and wither (green/dark + drop), magic (purple + star), explosion (red + burst), other (grey).
5. Crit: golden, 1.5 times larger, with a starburst.
6. Burn, poison and wither ticks are summed into one smaller number per second in their colour (guess, tune at FC1).
7. Your own hits are full size; other players' hits are 70% size and slightly faded. Option: show only my hits.
8. Drawn on top of the finished picture so shaders never darken or recolour them; shrink with distance; hidden behind walls.
9. Shown to every player tracking the dummy. Singleplayer, LAN and dedicated all work; no state in static fields.
10. If Juicy Numbers is installed its health-reading sees no change on the dummy: one number per hit, not two. Checked in the test profile.

### 5.5 DPS tally
1. A small tally floats above the hat in the Minecraft font: last hit, damage per second, total, hit count.
2. A streak starts at the first hit and ends after 4 quiet seconds (guess, tune at FC2). The tally fades 2 seconds later and resets on the next hit.
3. DPS = streak total divided by streak length, with a floor of 1 second so one hit never reads as infinite.
4. Streaks are per attacker. The tally shows the latest attacker's streak, and that player's name when a second player hits within the window.
5. Sneak + right click with a stick resets the tally at once.
6. Client option hides the tally for me; server option hides it for everyone.

### 5.6 Dress-up
1. Right click with an armour piece equips it in that slot; a piece already there returns to the player (else drops at the feet).
2. Right click with any other item puts it in the main hand (swap with what it held).
3. Right click with an empty hand removes the last-added piece (hand item first, then boots up to helmet).
4. Armour counts: protection, toughness and protection enchantments change the numbers because the dummy takes real damage. Thorns do nothing; armour never wears out.
5. The scarecrow wears its straw hat by default; a helmet hides it. Skulls and carved pumpkins render as vanilla.
6. Items return as the same stacks, components intact (shulker boxes, bundles, enchanted gear).

### 5.7 Pickup and recipe
1. Sneak + empty-hand right click picks it up: the item returns to the inventory (else the feet), its gear returns separately. Creative: removed, gear still returned (nothing is lost). Pick-block gives the item.
2. Recipe (guess, tune at FC1): leather, hay bale, 2 sticks, shaped as a scarecrow. In the recipe book from the first day.
3. Tooltip lists the three actions (place, dress, sneak pick up).

### 5.8 Config and live tune
`config/whimsy_dummy.json`, re-read while the game runs (mtime poll + `Tune.DEFAULTS`, the SnappyBlocks pattern); every guess above is a value; `/whimsydummy tune <key> <value>` for ops. Mod Menu screen for client options. Server rules: iframes, tally on/off. Client options: number size, hearts, mine-only, motion strength, reduce motion (spin becomes a lean, no hat pop, no straw burst).

### 5.9 Persisted data
Gear, held item, name, facing. The tally and numbers are not saved.

### 5.10 Redstone signal
1. If a vanilla Target block is directly under the dummy's feet, each hit powers that Target block as if a projectile struck its centre: strength = damage divided by 2 rounded up, at most 15 (guess, tune at FC2), lasting as long as a vanilla projectile hit.
2. No custom block, no hidden block, nothing left behind if the mod is removed.
3. Environment damage gives no signal.
4. If it cannot be hooked cleanly (spike in M3), the feature is cut and the page says nothing about it.

## 6. Controls
| Input | Context | Action |
|---|---|---|
| Right click, item | scarecrow | place an armour piece or hand item |
| Right click, empty hand | scarecrow | remove the last piece |
| Sneak + right click, empty hand | scarecrow | pick up |
| Sneak + right click, stick | scarecrow | reset tally |
| Attack | scarecrow | the hit under test |
No new key binds.

## 7. Multiplayer and security
- Server computes the damage and sends one small hit event (amount, kind, crit, attacker id, position) to players tracking the dummy; the client only draws.
- Two players in the same tick: two numbers, two streaks.
- No grief path: the dummy hurts nobody, breaks nothing, takes only gear that players gave it, returns it.
- Dress-up and pickup run on the server with reach checks like any entity interaction; claim mods may protect the entity.
- Packets are rate-limited per dummy (at most 20 hit events per second per dummy, guess, tune at M4).
- Vanilla client on a modded server cannot join (missing entity); stated on the page.

## 8. Data and persistence
Entity NBT carries gear, hand item, name, facing and a data version. Mod removed from a world: scarecrows vanish with their gear; the page says to pick them up first. Chunk unload keeps gear; tally dropped. Static state is cleared when the integrated server stops. Updates keep old dummies loading.

## 9. Compatibility
| Mod | Expected | Checked by | Milestone |
|---|---|---|---|
| Juicy Numbers | one number per hit, not two | scene `juicy` | M4 |
| Iris + Complementary | numbers and model never black or darkened | scene `shader` | M1, M2 |
| Sodium | model and numbers render | scene `look` | M2 |
| EMF/ETF, Fresh Animations Player | model not replaced wrongly, bones animate | scene `look` | M4 |
| Punchy | hit reaction unchanged | scene `sway` | M4 |
| Fabric API alone | works | smoke | M1 |

## 10. Performance
Idle dummy: no tick work. Hit: one packet. Client: at most 0.3 ms per frame with 10 dummies and 100 numbers alive (guess, tune at M4). Server: at most 0.05 ms per dummy per tick while being hit. Measured by scene `perf` and a 10-dummy hit loop on a dedicated server.

## 11. Technical design
Template: `mods/HotAirBalloons` (custom entity, synced data, dedicated-server test) and `mods/JuicyNumbers` (numbers renderer, live config). Entity extends a living entity so armour, effects and enchantments run through vanilla damage maths; health is refilled before each hit and the health delta recorded server side. Client keeps a per-dummy ring of at most 24 numbers; the renderer draws on top of the final picture. The Target-block hook is a mixin accessor on the vanilla Target block's redstone update (verify against 26.3 with `wb src`). Sides, mixins and vanilla paths are confirmed at M1 and written into the mod's CLAUDE.md.

## 12. Risks and spikes
| Risk | Spike | Milestone | Fallback |
|---|---|---|---|
| Numbers not true with armour, crit, a hit over the pool | scene `truth`: 30 hits | M1 | one fix attempt; below 98%, stop and report |
| Numbers dark or hidden under shaders | scene `shader` | M1 | switch to a screen-space pass |
| The model looks cheap | three iterations, critic each time | M1 start | more iterations only on the user's word |
| Sway and spin feel wrong | FC1 with live tune | M1 | tune numbers, not code |
| Target block hook not clean | accessor spike | M3 | cut redstone |
| Double numbers with Juicy Numbers | scene `juicy` | M4 | refill rule already planned |

## 13. Milestones
Each milestone: build green, version bump, installed in the Fabric 26.3 profile, committed.

| | Milestone | Exit check |
|---|---|---|
| M0 | Scaffold | builds; `mt.py WhimsyDummy quick` boots |
| M1a | Model first: three iterations (blockout, detail, hero polish), shown as render sheets, critic each time, face pick | critic PASS on iteration 3; the user picks the final model and face from the sheet |
| M1 | Spike and ugly playable core: placeable dummy with the final model, never dies, real numbers with placeholder digits, basic sway | scene `truth`: 100% of 30 hits within 0.05 (sword, crit, bow, fire, `/damage` 100000, diamond-dressed); scene `shader`: digit contrast 3:1 or better under Complementary. **Stop/go:** GO if both pass. Shaders darken digits: switch to a screen-space pass (variant, not death). Truth under 98% after one fix: stop and report |
| FC1 | Feel check 1, about 3 minutes, Fabric 26.3 profile, any world: 1. `/give` the scarecrow, place it on grass. 2. Hit it with a sword, then a bow from 10 blocks. 3. Ten fast hits. 4. Jump and crit. 5. Judge: punch of the number, readability, fun of the sway. Tunables: `/whimsydummy tune` | user verdict |
| M2 | Whimsy: Chunky digits, kind colours and icons, spin, hat pop, straw chips, vanilla sounds | scenes `look`, `sway`; `wb img flicker` clean; critic PASS |
| FC2 | Feel check 2: axe, mace, trident, fire sword, potion; crit spin timing; sounds heard; tally readability | user verdict |
| M3 | DPS tally, dress-up, pickup, recipe, redstone spike | scenes `tally`, `dress` (armour moves the number by the vanilla formula), `target` (comparator reads the Target block); redstone cut if the hook fails after one attempt |
| M4 | Server and multiplayer, config, Mod Menu, compat, performance | `mp.py` both clients log the same numbers; scenes `rapid`, `perf` (under 0.3 ms), `juicy` (one number per hit); Iris, Sodium, EMF/ETF, Fresh Animations Player checked |
| M5 | 26.4 port, release prep | compile + mixin check on each target; full scenes on 26.3 and 26.4 Fabric; release lane |

## 14. Release
CurseForge first. Page in the house look: one hero clip (the crit spin), up to three feature clips (numbers, dress-up, tally), AI disclosure, Ko-fi and BisectHosting banners, 60 fps WebP. Public text names no tools. Version bumped each build.

## 15. Roadmap
1.0: sections 5.1 to 5.10. 1.1: NeoForge, more hat variants, a training-course structure idea.

## 16. Cut
Dispenser dressing, a second dummy kind (target board, boss), per-kind damage graphs, damage history screen, healing numbers, comic words (POW), DPS export, new sounds.

## 17. Prior art
Checked 2026-12-09 by web search (downloads not counted).
- MmmMmmMmmMmm Target Dummy (MehVahdJukaar), Forge and Fabric: dummy wiggles, big numbers, static or dynamic DPS, hearts option. The main competitor.
- Damage Tester: 26.3 Fabric and NeoForge, action-bar DPS, redstone signal from damage.
- Stoic Dummy, Damage Dummy Mod (configurable armour and shields), (SYF) Target dummy, fender8891's Target Dummy, Combat Dummy, Damage Indicator Plus (floating numbers on any mob).
- Own mod Juicy Numbers: damage numbers on any mob. The dummy stays separate.
Gap: character and polish. Competitors are utilitarian. Name check on CurseForge still to do.

## 18. Coverage
| Dimension | Answered in |
|---|---|
| Sides | 1, 7 |
| Multiplayer | 7 |
| Persistence | 5.9, 8 |
| Data safety | 5.6, 5.7, 8 |
| Uninstall | 8 |
| Updates | 8 |
| Config | 5.8 |
| Performance | 4, 10 |
| Compatibility | 9 |
| Versions | 1, 13 (M5) |
| Controls | 6 |
| Discoverability | 5.7 (recipe book, tooltip) |
| Accessibility | 5.4 (icons beside colours), 5.8 (reduce motion), subtitles |
| Localisation | N/A beyond lang files: all text lives there |
| Game modes | 5.1, 5.7 |
| Dimensions | N/A: works the same everywhere |
| Command bypass | `/summon`, `/data` and `/kill` work; no placement logic to bypass |

## 19. Open questions
- Final name: Whimsy Dummy applies until the user picks another. Default until then: Whimsy Dummy.
- Face variant: decided at the end of M1a. Default until then: the smile.
- Whether the redstone strength scale (damage divided by 2) feels right: FC2. Default until then: damage divided by 2, at most 15.
