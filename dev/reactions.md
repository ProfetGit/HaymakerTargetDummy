# Hit reactions: three styles, one to be picked (2026-12-10)

User: "Make arrows stick to the target dummy. Make 3 different damage reaction animations, 1 whimsical, 1 cartoony,
1 Actions and stuff style. I want so see the difference between these styles. define each style. i will choose the
best one. Animate them properly, dont cur corners."

The styles must be told apart in a muted 2-second clip. They differ in timing, shape, parts and debris, not only in size.

## Shared by all three
- Directional: the dummy reacts away from the attacker; impact height matters (head hit vs body hit vs off-centre).
- Strength grows with damage (a fist tap is clearly smaller than a netherite axe), with a cap.
- A new hit mid-reaction continues from the current pose (inertial blend, about 0.12 s). No pops, ever.
- Frame time (age + partial tick), never wall clock. Deterministic for a given hit, so clips are repeatable.
- The plinth never moves; nothing passes through the plinth or the ground. Ends exactly in the rest pose.
- Idle costs nothing. No new sound files: vanilla sounds only.
- Straw chips are small textured pixel pieces (never one flat colour, never dot clouds, never mini copies of the
  dummy), lit so they are never black (mod-engineering.md "Particles and effects never go black").
- Channels available: whole upper (lean x/z, twist/spin yaw, hop y), body (rotation, scale), head (rotation, offset),
  each arm (3 axes), tuft (3 axes), face.

## A. Storybook (whimsical)
A light, charming toy that floats rather than jolts. Everything moves on curves, nothing snaps, it seems to enjoy it.
- 0-0.2 s: soft sine ease away from the hit, up to about 20 degrees, with a 1.5 px hop (peak near 0.18 s).
- 0.2-1.8 s: weeble rock in a closing spiral (lean x and z a quarter period apart, so the top draws circles),
  period about 0.7 s, plus a slow drifting twirl of up to 15 degrees.
- Head: curious side tilt about 10 degrees, 0.12 s behind. Arms: float up about 25 degrees like little wings, two
  soft flaps on the way down. Tuft: last to arrive, sways longest. Squash and stretch at most 4%.
- Crit: slow full pirouette (about 0.9 s, ease in and out) with a 4 px hop, arms out, soft 6% landing squash.
- Debris: 3-5 straw pieces that float down slowly, rocking like leaves. Sound: grass hit pitched up; crit adds an
  amethyst chime.

## B. Cartoon (cartoony)
Saturday-morning cartoon: elastic, exaggerated, squash, stretch, boing.
- 0-0.13 s: impact squash (about 22% flatter along the hit, 18% wider across), held for a hit-stop of 0.08 s.
- 0.13-0.3 s: slingshot to about 55 degrees with about 18% stretch; head trails then whips past; arms windmill; tuft
  flattens back.
- Then an elastic boing: 3-4 big decaying swings, period about 0.36 s, first return about 65% of the throw to the
  other side; stretch at full speed, squash at the ends; head on its own looser spring with up to 2 px neck stretch.
- Ends with a small dizzy shiver. About 1.4 s.
- Face: X eyes from impact until the first return (if the chosen eyes already are X, use the cross stitches).
- Crit: wind-up squash, then three fast spins decelerating like a top, arms straight out, stretched tall, then a dizzy
  circular wobble.
- Debris: a fast radial pop of 8-10 straw pieces. Sound: grass hit plus a small slime boing; crit adds the crit sound.

## C. Actions & Stuff
Hand-animated vanilla: solid blocks on joints, no rubber (no scaling at all), snappy and weighty. Each part has its own
mass and arrives a beat after the one before.
- Snap: one tick to 70% of the peak, peak by 0.15 s (about 28 degrees), held 0.06 s.
- Return: one clear overshoot (about 40%), one small settle (about 12%), done by about 1.0 s. Period about 0.45 s.
- Overlap: sack at t, body twist +0.03 s, head +0.07 s (its own neck snap up to 28 degrees, more on a head hit), arms
  +0.09 s swinging on their pegs by inertia (up to 35 degrees, own pendulum decay, left and right not mirrored), tuft
  +0.14 s.
- Off-centre hits twist the whole sack on its post up to 25 degrees and back with overshoot.
- Weight: the sack drops 1 px on the post after the snap and recovers.
- Crit: 0.05 s anticipation toward the attacker, hard snap, one full spin in 0.55 s ease-out with the arms flared out
  by the spin, heavy 2 px landing with one small bounce.
- Debris: 4-6 chunky straw pieces with gravity, one bounce. Sound: grass break plus a low wooden knock.

## Choosing
Client option `reaction` = `storybook` | `cartoon` | `actions` (default `actions`), in the settings screen next to
Eyes, applied live. After the pick, the other two are removed or kept as options (the user's call).

## Arrows
- Non-piercing arrows (plain, tipped, spectral; bow, crossbow, dispenser) stay stuck exactly where they hit, on the
  visible surface of the model (not floating on the hitbox), in the bone they hit, so they ride every reaction.
- Up to 16 per dummy (oldest drops), each falls out after about 30 s. Gone with the dummy. Not saved on reload.
- Everyone sees the same arrows, including players who arrive later.
- The arrow is used up, as when shooting a mob.
