#!/usr/bin/env python3
"""Build every Domain Story in stories.py: an editable .egn file and a .png picture.

Both come from the same layout, so the source and the picture cannot disagree.

Run:  python3 tools/domain_stories/build.py
"""
import os
import subprocess
import tempfile
from concurrent.futures import ThreadPoolExecutor

from egn import build
from render import CHROME, render
from stories import STORIES

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                   "..", "..", "docs", "domain-stories")


def screenshot(svg, width, height, png_path):
    """Headless Chrome shapes Persian text correctly, which librsvg does not."""
    with tempfile.NamedTemporaryFile("w", suffix=".html", encoding="utf-8") as page:
        page.write('<!doctype html><meta charset="utf-8">'
                   f'<style>html,body{{margin:0;padding:0}}</style>{svg}')
        page.flush()
        subprocess.run([
            CHROME, "--headless", "--disable-gpu", "--hide-scrollbars",
            f"--screenshot={png_path}", f"--window-size={width},{height}",
            "--force-device-scale-factor=1.5", f"file://{page.name}",
        ], check=True, capture_output=True)


def build_story(story):
    base = os.path.join(OUT, story["id"])
    build(story, base + ".egn")
    screenshot(*render(story), os.path.abspath(base + ".png"))


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    # Each picture starts its own Chrome, so a few at a time is much faster.
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(build_story, STORIES))
    print(f"built {len(STORIES)} stories")
