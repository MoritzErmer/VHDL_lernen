#!/usr/bin/env python3
"""Converts the lessons of all courses into content/haeppchen.json for the Android app.

Courses: VHDL (this repository), Regelungstechnik II (rt/ in this repository) and Rechnerarchitektur (MoritzErmer/Rechnerarchtektur_Lernen, cloned next to
it or passed with --ra PATH / RA_REPO). Block names and lesson order come from the tables in each README.md
(same convention as the website build in the Rechnerarchitektur repository).

The app renders this JSON natively (no HTML/WebView), so downloaded content can
never execute code. Supported markdown subset: paragraphs, fenced code blocks,
tables, bullet/numbered lists and inline **bold**, `code`, [links](...).

Optional section "## Kurzfragen": flash cards for quick exam questions, each written as
<details><summary>Question (F24 A1 F2)</summary> answer markdown </details>. A trailing exam code in
parentheses becomes the card's source. Each lesson also gets "exams": the exam codes (F24, H19, ...) named in its
Klausur section and in its cards, so the app can group lessons by exam.

Optional section "## Check": quick self-tests that need no typing of formulas. Each item starts with "? question";
"= 0,08 s ±5 %" makes it a number question (tolerance absolute or in %, default 2 %), "- [x] right" / "- [ ] wrong"
lines make it a choice question; "> text" explains the answer.

Usage (repo root):  python3 tools/build_content.py [--ra PATH] [--revision N]
                    python3 tools/build_content.py --check   -> exit 1 if the file is outdated
"""
import glob
import hashlib
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "content", "haeppchen.json")
SCHEMA = 1
COURSES = [
    # id, name, exam, code language, default location relative to this repository
    ("vhdl", "VHDL", "Entwurf digitaler Systeme", "vhdl", "."),
    ("ra", "Rechnerarchitektur", "Rechnerarchitektur und Rechnerorganisation", "ikr",
     "../moritzermer/rechnerarchtektur_lernen"),
    # Regelungstechnik II lives in this repository (rt/); text answers only, no code language
    ("rt", "Regelungstechnik II", "Regelungstechnik II", "rt", "rt"),
]
# Courses whose texts contain formulas as $...$ / $$...$$ (rendered by the app, see logic/Math.kt)
MATH_COURSES = {"rt"}
EMOJI = re.compile("[\U0001F000-\U0001FAFF\u2600-\u27BF\u2B00-\u2BFF\u23E9-\u23FA\uFE0F\u200D]")
ID_RE = re.compile(r"^[A-Z]\d\d$")
# Exam codes like F24 (Frühjahr 2024) or H19 (Herbst 2019). Question numbers such as "A1 F10" are excluded.
EXAM_RE = re.compile(r"(?<![A-Za-z0-9])(?<!A\d )(?<!A\d\d )([FH](?:1[5-9]|2\d))(?![0-9])")
CARD_RE = re.compile(r"<details><summary>(.*?)</summary>(.*?)</details>", re.S)
SOURCE_RE = re.compile(r"\s*\(((?:[FH]\d\d|Ü\d+)(?:[ ,][^()]*)?)\)\s*$")


def exam_codes(text: str) -> list:
    return sorted(set(EXAM_RE.findall(text)))


def cards(hid: str, md: str) -> list:
    out, seen = [], set()
    for q, a in CARD_RE.findall(md):
        q = EMOJI.sub("", q).strip()
        src = SOURCE_RE.search(q)
        question = SOURCE_RE.sub("", q).strip() if src else q
        cid = hid + "." + hashlib.sha1(question.encode()).hexdigest()[:6]
        if cid in seen or not a.strip():
            raise SystemExit(f"{hid}: Kurzfrage doppelt oder ohne Antwort: {question}")
        seen.add(cid)
        out.append({"id": cid, "q": question, "a": to_nodes(a), "src": src.group(1) if src else ""})
    return out


NUM_RE = re.compile(r"^=\s*([-−+]?[0-9.,]+(?:\s*[·*x×]\s*10\^\{?[-−+]?\d+\}?|e[-−+]?\d+)?)\s*([^±]*?)\s*(?:±\s*([0-9.,]+)\s*(%)?)?\s*$")


def number(s: str) -> float:
    s = s.replace("−", "-").replace(",", ".").replace(" ", "").replace("{", "").replace("}", "")
    s = re.sub(r"[·*x×]10\^", "e", s)
    return float(s)


