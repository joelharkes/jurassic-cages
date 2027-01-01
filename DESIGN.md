# Jurassic Cages: design

Claude keeps this file up to date.

## What the mod is about

Prehistoric animals live in the Minecraft world, next to all the normal mobs.
You can catch animals (prehistoric ones and normal mobs) in a **cage**, carry them around and let them out again.

## Built

- **Mammoth** (`jurassic_cages:mammoth`): big (about 2.3 blocks tall), hairy, calm until you hit it.
  - Lives in snowy biomes (anything tagged `c:is_snowy`), in groups of 1–3.
  - Calm like a cow: walks around, follows you if you hold wheat, two fed mammoths make a baby.
  - **If you hit one, the whole group charges at you** (head down, trunk up). A tusk swing takes 3 hearts and
    **throws you up in the air** (about 4 blocks). The Triceratops throws you back, the mammoth throws you up.
  - Babies are half size, have no tusks, and run away instead of fighting.
  - 40 health (a cow has 10), hard to push back. Drops 2–4 leather and 2–4 beef.
  - Sounds: cow sounds, but deeper.
  - Has a spawn egg (Spawn Eggs tab).
- **T-Rex** (`jurassic_cages:trex`): huge (5 blocks tall, about 9 long), green and scaly, **dangerous**.
  - Lives in jungles, plains and savannas (`c:is_jungle`, `c:is_plains`, `c:is_savanna`), alone. Very rare (weight 1).
  - Spawns outside in daylight on grass like an animal, but never on Peaceful. Does not burn in the sun, does not despawn.
  - **Always attacks players it sees** (up to 24 blocks away). Bites for 6 hearts and throws you back. 150 health (an iron golem has 100). Can't be pushed.
    A bit faster than a zombie, but you can get away by sprinting.
  - The jaw snaps open and shut while it chases you. The tail swishes, the tiny arms wiggle.
  - Sounds: ravager roars, deeper. Drops 2–5 bones and 3–6 beef.
  - The cage catches it in one click, like any other mob.
  - Has a spawn egg (Spawn Eggs tab).
- **Triceratops** (`jurassic_cages:triceratops`): mammoth-sized (2.4 blocks tall), brown with dark spots,
  an orange-red frill (shield) with a yellow edge, a dark beak and three ivory horns.
  - Lives in plains, savannas and forests (`c:is_plains`, `c:is_savanna`, `c:is_forest`), in herds of 2–4.
  - Eats plants and leaves you alone. **If you hit one, it charges at you with its horns (head down), and the
    rest of the herd joins in.** Horn hit: 3.5 hearts and throws you far back. 60 health. Hard to push back.
  - Babies have no long horns and run away instead of fighting.
  - Follows you if you hold wheat, two fed Triceratops make a baby.
  - Sounds: sniffer sounds, deeper; a hoglin crunch when it hits. Drops 1–3 leather and 2–4 beef.
  - Has a spawn egg (Spawn Eggs tab).
- **Raptor** (`jurassic_cages:raptor`): small (1.6 blocks tall, about as tall as you), sandy brown with dark stripes,
  yellow eyes, sharp teeth and claws.
  - Lives in jungles, deserts, badlands and forests (`c:is_jungle`, `c:is_desert`, `c:is_badlands`, `c:is_forest`),
    in packs of 2–3. Spawns outside in daylight like the T-Rex (also on sand and terracotta), never on Peaceful.
  - **Always attacks players it sees** (up to 20 blocks away). **Faster than you can sprint**, so you have to fight.
    **Leaps at you** from a few blocks away. Hit one and the rest of the pack comes too.
  - Weak: 12 health (two iron sword hits). Bites for 1.5 hearts. While hunting, its claws reach forward and its jaw snaps.
  - Sounds: fox sounds, deeper. Drops 0–2 bones and 0–2 feathers.
  - Has a spawn egg (Spawn Eggs tab).
