#!/usr/bin/env python3
"""Generate a zero-dependency, theme-matched live traction SVG card for Rambler Bangla.

Pulls public GitHub repository metrics (all-time release downloads split across Morphe .mpp
bundles and direct signed APKs, release count, GitHub stars, community issue resolution rate,
and recent release download momentum) and writes:
  - docs/stats-card.svg
  - docs/stats.json

Supports --input-json for offline deterministic tests and --preserve-timestamp-if-unchanged
so scheduled GitHub Actions runs never produce noisy commits when metrics have not changed.
"""
import argparse
import datetime
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request
from xml.sax.saxutils import escape

DEFAULT_REPO = "muhib-karim/Rambler-Bangla"
API_BASE = "https://api.github.com"


def _github_get_json(url, token=""):
    headers = {
        "Accept": "application/vnd.github+json",
        "User-Agent": "Rambler-Bangla-Stats-Generator/1.0",
        "X-GitHub-Api-Version": "2022-11-28",
    }
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def _paginate_github(url_base, token="", max_pages=10):
    items = []
    sep = "&" if "?" in url_base else "?"
    for page in range(1, max_pages + 1):
        batch = _github_get_json(f"{url_base}{sep}per_page=100&page={page}", token=token)
        if not isinstance(batch, list) or not batch:
            break
        items.extend(batch)
        if len(batch) < 100:
            break
    return items


def fetch_raw_github_data(repo, token=""):
    repo_info = _github_get_json(f"{API_BASE}/repos/{repo}", token=token)
    releases = _paginate_github(f"{API_BASE}/repos/{repo}/releases", token=token, max_pages=10)
    issues = _paginate_github(
        f"{API_BASE}/repos/{repo}/issues?state=all", token=token, max_pages=10
    )
    return {
        "repo": repo,
        "repo_info": repo_info,
        "releases": releases,
        "issues": issues,
    }


def _read_patch_count(repo_root):
    path = os.path.join(repo_root, "patches-list.json")
    if os.path.isfile(path):
        try:
            with open(path, encoding="utf-8") as fh:
                data = json.load(fh)
            patches = data.get("patches")
            if isinstance(patches, list) and patches:
                return len(patches)
        except Exception:
            pass
    return 68


def aggregate_metrics(raw_data, patch_count=68, generated_at=None):
    repo_info = raw_data.get("repo_info") or {}
    releases = raw_data.get("releases") or []
    issues = raw_data.get("issues") or []

    total_downloads = 0
    mpp_downloads = 0
    apk_downloads = 0
    other_downloads = 0
    published_releases = []

    for rel in releases:
        if not isinstance(rel, dict) or rel.get("draft"):
            continue
        rel_dl = 0
        for asset in rel.get("assets") or []:
            if not isinstance(asset, dict):
                continue
            count = max(0, int(asset.get("download_count") or 0))
            name = str(asset.get("name") or "")
            total_downloads += count
            rel_dl += count
            if name.endswith(".mpp"):
                mpp_downloads += count
            elif name.endswith(".apk"):
                apk_downloads += count
            else:
                other_downloads += count
        published_releases.append(
            {
                "tag": str(rel.get("tag_name") or "").strip(),
                "published_at": str(rel.get("published_at") or rel.get("created_at") or ""),
                "downloads": rel_dl,
                "prerelease": bool(rel.get("prerelease", False)),
            }
        )

    # Sort newest first by published_at timestamp (ISO-8601 UTC strings compare cleanly).
    published_releases.sort(key=lambda r: r["published_at"], reverse=True)
    latest_release = published_releases[0] if published_releases else {
        "tag": "v0.0.0",
        "published_at": "",
        "downloads": 0,
        "prerelease": False,
    }

    # Keep the 8 most recent releases in chronological order (oldest -> newest) for momentum chart.
    recent_chronological = list(reversed(published_releases[:8]))

    # Count only true issues (GitHub /issues returns PRs with a "pull_request" key).
    issues_open = 0
    issues_closed = 0
    for item in issues:
        if not isinstance(item, dict) or "pull_request" in item:
            continue
        state = str(item.get("state") or "").lower()
        if state == "closed":
            issues_closed += 1
        elif state == "open":
            issues_open += 1

    issues_total = issues_open + issues_closed
    resolution_pct = (
        round((issues_closed * 100.0) / issues_total) if issues_total > 0 else 100
    )

    if generated_at is None:
        generated_at = datetime.datetime.now(datetime.timezone.utc).strftime(
            "%Y-%m-%dT%H:%M:%SZ"
        )

    return {
        "repo": str(raw_data.get("repo") or repo_info.get("full_name") or DEFAULT_REPO),
        "generated_at": generated_at,
        "stars": max(0, int(repo_info.get("stargazers_count") or 0)),
        "forks": max(0, int(repo_info.get("forks_count") or 0)),
        "published_releases": len(published_releases),
        "total_downloads": total_downloads,
        "mpp_downloads": mpp_downloads,
        "apk_downloads": apk_downloads,
        "other_downloads": other_downloads,
        "latest_tag": latest_release["tag"],
        "latest_downloads": latest_release["downloads"],
        "issues_closed": issues_closed,
        "issues_open": issues_open,
        "issues_total": issues_total,
        "issue_resolution_pct": int(resolution_pct),
        "patch_count": int(patch_count),
        "recent_releases": [
            {
                "tag": r["tag"],
                "date": r["published_at"][:10],
                "downloads": r["downloads"],
            }
            for r in recent_chronological
        ],
    }


