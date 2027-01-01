#!/usr/bin/env python3
"""Static site generator for the Stremio Morphe Patches GitHub Pages site.

Reads README.md, docs/*.md and patches-list.json from the repository root and
writes plain HTML to site/_out. Python standard library only.

    python3 site/build.py
"""
import datetime
import html
import json
import posixpath
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SITE = ROOT / "site"
OUT = SITE / "_out"

BASE = "https://tikkamasalla.github.io/stremio-morphe-patches/"
REPO = "https://github.com/tikkamasalla/stremio-morphe-patches"
ADD_SOURCE = "https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches"
SITE_NAME = "Stremio Morphe Patches"
OG_IMAGE = "assets/hero.png"
OG_IMAGE_SIZE = (880, 440)

INDEX_TITLE = "Stremio Intro Skip & Morphe Patches for Android Phones & TV"
INDEX_DESC = (
    "Free Stremio intro skip, recap and credits patches for Android phones, Android TV, "
    "Google TV, Fire TV and Vimu. On-device detection, auto-pick and SDH filter."
)
OG_IMAGE_ALT = (
    "Stremio Intro Skip and Morphe Patches for Android phones, Android TV, Google TV, Fire TV and Vimu."
)

DOC_SEO = {
    "features": (
        "Stremio Intro Skip Guide: Android Phones, TV & Vimu",
        "How Stremio Morphe patches work on Android phones, Android TV and Vimu: intro skip sources, "
        "chapter rules, auto-pick, track memory and external players.",
    ),
}

PATCH_SEO = {
    "Intro Skip": (
        "Stremio Intro Skip Patch for Android Phones & Android TV",
        "Skip intros, recaps and credits in Stremio on Android phones, Android TV, Google TV and Fire TV "
        "with chapters, 5 online sources and on-device audio detection.",
    ),
    "Intro Skip (Vimu)": (
        "Vimu Intro Skip Patch: Skip Intros & Credits (Morphe)",
        "Free intro, recap and credits skip patch for Vimu Media Player 12.00 on Android TV, Google TV "
        "and Fire TV, using chapters and online timestamp sources.",
    ),
    "Auto-pick best stream": (
        "Stremio Auto-Pick Best Stream Patch (Android Phones & TV)",
        "Skip the stream list and auto-play the best 4K cached single-episode stream in Stremio on "
        "Android phones, Android TV, Google TV and Fire TV.",
    ),
    "Fix blank Home screen": (
        "Fix Blank Home Screen Patch for Stremio Android Phone",
        "Fixes Stremio's Home screen rendering blank on Android phones when all catalog rows are hidden, "
        "keeping Continue Watching visible.",
    ),
}

# Where each patch is explained in more detail: (label, path relative to the site root).
MORE_INFO = {
    "Intro Skip": [("Chapter-aware skip sources", "index.html#chapter-aware-skip-sources"),
                   ("Fingerprint Lookahead", "index.html#fingerprint-lookahead"),
                   ("Skip rules in the feature guide", "docs/features.html#skipping")],
    "Intro Skip (Vimu)": [("Chapter-aware skip sources", "index.html#chapter-aware-skip-sources"),
                          ("Vimu patches in the feature guide", "docs/features.html#vimu-patches")],
    "Intro Skip native fix (Vimu)": [("Vimu patches in the feature guide", "docs/features.html#vimu-patches")],
    "Intro Skip settings row (Vimu)": [("Vimu patches in the feature guide", "docs/features.html#vimu-patches")],
    "Re-sign check (Vimu)": [("Install notes for Vimu", "index.html#install"),
                             ("Vimu patches in the feature guide", "docs/features.html#vimu-patches")],
    "Addon subtitles in subtitle menu (Vimu)": [("Tracks and subtitles", "docs/features.html#tracks-and-subtitles")],
    "Auto-pick best stream": [("Auto-pick best stream", "index.html#auto-pick-best-stream"),
                              ("Stream ranking rules", "docs/features.html#auto-pick-best-stream")],
    "Avoid SDH subtitles": [("Per-show track memory", "index.html#per-show-track-memory"),
                            ("Tracks and subtitles", "docs/features.html#tracks-and-subtitles")],
    "Remember tracks per show": [("Per-show track memory", "index.html#per-show-track-memory"),
                                 ("Tracks and subtitles", "docs/features.html#tracks-and-subtitles")],
    "Hide spoilers": [("Spoiler shield", "index.html#spoiler-shield")],
    "Player clock": [("Also included", "index.html#also-included"),
                     ("Settings and playback extras", "docs/features.html#settings-and-playback-extras")],
    "Block tracking": [("Also included", "index.html#also-included"),
                       ("Settings and playback extras", "docs/features.html#settings-and-playback-extras")],
    "Remove unneeded permissions": [("Also included", "index.html#also-included"),
                                    ("Settings and playback extras", "docs/features.html#settings-and-playback-extras")],
    "Skip broken styled subtitle lines": [("Also included", "index.html#also-included")],
    "LiveEar tap": [("Fingerprint Lookahead", "index.html#fingerprint-lookahead")],
    "Smoother playback": [("Also included", "index.html#also-included"),
                          ("Settings and playback extras", "docs/features.html#settings-and-playback-extras")],
    "Mod settings": [("Open Mod settings", "index.html#install")],
    "Mod settings manifest": [("Open Mod settings", "index.html#install")],
    "Side-by-side install": [("Install notes", "index.html#install")],
}
EXTERNAL_PLAYER = [("External player hand-off", "index.html#external-player-hand-off"),
                   ("External players in the feature guide", "docs/features.html#external-players")]

