"""Control-engineering block diagrams (Regelungstechnik): transfer blocks, summing points with signs,
branch points and arrows, in the style of the RT II lecture notes.

A diagram is a JSON file (diagrams/src/*.bsb):

{
  "blocks": {"R":  {"x": 120, "y": 20, "tf": "K"},                 # top-left corner, text in the box
             "S2": {"x": 200, "y": 15, "tf": ["1", "1 + pT₂"]},     # fraction: numerator, denominator
             "I":  {"x": 60, "y": 90, "tf": "∫", "w": 40}},         # optional fixed width / height
  "sums":   {"S": [80, 35]},                                         # centre of a summing point
  "points": {"P": [300, 35]},                                        # branch points (drawn as dots)
  "wires": [
    {"p": [[20, 35], "S.l"], "sign": "+", "label": "w"},           # from a coordinate to the sum's left port
    {"p": ["P", [300, 90], "K1.r"], "sign": "-"},                   # corners are given or added automatically
    {"p": ["S2.r", [340, 35]], "label": "x", "lab": [330, 29]},     # label position given explicitly
  ],
  "frames": [{"x": 50, "y": 5, "w": 120, "h": 120, "title": "RRG"}],   # dashed box, e.g. the controller
  "texts": [[x, y, "text", "l"]]
}

Ports: NAME.l / .r / .t / .b (left, right, top, bottom); a bare name is the centre (points, sums).
Between two path points that differ in x and y a corner is inserted: horizontal first, or vertical first
with "vh": true. Every wire ends in an arrow ("arrow": false turns it off). "sign" is written next to the
arrow head at the summing point; "signpos": [x, y] places it explicitly. "hl": true draws in the accent colour.
"""

FONT = 13
CHAR_W = 7.4          # rough width of one character at FONT size
R_SUM = 6


def text_w(s):
    return len(s) * CHAR_W


