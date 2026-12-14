"""Makes the mod's pictures (textures). Run: python3 tools/make_textures.py

The mammoth texture layout must match MammothModel.java (texOffs and box sizes).
"""
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/jurassic_cages/textures"

FUR = (112, 70, 42)
FUR_DARK = (78, 46, 26)
FUR_LIGHT = (140, 92, 56)
SKIN = (70, 52, 44)
IVORY = (236, 226, 196)
IVORY_SHADE = (205, 192, 158)


def shade(color, amount):
	return tuple(max(0, min(255, c + amount)) for c in color)


def box_faces(u, v, w, h, d):
	"""The 6 faces of a model box on the texture, like Minecraft lays them out."""
	return {
		"top": (u + d, v, w, d),
		"bottom": (u + d + w, v, w, d),
		"right": (u, v + d, d, h),
		"front": (u + d, v + d, w, h),
		"left": (u + d + w, v + d, d, h),
		"back": (u + 2 * d + w, v + d, w, h),
	}


def hairy(img, rect, base, rng, streaks=True):
	"""Shaggy fur: random dots, plus darker hair streaks hanging down."""
	x0, y0, w, h = rect
	px = img.load()
	for x in range(x0, x0 + w):
		for y in range(y0, y0 + h):
			px[x, y] = shade(base, rng.randint(-12, 12)) + (255,)
	if streaks:
		for x in range(x0, x0 + w):
			if rng.random() < 0.45:
				start = y0 + rng.randint(0, max(0, h - 1))
				length = rng.randint(2, 5)
				for y in range(start, min(y0 + h, start + length)):
					px[x, y] = shade(FUR_DARK, rng.randint(-8, 8)) + (255,)


def paint_box(img, rect_box, base, rng, streaks=True):
	for name, rect in box_faces(*rect_box).items():
		face_base = shade(base, -18) if name == "bottom" else (shade(base, 10) if name == "top" else base)
		hairy(img, rect, face_base, rng, streaks and name not in ("top", "bottom"))


def mammoth():
	rng = random.Random(7)
	img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
	px = img.load()

	paint_box(img, (0, 0, 14, 14, 20), FUR, rng)  # body
	paint_box(img, (68, 0, 10, 4, 10), FUR_DARK, rng, streaks=False)  # hump
	paint_box(img, (68, 14, 10, 10, 7), FUR, rng)  # head
	paint_box(img, (46, 34, 1, 5, 4), FUR_DARK, rng, streaks=False)  # ears
	paint_box(img, (20, 34, 4, 8, 3), FUR_LIGHT, rng, streaks=False)  # trunk
	paint_box(img, (34, 34, 3, 5, 3), FUR_LIGHT, rng, streaks=False)  # trunk tip
	paint_box(img, (56, 34, 2, 6, 2), FUR_DARK, rng)  # tail
	paint_box(img, (0, 34, 5, 8, 5), FUR, rng)  # legs

	# Trunk rings (little lines across the trunk).
	for rect in (box_faces(20, 34, 4, 8, 3), box_faces(34, 34, 3, 5, 3)):
		for name in ("front", "left", "right", "back"):
			x0, y0, w, h = rect[name]
			for y in range(y0 + 1, y0 + h, 2):
				for x in range(x0, x0 + w):
					px[x, y] = shade(SKIN, 25) + (255,)

	# Feet: dark toenails at the bottom of each leg side.
	for name in ("front", "left", "right", "back"):
		x0, y0, w, h = box_faces(0, 34, 5, 8, 5)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = SKIN + (255,)
		for x in range(x0 + 1, x0 + w, 2):
			px[x, y0 + h - 1] = (200, 190, 170, 255)
	x0, y0, w, h = box_faces(0, 34, 5, 8, 5)["bottom"]
	for x in range(x0, x0 + w):
		for y in range(y0, y0 + h):
			px[x, y] = SKIN + (255,)

	# Face: eyes and a darker forehead tuft.
	fx, fy, fw, fh = box_faces(68, 14, 10, 10, 7)["front"]
	for x in range(fx, fx + fw):
		for y in range(fy, fy + 2):
			px[x, y] = shade(FUR_DARK, rng.randint(-6, 6)) + (255,)
	for ex in (fx + 1, fx + fw - 3):
		px[ex, fy + 4] = (250, 250, 250, 255)
		px[ex + 1, fy + 4] = (20, 14, 10, 255)
		for x in (ex, ex + 1):
			px[x, fy + 3] = shade(FUR_DARK, -20) + (255,)

	# Tusks: ivory, a bit darker underneath.
	for tusk_box in ((64, 34, 2, 2, 8), (84, 34, 2, 2, 4)):
		for name, (x0, y0, w, h) in box_faces(*tusk_box).items():
			color = IVORY_SHADE if name in ("bottom", "left", "right") else IVORY
			for x in range(x0, x0 + w):
				for y in range(y0, y0 + h):
					px[x, y] = shade(color, rng.randint(-6, 6)) + (255,)

	out = TEX / "entity/mammoth.png"
	out.parent.mkdir(parents=True, exist_ok=True)
	img.save(out)


