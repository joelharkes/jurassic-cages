<p align="center">
  <img src="src/main/resources/assets/jurassic_cages/icon.png" width="128" alt="Jurassic Cages icon">
</p>

<h1 align="center">Jurassic Cages</h1>

<p align="center"><b>Catch a T-Rex. Take it home.</b><br>
A Fabric mod for Minecraft 26.4.1 with prehistoric animals, and cages to catch them.</p>

---

Prehistoric animals live in your Minecraft world, next to all the normal mobs. Some are calm, some hunt you. Put them to sleep,
catch them in a cage, carry them home and build your own park.

![T-Rex](docs/screenshots/trex.jpg)

> **Alpha:** this is an early version. Expect rough edges and balance changes.

## The animals

| Animal | Where | Watch out |
|--------|-------|-----------|
| **Mammoth** | snowy places, in groups | Calm, until you hit one: the whole group charges and throws you up in the air. |
| **Triceratops** | plains, savannas, forests, in herds | Calm too. Hit one and the herd comes for you, horns first. |
| **Raptor** | jungles, deserts, badlands, forests, in packs | Small and weak, but faster than you can sprint, and it leaps. |
| **T-Rex** | jungles, plains, savannas, very rare | Hunts you on sight. One bite takes 6 hearts. You can sprint away. |
| **Spinosaurus** | rivers and swamps, very rare | The biggest hunter. It walks along the river bed and swims up to you. |
| **Mosasaurus** | deep oceans, rare | Hunts swimmers and boats, and bites you out of your boat. On land you are safe. |

Feed two mammoths or two Triceratops wheat and they have a baby. The hunters never appear on Peaceful.

![Spinosaurus](docs/screenshots/spinosaurus.jpg)
![Triceratops herd](docs/screenshots/triceratops.jpg)
![Mammoths](docs/screenshots/mammoths.jpg)
![Raptor pack](docs/screenshots/raptors.jpg)
![Mosasaurus](docs/screenshots/mosasaurus.jpg)

## Dino kings and temples

Every dino has a **king**: bigger, stronger, with a golden crown and its own trick. Each king lives in its own temple. Beat it to win
its crown, and wear the crown for a special power. After 30 minutes the king is back.

| King | Temple | Trick | Its crown gives |
|------|--------|-------|-----------------|
| **T-Rex King** | jungle | roars and pushes you away | more damage |
| **Raptor King** | desert | calls more Raptors | more speed |
| **Triceratops King** | plains | charges and smashes pillars | harder to push |
| **Mammoth King** | snowy plains and taiga | stomps and throws you up | 2 extra hearts |
| **Spinosaurus King** | swamp | jumps at you from far away | faster swimming |
| **Mosasaurus King** | deep ocean | makes a whirlpool that pulls you down | longer breath |

You can also catch a king, but only when it is almost beaten. Find a temple with `/locate structure jurassic_cages:trex_temple`
(or `raptor`, `triceratops`, `mammoth`, `spinosaurus`, `mosasaurus`).

There is also a **Broken Dino Park** in jungles and plains, with a Triceratops still in its cage:
`/locate structure jurassic_cages:dino_park`. Parks and temples only appear in new parts of your world.

## Catching animals

- **Cage:** right-click a mob with an empty cage to catch it, right-click the ground to let it out. It works on every mob,
  also normal ones, but not on the Ender Dragon or the Wither. The mob keeps its health, name and age. You get the cage back.
  *Recipe: an iron ingot on top, 5 iron bars in a U shape below.*
- **Tranquilizer Gun:** right-click shoots a Sleeping Dart. One dart puts any mob (except those two bosses) to sleep for a
  minute. Hitting a sleeping mob wakes it up. *Recipe: 3 iron ingots on top; a tripwire hook in the middle and planks on the
  right below.*
- **Sleeping Dart:** *arrow + poppy = 2 darts.*

![Cage](docs/screenshots/cage.jpg)

In creative, the spawn eggs are in the Spawn Eggs tab and the rest is in Tools & Utilities.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft **26.4.1**.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api).
3. Download Jurassic Cages from the [releases page](https://github.com/joelharkes/jurassic-cages/releases).
4. Put both jars in your `mods` folder.

Or let a script do steps 2 to 4. It puts the latest Jurassic Cages and the right Fabric API in your `mods` folder, and running it
again updates Jurassic Cages. Open a terminal and paste:

- **Windows** (PowerShell): `irm https://raw.githubusercontent.com/joelharkes/jurassic-cages/main/install.ps1 | iex`
- **Linux and macOS**: `curl -fsSL https://raw.githubusercontent.com/joelharkes/jurassic-cages/main/install.sh | bash`

For a server or another launcher, set `JURASSIC_CAGES_MODS_DIR` to its mods folder first.

Jurassic Cages is needed **on both the client and the server**.

## Works well with

These mods are made to run together, in any combination (use versions for the same Minecraft version):

- [PAM: Progressive Adventure Mod](https://github.com/joelharkes/pam): start weak, grow strong: hearts, skills, perks and a bestiary
- [War Mod](https://github.com/joelharkes/war-mod): guns, bombs, a tank and a missile truck
- [Construction Mod](https://github.com/joelharkes/construction-mod): blueprints that build a whole building

With PAM, raptors only appear from Adventure Rank 15 and the giant hunters from Rank 35 (PAM 0.10.0 or newer).

## Feedback and ideas

Found a bug or have an idea? [Open an issue](https://github.com/joelharkes/jurassic-cages/issues/new/choose).
See [CONTRIBUTING.md](CONTRIBUTING.md) if you want to help with code.

## License

[MIT](LICENSE)
