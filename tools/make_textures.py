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
	print("textures written to", TEX)