def _metrics_fingerprint(metrics):
    copy = dict(metrics)
    copy.pop("generated_at", None)
    return copy


def _fmt_int(value):
    return f"{int(value):,}"


def _fmt_compact(value):
    n = int(value)
    if n >= 1_000_000:
        return f"{n / 1_000_000:.1f}M"
    if n >= 10_000:
        return f"{n / 1_000:.1f}k"
    return f"{n:,}"


def _short_tag(tag):
    clean = str(tag or "").strip()
    if len(clean) <= 8:
        return clean
    return clean[:7] + "…"


def render_stats_svg(metrics):
    font = "'Google Sans Text', 'DejaVu Sans', system-ui, -apple-system, 'Segoe UI', sans-serif"
    mono = "'JetBrains Mono', 'DejaVu Sans Mono', ui-monospace, SFMono-Regular, Menlo, monospace"

    total_dl = _fmt_int(metrics["total_downloads"])
    mpp_dl = _fmt_int(metrics["mpp_downloads"])
    apk_dl = _fmt_int(metrics["apk_downloads"])
    rel_count = _fmt_int(metrics["published_releases"])
    latest_tag = escape(metrics["latest_tag"] or "v0.0.0")
    latest_dl = _fmt_int(metrics["latest_downloads"])
    stars = _fmt_int(metrics["stars"])
    forks = int(metrics["forks"])
    stars_sub = (
        f"{_fmt_int(forks)} forks · GPL-3.0 open source"
        if forks > 0
        else "GPL-3.0 open source · zero telemetry"
    )
    res_pct = f"{int(metrics['issue_resolution_pct'])}%"
    issues_closed = int(metrics["issues_closed"])
    issues_total = int(metrics["issues_total"])
    issues_sub = (
        f"{issues_closed} / {issues_total} community issues closed"
        if issues_total > 0
        else "0 open issues · actively maintained"
    )
    patch_count = int(metrics["patch_count"])
    updated_label = escape(
        str(metrics["generated_at"]).replace("T", " ").replace("Z", " UTC")
    )

    recent = metrics.get("recent_releases") or []
    max_dl = max([r["downloads"] for r in recent] + [1])

    # Build momentum bar chart SVG elements inside x=54..762, baseline y=264, max height 52px
    bars_svg = []
    chart_x = 54
    chart_w = 708
    bar_bottom = 264
    max_bar_h = 52
    n_bars = len(recent)
    if n_bars > 0:
        slot = chart_w / float(n_bars)
        bar_w = min(56.0, slot * 0.56)
        for i, item in enumerate(recent):
            cx = chart_x + slot * (i + 0.5)
            bx = cx - bar_w / 2.0
            dl = int(item["downloads"])
            bar_h = max(6.0, (dl / float(max_dl)) * max_bar_h) if dl > 0 else 4.0
            by = bar_bottom - bar_h
            is_latest = i == n_bars - 1
            fill = "url(#barGold)" if is_latest else "url(#barCyan)"
            val_color = "#FCD34D" if is_latest else "#E2E8F0"
            tag_color = "#F6B13E" if is_latest else "#94A3B8"
            bars_svg.append(
                f'    <rect x="{bx:.1f}" y="{by:.1f}" width="{bar_w:.1f}" '
                f'height="{bar_h:.1f}" rx="6" fill="{fill}"/>\n'
                f'    <text x="{cx:.1f}" y="{by - 6:.1f}" text-anchor="middle" '
                f'font-family="{mono}" font-size="11" font-weight="700" '
                f'fill="{val_color}">{escape(_fmt_compact(dl))}</text>\n'
                f'    <text x="{cx:.1f}" y="{bar_bottom + 16}" text-anchor="middle" '
                f'font-family="{mono}" font-size="10.5" font-weight="600" '
                f'fill="{tag_color}">{escape(_short_tag(item["tag"]))}</text>'
            )
    else:
        bars_svg.append(
            f'    <text x="408" y="232" text-anchor="middle" font-family="{font}" '
            f'font-size="12" fill="#94A3B8">No published releases yet</text>'
        )

    bars_block = "\n".join(bars_svg)

    title = escape(
        f"Rambler Bangla Live Traction — {total_dl} Downloads, {rel_count} Releases, {stars} Stars"
    )
    desc = escape(
        f"Auto-updated GitHub popularity and release traction card for {metrics['repo']}: "
        f"{total_dl} all-time downloads ({mpp_dl} Morphe bundles, {apk_dl} signed APKs), "
        f"{rel_count} published releases, {stars} GitHub stars, and {res_pct} community issue resolution."
    )

    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="316" viewBox="0 0 1280 316" role="img" aria-labelledby="title desc">
  <title id="title">{title}</title>
  <desc id="desc">{desc}</desc>
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#050A14"/>
      <stop offset="0.52" stop-color="#0A1529"/>
      <stop offset="1" stop-color="#0F213D"/>
    </linearGradient>
    <radialGradient id="mintGlow" cx="0.16" cy="0.22" r="0.42">
      <stop offset="0" stop-color="#34D399" stop-opacity="0.16"/>
      <stop offset="1" stop-color="#34D399" stop-opacity="0"/>
    </radialGradient>
    <radialGradient id="cyanGlow" cx="0.82" cy="0.28" r="0.40">
      <stop offset="0" stop-color="#38BDF8" stop-opacity="0.18"/>
      <stop offset="1" stop-color="#38BDF8" stop-opacity="0"/>
    </radialGradient>
    <radialGradient id="amberGlow" cx="0.52" cy="0.92" r="0.38">
      <stop offset="0" stop-color="#F59E0B" stop-opacity="0.13"/>
      <stop offset="1" stop-color="#F59E0B" stop-opacity="0"/>
    </radialGradient>
    <linearGradient id="card" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#0E2039" stop-opacity="0.94"/>
      <stop offset="1" stop-color="#081426" stop-opacity="0.96"/>
    </linearGradient>
    <linearGradient id="barCyan" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#38BDF8"/>
      <stop offset="1" stop-color="#0284C7" stop-opacity="0.72"/>
    </linearGradient>
    <linearGradient id="barGold" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#FCD34D"/>
      <stop offset="1" stop-color="#F59E0B"/>
    </linearGradient>
  </defs>

  <!-- Canvas -->
  <rect width="1280" height="316" rx="22" fill="url(#bg)"/>
  <rect width="1280" height="316" rx="22" fill="url(#mintGlow)"/>
  <rect width="1280" height="316" rx="22" fill="url(#cyanGlow)"/>
  <rect width="1280" height="316" rx="22" fill="url(#amberGlow)"/>
  <rect x="0.75" y="0.75" width="1278.5" height="314.5" rx="21.25" fill="none" stroke="#1E3A5F" stroke-width="1.5"/>

  <!-- Header row -->
  <circle cx="42" cy="34" r="5" fill="#34D399"/>
  <text x="56" y="38.5" font-family="{font}" font-size="12" font-weight="700" fill="#34D399" letter-spacing="1.4">LIVE GITHUB TRACTION &amp; POPULARITY</text>
  <rect x="920" y="20" width="328" height="28" rx="14" fill="#0B192E" stroke="#1E3A5F" stroke-width="1"/>
  <text x="1084" y="38" text-anchor="middle" font-family="{mono}" font-size="11" font-weight="600" fill="#94A3B8">Synced {updated_label}</text>

  <!-- 4 KPI Cards -->
  <!-- Card 1: Total Downloads -->
  <g transform="translate(32 58)">
    <rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
    <rect x="16" y="0" width="260" height="3" rx="1.5" fill="#34D399" fill-opacity="0.9"/>
    <text x="20" y="25" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">ALL-TIME DOWNLOADS</text>
    <text x="20" y="59" font-family="{font}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(total_dl)}</text>
    <text x="20" y="79" font-family="{font}" font-size="11.5" font-weight="600" fill="#86EFAC">{escape(mpp_dl)} Morphe .mpp · {escape(apk_dl)} Signed APKs</text>
  </g>

  <!-- Card 2: Published Releases -->
  <g transform="translate(340 58)">
    <rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
    <rect x="16" y="0" width="260" height="3" rx="1.5" fill="#F6B13E" fill-opacity="0.9"/>
    <text x="20" y="25" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">RELEASES SHIPPED</text>
    <text x="20" y="59" font-family="{font}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(rel_count)}</text>
    <text x="20" y="79" font-family="{font}" font-size="11.5" font-weight="600" fill="#FCD34D">Latest {latest_tag} · {escape(latest_dl)} downloads</text>
  </g>

  <!-- Card 3: GitHub Stars -->
  <g transform="translate(648 58)">
    <rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
    <rect x="16" y="0" width="260" height="3" rx="1.5" fill="#FBBF24" fill-opacity="0.9"/>
    <text x="20" y="25" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">GITHUB STARS</text>
    <text x="20" y="59" font-family="{font}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(stars)}</text>
    <text x="20" y="79" font-family="{font}" font-size="11.5" font-weight="600" fill="#CBD5E1">{escape(stars_sub)}</text>
  </g>

  <!-- Card 4: Community Issue Resolution -->
  <g transform="translate(956 58)">
    <rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
    <rect x="16" y="0" width="260" height="3" rx="1.5" fill="#38BDF8" fill-opacity="0.9"/>
    <text x="20" y="25" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">ISSUES RESOLVED</text>
    <text x="20" y="59" font-family="{font}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(res_pct)}</text>
    <text x="20" y="79" font-family="{font}" font-size="11.5" font-weight="600" fill="#7DD3FC">{escape(issues_sub)}</text>
  </g>

  <!-- Bottom Left: Recent Release Momentum Bar Chart -->
  <rect x="32" y="164" width="752" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
  <text x="52" y="186" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">RECENT RELEASE DOWNLOAD MOMENTUM</text>
  <text x="764" y="186" text-anchor="end" font-family="{font}" font-size="11" font-weight="600" fill="#64748B">Morphe .mpp + Signed APK per tag</text>
  <line x1="52" y1="264.5" x2="764" y2="264.5" stroke="#1E3A5F" stroke-width="1"/>
{bars_block}

  <!-- Bottom Right: Verified Build & Privacy Guarantees -->
  <rect x="800" y="164" width="448" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>
  <text x="822" y="186" font-family="{font}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">VERIFIED SUITE SNAPSHOT</text>

  <rect x="822" y="200" width="194" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/>
  <text x="836" y="221" font-family="{font}" font-size="12" font-weight="700" fill="#38BDF8">{patch_count} Morphe 2.6 Patches</text>

  <rect x="1030" y="200" width="196" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/>
  <text x="1044" y="221" font-family="{font}" font-size="12" font-weight="700" fill="#34D399">0 Telemetry · 100% Local</text>

  <rect x="822" y="244" width="194" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/>
  <text x="836" y="265" font-family="{font}" font-size="12" font-weight="700" fill="#FCD34D">150,887 BD Lexicon</text>

  <rect x="1030" y="244" width="196" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/>
  <text x="1044" y="265" font-family="{font}" font-size="12" font-weight="700" fill="#C4B5FD">SHA-256 Signed OTA</text>