def checks(hid: str, md: str) -> list:
    out = []
    for chunk in re.split(r"(?m)^\?\s+", md)[1:]:
        lines = [l.strip() for l in chunk.strip().split("\n")]
        q, item, why = lines[0], {}, []
        options, correct = [], []
        for line in lines[1:]:
            opt = re.match(r"^- \[([ xX])\]\s+(.*)$", line)
            num = NUM_RE.match(line)
            if opt:
                if opt.group(1) != " ":
                    correct.append(len(options))
                options.append(opt.group(2))
            elif num:
                value = number(num.group(1))
                tol = num.group(3)
                tol = (abs(value) * number(tol) / 100 if num.group(4) else number(tol)) if tol else abs(value) * 0.02
                item = {"num": value, "tol": tol, "unit": num.group(2)}
            elif line.startswith(">"):
                why.append(line[1:].strip())
            elif line:
                q += " " + line
        if options:
            if not correct or item:
                raise SystemExit(f"{hid}: Check ohne richtige Antwort oder gemischt: {q}")
            # Rotate deterministically so the right answer is not always on top.
            shift = int(hashlib.sha1(q.encode()).hexdigest(), 16) % len(options)
            options = options[shift:] + options[:shift]
            correct = sorted((c - shift) % len(options) for c in correct)
            item = {"options": options, "correct": correct}
        if not item:
            raise SystemExit(f"{hid}: Check ohne Antwort: {q}")
        item["q"] = q
        item["why"] = to_nodes("\n".join(why))
        out.append(item)
    return out


def clean(md: str) -> str:
    md = md.replace("\U0001F9E0", "Knobelfrage:")  # brain emoji in the Rechnerarchitektur lessons
    md = re.sub(r"\[([^\]]+)\]\(([A-Z]\d\d)_[^)]*\.md\)", r"[\1](#\2)", md)
    md = re.sub(r"\[([^\]]+)\]\(\.\./README\.md\)", r"\1", md)
    md = md.replace("Am Rechner:", "Am Rechner (Repo-Ordner):")
    md = EMOJI.sub("", md)
    return md.strip()


def table_row(line: str) -> list:
    return [c.strip() for c in line.strip().strip("|").split("|")]


def diagram_node(name: str, alt: str) -> dict:
    """Embeds a diagram built by tools/build_diagrams.py (drawing primitives, rendered natively)."""
    path = os.path.join(ROOT, "diagrams", name + ".json")
    if not os.path.exists(path):
        raise SystemExit(f"Diagramm {name} fehlt: python3 tools/build_diagrams.py ausführen")
    with open(path, encoding="utf-8") as fh:
        d = json.load(fh)
    return {"t": "diagram", "id": name, "alt": alt, "w": d["w"], "h": d["h"], "prims": d["prims"]}


def to_nodes(md: str) -> list:
    """Very small block-level markdown parser for the subset used in the lessons."""
    lines = clean(md).split("\n")
    nodes, para, lst = [], [], None
    i = 0

    def flush_para():
        nonlocal para
        if para:
            nodes.append({"t": "p", "s": " ".join(s.strip() for s in para)})
            para = []

    def flush_list():
        nonlocal lst
        if lst:
            nodes.append(lst)
            lst = None

    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        diagram = re.match(r"^!\[([^\]]*)\]\((?:\.\./)+diagrams/(\w+)\.svg\)\s*$", stripped)
        if diagram:
            flush_para(); flush_list()
            nodes.append(diagram_node(diagram.group(2), diagram.group(1)))
            i += 1
            continue
        if stripped.startswith("$$"):               # display formula, may span several lines
            flush_para(); flush_list()
            tex = stripped[2:]
            while not tex.rstrip().endswith("$$") and i + 1 < len(lines):
                i += 1
                tex += "\n" + lines[i].strip()
            tex = tex.rstrip()
            tex = tex[:-2] if tex.endswith("$$") else tex
            # each source line is a formula line (like an explicit \\)
            tex = re.sub(r"\s*(?:\\\\)?\s*\n\s*", r" \\\\ ", tex.strip())
            nodes.append({"t": "math", "s": tex})
            i += 1
            continue
        heading = re.match(r"^###\s+(.+?)\s*$", line)
        if heading:                                 # sub heading; in a solution it starts a step
            flush_para(); flush_list()
            nodes.append({"t": "h", "s": heading.group(1)})
            i += 1
            continue
        fence = re.match(r"^(\s*)```(\w*)\s*$", line)
        if fence:
            flush_para(); flush_list()
            indent, lang = len(fence.group(1)), fence.group(2)
            code = []
            i += 1
            while i < len(lines) and not lines[i].strip().startswith("```"):
                code.append(lines[i][indent:] if lines[i][:indent].strip() == "" else lines[i])
                i += 1
            nodes.append({"t": "code", "lang": lang or "", "s": "\n".join(code)})
            i += 1
            continue
        if stripped.startswith("|") and i + 1 < len(lines) and re.match(r"^\s*\|[\s:|-]+\|\s*$", lines[i + 1]):
            flush_para(); flush_list()
            rows = [table_row(line)]
            i += 2
            while i < len(lines) and lines[i].strip().startswith("|"):
                rows.append(table_row(lines[i]))
                i += 1
            nodes.append({"t": "table", "rows": rows})
            continue
        bullet = re.match(r"^- (.*)$", line)
        number = re.match(r"^(\d+)\. (.*)$", line)
        if bullet or number:
            flush_para()
            kind = "ul" if bullet else "ol"
            if not lst or lst["t"] != kind:
                flush_list()
                lst = {"t": kind, "items": []}
            lst["items"].append((bullet or number).group(bullet and 1 or 2))
            i += 1
            continue
        if lst and line.startswith("  ") and stripped:
            lst["items"][-1] += " " + stripped     # continuation of a list item
            i += 1
            continue
        if not stripped:
            flush_para(); flush_list()
            i += 1
            continue
        flush_list()
        para.append(line)
        i += 1
    flush_para(); flush_list()
    return nodes