- **Spinosaurus** (`jurassic_cages:spinosaurus`): **the biggest hunter**: about 8.5 blocks tall with its giant sail
  (the sail alone is about 4.5 blocks), about 10 long. Its hitbox is 6 blocks tall (the sail top sticks out).
  Gray-green, a tall red-orange sail on its back, a long crocodile-like snout full of teeth, long clawed arms,
  a tall flat swimming tail.
  - Lives alone by rivers and in swamps (`c:is_river`, `c:is_swamp`). Very rare (weight 1). Spawns in daylight
    like the T-Rex, never on Peaceful. Does not despawn.
  - **Always attacks players it sees** (up to 24 blocks away). Bites for 6 hearts. 180 health. Can't be pushed.
  - **Walks and swims**: it sinks and walks along the bottom of rivers and lakes (its head often sticks out, like a
    crocodile), as fast as on land, and never drowns. If you swim above it, it swims up to get you.
    Water won't save you! A bit slower than the T-Rex on land.
  - While hunting, its claws reach forward and its long jaws snap.
  - Sounds: polar bear roars, very deep; a big chomp when it bites. Drops 3–6 bones and cod.
  - Has a spawn egg (Spawn Eggs tab).
- **Mosasaurus** (`jurassic_cages:mosasaurus`): a giant sea lizard, about 7 blocks long. Dark blue-gray with pale
  speckles and a pale belly, big jaws with two rows of teeth, four flippers and a shark-like tail fin.
  - Lives alone in deep oceans (`c:is_deep_ocean`). Rare (weight 1). Never on Peaceful.
  - Swims smoothly like a dolphin. **Hunts any player in the water: swimming or in a boat** (sees you up to 32 blocks).
    On land you are safe: it gives up.
  - **Its bite knocks you out of your boat!** Bites for 5 hearts. 120 health. Can't be pushed.
  - While hunting, its jaws snap wide open. The tail swishes, the flippers paddle.
  - Out of the water it dries out (like a dolphin).
  - Sounds: guardian sounds, much deeper; a big chomp when it bites. Drops 1–3 bones and 2–5 cod.
  - Has a spawn egg (Spawn Eggs tab).
- **Cage** (`jurassic_cages:cage`): Tools & Utilities tab, stacks to 16.
  - Right-click a mob with an empty cage: the mob goes inside. The cage is now called "Cage with Mammoth"
    (or Zombie, Cow, ...) and shows an animal behind the bars.
  - Right-click the ground with a full cage: the mob comes out, and you get the empty cage back.
  - Catches any mob, also normal ones. Not the Ender Dragon or the Wither (tag `jurassic_cages:cannot_be_caged`).
  - The mob keeps everything: health, name, baby or not, tamed or not. A mob let out of a cage never despawns.
  - Recipe: iron ingot on top, iron bars in a U shape below (5 iron bars + 1 iron ingot).

- **Tranquilizer Gun** (`jurassic_cages:tranquilizer_gun`): Tools & Utilities tab, does not stack.
  - Right-click: shoots a **Sleeping Dart** (flies fast and almost straight). Short wait between shots (0.75 s).
  - Uses Sleeping Darts from your other hand first, then your inventory. Creative needs no darts.
    No darts: a click and "No Sleeping Darts!".
  - **One dart puts any mob to sleep for 1 minute** (not the Ender Dragon or the Wither,
    tag `jurassic_cages:cannot_be_put_to_sleep`). The dart doesn't hurt.
  - A sleeping mob stands completely still and does nothing (no walking, no attacking), with blue swirls around it.
    Then you can walk up and catch it with a cage. A caged mob keeps sleeping when you let it out.
  - **Hitting a sleeping mob wakes it up** (so the gun is for catching, not for free kills).
  - Recipe: 3 iron ingots on top, then a tripwire hook (trigger) and any planks (grip) below.
- **Sleeping Dart** (`jurassic_cages:sleeping_dart`): stacks to 64. Recipe (any shape): arrow + poppy = 2 darts.

- **Broken Dino Park** (structure `jurassic_cages:dino_park`): an old park, overgrown with vines and moss. First small version.
  - Found in jungles and plains (`c:is_jungle`, `c:is_plains`), about as rare as a jungle temple, not right next to villages.
  - **Closed cage**: a Triceratops lives inside. A button opens the iron door; the door is too small for the Triceratops,
    so you go in and catch it with a cage (or break the bars).
  - **Broken cage**: bigger, the sign says "T-Rex". A hole in the wall and the roof, bones on the floor, and giant
    footprints leading away. (No T-Rex is placed: it got out!)
  - **Keeper's hut** with a hole in the roof. The chest always has 1 cage and 3-6 Sleeping Darts, 1 in 3 has a Tranquilizer Gun,
    plus wheat, bones, iron bars, iron, bread or a lead.
  - Gate with a sign: "DINO PARK / Close the doors!"

