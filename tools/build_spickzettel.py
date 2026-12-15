#!/usr/bin/env python3
"""Builds the printable cheat sheets in docs/spickzettel/ (HTML -> PDF).

Sources: docs/spickzettel/src/*.html with the placeholders
  {{css}}          the shared style sheet (src/style.css)
  {{svg:NAME}}     a diagram from diagrams/NAME.svg (light colours, for printing)
Output: docs/spickzettel/NAME.html and, with --pdf, NAME.pdf (needs Node and Playwright/Chromium).

Usage (repo root): python3 tools/build_spickzettel.py [--pdf]
"""
import glob
import os
import re
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "docs", "spickzettel", "src")
OUT = os.path.join(ROOT, "docs", "spickzettel")


def svg(name):
    text = open(os.path.join(ROOT, "diagrams", name + ".svg"), encoding="utf-8").read()
    text = re.sub(r"@media \(prefers-color-scheme: dark\)\{.*?\}\}", "", text)   # print: always light
    text = re.sub(r'<rect width="100%" height="100%" class="f-surface"/>', "", text)
    return re.sub(r'(<svg[^>]*?) width="[\d.]+" height="[\d.]+"', r'\1', text, count=1)


def main():
    css = open(os.path.join(SRC, "style.css"), encoding="utf-8").read()
    built = []
    for path in sorted(glob.glob(os.path.join(SRC, "*.html"))):
        html = open(path, encoding="utf-8").read().replace("{{css}}", css)
        html = re.sub(r"\{\{svg:(\w+)\}\}", lambda m: svg(m.group(1)), html)
        out = os.path.join(OUT, os.path.basename(path))
        open(out, "w", encoding="utf-8").write(html)
        built.append(out)
    if "--pdf" in sys.argv:
        subprocess.run(["node", os.path.join(ROOT, "tools", "spickzettel_pdf.js"), *built], check=True)
    print("Spickzettel:", ", ".join(os.path.basename(b) for b in built))


if __name__ == "__main__":
    main()