# ---------------------------------------------------------------- helpers

STOP = {"a", "an", "the", "and", "or", "of", "to", "in", "for", "with", "from", "on", "so", "as", "by", "at", "is", "it"}


def esc(s):
    return html.escape(s, quote=True)


def slugify(text):
    s = re.sub(r"<[^>]+>", "", text).strip().lower()
    s = re.sub(r"[^\w\s-]", "", s)
    return re.sub(r"\s", "-", s)


def git_date(*paths):
    try:
        out = subprocess.run(
            ["git", "log", "-1", "--format=%cs", "--", *[str(p) for p in paths]],
            cwd=ROOT, capture_output=True, text=True, check=True).stdout.strip()
        if re.fullmatch(r"\d{4}-\d{2}-\d{2}", out):
            return out
    except Exception:
        pass
    return datetime.date.today().isoformat()


def trim(text, limit=158):
    text = re.sub(r"\s+", " ", text).strip()
    if len(text) <= limit:
        return text
    cut = text[:limit]
    dot = cut.rfind(". ")
    if dot > limit * 0.55:
        return cut[:dot + 1]
    for sep in (", ", "; ", ": "):
        k = cut.rfind(sep)
        if k > limit * 0.7:
            return cut[:k]
    words = cut[:cut.rfind(" ")].rstrip(",;:").split(" ")
    while len(words) > 3 and words[-1].lower() in STOP:
        words.pop()
    return " ".join(words).rstrip(",;:")


def plain(md):
    s = re.sub(r"`([^`]*)`", r"\1", md)
    s = re.sub(r"!\[[^\]]*\]\([^)]*\)", "", s)
    s = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", s)
    s = re.sub(r"<[^>]+>", "", s)
    return re.sub(r"[*_]{1,3}", "", s).strip()


# ---------------------------------------------------------------- markdown


