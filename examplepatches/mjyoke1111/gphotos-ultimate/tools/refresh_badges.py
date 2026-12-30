#!/usr/bin/env python3
"""Refresh the self-hosted SVG badges in a repo from live GitHub data.

Reads every docs/badge-*.svg referenced by the README, parses its aria-label
("<label>: <value>"), and re-renders the badges whose value comes from GitHub
(download counts and release tags). Badges whose value is static text are left
alone. Stdlib only; uses GITHUB_TOKEN when present.
"""
from __future__ import annotations
import json, os, re, sys, urllib.request
from pathlib import Path

API = "https://api.github.com"
CHAR_W = 6.6

def api(url, token):
    req = urllib.request.Request(url, headers={"Accept": "application/vnd.github+json",
                                               "User-Agent": "refresh-badges/1.0"})
    if token:
        req.add_header("Authorization", f"Bearer {token}")
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode())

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

def main():
    repo = os.environ.get("GITHUB_REPOSITORY", "")
    token = os.environ.get("GITHUB_TOKEN", "")
    readme = Path("README.md")
    if not repo or not readme.exists():
        print("need GITHUB_REPOSITORY and README.md", file=sys.stderr)
        return 1
    text = readme.read_text(encoding="utf-8")
    paths = sorted(set(re.findall(r"(?:docs|assets)/[A-Za-z0-9._/-]*badge-[a-z0-9-]+\.svg", text)))
    if not paths:
        print("no local badges referenced")
        return 0
    releases = None
    changed = 0
    for p in paths:
        f = Path(p)
        if not f.exists():
            print(f"missing {p}")
            continue
        svg = f.read_text(encoding="utf-8")
        m = re.search(r'aria-label="([^":]+):\s*([^"]*)"', svg)
        if not m:
            continue
        label, value = m.group(1), m.group(2)
        low = label.lower()
        color = re.search(r'<rect width="\d+" height="\d+" rx="4" fill="(#[0-9A-Fa-f]{3,8})"', svg)
        color = color.group(1) if color else "#38BDF8"
        label_color = re.search(r'<rect width="\d+" height="\d+" rx="4" fill="(#[0-9A-Fa-f]{3,8})"/><path', svg)
        label_color = label_color.group(1) if label_color else "#0B192E"
        big = 'height="28"' in svg
        new = None
        if "vsx" in low or "marketplace" in low or "store" in low:
            continue  # not a GitHub counter; leave alone
        if "ownload" in low:
            if releases is None:
                releases = api(f"{API}/repos/{repo}/releases?per_page=100", token)
            pub = [r for r in releases if isinstance(r, dict) and not r.get("draft")]
            if "latest" in low:
                total = sum(int(a.get("download_count") or 0) for a in (pub[0].get("assets") if pub else []) or [])
            else:
                total = sum(int(a.get("download_count") or 0) for r in pub for a in r.get("assets") or [])
            new = compact(total)
        elif low.strip() in ("release", "version", "latest release"):
            if releases is None:
                releases = api(f"{API}/repos/{repo}/releases?per_page=100", token)
            pub = [r for r in releases if isinstance(r, dict) and not r.get("draft")]
            tag = pub[0]["tag_name"] if pub else "no release"
            if tag.startswith("v") and not value.startswith("v"):
                tag = tag[1:]
            new = tag
        if new is None or new == value:
            continue
        f.write_text(render(label, new, color, label_color, big), encoding="utf-8", newline="\n")
        print(f"{p}: {label} {value} -> {new}")
        changed += 1
    print(f"refreshed {changed} badge(s)")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
