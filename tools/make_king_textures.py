"""Makes the pictures of the dino kings: king skins, crowns (item and worn) and king spawn eggs.

Run after make_textures.py: python3 tools/make_king_textures.py (needs only Python, no PIL).
A king skin is the normal dino's skin in other colors, 32 pixels taller. The crown is in the new part;
its place must match createKingLayer in the dino's model.
"""
import struct
import zlib
from pathlib import Path

TEXTURES = Path(__file__).resolve().parent.parent / "src/main/resources/assets/jurassic_cages/textures"

# name: (crown width and depth, like in the model; skin color change; gem color)
KINGS = {
	"trex": ((8, 6), (1.35, 0.62, 0.55), (214, 40, 40)),
	"raptor": ((5, 5), (0.55, 0.5, 0.6), (255, 140, 20)),
	"triceratops": ((8, 4), (0.6, 0.85, 1.5), (40, 190, 80)),
	"mammoth": ((8, 6), None, (130, 220, 255)),  # None: a white mammoth
	"spinosaurus": ((6, 5), (0.95, 0.6, 1.35), (170, 70, 230)),
	"mosasaurus": ((6, 6), (0.55, 1.25, 1.05), (40, 90, 240)),
}
GOLD = (250, 205, 60, 255)
LIGHT = (255, 238, 140, 255)
DARK = (190, 130, 25, 255)
CLEAR = (0, 0, 0, 0)


def read(path):
	"""Reads an RGBA PNG into rows of pixels."""
	data = path.read_bytes()
	width, height, depth, color = struct.unpack(">IIBB", data[16:26])
	assert (depth, color) == (8, 6), path
	pos, packed = 8, b""
	while pos < len(data):
		length, kind = struct.unpack(">I4s", data[pos:pos + 8])
		if kind == b"IDAT":
			packed += data[pos + 8:pos + 8 + length]
		pos += length + 12
	raw, stride, last, rows = zlib.decompress(packed), width * 4, bytes(width * 4), []
	for y in range(height):
		kind, line = raw[y * (stride + 1)], bytearray(raw[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
		for i in range(stride):
			a, b, c = line[i - 4] if i > 3 else 0, last[i], last[i - 4] if i > 3 else 0
			p = a + b - c
			paeth = min((abs(p - a), 0, a), (abs(p - b), 1, b), (abs(p - c), 2, c))[2]
			line[i] = (line[i] + (0, a, b, (a + b) // 2, paeth)[kind]) % 256
		rows.append([tuple(line[x * 4:x * 4 + 4]) for x in range(width)])
		last = line
	return rows


def write(path, rows):
	path.parent.mkdir(parents=True, exist_ok=True)

	def chunk(kind, data):
		return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

	raw = b"".join(b"\0" + b"".join(bytes(p) for p in row) for row in rows)
	path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", len(rows[0]), len(rows), 8, 6, 0, 0, 0))
			+ chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def recolor(pixel, change):
	r, g, b, a = pixel
	if min(r, g, b) > 190 or a == 0:  # teeth and tusks stay white
		return pixel
	if change is None:
		return tuple(int(v + (w - v) * 0.68) for v, w in zip((r, g, b), (235, 242, 250))) + (a,)
	return tuple(min(255, int(v * c)) for v, c in zip((r, g, b), change)) + (a,)


def crown_band(rows, x0, y0, length, gem):
	"""A strip of crown, 4 pixels high: points on top, a gold band with gems below."""
	for x in range(length):
		point = x % 3 != 2
		rows[y0][x0 + x] = LIGHT if x % 3 == 0 else CLEAR
		rows[y0 + 1][x0 + x] = GOLD if point else CLEAR
		rows[y0 + 2][x0 + x] = gem + (255,) if x % 3 == 1 else LIGHT
		rows[y0 + 3][x0 + x] = DARK


ICON = [
	"................", "................", "................",
	"..L....LL....L..", "..G....GG....G..", "..GL..LGGD..LG..", "..GG..GGGG..GG..",
	"..GGLGGGGGGLGG..", "..GGGGGGGGGGGG..", "..GLGGGGGGGGGD..", "..GGjGGJjGGjGD..",
	"..GGJGGJJGGJGD..", "..GGGGGGGGGGGD..", "..DDDDDDDDDDDD..", "................", "................"]


def main():
	for name, ((width, depth), change, gem) in KINGS.items():
		skin = [[recolor(p, change) for p in row] for row in read(TEXTURES / f"entity/{name}.png")]
		top = len(skin)
		skin += [[CLEAR] * len(skin[0]) for _ in range(32)]
		crown_band(skin, 0, top + depth, 2 * (width + depth), gem)
		write(TEXTURES / f"entity/{name}_king.png", skin)

		bright = tuple(min(255, v + 70) for v in gem)
		colors = {".": CLEAR, "G": GOLD, "L": LIGHT, "D": DARK, "J": gem + (255,), "j": bright + (255,)}
		write(TEXTURES / f"item/{name}_crown.png", [[colors[c] for c in row] for row in ICON])

		worn = [[CLEAR] * 64 for _ in range(32)]
		crown_band(worn, 0, 8, 32, gem)  # around the head, at the top
		write(TEXTURES / f"entity/equipment/humanoid/{name}_crown.png", worn)

		egg = [[recolor(p, change) for p in row] for row in read(TEXTURES / f"item/{name}_spawn_egg.png")]
		for y, line in enumerate(["L.L.L", "GGGGG", "DJDJD"]):
			for x, c in enumerate(line):
				if c != ".":
					egg[y][5 + x] = colors[c]
		write(TEXTURES / f"item/{name}_king_spawn_egg.png", egg)


if __name__ == "__main__":
	main()