class Md:
    """Small markdown converter: headings, lists, code, links, images, tables, raw HTML."""

    def __init__(self, src_dir, root):
        self.src_dir = src_dir  # repo-relative directory of the source file ("" or "docs")
        self.root = root        # prefix from the output page back to the site root
        self.ids = {}
        self.headings = []
        self.first_img = True

    # -- url handling
    def resolve(self, url, asset=False):
        if re.match(r"^[a-z][a-z0-9+.-]*:", url) or url.startswith("//"):
            return url
        if url.startswith("#"):
            return url
        path, _, frag = url.partition("#")
        full = posixpath.normpath(posixpath.join(self.src_dir, path)) if path else ""
        frag = "#" + frag if frag else ""
        if full.startswith("../"):
            return url
        if full == "README.md":
            return self.root + "index.html" + frag
        m = re.fullmatch(r"docs/([^/]+)\.md", full)
        if m:
            return self.root + "docs/" + m.group(1).lower() + ".html" + frag
        if asset or full.startswith("assets/"):
            return self.root + full + frag
        return f"{REPO}/blob/main/{full}{frag}"

    def rewrite_html(self, text):
        def attr(m):
            name, url = m.group(1), m.group(2)
            asset = name in ("src", "srcset")
            return f'{name}="{self.resolve(url, asset)}"'
        text = re.sub(r'\b(src|srcset|href)="([^"]+)"', attr, text)

        def img(m):
            tag = m.group(0)
            if "loading=" in tag:
                return tag
            if self.first_img:
                self.first_img = False
                return tag
            return tag[:-1].rstrip("/ ") + ' loading="lazy">'
        return re.sub(r"<img\b[^>]*>", img, text)

    # -- inline
    def inline(self, text):
        store = []

        def keep(s):
            store.append(s)
            return f"\x00{len(store) - 1}\x00"

        text = re.sub(r"`([^`]+)`", lambda m: keep(f"<code>{esc(m.group(1))}</code>"), text)
        text = re.sub(r"<img\b[^>]*>|<br\s*/?>", lambda m: keep(self.rewrite_html(m.group(0))), text)
        text = re.sub(r"<(https?://[^>\s]+)>", lambda m: keep(f'<a href="{esc(m.group(1))}">{esc(m.group(1))}</a>'), text)
        text = esc(text)
        text = re.sub(
            r"!\[([^\]]*)\]\(([^)\s]+)\)",
            lambda m: keep(self.rewrite_html(f'<img src="{m.group(2)}" alt="{m.group(1)}">')), text)
        text = re.sub(
            r"\[([^\]]+)\]\(([^)\s]+)\)",
            lambda m: keep(f'<a href="{esc(self.resolve(html.unescape(m.group(2))))}">{self.inline_nested(m.group(1))}</a>'),
            text)
        text = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", text)
        text = re.sub(r"(?<![\w*])\*(?![\s*])(.+?)(?<![\s*])\*(?![\w*])", r"<em>\1</em>", text)
        text = re.sub(r"(?<![\"'>=\w])(https?://[^\s<\x00]+[^\s<.,;:)\x00])",
                      lambda m: keep(f'<a href="{m.group(1)}">{m.group(1)}</a>'), text)
        for _ in range(4):
            text = re.sub(r"\x00(\d+)\x00", lambda m: store[int(m.group(1))], text)
        return text

    def inline_nested(self, text):
        text = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", text)
        return re.sub(r"(?<![\w*])\*(?![\s*])(.+?)(?<![\s*])\*(?![\w*])", r"<em>\1</em>", text)

    # -- blocks
    def heading_id(self, text):
        base = slugify(text) or "section"
        n = self.ids.get(base, 0)
        self.ids[base] = n + 1
        return base if n == 0 else f"{base}-{n}"

    def render(self, md):
        lines = md.replace("\r\n", "\n").split("\n")
        out = []
        i = 0
        n = len(lines)
        while i < n:
            line = lines[i]
            s = line.strip()
            if not s:
                i += 1
                continue
            if s.startswith("```"):
                lang = s[3:].strip()
                i += 1
                code = []
                while i < n and not lines[i].strip().startswith("```"):
                    code.append(lines[i])
                    i += 1
                i += 1
                cls = f' class="language-{esc(lang)}"' if lang else ""
                out.append(f"<pre><code{cls}>{esc(chr(10).join(code))}</code></pre>")
                continue
            if s.startswith("<!--"):
                while i < n and "-->" not in lines[i]:
                    i += 1
                i += 1
                continue
            if re.match(r"^<(/?)(p|picture|div|details|summary|table|a|img|br|center|h[1-6])\b", s):
                block = []
                while i < n and lines[i].strip():
                    block.append(lines[i])
                    i += 1
                out.append(self.rewrite_html("\n".join(block)))
                continue
            m = re.match(r"^(#{1,6})\s+(.*?)\s*#*$", s)
            if m:
                level = len(m.group(1))
                inner = self.inline(m.group(2))
                hid = self.heading_id(plain(m.group(2)))
                self.headings.append((level, plain(m.group(2)), hid))
                out.append(f'<h{level} id="{hid}">{inner}</h{level}>')
                i += 1
                continue
            if re.match(r"^(-{3,}|\*{3,}|_{3,})$", s):
                out.append("<hr>")
                i += 1
                continue
            if s.startswith("|") and i + 1 < n and re.match(r"^\|?\s*:?-{2,}", lines[i + 1].strip()):
                html_t, i = self.table(lines, i)
                out.append(html_t)
                continue
            if s.startswith(">"):
                quote = []
                while i < n and lines[i].strip().startswith(">"):
                    quote.append(re.sub(r"^\s*>\s?", "", lines[i]))
                    i += 1
                out.append("<blockquote>" + self.render("\n".join(quote)) + "</blockquote>")
                continue
            if LIST_RE.match(line):
                html_l, i = self.lists(lines, i)
                out.append(html_l)
                continue
            para = []
            while i < n and lines[i].strip() and not self.starts_block(lines, i):
                para.append(lines[i].strip())
                i += 1
            if not para:
                para = [lines[i].strip()]
                i += 1
            out.append("<p>" + self.inline(" ".join(para)) + "</p>")
        return "\n".join(out)

    def starts_block(self, lines, i):
        s = lines[i].strip()
        return bool(s.startswith(("```", "#", ">")) or LIST_RE.match(lines[i])
                    or re.match(r"^<(p|picture|div|details|table)\b", s))

    def table(self, lines, i):
        def cells(row):
            row = row.strip()
            if row.startswith("|"):
                row = row[1:]
            if row.endswith("|"):
                row = row[:-1]
            return [c.strip() for c in row.split("|")]
        head = cells(lines[i])
        aligns = []
        for c in cells(lines[i + 1]):
            if c.startswith(":") and c.endswith(":"):
                aligns.append("center")
            elif c.endswith(":"):
                aligns.append("right")
            else:
                aligns.append("")
        i += 2
        rows = []
        while i < len(lines) and lines[i].strip().startswith("|"):
            rows.append(cells(lines[i]))
            i += 1

        def td(tag, text, k):
            a = aligns[k] if k < len(aligns) and aligns[k] else ""
            style = f' style="text-align:{a}"' if a else ""
            return f"<{tag}{style}>{self.inline(text)}</{tag}>"
        out = ['<div class="table-wrap"><table><thead><tr>']
        out += [td("th", c, k) for k, c in enumerate(head)]
        out.append("</tr></thead><tbody>")
        for r in rows:
            out.append("<tr>" + "".join(td("td", c, k) for k, c in enumerate(r)) + "</tr>")
        out.append("</tbody></table></div>")
        return "".join(out), i

    def lists(self, lines, i):
        items = []
        while i < len(lines):
            m = LIST_RE.match(lines[i])
            if m:
                items.append([len(m.group(1)), m.group(2)[0].isdigit(), [m.group(3)]])
                i += 1
            elif lines[i].strip() and lines[i].startswith(" ") and items:
                items[-1][2].append(lines[i].strip())
                i += 1
            else:
                break
        out = []
        pos = 0
        while pos < len(items):
            chunk, pos = self.list_items(items, pos, items[pos][0])
            out.append(chunk)
        return "".join(out), i

    def list_items(self, items, pos, indent):
        tag = "ol" if items[pos][1] else "ul"
        out = [f"<{tag}>"]
        while pos < len(items) and items[pos][0] == indent:
            text = self.inline(" ".join(items[pos][2]))
            pos += 1
            sub = ""
            if pos < len(items) and items[pos][0] > indent:
                sub, pos = self.list_items(items, pos, items[pos][0])
            out.append(f"<li>{text}{sub}</li>")
        out.append(f"</{tag}>")
        return "".join(out), pos