- **Dino kings and their temples**: six bosses, each in its own temple (structures `jurassic_cages:<dino>_temple`). A king is its normal dino,
  but bigger, in other colors, with a golden crown, a boss bar and one trick (every 8 seconds). It attacks players on sight and is too big for the temple door.

  | King | Temple | Trick | Health | Its crown gives |
  |---|---|---|---|---|
  | T-Rex King | step pyramid, jungle | roars: pushes you away | 300 | +1 heart damage |
  | Raptor King | sandstone with towers, desert | calls 2 Raptors (4 at most) | 100 | 15% faster |
  | Triceratops King | white temple with pillars, plains | charges and smashes the gray pillars | 200 | harder to push |
  | Mammoth King | ice dome, snowy plains and taiga | stomps: you fly up (jump to dodge) | 200 | +2 hearts |
  | Spinosaurus King | sunken temple with a pool, swamp | jumps at you from far away | 320 | swim faster |
  | Mosasaurus King | under water, deep ocean | whirlpool: pulls you down | 180 | longer breath |

  - **Cages and Sleeping Darts only work when a king has a quarter of its health left or less.** Catch it for your park, or beat it for the crown.
  - **Kings come back** to their own temple 30 minutes of playing (1.5 Minecraft days) after they were beaten or caught, but only when no player is
    inside (the front yard counts too). Sleeping in a bed doesn't make it faster. The chests don't fill up again. In a temple that was already empty
    (older worlds), the 30 minutes start when a player walks in.
  - Crowns can be worn, never break and protect a bit more than an iron helmet.
  - Every temple has a king statue, a sign with a hint, a supplies chest (food, arrows, darts, healing; water breathing in the sea) and a
    treasure room behind the hall. The jungle and desert temples have an arrow trap in the corridor. Bubbles in the sea temple give you air.
  - As rare as a jungle temple. Kings have spawn eggs.

