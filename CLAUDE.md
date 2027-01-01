# CLAUDE.md

Working notes for Claude Code on this repo. Keep this file current: update it when the
stack, commands, conventions or key decisions change.

## Workflow

- **Push back.** Don't just build what is asked when an idea doesn't fit the mod, is too hard, or makes the game boring or
  broken. Give a reason and a better idea or a smaller first step, then let the designer decide.
- **Ask before building.** For each new idea: say back what you understood, give a suggestion, and ask 1-3 simple questions.
  Build in small steps that are quick to try.
- **Own the code.** Fix things that are badly built or no longer fit, and keep the design doc in sync.
- Keep it fun and kid-friendly (no gore, no real-world violence; Minecraft-style battles are fine).
- After building, say what to test in-game, step by step.

## Project

**Jurassic Cages** (working name; mod ID `jurassic_cages`, package `com.jurassiccages`), a Fabric mod for Minecraft Java. What it
is about is up to the designer; record it in [DESIGN.md](DESIGN.md) as it grows.

- Design, ideas, decisions log and playtest checklist: [DESIGN.md](DESIGN.md). Record every decision the designer makes there.
- Public repo: https://github.com/joelharkes/jurassic-cages. Everything committed is public: never write names, ages or family details
  (say "the designer"). Private notes go in `CLAUDE.local.md` (git-ignored). Commit per feature/change.