LIST_RE = re.compile(r"^(\s*)([*+-]|\d+[.)])\s+(.*)$")


# ---------------------------------------------------------------- page chrome

FAVICON = ("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E"
           "%3Crect width='32' height='32' rx='7' fill='%237b5bf5'/%3E"
           "%3Cpath d='M11 9l12 7-12 7z' fill='white'/%3E%3C/svg%3E")


def page(*, title, desc, path, body, root, jsonld=(), noindex=False, abs_assets=False, og_type="website"):
    """Wrap body HTML in the site layout. path is the page path relative to the site root."""
    pre = BASE if abs_assets else root
    canonical = BASE + path
    if path == "index.html":
        canonical = BASE
    elif path.endswith("/index.html"):
        canonical = BASE + path[:-len("index.html")]
    img = BASE + OG_IMAGE
    head = [
        '<meta charset="utf-8">',
        '<meta name="viewport" content="width=device-width, initial-scale=1">',
        f"<title>{esc(title)}</title>",
        f'<meta name="description" content="{esc(desc)}">',
        '<meta name="robots" content="noindex">' if noindex else '<meta name="robots" content="index, follow, max-image-preview:large">',
        '<meta name="color-scheme" content="light dark">',
        f'<link rel="canonical" href="{canonical}">',
        f'<link rel="icon" href="{FAVICON}">',
        f'<link rel="stylesheet" href="{pre}style.css">',
        f'<meta property="og:site_name" content="{SITE_NAME}">',
        f'<meta property="og:type" content="{og_type}">',
        f'<meta property="og:title" content="{esc(title)}">',
        f'<meta property="og:description" content="{esc(desc)}">',
        f'<meta property="og:url" content="{canonical}">',
        f'<meta property="og:image" content="{img}">',
        f'<meta property="og:image:width" content="{OG_IMAGE_SIZE[0]}">',
        f'<meta property="og:image:height" content="{OG_IMAGE_SIZE[1]}">',
        f'<meta property="og:image:alt" content="{esc(OG_IMAGE_ALT)}">',
        '<meta property="og:locale" content="en_US">',
        '<meta name="twitter:card" content="summary_large_image">',
        f'<meta name="twitter:title" content="{esc(title)}">',
        f'<meta name="twitter:description" content="{esc(desc)}">',
        f'<meta name="twitter:image" content="{img}">',
        f'<meta name="twitter:image:alt" content="{esc(OG_IMAGE_ALT)}">',
    ]
    for obj in jsonld:
        head.append('<script type="application/ld+json">' + json.dumps(obj, ensure_ascii=True).replace("</", "<\\/") + "</script>")
    nav = (f'<a href="{pre}index.html">Home</a>'
           f'<a href="{pre}patches/index.html">Patches</a>'
           f'<a href="{pre}docs/features.html">Feature guide</a>'
           f'<a href="{REPO}/releases/latest">Releases</a>'
           f'<a href="{REPO}">GitHub</a>')
    return f"""<!doctype html>
<html lang="en">
<head>
{chr(10).join(head)}
</head>
<body>
<a class="skip" href="#main">Skip to content</a>
<header class="site-header"><div class="wrap">
<a class="brand" href="{pre}index.html">{SITE_NAME}</a>
<nav aria-label="Main">{nav}</nav>
</div></header>
<main id="main" class="wrap">
{body}
</main>
<footer class="site-footer"><div class="wrap">
<p>{SITE_NAME} is a set of open source patches for the Morphe app patcher, released under the GPLv3. This project is not affiliated with Stremio, Vimu or Morphe.</p>
<p><a href="{REPO}">Source on GitHub</a> &middot; <a href="{REPO}/issues">Report a problem</a> &middot; <a href="{pre}sitemap.xml">Sitemap</a></p>
</div></footer>
</body>
</html>
"""


def breadcrumb_ld(crumbs):
    return {
        "@context": "https://schema.org",
        "@type": "BreadcrumbList",
        "itemListElement": [
            {"@type": "ListItem", "position": k + 1, "name": name, "item": url}
            for k, (name, url) in enumerate(crumbs)
        ],
    }


