#!/usr/bin/env python3
"""Build the handbook PDF from chapters/*.html and handbook.css.

Usage: python3 build.py [OUTPUT.pdf]   (default: build/Theatrical-StageDesk-Handbook.pdf next to this script)
Set CHROME to the browser binary if it is not found."""
import glob, html, os, pathlib, re, shutil, subprocess, sys, tempfile
import pymupdf
T = os.path.dirname(os.path.abspath(__file__))
C = os.path.join(T, "chapters")
OUT = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(T, "build", "Theatrical-StageDesk-Handbook.pdf"))
CSS = "".join(open(os.path.join(T, n), encoding="utf-8").read() for n in ("handbook.css", "cover.css"))
MISSING = []
def find_chrome():
    names = ["google-chrome", "google-chrome-stable", "chromium", "chromium-browser"]
    paths = [os.environ.get("CHROME")] + [shutil.which(n) for n in names]
    paths += ["/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"]
    for p in paths:
        if p and os.path.exists(p): return p
    sys.exit("Chrome or Chromium not found; set CHROME to its path")
CHROME = find_chrome()
def image(path):
    """Turn a path relative to chapters/ into a file URI."""
    full = os.path.normpath(os.path.join(C, path))
    if not os.path.exists(full): MISSING.append(path)
    return pathlib.Path(full).as_uri()
PARTS = {"01": "Part 1 · Hardware", "06": "Part 2 · Displays", "10": "Part 3 · Complete workflow", "15": "Appendix"}
def plain(s): return html.unescape(re.sub(r"<[^>]+>", "", s)).strip()
chapters, toc, heads, n, sec = [], [], [], 0, 0
for f in sorted(glob.glob(os.path.join(C, "*.html"))):
    num = os.path.basename(f)[:2]
    body = open(f, encoding="utf-8").read()
    body = re.sub(r'src="([^"]+)"', lambda m: 'src="%s"' % image(m.group(1)), body)
    if num in PARTS and not f.endswith("00-start.html"):
        toc.append(("p", PARTS[num], None))
    def head(m):
        global n, sec
        level, inner = m.group(1), m.group(2)
        i = "h-start" if level == "1" and f.endswith("00-start.html") else "h%d" % len(heads)
        title = plain(inner)
        if level == "1" and not f.endswith("00-preface.html") and num != "15":
            n += 1; title = "%d. %s" % (n, title); inner = "%d. %s" % (n, inner)
        heads.append((i, title))
        toc.append(("c" if level == "1" else "s", title, i))
        return '<h%s id="%s">%s</h%s>' % (level, i, inner, level)
    body = re.sub(r"<h([12])[^>]*>(.*?)</h\1>", head, body, flags=re.S)
    if num in PARTS:
        body = '<div class="part">%s</div>\n%s' % (PARTS[num], body)
    chapters.append(body)
def render(pages):
    t = ['<div class="toc"><div class="h">Contents</div>']
    for kind, title, i in toc:
        if kind == "p": t.append('<div class="p">%s</div>' % title)
        else: t.append('<div class="%s"><a href="#%s">%s<span class="d"></span><span>%s</span></a></div>' % (kind, i, html.escape(title), pages.get(i, "000")))
    t.append("</div>")
    cover = open(os.path.join(T, "cover.html"), encoding="utf-8").read()
    cover = re.sub(r'src="([^"]+)"', lambda m: 'src="%s"' % image(os.path.join("..", m.group(1))), cover)
    doc = '<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>Theatrical: StageDesk Handbook</title><style>%s</style></head><body>%s%s%s</body></html>' % (CSS, cover, "".join(t), "".join(chapters))
    with tempfile.TemporaryDirectory() as tmp:
        p = pathlib.Path(tmp, "handbook.html")
        p.write_text(doc, encoding="utf-8")
        subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--no-pdf-header-footer", "--print-to-pdf=" + OUT, p.as_uri()], check=True, capture_output=True, timeout=600)
def find_pages():
    d = pymupdf.open(OUT); dest = d.resolve_names(); pages = {}
    for i, _ in heads:
        if i in dest: pages[i] = dest[i]["page"] + 1
    return pages, len(d)
if MISSING: sys.exit("Missing images: " + ", ".join(MISSING))
os.makedirs(os.path.dirname(OUT), exist_ok=True)
render({})
if MISSING: sys.exit("Missing images: " + ", ".join(MISSING))
pages, _ = find_pages()
render(pages)
pages2, count = find_pages()
if pages2 != pages: render(pages2); pages2, count = find_pages()
print(OUT)
print("pages:", count, "headings:", len(heads), "without page:", len(heads) - len(pages2))
