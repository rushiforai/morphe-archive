#!/usr/bin/env python3
"""Generate self-hosted replacements for the shields.io badges used in a README."""
from __future__ import annotations
import argparse
import json
import os
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path
from urllib.parse import parse_qs, unquote, urlparse

API = "https://api.github.com"
CHAR_W = 6.6
NAMED = {"brightgreen": "#4c1", "green": "#97ca00", "yellowgreen": "#a4a61d", "yellow": "#dfb317",
         "orange": "#fe7d37", "red": "#e05d44", "blue": "#007ec6", "grey": "#555", "gray": "#555",
         "lightgrey": "#9f9f9f", "lightgray": "#9f9f9f", "success": "#4c1", "important": "#fe7d37",
         "critical": "#e05d44", "informational": "#007ec6", "inactive": "#9f9f9f", "purple": "#8B5CF6",
         "black": "#000000", "white": "#ffffff"}

def _get(url, token="", media="application/vnd.github+json"):
    req = urllib.request.Request(url, headers={"Accept": media, "User-Agent": "badge-generator/1.0"})
    if token:
        req.add_header("Authorization", f"Bearer {token}")
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode("utf-8"))

def compact(n):
    n = int(n)
    if n >= 1_000_000:
        return f"{n/1_000_000:.1f}M"
    if n >= 10_000:
        return f"{n/1_000:.1f}k"
    return f"{n:,}"

def esc(t):
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")

def render(label, value, color, label_color="#0B192E", big=False):
    color = color[:-4] if color.lower().endswith(".svg") else color
    label_color = label_color[:-4] if label_color.lower().endswith(".svg") else label_color
    color = NAMED.get(color.lstrip("#").lower(), color)
    label_color = NAMED.get(label_color.lstrip("#").lower(), label_color)
    if not color.startswith("#"):
        color = "#" + color
    if big:
        lw = int(len(label)*7.6)+24
        vw = int(len(value)*7.6)+24
        h, fs, ls = 28, 10.5, 0.6
        tl, tv = esc(label.upper()), esc(value.upper())
    else:
        lw = int(len(label)*CHAR_W)+12
        vw = int(len(value)*CHAR_W)+12
        h, fs, ls = 20, 11, 0
        tl, tv = esc(label), esc(value)
    total = lw + vw
    return "\n".join([
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{total}" height="{h}" viewBox="0 0 {total} {h}" role="img" aria-label="{esc(label)}: {esc(value)}">',
        f'  <title>{esc(label)}: {esc(value)}</title>',
        f'  <rect width="{total}" height="{h}" rx="4" fill="{color}"/>',
        f'  <rect width="{lw}" height="{h}" rx="4" fill="{label_color}"/><path d="M{lw} 0h6v{h}h-6z" fill="{color}"/>',
        f'  <g text-anchor="middle" dominant-baseline="central" font-family="Verdana,Geneva,DejaVu Sans,sans-serif" font-size="{fs}" font-weight="700" letter-spacing="{ls}">',
        f'    <text x="{lw/2:.1f}" y="{h/2:g}" fill="#FFFFFF">{tl}</text>',
        f'    <text x="{lw + vw/2:.1f}" y="{h/2:g}" fill="#FFFFFF">{tv}</text>',
        '  </g>\n</svg>']) + "\n"

def slug(s): return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-") or "badge"

def resolve(url, repo, token, cache):
    u = urlparse(url)
    q = parse_qs(u.query)
    big = q.get("style", [""])[0] == "for-the-badge"
    label_color = "#" + q.get("labelColor", ["0B192E"])[0].lstrip("#")
    color = "#" + q.get("color", ["38BDF8"])[0].lstrip("#")
    explicit_label = unquote(q["label"][0]) if "label" in q else None
    path = u.path
    if path.startswith("/badge/"):
        body = path[len("/badge/"):]
        parts, cur, i = [], "", 0
        while i < len(body):
            if body[i] == "-":
                if i+1 < len(body) and body[i+1] == "-":
                    cur += "-"
                    i += 2
                    continue
                parts.append(cur)
                cur = ""
                i += 1
                continue
            cur += body[i]
            i += 1
        parts.append(cur)
        if len(parts) < 2:
            return None
        color = "#" + parts[-1].lstrip("#")
        rest = parts[:-1]
        label = unquote(rest[0]).replace("_", " ")
        value = unquote(rest[1] if len(rest) > 1 else rest[0]).replace("_", " ")
        return label, value, color, label_color, big
    m = re.match(r"^/github/(.+)$", path)
    if not m:
        return None
    seg = m.group(1).split("/")
    kind = seg[0]
    def repo_data():
        if "repo" not in cache:
            cache["repo"] = _get(f"{API}/repos/{repo}", token)
        return cache["repo"]
    if kind in ("stars", "forks"):
        d = repo_data()
        v = int(d.get("stargazers_count" if kind == "stars" else "forks_count") or 0)
        return (explicit_label or ("Stars" if kind == "stars" else "Forks")), f"{v:,}", color, label_color, big
    if kind == "license":
        return (explicit_label or "license"), ((repo_data().get("license") or {}).get("spdx_id") or "unknown"), color, label_color, big
    if kind == "downloads":
        if "releases" not in cache:
            cache["releases"] = _get(f"{API}/repos/{repo}/releases?per_page=100", token)
        pub = [r for r in cache["releases"] if isinstance(r, dict) and not r.get("draft")]
        if "latest" in seg[1:]:
            total = sum(int(a.get("download_count") or 0) for a in (pub[0].get("assets") if pub else []) or [])
        else:
            total = sum(int(a.get("download_count") or 0) for r in pub for a in r.get("assets") or [])
        return (explicit_label or "Downloads"), compact(total), color, label_color, big
    if kind == "v" and seg[1:2] in (["release"], ["tag"]):
        if seg[1] == "release":
            rels = _get(f"{API}/repos/{repo}/releases?per_page=1", token)
            tag = rels[0]["tag_name"] if rels else "no release"
        else:
            tags = _get(f"{API}/repos/{repo}/tags?per_page=1", token)
            tag = tags[0]["name"] if tags else "no tag"
        return (explicit_label or "release"), tag, color, label_color, big
    if kind == "languages" and seg[1:2] == ["top"]:
        langs = _get(f"{API}/repos/{repo}/languages", token) or {}
        top = max(langs.items(), key=lambda kv: kv[1])[0] if langs else "unknown"
        return (explicit_label or "language"), top, color, label_color, big
    if kind == "languages" and seg[1:2] == ["count"]:
        langs = _get(f"{API}/repos/{repo}/languages", token) or {}
        return (explicit_label or "languages"), str(len(langs)), color, label_color, big
    if kind == "actions" and seg[1:3] == ["workflow", "status"]:
        wf = seg[-1]
        runs = _get(f"{API}/repos/{repo}/actions/workflows/{wf}/runs?branch=main&per_page=5", token)
        r = next((x for x in (runs.get("workflow_runs") or []) if x.get("status") == "completed"), None) or {}
        concl = str(r.get("conclusion") or "unknown").lower()
        value = {"success": "passing", "failure": "failing", "cancelled": "cancelled"}.get(concl, "unknown")
        c = {"passing": "#22C58B", "failing": "#EF4444"}.get(value, "#94A3B8")
        return (explicit_label or wf.replace(".yml", "").upper()), value, c, label_color, big
    return None