def breadcrumb_html(root, crumbs):
    parts = [f'<a href="{root}{href}">{esc(name)}</a>' for name, href in crumbs[:-1]]
    parts.append(f"<span>{esc(crumbs[-1][0])}</span>")
    return '<nav class="crumbs" aria-label="Breadcrumb">' + " / ".join(parts) + "</nav>"


# ---------------------------------------------------------------- data


def load_patches():
    data = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    patches = []
    for p in data["patches"]:
        desc_parts = [x.strip() for x in p["description"].split("\n\n") if x.strip()]
        # The README states that movies never skip, so the site keeps to TV shows and anime.
        text = desc_parts[0].replace("TV shows, movies and anime", "TV shows and anime")
        pkgs = p["compatiblePackages"]
        pkg = pkgs[0] if pkgs else {"packageName": "", "name": "Stremio", "targets": []}
        patches.append({
            "name": p["name"],
            "slug": re.sub(r"[^a-z0-9]+", "-", p["name"].lower()).strip("-"),
            "description": text,
            "default": p["default"],
            "app": pkg["name"],
            "package": pkg["packageName"],
            "versions": [t["version"] for t in pkg["targets"] if t.get("version")],
            "options": p.get("options", []),
            "deps": p.get("dependencies", []),
        })
    patches.sort(key=lambda x: x["name"].lower())
    return data["version"], patches


def supported_rows(readme):
    """Rows of the README 'Supported versions' table as (app, versions, notes)."""
    m = re.search(r"^## Supported versions\n(.*?)(?=^## )", readme, re.S | re.M)
    rows = []
    if m:
        for line in m.group(1).split("\n"):
            if line.startswith("|") and not re.match(r"^\|\s*(App|-)", line):
                cells = [c.strip() for c in line.strip().strip("|").split("|")]
                if len(cells) >= 3:
                    rows.append(tuple(cells[:3]))
    return rows


# ---------------------------------------------------------------- pages


def build_docs():
    docs = []
    for f in sorted((ROOT / "docs").glob("*.md")):
        slug = f.stem.lower()
        text = f.read_text(encoding="utf-8")
        md = Md("docs", "../")
        body = md.render(text)
        h1 = next((h[1] for h in md.headings if h[0] == 1), f.stem)
        first_p = next((plain(b) for b in re.split(r"\n\s*\n", text) if b.strip() and not b.lstrip().startswith("#")), h1)
        title, desc = DOC_SEO.get(slug, (f"{h1} | {SITE_NAME}", trim(first_p)))
        docs.append({"slug": slug, "file": f, "h1": h1, "title": title, "desc": trim(desc),
                     "body": body, "summary": trim(first_p, 200), "date": git_date(f)})
    return docs


def write(path, content):
    target = OUT / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(content, encoding="utf-8", newline="\n")