def code_blocks(md: str, lang: str) -> list:
    return [b.strip("\n") for b in re.findall(r"```" + lang + r"\n(.*?)```", md, re.S)]


def readme_blocks(root: str) -> list:
    """[(block id, name, [lesson files in order])] from the README tables."""
    blocks, current = [], None
    for line in open(os.path.join(root, "README.md"), encoding="utf-8"):
        h = re.match(r"^## .*?Block ([A-Z]) [–-] (.+?)\s*$", line)
        if h:
            current = (h.group(1), EMOJI.sub("", h.group(2)).strip(), [])
            blocks.append(current)
            continue
        row = re.match(r"^\|\s*([A-Z]\d\d)\s*\|\s*\[[^\]]*\]\((haeppchen/[^)]+\.md)\)", line)
        if row and current and row.group(1)[0] == current[0]:
            current[2].append(os.path.join(root, row.group(2)))
    return [b for b in blocks if b[2]]


def parse(path: str, lang: str) -> dict:
    text = open(path, encoding="utf-8").read()
    lines = text.splitlines()
    m = re.match(r"# ([A-Z]\d\d) · (.+)", lines[0])
    hid, title = m.group(1), EMOJI.sub("", m.group(2)).strip()
    minutes = int(re.search(r"(\d+) min", lines[2]).group(1))
    sections, current = {}, None
    for line in lines[3:]:
        if line.startswith("## "):
            head = line[3:]
            current = next((k for k in ("Ziel", "Erklärung", "Aufgabe", "Klausur", "Kurzfragen", "Check") if k in head), head)
            sections[current] = []
        elif current:
            sections[current].append(line)
    sec = {k: "\n".join(v).strip() for k, v in sections.items()}
    aufgabe = sec.get("Aufgabe", "")
    det = re.search(r"<details><summary>.*?</summary>(.*?)</details>", aufgabe, re.S)
    loesung = det.group(1).strip() if det else ""
    aufgabe_md = re.sub(r"<details>.*?</details>", "", aufgabe, flags=re.S).strip()
    sol_code = code_blocks(loesung, lang)
    starter = next((c for c in code_blocks(aufgabe_md, lang)
                    if "???" in c or c.lstrip().startswith((".reg", ".mem"))), "")
    if not ID_RE.match(hid) or not loesung:
        raise SystemExit(f"{path}: ID oder Lösung fehlt")
    return {
        "id": hid,
        "block": hid[0],
        "title": title,
        "min": minutes,
        "mode": "code" if sol_code else "text",
        "starter": starter,
        "solutionCode": "\n\n".join(sol_code),
        "ziel": to_nodes(sec.get("Ziel", "")),
        "erklaerung": to_nodes(sec.get("Erklärung", "")),
        "aufgabe": to_nodes(aufgabe_md),
        "aufgabeMd": clean(aufgabe_md),
        "loesung": to_nodes(loesung),
        "loesungMd": clean(loesung),
        "klausur": to_nodes(sec.get("Klausur", "")),
        "cards": (deck := cards(hid, sec.get("Kurzfragen", ""))),
        "checks": checks(hid, sec.get("Check", "")),
        "exams": exam_codes(sec.get("Klausur", "") + " " + " ".join(c["src"] for c in deck)),
    }