All balance numbers are in `Balance.java` (the park's rarity and loot are in its JSON files).

## Ideas

Ideas the designer had that are not built yet. Move an idea up to "Built" when it is done.

- More prehistoric animals, one at a time (anything the designer likes).
- Make the Broken Dino Park bigger (more cages, other dinos, a lab?) after the designer tried the first version.
- Maybe a T-Rex tooth drop (a trophy, or to craft something).

## Decisions

| Date | Decision |
|------|----------|
| 2027-01-01 | Released 0.3.0: the dino park, temples, kings and crowns (the designer). |
| 2027-01-01 | All kings come back by themselves after 1.5 Minecraft days = 30 minutes (the designer; not with a special item). Not while a player is inside, and chests stay empty: Claude's picks. |
| 2027-01-01 | Build all six temples and kings now, not one by one. Kings wear a crown you can win (the designer). Tricks, crown powers, colors, chests and "catch only when almost beaten": Claude's picks. |
| 2027-01-01 | Every dino gets its own temple, each with a **different dino king** (the designer; not one king for all). |
| 2027-01-01 | First structure: a **broken dino park** (the designer). Jungle and plains, Triceratops in the closed cage, loot and small first size: Claude's picks, the designer can still change them. |
| 2026-12-30 | 0.2.0: moved to Minecraft 26.4.1, together with our other mods. Nothing in the mod itself changed. |
| 2026-12-30 | Public on GitHub, first release 0.1.0. Must work together with PAM and our other mods. |
| 2026-12-07 | Repo created: Fabric, Minecraft 26.2.  |
| 2026-12-07 | The designer named the mod **Jurassic Cages** (mod ID `jurassic_cages`, package `com.jurassiccages`). |
| 2026-12-07 | The mod: prehistoric animals spawn next to the normal mobs, plus a cage to catch them. |
| 2026-12-07 | First animal: the **mammoth** (friendly, snowy biomes). |
| 2026-12-07 | The cage catches normal mobs too, not only prehistoric ones. |
| 2026-12-10 | Second animal: the **T-Rex**. Always attacks, lives in jungles, plains and savannas. |
| 2026-12-10 | The cage catches the T-Rex in one click, like any mob (no "hurt it first" rule). |
| 2026-12-10 | Third animal: the **Triceratops**. Fights back with its horns when hit; plains, savannas and forests; mammoth-sized. |
| 2026-12-10 | Mammoths fight back when hit, as a group, and throw you up in the air (the designer picked "group"; "up in the air" was Claude's pick, not asked for). |
| 2026-12-10 | Fourth animal: the **Raptor**. Small, fast, weak, hunts in packs, always attacks, leaps at you; jungles, deserts, badlands, forests. |
| 2026-12-10 | **Tranquilizer gun**: 1 dart always works, darts are crafted ammo, sleep lasts 1 minute (the designer). Hitting a sleeping mob wakes it up (Claude, so it's not a free kill). |
| 2026-12-11 | Ender Dragon and Wither stay immune to Sleeping Darts (the designer asked why the dragon didn't stop; kept as is, can still become "dizzy" or "sleeps"). |
| 2026-12-11 | Water dinos: **Mosasaurus** (deep oceans, attacks on sight, bites you out of your boat) and **Spinosaurus** (next, 6 blocks tall, attacks on sight). |
| 2026-12-14 | **Spinosaurus** built: 6 blocks tall, rivers and swamps, walks and swims, attacks on sight. |
| 2026-12-14 | Spinosaurus no longer floats like a cork: walks on the bottom, swims up to you (playtest). |
| 2026-12-14 | Spinosaurus sail made 2 blocks taller (about 4.5 blocks; the whole animal about 8.5 blocks tall). |
| 2026-12-10 | T-Rex made bigger (5 blocks tall) and stronger (150 health, 6-heart bite). Made rarer so new worlds stay fair. |

## Playtest checklist

Things that are built but the designer hasn't tried in the game yet.

- [ ] Find each temple (`/locate structure jurassic_cages:trex_temple`, or raptor, triceratops, mammoth, spinosaurus, mosasaurus). Is it fun to explore?
- [ ] Fight each king in Survival with good armor. Too easy or too hard? Is the trick fun?
- [ ] Beat a king, leave the temple and come back after 30 minutes. Is it back? Too fast or too slow?
- [ ] Catch a king that is almost beaten. Wear a crown.
- [ ] Find a Broken Dino Park: `/locate structure jurassic_cages:dino_park` in a new world. Is it easy to find? Too small?
- [ ] Press the button, go in and catch the Triceratops. Look in the chest in the hut.
- [ ] Craft a Tranquilizer Gun and Sleeping Darts. Shoot a T-Rex, then catch it with a cage.
- [ ] Hit a sleeping mob. Does it wake up?

- [ ] Summon a mammoth (spawn egg or `/summon jurassic_cages:mammoth`). Does it look and sound like a mammoth?
- [ ] Feed two mammoths wheat. Do they make a baby?
- [ ] Hit a mammoth in Survival. Does the group charge? Does the tusk swing throw you up?
- [ ] Catch a mammoth with a cage, then let it out again.
- [ ] Catch a normal mob (cow, zombie, villager) and let it out.
- [ ] Craft a cage.
- [ ] Find wild mammoths in a snowy biome (make a new world, or go far to new land).
- [ ] Summon a T-Rex in Survival. Does it chase you? Is it too strong, too weak, too fast?
- [ ] Catch a T-Rex with a cage and let it out again.
- [ ] Find a wild T-Rex in a jungle, plains or savanna.
- [ ] Hit a Triceratops in Survival. Does it (and its herd) charge at you? Does the horn hit throw you back?
- [ ] Feed two Triceratops wheat. Does the baby run away when hit?
- [ ] Find a wild Triceratops herd in plains, savanna or forest.
- [ ] Spawn a Spinosaurus near water. Does it chase you into the water? Is it too strong?
- [ ] Spawn a Mosasaurus in the ocean, get in a boat. Does it bite you out? Can you escape to land?
- [ ] Shoot a Mosasaurus with a Sleeping Dart and catch it with a cage.
- [ ] Spawn 3 Raptors in Survival. Do they leap at you? Is the pack too hard or too easy?
- [ ] Find a wild Raptor pack in a jungle, desert, badlands or forest.