def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default=os.environ.get("GITHUB_REPOSITORY", ""))
    ap.add_argument("--readme", default="README.md")
    ap.add_argument("--out-dir", default="docs")
    ap.add_argument("--dry-run", action="store_true")
    a = ap.parse_args(argv)
    token = os.environ.get("GITHUB_TOKEN", "")
    p = Path(a.readme)
    text = p.read_text(encoding="utf-8")
    urls = sorted(set(re.findall(r"https://img\.shields\.io/[^\"\s\)]+", text)))
    cache, mapping, made = {}, {}, []
    for u in urls:
        try: got = resolve(u, a.repo, token, cache)
        except (urllib.error.URLError, urllib.error.HTTPError, TimeoutError) as e:
            print(f"skip {u[:60]}: {e}", file=sys.stderr)
            continue
        if not got:
            continue
        label, value, color, label_color, big = got
        name = f"badge-{slug(label)}.svg"
        mapping[u] = f"{a.out_dir}/{name}"
        made.append((name, label, value, color, big))
        if not a.dry_run:
            q = Path(a.out_dir) / name
            q.parent.mkdir(parents=True, exist_ok=True)
            q.write_text(render(label, value, color, label_color, big), encoding="utf-8", newline="\n")
    # The README is rewritten to local paths on the first run, so later runs find
    # no shields.io URLs left to regenerate and every badge silently froze at the
    # value it had that day. Refresh the badges that carry live numbers from the
    # files themselves: the file name says what it counts, and the file keeps its
    # own label, colours and size.
    import urllib.parse as _up
    live_sources = {
        "badge-release.svg": "/github/v/release/{repo}",
        "badge-version.svg": "/github/v/release/{repo}",
        "badge-latest-downloads.svg": "/github/downloads/{repo}/latest/total",
        "badge-downloads.svg": "/github/downloads/{repo}/total",
        "badge-stars.svg": "/github/stars/{repo}",
        "badge-forks.svg": "/github/forks/{repo}",
        "badge-license.svg": "/github/license/{repo}",
    }
    for fname, spec in live_sources.items():
        q = Path(a.out_dir) / fname
        if not q.is_file():
            continue
        try:
            old = q.read_text(encoding="utf-8")
        except OSError:
            continue
        m_label = re.search(r"<title>([^<:]*):", old)
        fills = re.findall(r'fill="(#[0-9A-Fa-f]{3,6})"', old)
        old_big = 'height="28"' in old
        url = "https://img.shields.io" + spec.format(repo=a.repo)
        if m_label:
            url += "?label=" + _up.quote(m_label.group(1))
        try:
            got = resolve(url, a.repo, token, cache)
        except (urllib.error.URLError, urllib.error.HTTPError, TimeoutError) as e:
            print(f"skip {fname}: {e}", file=sys.stderr)
            continue
        if not got:
            continue
        label, value, color, label_color, big = got
        if len(fills) >= 2:
            color, label_color = fills[0], fills[1]
        q.write_text(render(label, value, color, label_color, old_big), encoding="utf-8", newline="\n")
        made.append((fname, label, value, color, old_big))

    new = text
    for u, local in mapping.items(): new = new.replace(u, local)
    if not a.dry_run:
        p.write_text(new, encoding="utf-8", newline="\n")
    for n, l, v, c, b in made: print(f"{n:34} {l!r:22} {v!r:24} {c} big={b}")
    print(f"generated {len(made)}; shields left: {new.count('shields.io')}")

if __name__ == "__main__":
    main()
