# -*- coding: utf-8 -*-
"""Shared layout engine: turns a story spec into placed shapes and connections.

Both gen.py (.egn export) and render.py (SVG/PNG export) build on this, so the
two always agree on where things sit.
"""

SHAPE = 75                 # egon draws actors / work objects in a 75x75 box
ROW = 150                  # vertical distance between two sentences
Y0 = 80
LANE_X = {"L": 60, "R": 1060}
MIN_ACTOR_GAP = 140


def layout(story):
    """Return (shapes, connections).

    shapes: list of dicts {key, kind, icon, name, x, y, role}
    connections: list of dicts {src, dst, label, number}  (src/dst are keys)
    """
    sentences = story["sentences"]
    rows = [Y0 + i * ROW for i in range(len(sentences))]

    # where does each actor appear?
    appearances = {}
    for i, s in enumerate(sentences):
        appearances.setdefault(s["actor"], []).append(rows[i])
        if s.get("target") in story["actors"]:
            appearances.setdefault(s["target"], []).append(rows[i])

    by_lane = {}
    for key, spec in story["actors"].items():
        if key in appearances:
            by_lane.setdefault(spec["lane"], []).append(key)

    shapes, pos = [], {}
    for lane, keys in by_lane.items():
        keys.sort(key=lambda k: sum(appearances[k]) / len(appearances[k]))
        last = None
        for k in keys:
            y = sum(appearances[k]) / len(appearances[k])
            if last is not None and y - last < MIN_ACTOR_GAP:
                y = last + MIN_ACTOR_GAP
            last = y
            pos[k] = (LANE_X[lane], y)

    for key, (x, y) in pos.items():
        spec = story["actors"][key]
        shapes.append({
            "key": key, "role": "actor", "icon": spec["icon"],
            "kind": f"domainStory:actor{spec['icon']}",
            "name": spec["name"], "x": x, "y": y,
        })

    conns = []
    for i, s in enumerate(sentences):
        y = rows[i]
        ax = pos[s["actor"]][0]
        tgt = s.get("target")
        # Without a target the object still sits midway, so it never leaves the page.
        others = [p[0] for k, p in pos.items() if k != s["actor"]]
        tx = pos[tgt][0] if tgt in pos else others[0]
        ox = (ax + tx) / 2
        okey = f"obj{i}"
        shapes.append({
            "key": okey, "role": "object", "icon": s["icon"],
            "kind": f"domainStory:workObject{s['icon']}",
            "name": s["object"], "x": ox, "y": y,
        })
        conns.append({"src": s["actor"], "dst": okey,
                      "label": s["verb"], "number": i + 1})
        if tgt in pos:
            conns.append({"src": okey, "dst": tgt,
                          "label": s["prep"], "number": None})

    return shapes, conns


def dock(src, dst):
    """Clip the centre-to-centre line at the boundary of the source's box."""
    cx, cy = src[0] + SHAPE / 2, src[1] + SHAPE / 2
    tx, ty = dst[0] + SHAPE / 2, dst[1] + SHAPE / 2
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    h = SHAPE / 2
    scale = min(h / abs(dx) if dx else 1e9, h / abs(dy) if dy else 1e9)
    return cx + dx * scale, cy + dy * scale