def build():
    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)

    version, patches = load_patches()
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    bundle = json.loads((ROOT / "patches-bundle.json").read_text(encoding="utf-8"))
    release_url = f"{REPO}/releases/tag/v{version}"
    mpp_url = bundle.get("download_url", release_url)
    docs = build_docs()
    versions_table = supported_rows(readme)
    pages = []  # (path, lastmod)
    patch_date = git_date(ROOT / "patches-list.json")
    readme_date = git_date(ROOT / "README.md", ROOT / "patches-list.json")

    apps = {}
    for p in patches:
        apps.setdefault(p["app"], []).append(p)

    # ---- patch pages
    for p in patches:
        root = "../"
        cell = Md("", root)
        app_rows = [r for r in versions_table if p["app"].lower() in r[0].lower()]
        more = MORE_INFO.get(p["name"])
        if more is None:
            more = EXTERNAL_PLAYER if re.search(r"external|binge|journal", p["name"], re.I) else [("All features", "index.html#features")]
        state = "On by default" if p["default"] else "Off by default"
        body = [breadcrumb_html(root, [("Home", "index.html"), ("Patches", "patches/index.html"), (p["name"], "")]),
                f"<h1>{esc(p['name'])}</h1>",
                f'<p class="lead">{esc(p["description"])}</p>',
                '<div class="facts"><dl>'
                f"<dt>App</dt><dd>{esc(p['app'])} (<code>{esc(p['package'])}</code>)</dd>"
                f"<dt>Patcher</dt><dd><a href=\"https://morphe.software\">Morphe</a> patch, same format as ReVanced patches</dd>"
                f"<dt>Default</dt><dd>{state}</dd>"
                f"<dt>Release</dt><dd><a href=\"{release_url}\">v{esc(version)}</a></dd>"
                "</dl></div>"]
        if app_rows:
            body.append(f"<h2>Supported {esc(p['app'])} versions</h2>")
            body.append('<div class="table-wrap"><table><thead><tr><th>App</th><th>Version</th><th>Notes</th></tr></thead><tbody>'
                        + "".join(f"<tr><td>{cell.inline(a)}</td><td>{cell.inline(v)}</td><td>{cell.inline(n)}</td></tr>" for a, v, n in app_rows)
                        + "</tbody></table></div>")
        elif p["versions"]:
            body.append(f"<h2>Supported {esc(p['app'])} versions</h2><p>{esc(', '.join(p['versions']))}</p>")
        if p["options"]:
            body.append("<h2>Options</h2><ul>" + "".join(
                f"<li><strong>{esc(o['title'])}</strong>: {esc(o['description'])} "
                f"(default {'on' if o.get('default') else 'off'})</li>" for o in p["options"]) + "</ul>")
        if p["deps"] and p["deps"] != ["BytecodePatch"] and p["deps"] != ["ResourcePatch"]:
            body.append("<h2>Works with</h2><p>" + esc(", ".join(p["deps"])) + "</p>")
        body.append("<h2>How to use it</h2><ol>"
                    f'<li>Add the patch source in Morphe Manager: <a href="{ADD_SOURCE}">add this source</a>.</li>'
                    f"<li>Select {esc(p['app'])} and enable <strong>{esc(p['name'])}</strong>.</li>"
                    "<li>Patch and install the APK on your Android phone, Android TV, Google TV or Fire TV.</li></ol>")
        body.append("<h2>Read more</h2><ul>" + "".join(f'<li><a href="{root}{u}">{esc(t)}</a></li>' for t, u in more) + "</ul>")
        same = [q for q in apps[p["app"]] if q["slug"] != p["slug"]]
        if same:
            body.append(f"<h2>Other {esc(p['app'])} patches</h2><ul class=\"cols\">" + "".join(
                f'<li><a href="{q["slug"]}.html">{esc(q["name"])}</a></li>' for q in same) + "</ul>")
        if p["name"] in PATCH_SEO:
            title, desc = PATCH_SEO[p["name"]]
        else:
            title = f"{p['name']}: {p['app']} patch for Morphe (Android & TV)"
            desc = trim(f"{p['name']} is a {p['app']} patch for Morphe. {p['description']}", 158)
            tail = " For Android phones, Android TV, Google TV and Fire TV."
            if len(desc) + len(tail) <= 158 and desc.endswith("."):
                desc += tail
        path = f"patches/{p['slug']}.html"
        crumbs = [(SITE_NAME, BASE), ("Patches", BASE + "patches/"), (p["name"], BASE + path)]
        write(path, page(title=title, desc=desc, path=path, body="\n".join(body), root=root,
                         jsonld=[breadcrumb_ld(crumbs)], og_type="article"))
        pages.append((path, patch_date))

    # ---- patches index
    body = [breadcrumb_html("../", [("Home", "index.html"), ("Patches", "")]),
            "<h1>Stremio and Vimu patches for Morphe</h1>",
            f'<p class="lead">All {len(patches)} patches in v{esc(version)}, grouped by app. '
            "Add the source in Morphe Manager, pick the patches you want and install the patched APK.</p>"]
    for app, plist in apps.items():
        body.append(f'<h2 id="{slugify(app)}">{esc(app)} patches ({len(plist)})</h2>')
        body.append('<div class="table-wrap"><table><thead><tr><th>Patch</th><th>What it does</th><th>Default</th></tr></thead><tbody>'
                    + "".join(f'<tr><td><a href="{q["slug"]}.html">{esc(q["name"])}</a></td><td>{esc(q["description"])}</td>'
                              f'<td>{"on" if q["default"] else "off"}</td></tr>' for q in plist)
                    + "</tbody></table></div>")
    path = "patches/index.html"
    write(path, page(
        title="Stremio & Vimu Patches: Full List (Android Phones & TV)",
        desc=trim(f"All {len(patches)} free Stremio and Vimu patches for Android phones, Android TV, Google TV and Fire TV: "
                  "intro skip, skip credits, auto-pick and SDH filter."),
        path=path, body="\n".join(body), root="../",
        jsonld=[breadcrumb_ld([(SITE_NAME, BASE), ("Patches", BASE + "patches/")])]))
    pages.append((path, patch_date))

    # ---- docs pages
    for d in docs:
        root = "../"
        body = breadcrumb_html(root, [("Home", "index.html"), (d["h1"], "")]) + "\n" + d["body"]
        path = f"docs/{d['slug']}.html"
        crumbs = [(SITE_NAME, BASE), (d["h1"], BASE + path)]
        write(path, page(title=d["title"], desc=d["desc"], path=path, body=body, root=root,
                         jsonld=[breadcrumb_ld(crumbs)], og_type="article"))
        pages.append((path, d["date"]))

    # ---- landing page
    write("index.html", build_index(readme, patches, apps, docs, version, release_url, mpp_url, readme_date))
    pages.insert(0, ("index.html", readme_date))

    # ---- 404, robots, sitemap, llms.txt
    write("404.html", page(
        title="Page not found | " + SITE_NAME, desc="This page does not exist. Go to the Stremio Morphe Patches home page.",
        path="404.html", noindex=True, abs_assets=True, root=BASE,
        body=f'<h1>Page not found</h1><p>That page does not exist. Go to the <a href="{BASE}">home page</a> '
             f'or the <a href="{BASE}patches/">patch list</a>.</p>'))
    write("robots.txt", f"User-agent: *\nAllow: /\n\nSitemap: {BASE}sitemap.xml\n")
    write("llms.txt", build_llms_txt(version, patches, apps, release_url))
    urls = []
    for path, date in pages:
        loc = BASE if path == "index.html" else BASE + (path[:-len("index.html")] if path.endswith("/index.html") else path)
        urls.append(f"  <url>\n    <loc>{loc}</loc>\n    <lastmod>{date}</lastmod>\n  </url>")
    write("sitemap.xml", '<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'
          + "\n".join(urls) + "\n</urlset>\n")

    # ---- static files
    shutil.copy(SITE / "style.css", OUT / "style.css")
    assets = ROOT / "assets"
    for f in list(assets.glob("*.png")) + list(assets.glob("*.webp")) + list((assets / "logos").glob("*.png")):
        dest = OUT / f.relative_to(ROOT)
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy(f, dest)
    # Search engine verification and IndexNow key files dropped into site/ are copied to the site root.
    for pattern in ("google*.html", "BingSiteAuth.xml", "*.txt"):
        for f in SITE.glob(pattern):
            shutil.copy(f, OUT / f.name)
    (OUT / ".nojekyll").write_text("", encoding="utf-8")
    print(f"built {len(pages)} pages into {OUT}")
    return [BASE if p == "index.html" else BASE + (p[:-len("index.html")] if p.endswith("/index.html") else p) for p, _ in pages]


