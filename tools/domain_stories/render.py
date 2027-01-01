"""Draw one Domain Story as SVG."""
import base64
import html
import json
import os
import re

from layout import layout, dock, SHAPE

HERE = os.path.dirname(os.path.abspath(__file__))
ICONS = json.load(open(os.path.join(HERE, "icons.json")))
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

ICON = 46                  # drawn icon size
PAD = 40
NUM_FRAC = 0.22            # how far along the arrow the sequence number sits
LABEL_FRAC = 0.56          # how far along the arrow the verb sits
LABEL_FS = 15              # arrow label font size
NAME_FS = 15               # shape name font size
NAME_MAX = 16              # characters per line before wrapping
FONT = ("'SF Arabic', 'Geeza Pro', 'Vazirmatn', 'Noto Sans Arabic', "
        "'Helvetica Neue', Arial, sans-serif")


def wrap(text, width=NAME_MAX):
    words, lines, cur = text.split(), [], ""
    for w in words:
        trial = (cur + " " + w).strip()
        if len(trial) <= width or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines[:3]


def text_px(s, fs):
    """Rough advance width, deliberately generous so nothing gets clipped."""
    return len(s) * fs * 0.62


def icon_svg(role, name, x, y):
    raw = ICONS["actors" if role == "actor" else "workObjects"][name]
    if raw.startswith("data:"):          # egon stores some icons base64-encoded
        raw = base64.b64decode(raw.split(",", 1)[1]).decode("utf-8")
    vb = re.search(r'viewBox="([^"]+)"', raw)
    view = vb.group(1) if vb else "0 0 24 24"
    inner = raw[raw.index(">") + 1: raw.rindex("</svg>")]
    return (f'<svg x="{x:.1f}" y="{y:.1f}" width="{ICON}" height="{ICON}" '
            f'viewBox="{view}" overflow="visible">{inner}</svg>')


def render(story):
    title = story["title"]
    shapes, conns = layout(story)
    at = {s["key"]: (s["x"], s["y"]) for s in shapes}

    # --- canvas bounds -----------------------------------------------------
    name_w = {s["key"]: max(text_px(l, NAME_FS) for l in wrap(s["name"])) for s in shapes}
    minx = min(s["x"] + SHAPE / 2 - name_w[s["key"]] / 2 for s in shapes)
    maxx = max(s["x"] + SHAPE / 2 + name_w[s["key"]] / 2 for s in shapes)
    miny = min(s["y"] for s in shapes)
    maxy = max(s["y"] + SHAPE + len(wrap(s["name"])) * 19 for s in shapes)
    ox, oy = PAD - minx, PAD + 54 - miny
    W = int(maxx - minx + 2 * PAD)
    H = int(maxy - miny + 2 * PAD + 54)

    p = []
    p.append(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" '
             f'viewBox="0 0 {W} {H}" font-family={json.dumps(FONT)}>')
    p.append('<defs><marker id="ah" markerWidth="11" markerHeight="8" refX="10" refY="4" '
             'orient="auto"><path d="M0,0 L11,4 L0,8 z" fill="#111"/></marker></defs>')
    p.append(f'<rect width="{W}" height="{H}" fill="#ffffff"/>')
    p.append(f'<text x="{W/2}" y="40" text-anchor="middle" font-size="22" '
             f'font-weight="700" fill="#111" style="unicode-bidi:plaintext">'
             f'{html.escape(title)}</text>')

    # --- connections, drawn in three passes so a later label's white plate
    #     can never swallow an earlier arrow's number circle ----------------
    lines, labels, numbers = [], [], []
    for c in conns:
        a, b = at[c["src"]], at[c["dst"]]
        x1, y1 = dock(a, b)
        x2, y2 = dock(b, a)
        x1, y1, x2, y2 = x1 + ox, y1 + oy, x2 + ox, y2 + oy
        lines.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" '
                     f'stroke="#111" stroke-width="1.8" marker-end="url(#ah)"/>')

        # the label sits on the arrow, over a white plate, clear of the number
        mx, my = x1 + (x2 - x1) * LABEL_FRAC, y1 + (y2 - y1) * LABEL_FRAC
        lbl = c["label"]
        tw = text_px(lbl, LABEL_FS) + 14
        labels.append(
            f'<rect x="{mx - tw/2:.1f}" y="{my - 13:.1f}" width="{tw:.1f}" '
            f'height="22" rx="4" fill="#ffffff" />'
            f'<text x="{mx:.1f}" y="{my + 4:.1f}" text-anchor="middle" '
            f'font-size="{LABEL_FS}" fill="#111" '
            f'style="unicode-bidi:plaintext">{html.escape(lbl)}</text>')

        # sequence number, set a third of the way along so the circles of all
        # the arrows leaving one actor fan out instead of piling up on it
        if c["number"] is not None:
            cx = x1 + (x2 - x1) * NUM_FRAC
            cy = y1 + (y2 - y1) * NUM_FRAC
            numbers.append(
                f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="12.5" fill="#ffffff" '
                f'stroke="#111" stroke-width="1.8"/>'
                f'<text x="{cx:.1f}" y="{cy + 5:.1f}" text-anchor="middle" '
                f'font-size="14" font-weight="700" fill="#111">{c["number"]}</text>')

    p += lines + labels + numbers

    # --- shapes ------------------------------------------------------------
    for s in shapes:
        x, y = s["x"] + ox, s["y"] + oy
        cx = x + SHAPE / 2
        if s["role"] == "actor":
            p.append(f'<rect x="{x - 6:.1f}" y="{y - 6:.1f}" width="{SHAPE + 12}" '
                     f'height="{SHAPE + 12}" rx="10" fill="#eef3fb" stroke="#4a6fa5" '
                     f'stroke-width="2"/>')
        else:
            p.append(f'<rect x="{x - 2:.1f}" y="{y - 2:.1f}" width="{SHAPE + 4}" '
                     f'height="{SHAPE + 4}" rx="8" fill="#fdf6e8" stroke="#c99a2e" '
                     f'stroke-width="2"/>')
        p.append(icon_svg(s["role"], s["icon"], cx - ICON / 2, y + 9))

        lines = wrap(s["name"])
        for i, line in enumerate(lines):
            ty = y + SHAPE + 23 + i * 19
            # white plate, so arrows passing behind never cut through the name
            pw = text_px(line, NAME_FS) + 10
            p.append(f'<rect x="{cx - pw/2:.1f}" y="{ty - 14:.1f}" width="{pw:.1f}" '
                     f'height="19" rx="3" fill="#ffffff"/>')
            p.append(f'<text x="{cx:.1f}" y="{ty:.1f}" text-anchor="middle" '
                     f'font-size="{NAME_FS}" font-weight="600" fill="#111" '
                     f'style="unicode-bidi:plaintext">{html.escape(line)}</text>')

    p.append("</svg>")
    return "\n".join(p), W, H