- Must keep working next to our other mods, in any combination and without needing them: see
  [mod-compatibility.md](https://github.com/joelharkes/pam/blob/main/docs/mod-compatibility.md) (locally in `../minecraft-adventure-mod/docs/`).
- Status: 0.3.0: the mammoth, the T-Rex, the Triceratops, the Raptor, the Spinosaurus, the Mosasaurus, the cage, the tranquilizer gun,
  the Broken Dino Park, and six temples with dino kings and crowns.

## Code map

- `JurassicCages`: main entrypoint (runs on server and client).
- `ModContent`: registers every block, item and entity, mob spawns, creative tabs, and the cage's catch event.
- `Balance`: all balance numbers (health, speed, spawn weights, stack sizes).
- `entity/Mammoth`: the mammoth (an `Animal`, cow-like goals, breeds with `#cow_food`; fights back as a group,
  `doHurtTarget` tosses the target up).
- `entity/TRex`: the T-Rex (a `Monster` in the CREATURE spawn group: spawns in daylight on grass, never despawns,
  doesn't prefer dark places). Attacks players on sight.
- `entity/Triceratops`: an `Animal` that fights back (`HurtByTargetGoal` alerts the herd, `MeleeAttackGoal`).
- `entity/Raptor`: like the T-Rex (a `Monster` in CREATURE), small and fast, `LeapAtTargetGoal`, pack alerts.
- `entity/Spinosaurus`: like the T-Rex (a `Monster` in CREATURE), but goes underwater: no `FloatGoal`, water path
  malus 0, `WATER_MOVEMENT_EFFICIENCY` 1, `canBreatheUnderwater`. `jumpInLiquid` (what keeps mobs afloat) only runs
  while its target is above it; `aiStep` adds a sink/swim-up push.
- `entity/Mosasaurus`: a `WaterAnimal` (dolphin-style `SmoothSwimmingMoveControl`, `WaterBoundPathNavigation`,
  `travelInWater`). Targets players only while they are in water or in a boat; `doHurtTarget` dismounts them.
- `entity/SpawnRules`: daylight spawn rule for the hunters (T-Rex, Raptor): grass/sand/terracotta, not Peaceful.
- `entity/BabyPanicGoal`: only babies run away when hit (mammoth, Triceratops).
- `cage/CageItem`: catches a `Mob` into the vanilla `entity_data` component (minus position/UUID), releases it with
  `useOn`. Catching goes through Fabric `UseEntityCallback` so it runs before the mob's own right-click (villagers).
  Blocked mobs: entity tag `jurassic_cages:cannot_be_caged`. Item model switches on `has_component entity_data`.
- `tranq/TranquilizerGunItem` shoots `tranq/SleepingDart` (a `ThrowableItemProjectile`, drawn with `ThrownItemRenderer`),
  which gives the `ModContent.ASLEEP` effect (`tranq/AsleepEffect`). `mixin/MobMixin` cancels `Mob.serverAiStep`
  while asleep (works for goal and brain mobs). `ServerLivingEntityEvents.AFTER_DAMAGE` wakes a hurt mob.
- `client/JurassicCagesClient`: client entrypoint; `MammothModel` (128x64 texture) + `MammothRenderer` (draws the
  model 1.5x; in 26.x the renderer must apply `state.ageScale` itself, `getScale()` no longer includes baby size).
- `client/TRexModel` (128x64) + `TRexRenderer` (2.33x), `TriceratopsModel` (128x64) + `TriceratopsRenderer` (1.5x),
  `RaptorModel` (64x64) + `RaptorRenderer` (1x), `SpinosaurusModel` (128x128) + `SpinosaurusRenderer` (2.6x),
  `MosasaurusModel` (128x64, all parts hang on `body`, which tilts
  with `xRot`) + `MosasaurusRenderer` (2x). All the renderers use `PrehistoricRenderState` (`aggressive`: T-Rex jaw snaps, the others lower their head).
- `king/`: the six dino kings. Each extends its normal dino and implements `DinoKing` (`doTrick`); `KingPower` holds what they share (boss bar,
  trick timer, `isAlmostBeaten`, attributes). The `SCALE` attribute makes them bigger. `DinoKing.isTooStrong` blocks the cage and the dart.
  Looks: `createKingLayer` in each model adds the crown, `XRenderer::king` uses it; skins, crowns and king eggs come from
  `tools/make_king_textures.py` (no PIL, run it after `make_textures.py`). Crowns: `ModContent.registerCrown`, worn look in `assets/.../equipment`.
- `king/EmptyTemples`: kings come back (`Balance.KING_RESPAWN_TICKS`). Saved per level; finds the temple with the structure tag `dino_temple`, and reads
  the king's spot from the temple's .nbt. Needs the names `<dino>_temple` and `<dino>_king` to match. `/place template` temples don't count, only real ones.
- Temples: also in `tools/make_structures.py`, all six in one structure set (`dino_temples`). Doors are 2 wide so kings can't get out. The
  Triceratops King only breaks blocks in the tag `triceratops_king_smashes`.
- Broken Dino Park (data only, no Java): `tools/make_structures.py` draws `structure/dino_park.nbt` block by block (run it again after
  changes, never edit the .nbt; 26.4 palettes use `id`/`properties`). `worldgen/structure`, `structure_set` (rarity), `template_pool`, the biome tag
  `has_structure/dino_park` and `loot_table/chests/dino_park` do the rest. Only new chunks get parks.
- `src/gametest/.../KingTest`: the same robot player for kings, crowns, tricks and temples (flat and wild).
- `tools/make_textures.py`: makes all PNGs. Entity UV layouts must match the models (`MammothModel`, `TRexModel`, `TriceratopsModel`, `RaptorModel`, `SpinosaurusModel`, `MosasaurusModel`).
- `src/gametest/.../LookTest`: the screenshot "robot player" (see Commands). Places a dino park (checks door, loot, Triceratops),
  finds a wild one in a normal world. Summons mammoths, catches and releases one
  with a right-click, then looks at a T-Rex, Triceratops and Raptors, checks that a dart puts a Raptor to sleep,
  and builds a glass pool to check that a Mosasaurus bites the player out of a boat,
  then puts a Spinosaurus next to a T-Rex and checks that it sinks in the pool and swims up to the player. Add a screenshot for each new thing.

## Stack

- Minecraft **26.4.1**, Fabric Loader 0.20.1 (mod accepts >=0.19.5), Fabric API 0.170.1+26.4.1
- Loom 1.20.2 (`net.fabricmc.fabric-loom` plugin), Gradle 9.9 wrapper, Java 25
- Minecraft is **unobfuscated since 26.1**: Mojang names, no Yarn/mappings.
  Note the 1.21.11+ renames: `Identifier` (not ResourceLocation), `ResourceKey.identifier()`.
- Split client/main source sets (`src/main` runs on both sides, `src/client` only on the client).

## Commands

- `./gradlew build`: compile + jar in `build/libs/`
- `./gradlew runClient`: dev client (fixed name, so the test world keeps your stuff; set `username=` in `dev.properties`)
- **VS Code: Ctrl+F5** runs "Minecraft Client" (needs the Java Extension Pack, recommended in `.vscode/extensions.json`).
  `.vscode/launch.json` has `"preLaunchTask": "Build mod"` (`.vscode/tasks.json`: Gradle `classes clientClasses
  syncVscodeResources`; the sync overwrites the Java extension's stale `bin/` resources), `${workspaceFolder}` paths and
  no `projectName`. Re-running `./gradlew vscode` overwrites launch.json: redo these edits afterwards.
  The first Ctrl+F5 needs `./gradlew build` (or `./gradlew vscode`) to have run once, so `.gradle/loom-cache/launch.cfg` exists.
- `./gradlew runServer --args="--nogui"`: dev server (run dir `run/`; accept `run/eula.txt` the first time)
- Look up vanilla signatures with javap against
  `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-common-deobf/26.4.1/minecraft-common-deobf-26.4.1.jar`
  (client-only classes: `minecraft-clientonly-deobf`). Vanilla JSON (recipes, loot tables, lang) can be unzipped from it.
- Decompiled sources: `./gradlew genSources`, then the `-sources.jar` under `.gradle/loom-cache/minecraftMaven/`.
- No `curl` on this machine; use `python3 -I` + urllib for HTTP.
- **Seeing the game (screenshots):** `./gradlew runClientGameTest` starts a real client (needs the desktop display),
  runs `src/gametest/.../LookTest` and saves PNGs to `build/run/clientGameTest/screenshots/` (Read them to look).
  `runKingGameTest` and `runWildGameTest` run the two halves of `KingTest` (own folders in `build/run/`). Run two at the same time, not three,
  and run `./gradlew build gametestClasses` first, or they compile over each other.
- `Failed to exec spawn helper` when Gradle starts Java (e.g. after a JDK update): `./gradlew --stop`, then retry.
- Server smoke test after mixin changes: start `runServer` in the background, wait for `Done (` in the log, check
  for ERROR/Mixin lines, then stop it (`pkill -f KnotServer`; check with `ps -eo pid,args | grep devlaunchinjector`).

## Release

- Bump `version` in `gradle.properties`, add a `## X.Y.Z` section on top of `CHANGELOG.md` (for players, simple English), commit,
  and push the tag `vX.Y.Z`: `.github/workflows/release.yml` makes the GitHub release. Ask the user before pushing a tag.
- `release_channel` is alpha, beta or release. Not on Modrinth yet: that needs a project there, its id in `modrinth_project_id` and the
  repo secret `MODRINTH_TOKEN`.
- `install.sh` and `install.ps1` install the newest GitHub release. They read `minecraft_version` and `fabric_api_version` from
  `gradle.properties` at the tag and need the jar name `<mod id>-<version>.jar`. Change both together. Same scripts as in PAM.
- Screenshots for the README are in `docs/screenshots/` (JPG, quality 88).

## Conventions

- Must work in multiplayer (LAN/server): game logic on the server, client only shows things.
- Prefer vanilla attributes, data-driven JSON (recipes, loot tables, tags) and Fabric API events over mixins.
- All player-facing text goes through `src/main/resources/assets/jurassic_cages/lang/en_us.json`, in simple English.
- Balance numbers in one place (a config class once there are several), not scattered.
- Textures: PNGs made with Python/PIL (installed), scripts in `tools/`. Items/blocks: 16×16.
- Tabs for indentation.
- Git identity is set repo-locally.