def extract_faq_ld(faq_section):
    """Build a Schema.org FAQPage dict from the README '## FAQ' section."""
    items = []
    for chunk in re.split(r"^### ", faq_section, flags=re.M)[1:]:
        q, _, a = chunk.partition("\n")
        q = plain(q.strip())
        a = plain(re.sub(r"\s+", " ", a).strip())
        if q and a:
            items.append({
                "@type": "Question",
                "name": q,
                "acceptedAnswer": {"@type": "Answer", "text": a},
            })
    if not items:
        return None
    return {
        "@context": "https://schema.org",
        "@type": "FAQPage",
        "mainEntity": items,
    }


def build_llms_txt(version, patches, apps, release_url):
    lines = [
        f"# {SITE_NAME}",
        "",
        "> Free, open-source Stremio intro skip, recap skip, and credits skip patches for Android phones, "
        "Android TV, Google TV, Fire TV, and Vimu Media Player (applied with Morphe / ReVanced-style patcher).",
        "",
        f"- Website: {BASE}",
        f"- GitHub: {REPO}",
        f"- Add source in Morphe Manager: {ADD_SOURCE}",
        f"- Latest release: v{version} ({release_url})",
        f"- Feature guide: {BASE}docs/features.html",
        f"- All patches ({len(patches)}): {BASE}patches/",
        "",
        "## Supported apps",
    ]
    for app, plist in apps.items():
        pkg = plist[0]["package"]
        vers = sorted(
            {v for q in plist for v in q["versions"]},
            key=lambda s: [int(x) if x.isdigit() else x for x in re.split(r"(\d+)", s)],
        )
        lines.append(f"- {app} (`{pkg}`): {len(plist)} patches; versions {', '.join(vers)}")
    lines += [
        "",
        "## Highlights",
        "- On-device intro & credits detection (Fingerprint Lookahead), no database timestamps required",
        "- Theme-song fingerprints for 4,000+ shows (skips opening on the first episode played)",
        "- Chapter-aware skip sources: embedded chapters, IntroKiller Engine, AniSkip, TheIntroDB, IntroDB.app, SkipDB",
        "- Auto-pick best stream (filters CAM/TS/wrong episodes, ranks cached 4K single-episode streams)",
        "- Per-show audio and subtitle track memory + SDH subtitle filter",
        "- External player progress sync & binge playback (Vimu, mpv, Just Player)",
        "- Hide spoilers, player clock overlay (Stremio 1.6.12), block tracking, remove ad permissions, side-by-side install",
        "",
        "## Patches",
    ]
    for p in patches:
        lines.append(f"- [{p['name']}]({BASE}patches/{p['slug']}.html) ({p['app']}): {p['description']}")
    return "\n".join(lines) + "\n"