</svg>
'''


def main(argv=None):
    parser = argparse.ArgumentParser(description="Generate Rambler Bangla live stats SVG card.")
    parser.add_argument("--repo", default=DEFAULT_REPO, help="GitHub owner/repo slug")
    parser.add_argument("--input-json", default="", help="Optional offline JSON snapshot")
    parser.add_argument("--out-svg", default="docs/stats-card.svg", help="Output SVG path")
    parser.add_argument("--out-json", default="docs/stats.json", help="Output JSON metrics path")
    parser.add_argument(
        "--preserve-timestamp-if-unchanged",
        action="store_true",
        help="Keep previous generated_at timestamp if all metrics are identical",
    )
    args = parser.parse_args(argv)

    repo_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    patch_count = _read_patch_count(repo_root)

    if args.input_json:
        with open(args.input_json, encoding="utf-8") as fh:
            raw_data = json.load(fh)
    else:
        token = os.environ.get("GITHUB_TOKEN", "")
        raw_data = fetch_raw_github_data(args.repo, token=token)

    metrics = aggregate_metrics(raw_data, patch_count=patch_count)

    if args.preserve_timestamp_if_unchanged and os.path.isfile(args.out_json):
        try:
            with open(args.out_json, encoding="utf-8") as fh:
                prev = json.load(fh)
            if _metrics_fingerprint(prev) == _metrics_fingerprint(metrics) and prev.get("generated_at"):
                metrics["generated_at"] = prev["generated_at"]
        except Exception:
            pass

    svg_text = render_stats_svg(metrics)
    json_text = json.dumps(metrics, indent=2, sort_keys=False) + "\n"

    for out_path, content in ((args.out_svg, svg_text), (args.out_json, json_text)):
        parent = os.path.dirname(os.path.abspath(out_path))
        os.makedirs(parent, exist_ok=True)
        with open(out_path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(content)

    print(
        f"Stats card written: {args.out_svg} "
        f"(downloads={metrics['total_downloads']}, releases={metrics['published_releases']}, "
        f"stars={metrics['stars']}, issues={metrics['issues_closed']}/{metrics['issues_total']})"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