SCALE = (86, 108, 56)
SCALE_DARK = (54, 72, 34)
BELLY = (176, 166, 110)
MOUTH = (150, 60, 60)
TOOTH = (240, 236, 220)
CLAW = (226, 218, 190)


def scaly(img, rect, base, rng, stripes=False, dark=SCALE_DARK):
	"""Bumpy scales: random light and dark dots, and dark stripes across the back if asked."""
	x0, y0, w, h = rect
	px = img.load()
	for x in range(x0, x0 + w):
		for y in range(y0, y0 + h):
			c = shade(base, rng.randint(-10, 10))
			if (x + 2 * y) % 5 == 0:
				c = shade(c, -14)
			if stripes and (x // 2) % 3 == 0:
				c = shade(dark, rng.randint(-6, 6))
			px[x, y] = c + (255,)


def paint_scaly_box(img, rect_box, rng, stripes=True, belly=True, colors=(SCALE, SCALE_DARK, BELLY)):
	"""Scales on top and sides (with stripes), light belly underneath. Green unless other colors are given."""
	base, dark, belly_color = colors
	for name, rect in box_faces(*rect_box).items():
		if name == "bottom":
			scaly(img, rect, belly_color if belly else shade(base, -18), rng)
		elif name == "top":
			scaly(img, rect, shade(base, -8), rng, stripes, dark)
		else:
			scaly(img, rect, base, rng, stripes and name in ("left", "right"), dark)
			if belly and name in ("left", "right"):
				x0, y0, w, h = rect
				px = img.load()
				for x in range(x0, x0 + w):
					for y in range(y0 + h - max(1, h // 4), y0 + h):
						px[x, y] = shade(belly_color, rng.randint(-8, 8)) + (255,)


def trex():
	rng = random.Random(11)
	img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
	px = img.load()

	paint_scaly_box(img, (0, 0, 12, 12, 20), rng)  # body
	paint_scaly_box(img, (64, 0, 8, 12, 6), rng)  # neck
	paint_scaly_box(img, (92, 0, 10, 8, 7), rng, belly=False)  # skull
	paint_scaly_box(img, (64, 20, 8, 5, 9), rng, stripes=False, belly=False)  # snout
	paint_scaly_box(img, (0, 32, 7, 3, 10), rng, stripes=False)  # jaw
	paint_scaly_box(img, (34, 32, 5, 9, 6), rng)  # thigh
	paint_scaly_box(img, (56, 35, 4, 6, 4), rng, stripes=False, belly=False)  # shin
	paint_scaly_box(img, (72, 35, 5, 2, 7), rng, stripes=False, belly=False)  # foot
	paint_scaly_box(img, (98, 35, 2, 5, 2), rng, stripes=False, belly=False)  # arm
	paint_scaly_box(img, (0, 48, 8, 7, 8), rng)  # tail
	paint_scaly_box(img, (32, 48, 5, 5, 8), rng)  # tail 2
	paint_scaly_box(img, (58, 48, 3, 3, 6), rng)  # tail 3

	def fill(rect, color):
		x0, y0, w, h = rect
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				px[x, y] = shade(color, rng.randint(-8, 8)) + (255,)

	# Inside of the mouth: the snout's underside and the jaw's top are red.
	fill(box_faces(64, 20, 8, 5, 9)["bottom"], MOUTH)
	fill(box_faces(0, 32, 7, 3, 10)["top"], MOUTH)

	# Teeth: a row of white teeth along the bottom edge of the snout and the top edge of the jaw.
	for name in ("left", "right", "front"):
		x0, y0, w, h = box_faces(64, 20, 8, 5, 9)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = (TOOTH if x % 2 == 0 else MOUTH) + (255,)
		x0, y0, w, h = box_faces(0, 32, 7, 3, 10)[name]
		for x in range(x0, x0 + w):
			px[x, y0] = (TOOTH if x % 2 == 1 else MOUTH) + (255,)

	# Nostrils on top of the snout, at the front.
	x0, y0, w, h = box_faces(64, 20, 8, 5, 9)["top"]
	px[x0 + 2, y0 + 1] = (20, 20, 14, 255)
	px[x0 + w - 3, y0 + 1] = (20, 20, 14, 255)

	# Eyes on the sides of the skull: yellow with a black slit, and a dark brow above.
	for name, forward_is_left in (("right", True), ("left", False)):
		x0, y0, w, h = box_faces(92, 0, 10, 8, 7)[name]
		ex = x0 + 1 if forward_is_left else x0 + w - 3
		for x in (ex, ex + 1):
			px[x, y0 + 2] = shade(SCALE_DARK, -20) + (255,)
			px[x, y0 + 3] = (240, 200, 40, 255)
		px[ex + (1 if forward_is_left else 0), y0 + 3] = (10, 10, 10, 255)

	# Claws: light tips on the toes and on the little arms.
	x0, y0, w, h = box_faces(72, 35, 5, 2, 7)["front"]
	for x in (x0, x0 + 2, x0 + 4):
		px[x, y0 + h - 1] = CLAW + (255,)
	for name in ("front", "left", "right", "back"):
		x0, y0, w, h = box_faces(98, 35, 2, 5, 2)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = CLAW + (255,)

	out = TEX / "entity/trex.png"
	img.save(out)


TRICE = (150, 112, 70)
TRICE_DARK = (104, 74, 44)
TRICE_BELLY = (196, 176, 136)
FRILL = (196, 92, 44)
FRILL_EDGE = (236, 196, 80)
BEAK = (60, 54, 50)
TRICE_COLORS = (TRICE, TRICE_DARK, TRICE_BELLY)


def triceratops():
	rng = random.Random(13)
	img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
	px = img.load()

	paint_scaly_box(img, (0, 0, 14, 12, 20), rng, stripes=False, colors=TRICE_COLORS)  # body
	# Dark blotches on the back and sides instead of stripes.
	for name in ("top", "left", "right"):
		x0, y0, w, h = box_faces(0, 0, 14, 12, 20)[name]
		for _ in range(w * h // 18):
			bx, by = x0 + rng.randint(0, w - 2), y0 + rng.randint(0, max(0, h - 5 if name != "top" else h - 2))
			for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
				px[bx + dx, by + dy] = shade(TRICE_DARK, rng.randint(-8, 8)) + (255,)
	paint_scaly_box(img, (68, 0, 10, 9, 9), rng, stripes=False, belly=False, colors=TRICE_COLORS)  # head
	paint_scaly_box(img, (40, 32, 4, 4, 10), rng, colors=TRICE_COLORS)  # tail
	paint_scaly_box(img, (68, 32, 6, 8, 6), rng, stripes=False, belly=False, colors=TRICE_COLORS)  # legs

	def fill(rect, color, jitter=8):
		x0, y0, w, h = rect
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				px[x, y] = shade(color, rng.randint(-jitter, jitter)) + (255,)

	# Beak: dark gray, like a parrot's.
	for rect in box_faces(68, 18, 6, 6, 4).values():
		fill(rect, BEAK)

	# Horns: ivory, darker at the bottom where they grow out of the head.
	for box in ((88, 18, 2, 8, 2), (96, 18, 2, 4, 2)):
		for name, (x0, y0, w, h) in box_faces(*box).items():
			for x in range(x0, x0 + w):
				for y in range(y0, y0 + h):
					c = IVORY if name in ("top", "front") else IVORY_SHADE
					if name not in ("top", "bottom") and y >= y0 + h - 2:
						c = shade(IVORY_SHADE, -40)
					px[x, y] = shade(c, rng.randint(-6, 6)) + (255,)

	# Frill: orange-red shield with a yellow spotted edge, and a dark pattern in the middle.
	for name, rect in box_faces(0, 32, 18, 14, 2).items():
		fill(rect, FRILL)
	for name in ("front", "back"):
		x0, y0, w, h = box_faces(0, 32, 18, 14, 2)[name]
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				on_edge = x in (x0, x0 + w - 1) or y == y0
				if on_edge:
					px[x, y] = (FRILL_EDGE if (x + y) % 2 == 0 else shade(FRILL_EDGE, -40)) + (255,)
		# Two big dark spots, like eyes on a butterfly's wings.
		for cx in (x0 + 4, x0 + w - 6):
			for dx in range(3):
				for dy in range(3):
					px[cx + dx, y0 + 4 + dy] = shade(TRICE_DARK, -20) + (255,)
			px[cx + 1, y0 + 5] = FRILL_EDGE + (255,)
	for name in ("top", "left", "right"):
		fill(box_faces(0, 32, 18, 14, 2)[name], FRILL_EDGE, 12)

	# Eyes on the sides of the head, near the front.
	for name, front_is_left in (("right", True), ("left", False)):
		x0, y0, w, h = box_faces(68, 0, 10, 9, 9)[name]
		ex = x0 + 1 if front_is_left else x0 + w - 3
		px[ex, y0 + 3] = (240, 220, 120, 255)
		px[ex + 1, y0 + 3] = (240, 220, 120, 255)
		px[ex + (0 if front_is_left else 1), y0 + 3] = (10, 10, 10, 255)
		for x in (ex, ex + 1):
			px[x, y0 + 2] = shade(TRICE_DARK, -20) + (255,)

	# Feet: dark with light toenails.
	for name in ("front", "left", "right", "back"):
		x0, y0, w, h = box_faces(68, 32, 6, 8, 6)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = shade(TRICE_DARK, -20) + (255,)
		for x in range(x0 + 1, x0 + w, 2):
			px[x, y0 + h - 1] = CLAW + (255,)

	img.save(TEX / "entity/triceratops.png")


def triceratops_spawn_egg():
	"""Brown with orange-red (frill-colored) spots."""
	egg(TRICE, TRICE_DARK, ((5, 5), (9, 8), (6, 11), (10, 4), (4, 9), (9, 12)), (FRILL, FRILL_EDGE),
		"triceratops_spawn_egg.png", 9)


RAPTOR = (178, 140, 88)
RAPTOR_DARK = (98, 68, 40)
RAPTOR_BELLY = (220, 202, 156)
RAPTOR_COLORS = (RAPTOR, RAPTOR_DARK, RAPTOR_BELLY)


def raptor():
	rng = random.Random(17)
	img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	px = img.load()

	paint_scaly_box(img, (0, 0, 6, 7, 13), rng, colors=RAPTOR_COLORS)  # body
	paint_scaly_box(img, (38, 0, 3, 8, 3), rng, stripes=False, colors=RAPTOR_COLORS)  # neck
	paint_scaly_box(img, (0, 20, 4, 4, 8), rng, stripes=False, belly=False, colors=RAPTOR_COLORS)  # head
	paint_scaly_box(img, (24, 20, 3, 1, 6), rng, stripes=False, colors=RAPTOR_COLORS)  # jaw
	paint_scaly_box(img, (50, 0, 1, 5, 2), rng, stripes=False, belly=False, colors=RAPTOR_COLORS)  # arm
	paint_scaly_box(img, (42, 20, 3, 6, 4), rng, colors=RAPTOR_COLORS)  # thigh
	paint_scaly_box(img, (0, 32, 2, 6, 2), rng, stripes=False, belly=False, colors=RAPTOR_COLORS)  # shin
	paint_scaly_box(img, (8, 32, 3, 2, 4), rng, stripes=False, belly=False, colors=RAPTOR_COLORS)  # foot
	paint_scaly_box(img, (24, 32, 4, 4, 8), rng, colors=RAPTOR_COLORS)  # tail
	paint_scaly_box(img, (0, 44, 2, 2, 10), rng, colors=RAPTOR_COLORS)  # tail 2

	# A dark stripe along the top of the head, like a mask.
	x0, y0, w, h = box_faces(0, 20, 4, 4, 8)["top"]
	for y in range(y0, y0 + h):
		for x in range(x0 + 1, x0 + w - 1):
			px[x, y] = shade(RAPTOR_DARK, rng.randint(-6, 6)) + (255,)

	# Inside of the mouth and teeth (like the T-Rex, smaller).
	for rect in (box_faces(0, 20, 4, 4, 8)["bottom"], box_faces(24, 20, 3, 1, 6)["top"]):
		x0, y0, w, h = rect
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				px[x, y] = shade(MOUTH, rng.randint(-8, 8)) + (255,)
	for name in ("left", "right", "front"):
		x0, y0, w, h = box_faces(0, 20, 4, 4, 8)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = (TOOTH if x % 2 == 0 else MOUTH) + (255,)

	# Yellow eyes with a black slit on the sides of the head, near the back.
	for name, front_is_left in (("right", True), ("left", False)):
		x0, y0, w, h = box_faces(0, 20, 4, 4, 8)[name]
		ex = x0 + w - 3 if front_is_left else x0 + 1
		px[ex, y0 + 1] = (240, 200, 40, 255)
		px[ex + 1, y0 + 1] = (240, 200, 40, 255)
		px[ex + (1 if front_is_left else 0), y0 + 1] = (10, 10, 10, 255)

	# Claws on the hands and the big curved claw on each foot.
	for name in ("front", "left", "right", "back"):
		x0, y0, w, h = box_faces(50, 0, 1, 5, 2)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = CLAW + (255,)
	x0, y0, w, h = box_faces(8, 32, 3, 2, 4)["front"]
	for x in range(x0, x0 + w):
		px[x, y0 + h - 1] = CLAW + (255,)
	for name in ("left", "right"):
		x0, y0, w, h = box_faces(8, 32, 3, 2, 4)[name]
		px[x0 + (w // 2), y0] = CLAW + (255,)

	img.save(TEX / "entity/raptor.png")


def raptor_spawn_egg():
	"""Sandy brown with dark stripes-ish spots."""
	egg(RAPTOR, RAPTOR_DARK, ((5, 4), (9, 7), (5, 10), (10, 11), (7, 13), (4, 7)), (RAPTOR_DARK, shade(RAPTOR_DARK, -20)),
		"raptor_spawn_egg.png", 21)


SPINO = (96, 104, 78)
SPINO_DARK = (60, 66, 48)
SPINO_BELLY = (186, 180, 142)
SPINO_COLORS = (SPINO, SPINO_DARK, SPINO_BELLY)
SAIL = (196, 74, 40)
SAIL_TOP = (236, 150, 60)


def spinosaurus():
	rng = random.Random(29)
	img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
	px = img.load()

	paint_scaly_box(img, (0, 0, 10, 11, 20), rng, colors=SPINO_COLORS)  # body
	paint_scaly_box(img, (94, 0, 6, 10, 5), rng, stripes=False, colors=SPINO_COLORS)  # neck
	paint_scaly_box(img, (94, 15, 7, 6, 6), rng, stripes=False, belly=False, colors=SPINO_COLORS)  # skull
	paint_scaly_box(img, (0, 31, 5, 4, 12), rng, stripes=False, belly=False, colors=SPINO_COLORS)  # snout
	paint_scaly_box(img, (34, 31, 4, 2, 12), rng, stripes=False, colors=SPINO_COLORS)  # jaw
	paint_scaly_box(img, (66, 31, 2, 7, 3), rng, stripes=False, belly=False, colors=SPINO_COLORS)  # arm
	paint_scaly_box(img, (76, 31, 5, 9, 6), rng, colors=SPINO_COLORS)  # thigh
	paint_scaly_box(img, (98, 31, 4, 6, 4), rng, stripes=False, belly=False, colors=SPINO_COLORS)  # shin
	paint_scaly_box(img, (98, 41, 5, 2, 7), rng, stripes=False, belly=False, colors=SPINO_COLORS)  # foot
	paint_scaly_box(img, (0, 47, 7, 7, 10), rng, colors=SPINO_COLORS)  # tail
	paint_scaly_box(img, (34, 47, 4, 7, 10), rng, colors=SPINO_COLORS)  # tail 2
	paint_scaly_box(img, (62, 47, 2, 6, 8), rng, colors=SPINO_COLORS)  # tail 3

	# The sail: red at the bottom, orange at the top, with dark spines going up.
	# (The top piece is orange, the big lower piece goes from orange at the top to red at the bottom.)
	for box, top, bottom in (((60, 0, 1, 12, 16), SAIL_TOP, SAIL), ((0, 64, 1, 4, 10), shade(SAIL_TOP, 15), SAIL_TOP)):
		for name, (x0, y0, w, h) in box_faces(*box).items():
			for x in range(x0, x0 + w):
				for y in range(y0, y0 + h):
					f = (y - y0) / max(1, h - 1)
					c = tuple(int(top[i] * (1 - f) + bottom[i] * f) for i in range(3))
					if name in ("left", "right") and (x - x0) % 3 == 1:
						c = shade(c, -60)
					px[x, y] = shade(c, rng.randint(-8, 8)) + (255,)

	# Inside of the mouth and teeth along the long snout.
	for rect in (box_faces(0, 31, 5, 4, 12)["bottom"], box_faces(34, 31, 4, 2, 12)["top"]):
		x0, y0, w, h = rect
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				px[x, y] = shade(MOUTH, rng.randint(-8, 8)) + (255,)
	for name in ("left", "right", "front"):
		x0, y0, w, h = box_faces(0, 31, 5, 4, 12)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = (TOOTH if x % 2 == 0 else MOUTH) + (255,)
		x0, y0, w, h = box_faces(34, 31, 4, 2, 12)[name]
		for x in range(x0, x0 + w):
			px[x, y0] = (TOOTH if x % 2 == 1 else MOUTH) + (255,)

	# Nostrils near the front of the snout, eyes on the skull.
	x0, y0, w, h = box_faces(0, 31, 5, 4, 12)["top"]
	px[x0 + 1, y0 + 2] = (20, 20, 14, 255)
	px[x0 + w - 2, y0 + 2] = (20, 20, 14, 255)
	for name, front_is_left in (("right", True), ("left", False)):
		x0, y0, w, h = box_faces(94, 15, 7, 6, 6)[name]
		ex = x0 + 1 if front_is_left else x0 + w - 3
		for x in (ex, ex + 1):
			px[x, y0 + 1] = shade(SPINO_DARK, -20) + (255,)
			px[x, y0 + 2] = (240, 200, 40, 255)
		px[ex + (1 if front_is_left else 0), y0 + 2] = (10, 10, 10, 255)

	# Claws.
	for name in ("front", "left", "right", "back"):
		x0, y0, w, h = box_faces(66, 31, 2, 7, 3)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = CLAW + (255,)
	x0, y0, w, h = box_faces(98, 41, 5, 2, 7)["front"]
	for x in (x0, x0 + 2, x0 + 4):
		px[x, y0 + h - 1] = CLAW + (255,)

	img.save(TEX / "entity/spinosaurus.png")


def spinosaurus_spawn_egg():
	"""Gray-green with red-orange (sail-colored) spots."""
	egg(SPINO, SPINO_DARK, ((5, 5), (9, 8), (6, 11), (10, 4), (4, 9), (9, 12)), (SAIL, SAIL_TOP),
		"spinosaurus_spawn_egg.png", 31)


MOSA = (58, 82, 104)
MOSA_DARK = (36, 52, 70)
MOSA_BELLY = (200, 208, 204)
MOSA_COLORS = (MOSA, MOSA_DARK, MOSA_BELLY)


def mosasaurus():
	rng = random.Random(23)
	img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
	px = img.load()

	paint_scaly_box(img, (0, 0, 10, 9, 20), rng, stripes=False, colors=MOSA_COLORS)  # body
	paint_scaly_box(img, (60, 0, 8, 6, 10), rng, stripes=False, belly=False, colors=MOSA_COLORS)  # head
	paint_scaly_box(img, (60, 16, 7, 3, 9), rng, stripes=False, colors=MOSA_COLORS)  # jaw
	paint_scaly_box(img, (0, 29, 7, 6, 12), rng, stripes=False, colors=MOSA_COLORS)  # tail
	paint_scaly_box(img, (38, 29, 4, 4, 10), rng, stripes=False, colors=MOSA_COLORS)  # tail 2
	paint_scaly_box(img, (66, 29, 1, 9, 5), rng, stripes=False, belly=False, colors=MOSA_COLORS)  # tail fin
	paint_scaly_box(img, (78, 29, 7, 1, 5), rng, stripes=False, colors=MOSA_COLORS)  # front flipper
	paint_scaly_box(img, (78, 35, 5, 1, 4), rng, stripes=False, colors=MOSA_COLORS)  # back flipper

	# Light speckles on the back, like a whale shark.
	for box in ((0, 0, 10, 9, 20), (0, 29, 7, 6, 12), (60, 0, 8, 6, 10)):
		for name in ("top", "left", "right"):
			x0, y0, w, h = box_faces(*box)[name]
			for _ in range(w * h // 14):
				x, y = x0 + rng.randint(0, w - 1), y0 + rng.randint(0, max(0, (h - 1) if name == "top" else h // 2))
				px[x, y] = shade(MOSA_BELLY, -30) + (255,)

	# Inside of the mouth and two rows of teeth.
	for rect in (box_faces(60, 0, 8, 6, 10)["bottom"], box_faces(60, 16, 7, 3, 9)["top"]):
		x0, y0, w, h = rect
		for x in range(x0, x0 + w):
			for y in range(y0, y0 + h):
				px[x, y] = shade(MOUTH, rng.randint(-8, 8)) + (255,)
	for name in ("left", "right", "front"):
		x0, y0, w, h = box_faces(60, 0, 8, 6, 10)[name]
		for x in range(x0, x0 + w):
			px[x, y0 + h - 1] = (TOOTH if x % 2 == 0 else MOUTH) + (255,)
		x0, y0, w, h = box_faces(60, 16, 7, 3, 9)[name]
		for x in range(x0, x0 + w):
			px[x, y0] = (TOOTH if x % 2 == 1 else MOUTH) + (255,)

	# Small mean yellow eyes near the back of the head.
	for name, front_is_left in (("right", True), ("left", False)):
		x0, y0, w, h = box_faces(60, 0, 8, 6, 10)[name]
		ex = x0 + w - 3 if front_is_left else x0 + 1
		px[ex, y0 + 1] = shade(MOSA_DARK, -20) + (255,)
		px[ex + 1, y0 + 1] = shade(MOSA_DARK, -20) + (255,)
		px[ex, y0 + 2] = (240, 200, 40, 255)
		px[ex + 1, y0 + 2] = (240, 200, 40, 255)
		px[ex + (1 if front_is_left else 0), y0 + 2] = (10, 10, 10, 255)

	img.save(TEX / "entity/mosasaurus.png")


def mosasaurus_spawn_egg():
	"""Dark blue-gray with pale speckles."""
	egg(MOSA, MOSA_DARK, ((5, 5), (9, 8), (6, 11), (10, 4), (4, 9), (9, 12)), (MOSA_BELLY, shade(MOSA_BELLY, -40)),
		"mosasaurus_spawn_egg.png", 25)


SLEEP_BLUE = (110, 180, 255)
SLEEP_BLUE_DARK = (50, 100, 190)
WOOD = (130, 86, 50)
WOOD_DARK = (88, 56, 30)
STEEL = (150, 156, 164)
STEEL_LIGHT = (205, 212, 220)
STEEL_DARK = (70, 74, 82)


def tranquilizer_gun():
	"""Held like a sword: the barrel points up-right, wooden stock and grip at the bottom-left, blue dart tank on top."""
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()

	def put(x, y, c):
		if 0 <= x < 16 and 0 <= y < 16:
			px[x, y] = c + (255,)

	# Barrel: a diagonal steel bar, light on top, dark underneath.
	for x in range(5, 16):
		put(x, 14 - x, STEEL_LIGHT if x > 5 else STEEL)
		put(x, 15 - x, STEEL)
		put(x, 16 - x, STEEL_DARK)
	put(15, 0, STEEL_DARK)
	put(15, 1, STEEL_DARK)
	# Blue tank of sleeping stuff on top of the barrel.
	for x in range(7, 11):
		put(x, 13 - x, SLEEP_BLUE)
		put(x, 12 - x, SLEEP_BLUE_DARK if x in (7, 10) else SLEEP_BLUE)
	put(8, 4, (230, 245, 255))
	# Wooden stock behind the barrel.
	for x in range(0, 5):
		put(x, 14 - x, WOOD)
		put(x, 15 - x, WOOD)
		put(x, 16 - x, WOOD_DARK)
	put(0, 13, WOOD_DARK)
	# Grip hanging down from under the barrel, and a little trigger.
	for i in range(0, 4):
		put(6 + i, 11 + i, WOOD)
		put(5 + i, 11 + i, WOOD_DARK if i == 3 else WOOD)
	put(8, 10, STEEL_DARK)
	put(9, 11, STEEL_DARK)
	img.save(TEX / "item/tranquilizer_gun.png")


def sleeping_dart():
	"""Silver needle (top-right), blue sleepy middle, red poppy fluff at the back (bottom-left)."""
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()

	def put(x, y, c):
		px[x, y] = c + (255,)

	for x in range(11, 15):
		put(x, 15 - x, STEEL_LIGHT if x == 14 else STEEL)
	for x in range(5, 11):
		put(x, 15 - x, SLEEP_BLUE)
		put(x, 16 - x if 16 - x < 16 else 15, SLEEP_BLUE_DARK)
	put(7, 7, (230, 245, 255))
	poppy = (214, 48, 40)
	poppy_dark = (150, 24, 24)
	for (x, y) in ((1, 12), (2, 11), (3, 10), (2, 13), (3, 12), (4, 11), (1, 14), (3, 14), (4, 13), (1, 10), (4, 12)):
		put(x, y, poppy if (x + y) % 2 == 0 else poppy_dark)
	img.save(TEX / "item/sleeping_dart.png")


def asleep_icon():
	"""The effect icon (18x18): a big blue Z and a small one."""
	img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	c = SLEEP_BLUE + (255,)
	dark = SLEEP_BLUE_DARK + (255,)
	# Big Z
	d.line((3, 7, 10, 7), fill=c, width=2)
	d.line((10, 8, 3, 14), fill=c, width=2)
	d.line((3, 15, 10, 15), fill=dark, width=2)
	# Small z
	d.line((11, 2, 15, 2), fill=c)
	d.line((15, 3, 11, 6), fill=c)
	d.line((11, 6, 15, 6), fill=dark)
	out = TEX / "mob_effect/asleep.png"
	out.parent.mkdir(parents=True, exist_ok=True)
	img.save(out)


BAR = (160, 166, 172)
BAR_LIGHT = (214, 220, 226)
BAR_DARK = (92, 96, 104)


def cage(with_animal):
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	if with_animal:
		# A little brown animal inside (behind the bars).
		d.rectangle((4, 7, 11, 12), fill=FUR + (255,))
		d.rectangle((3, 6, 6, 10), fill=FUR_DARK + (255,))
		d.point((4, 7), fill=(20, 14, 10, 255))
		d.rectangle((5, 12, 6, 13), fill=FUR_DARK + (255,))
		d.rectangle((9, 12, 10, 13), fill=FUR_DARK + (255,))
	# Floor and roof.
	d.rectangle((1, 13, 14, 14), fill=BAR_DARK + (255,))
	d.line((1, 13, 14, 13), fill=BAR + (255,))
	d.rectangle((1, 2, 14, 3), fill=BAR + (255,))
	d.line((1, 2, 14, 2), fill=BAR_LIGHT + (255,))
	# Handle on top.
	d.line((6, 0, 9, 0), fill=BAR_DARK + (255,))
	d.point((6, 1), fill=BAR_DARK + (255,))
	d.point((9, 1), fill=BAR_DARK + (255,))
	# Bars.
	for x in (1, 4, 7, 10, 14):
		d.line((x, 4, x, 12), fill=BAR + (255,))
		d.point((x, 4), fill=BAR_LIGHT + (255,))
		d.point((x, 12), fill=BAR_DARK + (255,))
	name = "cage_full.png" if with_animal else "cage.png"
	out = TEX / "item" / name
	out.parent.mkdir(parents=True, exist_ok=True)
	img.save(out)


EGG_ROWS = {1: (6, 9), 2: (5, 10), 3: (4, 11), 4: (4, 11), 5: (3, 12), 6: (3, 12), 7: (3, 12), 8: (2, 13),
		9: (2, 13), 10: (2, 13), 11: (2, 13), 12: (3, 12), 13: (3, 12), 14: (4, 11), 15: (6, 9)}


def egg(base, edge_color, spots, spot_colors, name, seed):
	"""An egg shape in one color with an outline, a shiny top-left and spots."""
	rng = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	rows = EGG_ROWS
	for y, (a, b) in rows.items():
		for x in range(a, b + 1):
			edge = x in (a, b) or y in (1, 15) or (y - 1 in rows and not (rows[y - 1][0] <= x <= rows[y - 1][1]))
			color = edge_color if edge else shade(base, rng.randint(-10, 10))
			if not edge and x < (a + b) / 2 - 1 and y < 8:
				color = shade(color, 22)
			px[x, y] = color + (255,)
	for sx, sy in spots:
		px[sx, sy] = spot_colors[0] + (255,)
		px[sx + 1, sy] = spot_colors[1] + (255,)
	img.save(TEX / "item" / name)


def trex_spawn_egg():
	"""Green and scaly, with dark spots."""
	egg(SCALE, SCALE_DARK, ((5, 5), (9, 8), (6, 11), (10, 4), (4, 9), (9, 12)), (SCALE_DARK, shade(SCALE_DARK, -15)),
		"trex_spawn_egg.png", 5)


def spawn_egg():
	"""An egg shape, shaggy brown with ivory (tusk-colored) spots."""
	rng = random.Random(3)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	rows = {1: (6, 9), 2: (5, 10), 3: (4, 11), 4: (4, 11), 5: (3, 12), 6: (3, 12), 7: (3, 12), 8: (2, 13),
			9: (2, 13), 10: (2, 13), 11: (2, 13), 12: (3, 12), 13: (3, 12), 14: (4, 11), 15: (6, 9)}
	for y, (a, b) in rows.items():
		for x in range(a, b + 1):
			edge = x in (a, b) or y in (1, 15) or (y - 1 in rows and not (rows[y - 1][0] <= x <= rows[y - 1][1]))
			color = FUR_DARK if edge else shade(FUR, rng.randint(-10, 10))
			if not edge and x < (a + b) / 2 - 1 and y < 8:
				color = shade(color, 22)
			px[x, y] = color + (255,)
	for sx, sy in ((5, 5), (9, 8), (6, 11), (10, 4), (4, 9)):
		px[sx, sy] = IVORY + (255,)
		px[sx + 1, sy] = IVORY_SHADE + (255,)
	out = TEX / "item/mammoth_spawn_egg.png"
	img.save(out)


if __name__ == "__main__":
	mammoth()
	cage(False)
	cage(True)
	spawn_egg()
	trex()
	trex_spawn_egg()
	triceratops()
	triceratops_spawn_egg()
	raptor()
	raptor_spawn_egg()
	spinosaurus()
	spinosaurus_spawn_egg()
	mosasaurus()
	mosasaurus_spawn_egg()
	tranquilizer_gun()
	sleeping_dart()
	asleep_icon()
	print("textures written to", TEX)