def build_index(readme, patches, apps, docs, version, release_url, mpp_url, readme_date):
    root = ""
    text = re.sub(r"<!-- PATCHES_START -->.*?<!-- PATCHES_END -->", "", readme, flags=re.S)
    head, *rest = re.split(r"^## ", text, flags=re.M)
    sections = {}
    for chunk in rest:
        name, _, content = chunk.partition("\n")
        sections[name.strip()] = "## " + name.strip() + "\n" + content
    md = Md("", root)
    # hero picture and intro paragraphs: drop the README H1 and the line that only links to this site
    blocks = [
        b for b in re.split(r"\n\s*\n", head.strip())
        if b.strip() and BASE not in b and not b.lstrip().startswith("# ")
    ]
    hero = md.render(blocks[0]) if blocks and blocks[0].lstrip().startswith("<p>") else ""
    intro = md.render("\n\n".join(blocks[1:] if hero else blocks))

    parts = [f'<div class="hero">{hero}</div>',
             "<h1>Stremio intro skip &amp; Morphe patches for Android phones, Android TV and Vimu</h1>",
             f'<div class="lead">{intro}</div>',
             '<p class="actions">'
             f'<a class="btn primary" href="{ADD_SOURCE}">Add to Morphe</a>'
             f'<a class="btn" href="{release_url}">Download v{esc(version)}</a>'
             f'<a class="btn" href="{REPO}">View on GitHub</a></p>',
             '<h2 id="supported-apps">Supported apps</h2><div class="cards">']
    for app, plist in apps.items():
        pkg = plist[0]["package"]
        vers = sorted(
            {v for q in plist for v in q["versions"]},
            key=lambda s: [int(x) if x.isdigit() else x for x in re.split(r"(\d+)", s)],
        )
        extra = f"<p>Supports {esc(app)} {esc(', '.join(vers))}.</p>" if vers else "<p>Android TV and phone builds, see the version table below.</p>"
        parts.append(f'<a class="card" href="patches/index.html#{slugify(app)}"><strong>{esc(app)}</strong>'
                     f"<span><code>{esc(pkg)}</code></span><span>{len(plist)} patches</span>{extra}</a>")
    parts.append("</div>")
    for name in ("At a glance", "Install", "Supported versions", "Features", "How it compares", "FAQ", "Known limits", "Network connections", "Help"):
        if name in sections:
            parts.append(md.render(sections[name]))
    parts.append('<h2 id="all-patches">All patches</h2><p>Every patch in this source has its own page.</p><ul class="cols">'
                 + "".join(f'<li><a href="patches/{q["slug"]}.html">{esc(q["name"])}</a> <small>({esc(q["app"])})</small></li>' for q in patches)
                 + "</ul>")
    parts.append('<h2 id="documentation">Documentation</h2><ul>'
                 + "".join(f'<li><a href="docs/{d["slug"]}.html">{esc(d["h1"])}</a>: {esc(d["summary"])}</li>' for d in docs)
                 + f'<li><a href="{REPO}/blob/main/CHANGELOG.md">Changelog</a>: what changed in every release.</li></ul>')
    for name in ("Credits", "License"):
        if name in sections:
            parts.append(md.render(sections[name]))
    app_ld = {
        "@context": "https://schema.org",
        "@type": "SoftwareApplication",
        "name": SITE_NAME,
        "alternateName": ["Stremio Intro Skip", "Stremio patches for Morphe"],
        "description": INDEX_DESC,
        "applicationCategory": "MultimediaApplication",
        "applicationSubCategory": "Android app patches",
        "operatingSystem": "Android, Android TV, Google TV, Fire TV",
        "softwareRequirements": "Morphe Manager, Stremio for Android phone (2.4.0-2.7.1) or Android TV (1.6.12, 1.10.4-1.14.1), or Vimu 12.00",
        "softwareVersion": version,
        "dateModified": readme_date,
        "url": BASE,
        "downloadUrl": mpp_url,
        "codeRepository": REPO,
        "sameAs": [REPO, ADD_SOURCE],
        "license": "https://www.gnu.org/licenses/gpl-3.0.html",
        "image": BASE + OG_IMAGE,
        "keywords": (
            "Stremio intro skip, Stremio skip intro, skip recaps, skip credits, Stremio patches, "
            "Android phone, Android TV, Google TV, Fire TV, Vimu, Morphe patches, ReVanced patches"
        ),
        "featureList": [
            "Skip intro, recap, and credits on Android phones, Android TV, Google TV, Fire TV, and Vimu",
            "On-device audio fingerprinting (Fingerprint Lookahead) with no database required",
            "Theme-song fingerprints for more than 4,000 shows",
            "Chapter-aware skip sources: embedded chapters, IntroKiller Engine, AniSkip, TheIntroDB, IntroDB.app, SkipDB",
            "Auto-pick best stream and next-episode prefetch",
            "Per-show audio and subtitle track memory with SDH filter",
            "External player progress sync and binge playback for Vimu, mpv, and Just Player",
            "Hide spoilers, player clock overlay (Stremio 1.6.12), tracking blocker, and side-by-side install",
        ],
        "isAccessibleForFree": True,
        "offers": {"@type": "Offer", "price": "0", "priceCurrency": "USD"},
        "author": {"@type": "Person", "name": "tikkamasalla", "url": "https://github.com/tikkamasalla"},
    }
    site_ld = {
        "@context": "https://schema.org",
        "@type": "WebSite",
        "name": SITE_NAME,
        "alternateName": "Stremio Intro Skip",
        "url": BASE,
    }
    jsonld = [app_ld, site_ld]
    if "FAQ" in sections:
        faq_ld = extract_faq_ld(sections["FAQ"])
        if faq_ld:
            jsonld.append(faq_ld)
    return page(title=INDEX_TITLE, desc=INDEX_DESC, path="index.html", body="\n".join(parts), root=root, jsonld=jsonld)


if __name__ == "__main__":
    build()
    sys.exit(0)
