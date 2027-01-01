"""Makes the structure files (.nbt) of the mod. Run: python3 tools/make_structures.py

The dino park is drawn here block by block, so it can be changed without building it by hand in the game.
x goes east, y goes up, z goes south. Layer y=0 replaces the ground, y=1 is where you walk.
Places that are never set keep what the world has there.
"""
import gzip
import random
import struct
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/data/jurassic_cages/structure"
DATA_VERSION = 5141  # Minecraft 26.4.1 ("world_version" in its version.json)


# --- Writing NBT (Minecraft's save format) ---

class Double(float):
	"""A number that must be saved as a double."""


class Byte(int):
	"""A number that must be saved as a byte."""


def tag_type(value):
	if isinstance(value, Double):
		return 6
	if isinstance(value, float):
		return 5
	if isinstance(value, (bool, Byte)):
		return 1
	if isinstance(value, int):
		return 3
	if isinstance(value, str):
		return 8
	if isinstance(value, list):
		return 9
	if isinstance(value, dict):
		return 10
	raise TypeError(type(value))


def text(value):
	raw = value.encode()
	return struct.pack(">H", len(raw)) + raw


def payload(value):
	kind = tag_type(value)
	if kind == 6:
		return struct.pack(">d", value)
	if kind == 5:
		return struct.pack(">f", value)
	if kind == 1:
		return struct.pack(">b", value)
	if kind == 3:
		return struct.pack(">i", value)
	if kind == 8:
		return text(value)
	if kind == 9:
		inner = tag_type(value[0]) if value else 0
		return struct.pack(">bi", inner, len(value)) + b"".join(payload(v) for v in value)
	return b"".join(struct.pack(">b", tag_type(v)) + text(k) + payload(v) for k, v in value.items()) + b"\0"


# --- Drawing with blocks ---

SIDES = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
# Blocks that iron bars and fences do not connect to.
NOT_SOLID = ("air", "vine", "button", "sign", "carpet", "cobweb", "leaves", "chest", "grass", "fern", "lantern", "slab")


