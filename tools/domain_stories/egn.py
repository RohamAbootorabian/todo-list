"""Write one Domain Story as an egon.io .egn file (open it at https://egon.io)."""
import json
import os
import random

from layout import layout, dock

HERE = os.path.dirname(os.path.abspath(__file__))
ICONS = json.load(open(os.path.join(HERE, "icons.json")))


def build(story, out_path):
    title = story["title"]
    shapes, conns = layout(story)
    rng = random.Random(story["id"])
    ids, dst = {}, []

    for sh in shapes:
        sid = f"shape_{rng.randint(1000, 9999)}"
        ids[sh["key"]] = sid
        dst.append({
            "type": sh["kind"], "name": sh["name"], "id": sid,
            "pickedColor": "black", "x": int(sh["x"]), "y": int(sh["y"]),
            "$type": "Element", "di": {}, "$descriptor": {},
        })

    at = {sh["key"]: (sh["x"], sh["y"]) for sh in shapes}
    for c in conns:
        x1, y1 = dock(at[c["src"]], at[c["dst"]])
        x2, y2 = dock(at[c["dst"]], at[c["src"]])
        el = {
            "type": "domainStory:activity", "name": c["label"],
            "id": f"connection_{rng.randint(1000, 9999)}", "pickedColor": "black",
            "number": str(c["number"]) if c["number"] is not None else None,
            "waypoints": [
                {"original": {"x": round(x1), "y": round(y1)}, "x": round(x1), "y": round(y1)},
                {"original": {"x": round(x2), "y": round(y2)}, "x": round(x2), "y": round(y2)},
            ],
            "source": ids[c["src"]], "target": ids[c["dst"]],
            "$type": "Element", "di": {}, "$descriptor": {},
        }
        if c["number"] is not None:
            el["multipleNumberAllowed"] = False
        dst.append(el)

    used_actors = {s["icon"]: ICONS["actors"][s["icon"]]
                   for s in shapes if s["role"] == "actor"}
    used_wos = {s["icon"]: ICONS["workObjects"][s["icon"]]
                for s in shapes if s["role"] == "object"}

    doc = {
        "domain": {"name": title, "actors": used_actors, "workObjects": used_wos},
        "dst": dst + [{"info": title}, {"version": "2.0.1"}],
    }
    with open(out_path, "w", encoding="utf-8") as fh:
        json.dump(doc, fh, ensure_ascii=False, indent=1)
    return out_path