EXAM_NAME = {"F": "Frühjahr", "H": "Herbst"}


def exam_catalog(cid: str, lesson_ids: set) -> list:
    """klausuren/<course>.md: every old exam with its tasks, in own words (never the exam text itself).

    ## H24                      -> exam (code; the name is derived)
    ### A1 · Title (30 P)       -> task
    text / bullets             -> short description of the sub questions
    → A05, E04                  -> lessons that train the task
    """
    path = os.path.join(ROOT, "klausuren", cid + ".md")
    if not os.path.exists(path):
        return []
    exams, exam, task = [], None, None
    body = []

    def flush():
        nonlocal body
        if task is not None:
            task["body"] = to_nodes("\n".join(body))
        body = []

    for line in open(path, encoding="utf-8").read().split("\n"):
        m = re.match(r"^## ([FH]\d\d)\b", line)
        t = re.match(r"^### (A\d+)\s*[·-]\s*(.+?)\s*$", line)
        links = re.match(r"^\s*(?:→|->)\s*(.+)$", line)
        if m:
            flush(); task = None
            code = m.group(1)
            exam = {"code": code, "name": f"{EXAM_NAME[code[0]]} 20{code[1:]}", "tasks": []}
            exams.append(exam)
        elif t and exam is not None:
            flush()
            task = {"id": t.group(1), "title": t.group(2), "lessons": []}
            exam["tasks"].append(task)
        elif links and task is not None:
            ids = re.findall(r"\b([A-Z]\d\d)\b", links.group(1))
            bad = [i for i in ids if i not in lesson_ids]
            if bad:
                raise SystemExit(f"klausuren/{cid}.md {exam['code']} {task['id']}: unbekannte Häppchen {bad}")
            task["lessons"] = ids
        elif task is not None:
            body.append(line)
    flush()
    return exams


def build(ra_path: str, revision: int) -> str:
    courses = []
    for cid, name, exam, lang, default in COURSES:
        if default == "." or not default.startswith(".."):      # folder inside this repository
            root = os.path.normpath(os.path.join(ROOT, default))
        else:
            root = ra_path or os.path.normpath(os.path.join(ROOT, default))
        if not os.path.exists(os.path.join(root, "README.md")):
            print(f"Hinweis: Fach '{name}' übersprungen, Repo nicht gefunden unter {root}", file=sys.stderr)
            continue
        blocks = readme_blocks(root)
        items = [parse(f, lang) for _, _, files in blocks for f in files]
        courses.append({
            "id": cid, "name": name, "exam": exam, "lang": lang, "math": cid in MATH_COURSES,
            "klausuren": exam_catalog(cid, {i["id"] for i in items}),
            "blocks": [{"id": b, "name": n} for b, n, _ in blocks],
            "items": items,
        })
    digest = hashlib.sha256(json.dumps(courses, ensure_ascii=False, sort_keys=True).encode()).hexdigest()[:12]
    data = {"schema": SCHEMA, "version": digest, "revision": revision, "courses": courses}
    return json.dumps(data, ensure_ascii=False, indent=1) + "\n"


def arg(name: str, default=None):
    return sys.argv[sys.argv.index(name) + 1] if name in sys.argv else default


def main():
    text = build(arg("--ra", os.environ.get("RA_REPO")), int(arg("--revision", "0")))
    out = arg("--out", OUT)
    if "--check" in sys.argv:
        current = open(out, encoding="utf-8").read() if os.path.exists(out) else ""
        if current != text:
            print("content/haeppchen.json ist veraltet: python3 tools/build_content.py ausführen")
            sys.exit(1)
        print("content/haeppchen.json ist aktuell")
        return
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "w", encoding="utf-8") as fh:
        fh.write(text)
    data = json.loads(text)
    summary = ", ".join(f"{c['name']}: {len(c['items'])}" for c in data["courses"])
    print(f"{summary} Häppchen -> {os.path.relpath(out, ROOT)} ({len(text.encode()) // 1024} KB)")


if __name__ == "__main__":
    main()