class Structure:
	def __init__(self, size):
		self.size = size
		self.blocks = {}
		self.nbt = {}
		self.entities = []

	def set(self, x, y, z, name, nbt=None, **properties):
		assert all(0 <= p < s for p, s in zip((x, y, z), self.size)), (x, y, z)
		if name == "water":
			properties = {"level": "0"}
		elif name == "grass_block":
			properties = {"snowy": "false"}
		elif name == "bone_block" or name == "quartz_pillar":
			properties = {"axis": "y", **properties}
		self.blocks[x, y, z] = (name, properties)
		self.nbt.pop((x, y, z), None)
		if nbt:
			self.nbt[x, y, z] = nbt

	def name(self, x, y, z):
		return self.blocks.get((x, y, z), ("air", {}))[0]

	def fill(self, x0, y0, z0, x1, y1, z1, name, **properties):
		for x in range(x0, x1 + 1):
			for y in range(y0, y1 + 1):
				for z in range(z0, z1 + 1):
					self.set(x, y, z, name() if callable(name) else name, **properties)

	def entity(self, x, y, z, nbt):
		self.entities.append({"pos": [Double(x), Double(y), Double(z)], "blockPos": [int(x), int(y), int(z)], "nbt": nbt})

	def sign(self, structure, x, y, z, block, lines, **properties):
		"""A sign. The words are in the lang file: structure.jurassic_cages.<structure>.<line>."""
		empty = {"text": ""}
		messages = ([{"translate": f"structure.jurassic_cages.{structure}.{line}"} for line in lines] + [empty] * 4)[:4]
		side = {"messages": messages, "color": "black", "has_glowing_text": False}
		blank = {"messages": [empty] * 4, "color": "black", "has_glowing_text": False}
		self.set(x, y, z, block, {"id": "minecraft:sign", "front_text": side, "back_text": blank, "is_waxed": True},
				waterlogged="false", **properties)

	def connect(self):
		"""Iron bars and fences must know their neighbours, the game does not work it out for structures."""
		for (x, y, z), (name, properties) in self.blocks.items():
			if name != "iron_bars" and not name.endswith("_fence"):
				continue
			for side, (dx, dz) in SIDES.items():
				other = self.name(x + dx, y, z + dz)
				joins = not any(word in other for word in NOT_SOLID)
				if name == "iron_bars" and other.endswith("_fence") or name != "iron_bars" and other == "iron_bars":
					joins = False
				properties[side] = str(joins).lower()
			properties["waterlogged"] = "false"

	def save(self, name):
		self.connect()
		palette, index, blocks = [], {}, []
		for pos, (block, properties) in sorted(self.blocks.items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
			key = (block, tuple(sorted(properties.items())))
			if key not in index:
				index[key] = len(palette)
				palette.append({"id": "minecraft:" + block, **({"properties": properties} if properties else {})})
			entry = {"pos": list(pos), "state": index[key]}
			if pos in self.nbt:
				entry["nbt"] = self.nbt[pos]
			blocks.append(entry)
		root = {"DataVersion": DATA_VERSION, "size": list(self.size), "palette": palette, "blocks": blocks, "entities": self.entities}
		OUT.mkdir(parents=True, exist_ok=True)
		data = b"\x0a" + text("") + payload(root)
		(OUT / f"{name}.nbt").write_bytes(gzip.compress(data, mtime=0))


def overgrow(park, rng):
	"""Nature takes over: vines on the stone bricks, moss and leaves on top."""
	for (x, y, z), (name, _) in list(park.blocks.items()):
		if y == 0 or "brick" not in name or "slab" in name:
			continue
		for side, (dx, dz) in SIDES.items():
			spot = (x + dx, y, z + dz)
			if park.name(*spot) == "air" and spot in park.blocks and rng.random() < 0.22:
				opposite = {"north": "south", "south": "north", "west": "east", "east": "west"}[side]
				park.set(*spot, "vine", **{s: str(s == opposite).lower() for s in [*SIDES, "up"]})
		if park.blocks.get((x, y + 1, z), ("",))[0] == "air":
			if rng.random() < 0.25:
				park.set(x, y + 1, z, "moss_carpet")
			elif y > 4 and rng.random() < 0.25:
				park.set(x, y + 1, z, "oak_leaves", persistent="true", distance="7", waterlogged="false")


# --- The broken dino park ---

def dino_park():
	rng = random.Random(65)  # always the same "random", so the file only changes when this script changes
	park = Structure((27, 9, 21))

	def old_bricks():
		return rng.choice(["stone_bricks", "mossy_stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks"])

	def path():
		return rng.choice(["gravel", "gravel", "cobblestone", "mossy_cobblestone", "coarse_dirt"])

	def cage_floor():
		return rng.choice(["coarse_dirt", "coarse_dirt", "gravel", "moss_block"])

	def cage(x0, z0, x1, z1, top):
		"""Stone pillars every 4 blocks, a stone edge at the bottom and top, iron bars in between and as the roof."""
		park.fill(x0, 0, z0, x1, 0, z1, cage_floor)
		for x in range(x0, x1 + 1):
			for z in range(z0, z1 + 1):
				if x not in (x0, x1) and z not in (z0, z1):
					park.set(x, top, z, "iron_bars")
					continue
				pillar = (x - x0) % 4 == 0 and z in (z0, z1) or (z - z0) % 4 == 0 and x in (x0, x1)
				for y in range(top + 1):
					park.set(x, y, z, old_bricks() if pillar or y in (0, 1, top) else "iron_bars")

	# Ground and clean air.
	park.fill(0, 0, 0, 26, 0, 20, "grass_block", snowy="false")
	park.fill(0, 1, 0, 26, 8, 20, "air")
	park.fill(11, 0, 0, 12, 0, 20, path)
	park.fill(4, 0, 10, 12, 0, 11, path)
	park.fill(13, 0, 15, 15, 0, 16, path)

	# Cage 1: still closed, with a Triceratops. A button opens the door; the door is too small for the Triceratops.
	cage(1, 1, 9, 9, 5)
	for y in (1, 2, 3):
		park.set(4, y, 9, old_bricks())
		park.set(6, y, 9, old_bricks())
	park.set(5, 0, 9, "stone_bricks")
	park.set(5, 3, 9, "stone_bricks")
	park.set(5, 1, 9, "iron_door", facing="north", half="lower", hinge="left", open="false", powered="false")
	park.set(5, 2, 9, "iron_door", facing="north", half="upper", hinge="left", open="false", powered="false")
	park.set(6, 2, 10, "stone_button", face="wall", facing="south", powered="false")
	park.set(6, 2, 8, "stone_button", face="wall", facing="north", powered="false")
	park.sign("dino_park", 4, 2, 10, "oak_wall_sign", ["triceratops"], facing="south")
	park.set(2, 1, 2, "hay_block", axis="y")
	park.set(3, 1, 2, "hay_block", axis="x")
	park.set(2, 1, 3, "hay_block", axis="z")
	park.set(8, 1, 2, "water_cauldron", level="3")
	park.entity(5.5, 1.0, 5.0, {"id": "jurassic_cages:triceratops", "PersistenceRequired": True, "Rotation": [30.0, 0.0]})

	# Cage 2: bigger, and broken open. Something got out!
	cage(14, 1, 25, 11, 7)
	for z, height in {3: 3, 4: 5, 5: 6, 6: 6, 7: 5, 8: 2}.items():
		park.fill(14, 1, z, 14, height, z, "air")
	for x, z in [(15, 4), (15, 5), (15, 6), (16, 4), (16, 5), (16, 6), (16, 7), (17, 5), (17, 6), (18, 6), (21, 8), (22, 8), (22, 9)]:
		park.set(x, 7, z, "air")
	park.set(14, 7, 5, "air")
	park.set(14, 7, 6, "air")
	for x, z in [(13, 4), (12, 6), (13, 7), (15, 7)]:  # bits of the wall on the ground
		park.set(x, 1, z, rng.choice(["mossy_cobblestone", "cracked_stone_bricks"]))
	park.set(13, 1, 5, "stone_brick_slab", type="bottom", waterlogged="false")
	park.set(13, 1, 3, "mossy_stone_brick_slab", type="bottom", waterlogged="false")
	for x, z, axis in [(20, 4, "x"), (21, 4, "x"), (23, 7, "z"), (18, 9, "x")]:  # what is left of its dinner
		park.set(x, 1, z, "bone_block", axis=axis)
	park.set(24, 1, 2, "water_cauldron", level="1")
	park.sign("dino_park", 13, 2, 9, "oak_wall_sign", ["trex"], facing="west")

	# Giant three-toed footprints, from the hole to the grass.
	for x, z in [(9, 13), (5, 15), (2, 17)]:
		for dx, dz in [(0, 0), (-1, 0), (-1, 1), (0, 1), (-2, 0), (-1, 2), (-2, 2)]:
			park.set(x + dx, 0, z + dz, "coarse_dirt")

	# The keeper's hut, with a hole in the roof.
	park.fill(16, 0, 13, 22, 0, 18, "oak_planks")
	for x in range(16, 23):
		for z in range(13, 19):
			corner = x in (16, 22) and z in (13, 18)
			wall = x in (16, 22) or z in (13, 18)
			for y in range(1, 4):
				if corner:
					park.set(x, y, z, "oak_log", axis="y")
				elif wall:
					park.set(x, y, z, rng.choice(["cobblestone", "mossy_cobblestone"]) if y == 1 else "oak_planks")
			park.set(x, 4, z, "oak_planks" if wall else "oak_slab", **({} if wall else {"type": "bottom", "waterlogged": "false"}))
	for x, z in [(19, 15), (20, 15), (20, 16), (21, 16), (20, 17)]:
		park.set(x, 4, z, "air")
	park.fill(16, 1, 15, 16, 2, 15, "air")  # the door is gone
	for x, z in [(19, 13), (19, 18), (22, 16)]:  # broken windows
		park.set(x, 2, z, "air")
	park.set(21, 1, 14, "chest", {"id": "minecraft:chest", "LootTable": "jurassic_cages:chests/dino_park"},
			facing="west", type="single", waterlogged="false")
	park.set(21, 1, 17, "crafting_table")
	park.set(20, 1, 17, "barrel", facing="up", open="false")
	park.set(17, 3, 17, "cobweb")
	park.set(21, 3, 14, "cobweb")
	park.set(18, 1, 17, "moss_carpet")
	park.set(20, 1, 15, "moss_carpet")
	park.set(20, 1, 16, "moss_carpet")

	# The gate and what is left of the fence.
	for x in (10, 13):
		park.fill(x, 0, 20, x, 4, 20, old_bricks)
	park.fill(10, 5, 20, 13, 5, 20, "oak_log", axis="x")
	park.sign("dino_park", 9, 1, 20, "oak_sign", ["title", "doors"], rotation="0")
	for x in [0, 1, 2, 4, 5, 7, 14, 15, 16, 19, 20, 21, 23, 24, 26]:
		park.set(x, 1, 20, "oak_fence")

	overgrow(park, rng)
	for x in range(27):
		for z in range(21):
			if park.name(x, 0, z) == "grass_block" and park.name(x, 1, z) == "air" and rng.random() < 0.25:
				park.set(x, 1, z, rng.choice(["short_grass", "short_grass", "fern"]))

	park.save("dino_park")


# --- The temples of the dino kings ---

# Side views, one letter per block: B = body (3 wide), b = thin part (1 wide), L = two legs, W = white (teeth, horns, tusks; 1 wide),
# w = two white things (horns, tusks), G = the golden crown (3 wide).
STATUES = {
	"trex": ["......GGG.", "......BBBB", "......BBWW", ".....BBBBB", "...BBBB...", "bbBBBBb...", "..BBB.....", "..L.L.....", "..L.L....."],
	"raptor": [".....GG", ".....BBB", ".....b..", "bbBBBb..", "..BBbb..", "..L.L...", "..L.L..."],
	"triceratops": ["......GG..", "......B..w", "..BBBBB.w.", ".BBBBBBBB.", "bBBBBBBBBb", "..L..L....", "..L..L...."],
	"mammoth": [".....GGG..", ".....BBB..", ".BBBBBBBb.", "BBBBBBBBb.", "bBBBBBBwbw", ".L...L.bw.", ".L...L...."],
	"spinosaurus": ["...bbb.....", "..bbbbb.GG.", ".bbbbbbbBB.", ".bbbbbb.BBBB", "..BBBBBBBWWW", "bbBBBBB.....", "..BBB.b.....", "..L.L.......", "..L.L......."],
	"mosasaurus": [".......GG..", "bb.....BBB.", ".bBBBBBBBWW", "bbBBBBBBBBB", "..L...L....", ".b....b...."],
}


def statue(s, kind, x0, y0, z, stone, flip=False):
	"""A stone statue of the king, seen from the side. x0 is its left end, y0 the height of its feet."""
	rows = STATUES[kind]
	width = max(len(row) for row in rows)
	for up, row in enumerate(reversed(rows)):
		for along, letter in enumerate(row):
			if letter == ".":
				continue
			x = x0 + (width - 1 - along if flip else along)
			block = {"G": "gold_block", "W": "quartz_block", "w": "quartz_block"}.get(letter)
			for dz in {"B": (-1, 0, 1), "G": (-1, 0, 1), "L": (-1, 1), "w": (-1, 1)}.get(letter, (0,)):
				if letter == "G" and (along + dz) % 2:
					continue  # the points of the crown
				s.set(x, y0 + up, z + dz, block or stone())


def mix(rng, *blocks):
	"""Picks a random block each time, so walls look old."""
	return lambda: rng.choice(blocks)


def light(s, x, y, z):
	s.set(x, y, z, "lantern", hanging="true", waterlogged="false")


def chest(s, x, y, z, facing, loot, water=False):
	s.set(x, y, z, "chest", {"id": "minecraft:chest", "LootTable": "jurassic_cages:chests/" + loot},
			facing=facing, type="single", waterlogged=str(water).lower())


def king(s, kind, x, y, z):
	s.entity(x + 0.5, float(y), z + 0.5, {"id": f"jurassic_cages:{kind}_king", "PersistenceRequired": True, "Rotation": [0.0, 0.0]})


def porch(s, kind, cx, y, z0, z1, ground, stone):
	"""The place in front of the temple: a path, the statue of the king and a sign. y is the ground layer."""
	width = s.size[0]
	s.fill(1, y, z0, width - 2, y, z1, ground)
	s.fill(cx, y, z0, cx + 1, y, z1, stone)
	statue(s, kind, cx - 13, y + 1, (z0 + z1) // 2 + 1, stone)
	s.sign(f"{kind}_temple", cx + 3, y + 1, z1 - 1, "oak_sign", ["title", "hint"], rotation="0")


def treasure_room(s, cx, y, z0, wall, air="air"):
	"""A small room behind the hall, north of it. Too small for the king."""
	s.fill(cx - 3, y, z0, cx + 4, y + 4, z0 + 4, wall)
	s.fill(cx - 2, y + 1, z0 + 1, cx + 3, y + 3, z0 + 4, air)
	water = air == "water"
	chest(s, cx - 1, y + 1, z0 + 1, "south", "dino_temple_treasure", water)
	chest(s, cx + 2, y + 1, z0 + 1, "south", "dino_temple_treasure", water)
	s.set(cx, y + 1, z0 + 1, "gold_block")
	s.set(cx + 1, y + 1, z0 + 1, "gold_block")
	if water:
		s.set(cx, y + 2, z0, "sea_lantern")
	else:
		light(s, cx, y + 3, z0 + 2)


def arrow_trap(s, cx, y, z):
	"""Step on the plates in the corridor and arrows fly out of the walls. Look where you walk!"""
	arrows = {"id": "minecraft:dispenser", "Items": [{"Slot": Byte(4), "id": "minecraft:arrow", "count": 8}]}
	s.set(cx, y, z, "stone_pressure_plate", powered="false")
	s.set(cx + 1, y, z, "stone_pressure_plate", powered="false")
	s.set(cx - 1, y, z, "dispenser", arrows, facing="east", triggered="false")
	s.set(cx + 2, y, z, "dispenser", arrows, facing="west", triggered="false")


def trex_temple():
	"""A step pyramid in the jungle, full of moss and vines."""
	rng = random.Random(1)
	s = Structure((32, 17, 41))
	wall = mix(rng, "stone_bricks", "mossy_stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks", "mossy_cobblestone")
	cx = 15
	s.fill(0, 0, 0, 31, 0, 31, wall)
	for y in range(1, 14):
		inset = (y - 1) // 2
		s.fill(inset, y, inset, 31 - inset, y, 31 - inset, wall)
	s.fill(5, 0, 5, 26, 0, 26, mix(rng, "moss_block", "cobblestone", "mossy_cobblestone", "coarse_dirt"))
	s.fill(5, 1, 5, 26, 8, 26, "air")
	s.fill(1, 1, 32, 30, 10, 40, "air")
	s.fill(cx, 1, 27, cx + 1, 3, 31, "air")
	arrow_trap(s, cx, 1, 29)
	# The treasure room is inside the thick back wall.
	s.fill(cx - 2, 1, 2, cx + 3, 3, 3, "air")
	s.fill(cx, 1, 4, cx, 2, 4, "air")
	chest(s, cx - 2, 1, 2, "south", "dino_temple_treasure")
	chest(s, cx + 3, 1, 2, "south", "dino_temple_treasure")
	light(s, cx, 3, 2)
	for x in (8, 15, 16, 23):
		for z in (8, 15, 16, 23):
			light(s, x, 8, z)
	for x, z in [(7, 7), (24, 7), (7, 24), (24, 24)]:  # hide behind a pillar when it roars
		s.fill(x - 1, 1, z - 1, x, 8, z, wall)
	chest(s, 25, 1, 26, "north", "dino_temple_supplies")
	for x, z, axis in [(10, 9, "x"), (11, 9, "x"), (21, 12, "z"), (19, 21, "x")]:
		s.set(x, 1, z, "bone_block", axis=axis)
	porch(s, "trex", cx, 0, 32, 40, "grass_block", wall)
	overgrow(s, rng)
	king(s, "trex", 15, 1, 13)
	s.save("trex_temple")


def raptor_temple():
	"""Sandstone with four towers and an open roof in the middle."""
	rng = random.Random(2)
	s = Structure((33, 13, 41))
	wall = mix(rng, "sandstone", "sandstone", "cut_sandstone", "smooth_sandstone")
	cx = 15
	s.fill(0, 0, 4, 31, 0, 31, wall)
	s.fill(1, 1, 5, 30, 8, 31, "air")
	s.fill(3, 1, 5, 28, 7, 30, wall)
	s.fill(5, 1, 7, 26, 6, 28, "air")
	s.fill(11, 7, 13, 20, 7, 22, "air")  # the sun shines in
	for x in range(3, 29, 2):  # battlements
		for z in (5, 30):
			s.set(x, 8, z, "cut_sandstone")
	for x0 in (1, 26):
		for z0 in (4, 27):
			s.fill(x0, 1, z0, x0 + 4, 10, z0 + 4, wall)
			s.fill(x0, 5, z0, x0 + 4, 5, z0 + 4, "orange_terracotta")
			for dx, dz in [(0, 0), (2, 0), (4, 0), (0, 2), (4, 2), (0, 4), (2, 4), (4, 4)]:
				s.set(x0 + dx, 11, z0 + dz, "chiseled_sandstone")
	s.fill(7, 0, 9, 24, 0, 26, mix(rng, "orange_terracotta", "cut_sandstone", "smooth_sandstone"))
	for x in (9, 22):
		for z in (11, 17, 23):
			s.fill(x, 1, z, x, 6, z, "chiseled_sandstone")
	for x in (7, 24):
		for z in (10, 18, 26):
			light(s, x, 6, z)
	s.fill(1, 1, 32, 31, 9, 40, "air")
	s.fill(cx, 1, 29, cx + 1, 3, 31, "air")
	arrow_trap(s, cx, 1, 29)
	treasure_room(s, cx, 0, 1, wall)
	s.fill(cx, 1, 5, cx, 2, 6, "air")
	chest(s, 6, 1, 28, "north", "dino_temple_supplies")
	porch(s, "raptor", cx, 0, 32, 40, "sandstone", wall)
	king(s, "raptor", 15, 1, 15)
	s.save("raptor_temple")


def triceratops_temple():
	"""A white temple with rows of pillars. The king smashes the gray ones inside."""
	rng = random.Random(3)
	s = Structure((35, 17, 43))
	wall = mix(rng, "calcite", "calcite", "polished_diorite")
	cx = 16
	s.fill(0, 0, 0, 33, 0, 34, mix(rng, "polished_diorite", "stone_bricks"))
	s.fill(0, 1, 0, 33, 15, 34, "air")
	for x in range(0, 34):
		for z in range(0, 35):
			if (x in (0, 33) and z % 4 == 1 or z in (0, 34) and x % 4 == 1) and x not in (cx, cx + 1):
				s.fill(x, 1, z, x, 8, z, "quartz_pillar", axis="y")
	s.fill(3, 1, 3, 30, 8, 31, wall)
	s.fill(4, 1, 4, 29, 8, 30, "air")
	for step in range(0, 7):  # the roof
		s.fill(step * 2, 9 + step, 0, 33 - step * 2, 9 + step, 34, mix(rng, "bricks", "bricks", "terracotta"))
	s.fill(4, 0, 4, 29, 0, 30, mix(rng, "moss_block", "polished_diorite", "stone_bricks"))
	for x in (9, 23):
		for z in (9, 16, 23):
			s.fill(x, 1, z, x + 1, 8, z + 1, "polished_andesite")
	for x in (6, 16, 27):
		for z in (6, 13, 20, 28):
			light(s, x, 8, z)
	s.fill(cx, 1, 31, cx + 1, 3, 31, "air")
	# A small back room between the temple wall and the pillars.
	s.fill(cx - 3, 1, 1, cx + 4, 5, 3, wall)
	s.fill(cx - 2, 1, 2, cx + 3, 3, 2, "air")
	s.fill(cx, 1, 3, cx, 2, 3, "air")
	chest(s, cx - 2, 1, 2, "east", "dino_temple_treasure")
	chest(s, cx + 3, 1, 2, "west", "dino_temple_treasure")
	light(s, cx, 3, 2)
	chest(s, 29, 1, 30, "north", "dino_temple_supplies")
	s.fill(1, 1, 35, 33, 9, 42, "air")
	porch(s, "triceratops", cx, 0, 35, 42, "grass_block", mix(rng, "polished_diorite", "calcite"))
	king(s, "triceratops", 16, 1, 13)
	s.save("triceratops_temple")


def mammoth_temple():
	"""A round dome of ice and snow."""
	rng = random.Random(4)
	s = Structure((33, 16, 45))
	wall = mix(rng, "packed_ice", "packed_ice", "snow_block", "blue_ice")
	cx, cz = 15, 19
	for x in range(0, 32):
		for z in range(4, 36):
			for y in range(0, 15):
				far = ((x - 15.5) ** 2 + (z - 19.5) ** 2 + (y * 1.12) ** 2) ** 0.5
				if y == 0 and far < 15.5:
					s.set(x, 0, z, "snow_block" if far > 11 or rng.random() < 0.6 else "spruce_planks")
				elif far < 13.5:
					s.set(x, y, z, "air")
				elif far < 15.5:
					s.set(x, y, z, "sea_lantern" if rng.random() < 0.03 else wall())
	# The tunnel in, and the treasure room at the other side.
	s.fill(cx - 1, 0, 32, cx + 2, 4, 36, wall)
	s.fill(cx, 1, 32, cx + 1, 3, 36, "air")
	treasure_room(s, cx, 0, 1, wall)
	s.fill(cx, 1, 5, cx, 2, 6, "air")
	for x, z in [(8, 12), (22, 12), (8, 26), (22, 26)]:  # ice spikes
		for y, r in [(1, 1), (2, 1), (3, 0), (4, 0), (5, 0)]:
			s.fill(x - r, y, z - r, x + r, y, z + r, "blue_ice" if r == 0 else "packed_ice")
	chest(s, 22, 1, 29, "north", "dino_temple_supplies")
	s.fill(1, 1, 37, 31, 8, 44, "air")
	porch(s, "mammoth", cx, 0, 37, 44, "snow_block", mix(rng, "packed_ice", "blue_ice"))
	king(s, "mammoth", 15, 1, 15)
	s.save("mammoth_temple")


def spinosaurus_temple():
	"""Half sunk in the swamp: a hall without a roof, and a deep pool in the middle. Layer 4 is the ground outside."""
	rng = random.Random(5)
	s = Structure((34, 16, 43))
	wall = mix(rng, "mud_bricks", "mud_bricks", "packed_mud", "mossy_stone_bricks")
	cx = 16
	s.fill(1, 0, 4, 32, 4, 34, wall)
	s.fill(1, 5, 4, 32, 15, 34, "air")
	s.fill(1, 5, 4, 32, 13, 34, wall)
	s.fill(3, 5, 6, 30, 13, 32, "air")
	for x in range(1, 33):  # the top of the wall is broken
		for z in range(4, 35):
			if x in (1, 2, 31, 32) or z in (4, 5, 33, 34):
				for y in range(13, 13 - rng.choice([0, 0, 1, 1, 2]), -1):
					s.set(x, y, z, "air")
	for depth in (1, 2, 3):  # steps, so the king (and you) can walk out
		s.fill(6 + depth * 2, 5 - depth, 9 + depth * 2, 27 - depth * 2, 5 - depth, 29 - depth * 2, "water")
	for x, z in [(5, 8), (28, 8), (5, 30), (28, 30)]:
		s.fill(x, 5, z, x, 10, z, "mossy_stone_bricks")
		s.set(x, 11, z, "shroomlight")
	for x, z in [(3, 19), (30, 19), (12, 6), (21, 6), (10, 32), (23, 32)]:
		s.set(x, 7, z, "shroomlight")
	s.fill(cx, 5, 33, cx + 1, 7, 34, "air")
	treasure_room(s, cx, 4, 1, wall)
	s.fill(cx, 5, 5, cx, 6, 5, "air")
	s.fill(cx, 5, 4, cx, 6, 4, "air")
	chest(s, 30, 5, 32, "north", "dino_temple_supplies")
	s.fill(1, 2, 35, 32, 3, 42, "mud")
	s.fill(1, 5, 35, 32, 14, 42, "air")
	porch(s, "spinosaurus", cx, 4, 35, 42, mix(rng, "mud", "grass_block", "moss_block"), wall)
	overgrow(s, rng)
	king(s, "spinosaurus", 16, 5, 9)
	s.save("spinosaurus_temple")


def mosasaurus_temple():
	"""Prismarine, on the bottom of the deep ocean and full of water. The bubbles in the corners give you air."""
	rng = random.Random(6)
	s = Structure((33, 18, 42))
	wall = mix(rng, "prismarine_bricks", "prismarine_bricks", "prismarine", "dark_prismarine")
	cx = 15
	s.fill(1, 0, 4, 30, 12, 33, wall)
	s.fill(3, 1, 6, 28, 11, 31, "water")
	for step in range(1, 6):  # the stepped roof
		s.fill(1 + step * 2, 12 + step, 4 + step * 2, 30 - step * 2, 12 + step, 33 - step * 2, wall)
	s.fill(11, 12, 14, 20, 17, 23, "water")  # a big hole in the roof, but the walls around it keep the king in
	for x in range(11, 21):
		for z in range(14, 24):
			if (x + z) % 2 or x in (11, 20) or z in (14, 23):
				s.set(x, 12, z, "sea_lantern" if (x * z) % 7 == 0 else "dark_prismarine")
	for x in (1, 2, 3, 28, 29, 30):
		for z in (8, 14, 19, 23, 29):
			if x in (2, 29):
				s.set(x + (1 if x == 2 else -1), 5, z, "sea_lantern")
	for x in (6, 15, 16, 25):
		for z in (9, 18, 19, 28):
			s.set(x, 0, z, "sea_lantern")
	for x, z in [(4, 7), (27, 7), (4, 30), (27, 30)]:
		s.set(x, 0, z, "soul_sand")
		s.fill(x, 1, z, x, 11, z, "bubble_column", drag="false")
	s.fill(cx, 1, 32, cx + 1, 3, 33, "water")
	s.fill(cx - 3, 0, 1, cx + 4, 4, 5, wall)
	treasure_room(s, cx, 0, 1, wall, "water")
	s.fill(cx, 1, 4, cx, 2, 5, "water")
	chest(s, cx + 3, 1, 35, "south", "sea_temple_supplies", True)
	s.fill(1, 0, 34, 31, 0, 41, mix(rng, "sand", "gravel", "prismarine"))
	s.fill(1, 1, 34, 31, 9, 41, "water")
	chest(s, cx + 3, 1, 35, "south", "sea_temple_supplies", True)
	porch(s, "mosasaurus", cx, 0, 34, 41, mix(rng, "sand", "gravel", "prismarine"), wall)
	s.sign("mosasaurus_temple", cx + 3, 1, 40, "oak_sign", ["title", "hint"], rotation="0")
	king(s, "mosasaurus", 15, 5, 13)
	s.save("mosasaurus_temple")


if __name__ == "__main__":
	dino_park()
	trex_temple()
	raptor_temple()
	triceratops_temple()
	mammoth_temple()
	spinosaurus_temple()
	mosasaurus_temple()