def build(spec):
    prims, ports = [], {}

    def line(pts, role="line", w=1.3):
        prims.append({"k": "L", "pts": [round(v, 1) for p in pts for v in p], "s": role, "w": w})

    def text(x, y, s, a="c", z=FONT, c="ink"):
        prims.append({"k": "T", "x": round(x, 1), "y": round(y, 1), "s": s, "a": a, "z": z, "c": c})

    def dashed(x0, y0, x1, y1):
        prims.append({"k": "B", "pts": [x0, y0, x0, y0, x1, y1, x1, y1], "s": "line", "d": 1})

    # frames first, so everything else is drawn on top
    for f in spec.get("frames", []):
        x, y, w, h = f["x"], f["y"], f["w"], f["h"]
        for a, b in (((x, y), (x + w, y)), ((x + w, y), (x + w, y + h)), ((x + w, y + h), (x, y + h)), ((x, y + h), (x, y))):
            dashed(*a, *b)
        if f.get("title"):
            tw = text_w(f["title"]) * 1.15 + 12
            prims.append({"k": "P", "pts": [x, y - 20, x + tw, y - 20, x + tw, y, x, y], "s": "ink", "f": "surface", "w": 1.2})
            text(x + 5, y - 5, f["title"], a="l")

    for name, b in spec.get("blocks", {}).items():
        tf = b["tf"]
        frac = isinstance(tf, list)
        content = max(text_w(t) for t in tf) if frac else text_w(tf)
        w = b.get("w", max(32, content + 16))
        h = b.get("h", 42 if frac else 28)
        x, y = b["x"], b["y"]
        prims.append({"k": "P", "pts": [x, y, x + w, y, x + w, y + h, x, y + h], "s": "ink", "f": "surface", "w": 1.5})
        cx, cy = x + w / 2, y + h / 2
        if frac:
            bar = content + 4
            line([(cx - bar / 2, cy), (cx + bar / 2, cy)], role="ink", w=1.1)
            text(cx, cy - 5, tf[0])
            text(cx, cy + 15, tf[1])
        else:
            text(cx, cy + 4.5, tf)
        if b.get("title"):
            text(x, y - 5, b["title"], a="l", z=11, c="line")
        ports[name] = (cx, cy)
        ports[name + ".l"], ports[name + ".r"] = (x, cy), (x + w, cy)
        ports[name + ".t"], ports[name + ".b"] = (cx, y), (cx, y + h)

    for name, (cx, cy) in spec.get("sums", {}).items():
        prims.append({"k": "E", "x": cx, "y": cy, "rx": R_SUM, "ry": R_SUM, "s": "ink", "f": "surface", "w": 1.4})
        ports[name] = (cx, cy)
        ports[name + ".l"], ports[name + ".r"] = (cx - R_SUM, cy), (cx + R_SUM, cy)
        ports[name + ".t"], ports[name + ".b"] = (cx, cy - R_SUM), (cx, cy + R_SUM)

    dots = []
    for name, (px, py) in spec.get("points", {}).items():
        ports[name] = (px, py)
        dots.append((px, py))

    def resolve(p):
        if isinstance(p, str):
            if p not in ports:
                raise SystemExit(f"Blockschaltbild: unbekannter Anschluss '{p}'")
            return ports[p]
        return tuple(p)

    for wire in spec.get("wires", []):
        raw = [resolve(p) for p in wire["p"]]
        pts = [raw[0]]
        for q in raw[1:]:
            last = pts[-1]
            if abs(q[0] - last[0]) > 0.01 and abs(q[1] - last[1]) > 0.01:
                pts.append((last[0], q[1]) if wire.get("vh") else (q[0], last[1]))
            pts.append(q)
        role = "accent" if wire.get("hl") else "line"
        (x0, y0), (x1, y1) = pts[-2], pts[-1]
        length = max(((x1 - x0) ** 2 + (y1 - y0) ** 2) ** 0.5, 0.01)
        dx, dy = (x1 - x0) / length, (y1 - y0) / length
        if wire.get("arrow", True):
            # shorten the line a bit so the arrow tip stays sharp, then draw the filled head
            pts[-1] = (x1 - dx * 4, y1 - dy * 4)
            line(pts, role=role, w=1.9 if wire.get("hl") else 1.3)
            bx, by = x1 - dx * 9, y1 - dy * 9
            prims.append({"k": "P", "pts": [round(v, 1) for v in (x1, y1, bx - dy * 3.6, by + dx * 3.6, bx + dy * 3.6, by - dx * 3.6)],
                          "s": role, "f": role, "w": 0.8})
        else:
            line(pts, role=role, w=1.9 if wire.get("hl") else 1.3)
        if wire.get("sign"):
            if "signpos" in wire:
                sx, sy = wire["signpos"]
            elif abs(dx) > abs(dy):     # enters horizontally: sign above the line, before the circle
                sx, sy = x1 - dx * 10, y1 - 6
            elif dy < 0:                # enters from below
                sx, sy = x1 - 10, y1 + 16
            else:                       # enters from above: sign right of the arrow
                sx, sy = x1 + 10, y1 - 3
            text(sx, sy, "–" if wire["sign"] == "-" else wire["sign"], z=14 if wire["sign"] == "-" else 13)
        if wire.get("label"):
            if "lab" in wire:
                lx, ly = wire["lab"]
            else:   # above the middle of the longest horizontal segment
                segs = [(pts[i], pts[i + 1]) for i in range(len(pts) - 1) if abs(pts[i][1] - pts[i + 1][1]) < 0.01]
                a, b = max(segs, key=lambda s: abs(s[1][0] - s[0][0])) if segs else (pts[0], pts[1])
                lx, ly = (a[0] + b[0]) / 2, a[1] - 6
            text(lx, ly, wire["label"], c="accent" if wire.get("hl") else "ink")

    for px, py in dots:
        prims.append({"k": "E", "x": px, "y": py, "rx": 2.6, "ry": 2.6, "s": "ink", "f": "ink"})

    for t in spec.get("texts", []):
        text(t[0], t[1], t[2], a=t[3] if len(t) > 3 else "c", z=t[4] if len(t) > 4 else FONT,
             c=t[5] if len(t) > 5 else "ink")

    # bounding box -> size (all coordinates are kept, a small margin is added)
    xs, ys = [], []
    for p in prims:
        if p["k"] == "T":
            w = text_w(p["s"]) * p["z"] / FONT
            off = {"l": (0, w), "r": (-w, 0), "c": (-w / 2, w / 2)}[p["a"]]
            xs += [p["x"] + off[0], p["x"] + off[1]]
            ys += [p["y"] - p["z"], p["y"] + 3]
        elif p["k"] == "E":
            xs += [p["x"] - p["rx"], p["x"] + p["rx"]]
            ys += [p["y"] - p["ry"], p["y"] + p["ry"]]
        else:
            xs += p["pts"][0::2]
            ys += p["pts"][1::2]
    return {"w": round(max(xs) + 8, 1), "h": round(max(ys) + 8, 1), "prims": prims}
