#!/usr/bin/env python3
"""Generate a zero-dependency, theme-matched live traction SVG card for Rambler Bangla.

Writes docs/stats-card.svg and docs/stats.json. Supports --input-json for offline tests
and --preserve-timestamp-if-unchanged for byte-idempotent CI runs.
"""
import argparse
import datetime
import json
import os
import urllib.request
from xml.sax.saxutils import escape

DEFAULT_REPO = "muhib-karim/Rambler-Bangla"
API_BASE = "https://api.github.com"
_FONT = "'Google Sans Text', 'DejaVu Sans', system-ui, -apple-system, 'Segoe UI', sans-serif"
_MONO = "'JetBrains Mono', 'DejaVu Sans Mono', ui-monospace, SFMono-Regular, Menlo, monospace"


def _github_get_json(url, token=""):
    headers = {
        "Accept": "application/vnd.github+json",
        "User-Agent": "Rambler-Bangla-Stats-Generator/1.0",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    if token:
        headers["Authorization"] = f"Bearer {token}"
    with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def _paginate_github(url_base, token="", max_pages=10):
    items, sep = [], "&" if "?" in url_base else "?"
    for page in range(1, max_pages + 1):
        batch = _github_get_json(f"{url_base}{sep}per_page=100&page={page}", token=token)
        if not isinstance(batch, list) or not batch:
            break
        items.extend(batch)
        if len(batch) < 100:
            break
    return items


def fetch_raw_github_data(repo, token=""):
    return {
        "repo": repo,
        "repo_info": _github_get_json(f"{API_BASE}/repos/{repo}", token=token),
        "releases": _paginate_github(f"{API_BASE}/repos/{repo}/releases", token=token),
        "issues": _paginate_github(f"{API_BASE}/repos/{repo}/issues?state=all", token=token),
    }


def _read_patch_count(repo_root):
    path = os.path.join(repo_root, "patches-list.json")
    try:
        with open(path, encoding="utf-8") as fh:
            patches = json.load(fh).get("patches")
        if isinstance(patches, list) and patches:
            return len(patches)
    except Exception:
        pass
    return 69


def aggregate_metrics(raw_data, patch_count=70, generated_at=None):
    repo_info = raw_data.get("repo_info") or {}
    total_dl = mpp_dl = apk_dl = other_dl = 0
    published = []
    for rel in raw_data.get("releases") or []:
        if not isinstance(rel, dict) or rel.get("draft"):
            continue
        rel_dl = 0
        for asset in rel.get("assets") or []:
            if not isinstance(asset, dict):
                continue
            cnt = max(0, int(asset.get("download_count") or 0))
            name = str(asset.get("name") or "")
            total_dl += cnt
            rel_dl += cnt
            if name.endswith(".mpp"):
                mpp_dl += cnt
            elif name.endswith(".apk"):
                apk_dl += cnt
            else:
                other_dl += cnt
        published.append({
            "tag": str(rel.get("tag_name") or "").strip(),
            "published_at": str(rel.get("published_at") or rel.get("created_at") or ""),
            "downloads": rel_dl,
            "prerelease": bool(rel.get("prerelease", False)),
        })

    published.sort(key=lambda r: r["published_at"], reverse=True)
    latest = published[0] if published else {"tag": "v0.0.0", "published_at": "", "downloads": 0}
    issues_open = issues_closed = 0
    for item in raw_data.get("issues") or []:
        if not isinstance(item, dict) or "pull_request" in item:
            continue
        state = str(item.get("state") or "").lower()
        issues_closed += state == "closed"
        issues_open += state == "open"
    issues_total = issues_open + issues_closed
    res_pct = round((issues_closed * 100.0) / issues_total) if issues_total > 0 else 100

    return {
        "repo": str(raw_data.get("repo") or repo_info.get("full_name") or DEFAULT_REPO),
        "generated_at": generated_at or datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "stars": max(0, int(repo_info.get("stargazers_count") or 0)),
        "forks": max(0, int(repo_info.get("forks_count") or 0)),
        "published_releases": len(published),
        "total_downloads": total_dl, "mpp_downloads": mpp_dl, "apk_downloads": apk_dl, "other_downloads": other_dl,
        "latest_tag": latest["tag"], "latest_downloads": latest["downloads"],
        "issues_closed": issues_closed, "issues_open": issues_open, "issues_total": issues_total,
        "issue_resolution_pct": int(res_pct), "patch_count": int(patch_count),
        "recent_releases": [
            {"tag": r["tag"], "date": r["published_at"][:10], "downloads": r["downloads"]}
            for r in reversed(published[:8])
        ],
    }


def _metrics_fingerprint(metrics):
    return {k: v for k, v in metrics.items() if k != "generated_at"}


def _fmt_int(value):
    return f"{int(value):,}"


def _fmt_compact(value):
    n = int(value)
    return f"{n / 1_000_000:.1f}M" if n >= 1_000_000 else (f"{n / 1_000:.1f}k" if n >= 10_000 else f"{n:,}")


def _short_tag(tag):
    clean = str(tag or "").strip()
    return clean if len(clean) <= 8 else clean[:7] + "…"


def render_stats_svg(metrics):
    total_dl, mpp_dl, apk_dl = _fmt_int(metrics["total_downloads"]), _fmt_int(metrics["mpp_downloads"]), _fmt_int(metrics["apk_downloads"])
    rel_count, latest_tag, latest_dl = _fmt_int(metrics["published_releases"]), metrics["latest_tag"] or "v0.0.0", _fmt_int(metrics["latest_downloads"])
    stars, forks = _fmt_int(metrics["stars"]), int(metrics["forks"])
    stars_sub = f"{_fmt_int(forks)} forks · GPL-3.0 open source" if forks > 0 else "GPL-3.0 open source · zero telemetry"
    res_pct = f"{int(metrics['issue_resolution_pct'])}%"
    ic, it = int(metrics["issues_closed"]), int(metrics["issues_total"])
    issues_sub = f"{ic} / {it} community issues closed" if it > 0 else "0 open issues · actively maintained"
    updated = escape(str(metrics["generated_at"]).replace("T", " ").replace("Z", " UTC"))

    kpi_cards = "\n".join(
        f'  <g transform="translate({x} 58)">\n'
        f'    <rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>\n'
        f'    <rect x="16" y="0" width="260" height="3" rx="1.5" fill="{accent}" fill-opacity="0.9"/>\n'
        f'    <text x="20" y="25" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">{hdr}</text>\n'
        f'    <text x="20" y="59" font-family="{_FONT}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(val)}</text>\n'
        f'    <text x="20" y="79" font-family="{_FONT}" font-size="11.5" font-weight="600" fill="{scol}">{escape(sub)}</text>\n'
        f'  </g>'
        for x, accent, hdr, val, sub, scol in (
            (32, "#34D399", "ALL-TIME DOWNLOADS", total_dl, f"{mpp_dl} Morphe .mpp · {apk_dl} Signed APKs", "#86EFAC"),
            (340, "#F6B13E", "RELEASES SHIPPED", rel_count, f"Latest {latest_tag} · {latest_dl} downloads", "#FCD34D"),
            (648, "#FBBF24", "GITHUB STARS", stars, stars_sub, "#CBD5E1"),
            (956, "#38BDF8", "ISSUES RESOLVED", res_pct, issues_sub, "#7DD3FC"),
        )
    )

    recent = metrics.get("recent_releases") or []
    max_dl = max([r["downloads"] for r in recent] + [1])
    if recent:
        slot = 708.0 / len(recent)
        bar_w = min(56.0, slot * 0.56)
        bars_block = "\n".join(
            f'    <rect x="{cx - bar_w / 2:.1f}" y="{264 - bh:.1f}" width="{bar_w:.1f}" height="{bh:.1f}" rx="6" fill="url(#{"barGold" if last else "barCyan"})"/>\n'
            f'    <text x="{cx:.1f}" y="{258 - bh:.1f}" text-anchor="middle" font-family="{_MONO}" font-size="11" font-weight="700" fill="{"#FCD34D" if last else "#E2E8F0"}">{escape(_fmt_compact(dl))}</text>\n'
            f'    <text x="{cx:.1f}" y="280" text-anchor="middle" font-family="{_MONO}" font-size="10.5" font-weight="600" fill="{"#F6B13E" if last else "#94A3B8"}">{escape(_short_tag(item["tag"]))}</text>'
            for i, item in enumerate(recent)
            for cx, dl, last in [(54 + slot * (i + 0.5), int(item["downloads"]), i == len(recent) - 1)]
            for bh in [max(6.0, (dl / float(max_dl)) * 52) if dl > 0 else 4.0]
        )
    else:
        bars_block = f'    <text x="408" y="232" text-anchor="middle" font-family="{_FONT}" font-size="12" fill="#94A3B8">No published releases yet</text>'

    pills_block = "\n".join(
        f'  <rect x="{x}" y="{y}" width="{w}" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/>\n'
        f'  <text x="{x + 14}" y="{y + 21}" font-family="{_FONT}" font-size="12" font-weight="700" fill="{col}">{txt}</text>'
        for x, y, w, col, txt in (
            (822, 200, 194, "#38BDF8", f"{int(metrics['patch_count'])} Morphe 2.6 Patches"),
            (1030, 200, 196, "#34D399", "0 Telemetry · 100% Local"),
            (822, 244, 194, "#FCD34D", "150,887 BD Lexicon"),
            (1030, 244, 196, "#C4B5FD", "SHA-256 Signed OTA"),
        )
    )

    title = escape(f"Rambler Bangla Live Traction — {total_dl} Downloads, {rel_count} Releases, {stars} Stars")
    desc = escape(
        f"Auto-updated GitHub popularity and release traction card for {metrics['repo']}: "
        f"{total_dl} all-time downloads ({mpp_dl} Morphe bundles, {apk_dl} signed APKs), "
        f"{rel_count} published releases, {stars} GitHub stars, and {res_pct} community issue resolution."
    )
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="316" viewBox="0 0 1280 316" role="img" aria-labelledby="title desc">
  <title id="title">{title}</title>
  <desc id="desc">{desc}</desc>
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#050A14"/><stop offset="0.52" stop-color="#0A1529"/><stop offset="1" stop-color="#0F213D"/></linearGradient>
    <radialGradient id="mintGlow" cx="0.16" cy="0.22" r="0.42"><stop offset="0" stop-color="#34D399" stop-opacity="0.16"/><stop offset="1" stop-color="#34D399" stop-opacity="0"/></radialGradient>
    <radialGradient id="cyanGlow" cx="0.82" cy="0.28" r="0.40"><stop offset="0" stop-color="#38BDF8" stop-opacity="0.18"/><stop offset="1" stop-color="#38BDF8" stop-opacity="0"/></radialGradient>
    <radialGradient id="amberGlow" cx="0.52" cy="0.92" r="0.38"><stop offset="0" stop-color="#F59E0B" stop-opacity="0.13"/><stop offset="1" stop-color="#F59E0B" stop-opacity="0"/></radialGradient>
    <linearGradient id="card" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#0E2039" stop-opacity="0.94"/><stop offset="1" stop-color="#081426" stop-opacity="0.96"/></linearGradient>
    <linearGradient id="barCyan" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#38BDF8"/><stop offset="1" stop-color="#0284C7" stop-opacity="0.72"/></linearGradient>
    <linearGradient id="barGold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FCD34D"/><stop offset="1" stop-color="#F59E0B"/></linearGradient>
  </defs>
  <rect width="1280" height="316" rx="22" fill="url(#bg)"/>
  <rect width="1280" height="316" rx="22" fill="url(#mintGlow)"/>
  <rect width="1280" height="316" rx="22" fill="url(#cyanGlow)"/>
  <rect width="1280" height="316" rx="22" fill="url(#amberGlow)"/>
  <rect x="0.75" y="0.75" width="1278.5" height="314.5" rx="21.25" fill="none" stroke="#1E3A5F" stroke-width="1.5"/>
  <circle cx="42" cy="34" r="5" fill="#34D399"/>
  <text x="56" y="38.5" font-family="{_FONT}" font-size="12" font-weight="700" fill="#34D399" letter-spacing="1.4">LIVE GITHUB TRACTION &amp; POPULARITY</text>
  <rect x="920" y="20" width="328" height="28" rx="14" fill="#0B192E" stroke="#1E3A5F" stroke-width="1"/>
  <text x="1084" y="38" text-anchor="middle" font-family="{_MONO}" font-size="11" font-weight="600" fill="#94A3B8">Synced {updated}</text>
{kpi_cards}
  <rect x="32" y="164" width="752" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
  <text x="52" y="186" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">RECENT RELEASE DOWNLOAD MOMENTUM</text>
  <text x="764" y="186" text-anchor="end" font-family="{_FONT}" font-size="11" font-weight="600" fill="#94A3B8">Morphe .mpp + Signed APK per tag</text>
  <line x1="52" y1="264.5" x2="764" y2="264.5" stroke="#1E3A5F" stroke-width="1"/>
{bars_block}
  <rect x="800" y="164" width="448" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
  <text x="822" y="186" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">VERIFIED SUITE SNAPSHOT</text>
{pills_block}
</svg>
'''


def main(argv=None):
    parser = argparse.ArgumentParser(description="Generate Rambler Bangla live stats SVG card.")
    parser.add_argument("--repo", default=DEFAULT_REPO, help="GitHub owner/repo slug")
    parser.add_argument("--input-json", default="", help="Optional offline JSON snapshot")
    parser.add_argument("--out-svg", default="docs/stats-card.svg", help="Output SVG path")
    parser.add_argument("--out-json", default="docs/stats.json", help="Output JSON metrics path")
    parser.add_argument("--preserve-timestamp-if-unchanged", action="store_true",
                        help="Keep previous generated_at timestamp if all metrics are identical")
    args = parser.parse_args(argv)

    repo_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    if args.input_json:
        with open(args.input_json, encoding="utf-8") as fh:
            raw_data = json.load(fh)
    else:
        raw_data = fetch_raw_github_data(args.repo, token=os.environ.get("GITHUB_TOKEN", ""))

    metrics = aggregate_metrics(raw_data, patch_count=_read_patch_count(repo_root))
    if args.preserve_timestamp_if_unchanged and os.path.isfile(args.out_json):
        try:
            with open(args.out_json, encoding="utf-8") as fh:
                prev = json.load(fh)
            if _metrics_fingerprint(prev) == _metrics_fingerprint(metrics) and prev.get("generated_at"):
                metrics["generated_at"] = prev["generated_at"]
        except Exception:
            pass

    for out_path, content in ((args.out_svg, render_stats_svg(metrics)), (args.out_json, json.dumps(metrics, indent=2) + "\n")):
        os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
        with open(out_path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(content)

    print(
        f"Stats card written: {args.out_svg} (downloads={metrics['total_downloads']}, "
        f"releases={metrics['published_releases']}, stars={metrics['stars']}, "
        f"issues={metrics['issues_closed']}/{metrics['issues_total']})"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
