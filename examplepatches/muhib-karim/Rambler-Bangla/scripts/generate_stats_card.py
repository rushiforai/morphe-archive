#!/usr/bin/env python3
"""Generate a zero-dependency, theme-matched live traction SVG card for Rambler Bangla."""
import argparse, datetime, json, os, urllib.request
from pathlib import Path
from xml.sax.saxutils import escape

DEFAULT_REPO, API_BASE = "muhib-karim/Rambler-Bangla", "https://api.github.com"
_FONT = "'Google Sans Text', 'DejaVu Sans', system-ui, -apple-system, 'Segoe UI', sans-serif"
_MONO = "'JetBrains Mono', 'DejaVu Sans Mono', ui-monospace, SFMono-Regular, Menlo, monospace"

def _github_get_json(url, token="", media="application/vnd.github+json"):
    headers = {"Accept": media, "User-Agent": "Rambler-Bangla-Stats-Generator/1.0", "X-GitHub-Api-Version": "2022-11-28"}
    if token: headers["Authorization"] = f"Bearer {token}"
    with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))

def _paginate_github(url_base, token="", max_pages=10):
    items, sep = [], "&" if "?" in url_base else "?"
    for page in range(1, max_pages + 1):
        batch = _github_get_json(f"{url_base}{sep}per_page=100&page={page}", token=token)
        if not isinstance(batch, list) or not batch: break
        items.extend(batch)
        if len(batch) < 100: break
    return items

def _latest_workflow_run(repo, workflow_file, branch, token=""):
    """Newest completed run of a workflow, so the badge never reads 'running'."""
    try:
        data = _github_get_json(f"{API_BASE}/repos/{repo}/actions/workflows/{workflow_file}/runs?branch={branch}&per_page=5", token=token)
    except Exception:
        return {}
    runs = [r for r in ((data or {}).get("workflow_runs") or []) if isinstance(r, dict)]
    for run in runs:
        if str(run.get("status") or "").lower() == "completed":
            return run
    return runs[0] if runs else {}


def _star_history(repo, token=""):
    """Star timestamps, oldest first, for the self-hosted star history chart."""
    stamps, page = [], 1
    while page <= 20:
        batch = _github_get_json(f"{API_BASE}/repos/{repo}/stargazers?per_page=100&page={page}", token=token, media="application/vnd.github.star+json")
        if not isinstance(batch, list) or not batch:
            break
        stamps.extend(str(item.get("starred_at")) for item in batch if isinstance(item, dict) and item.get("starred_at"))
        if len(batch) < 100:
            break
        page += 1
    return stamps


def fetch_raw_github_data(repo, token=""):
    repo_info = _github_get_json(f"{API_BASE}/repos/{repo}", token=token)
    branch = (repo_info or {}).get("default_branch") or "main"
    return {"repo": repo, "repo_info": repo_info,
            "releases": _paginate_github(f"{API_BASE}/repos/{repo}/releases", token=token), "issues": _paginate_github(f"{API_BASE}/repos/{repo}/issues?state=all", token=token),
            "workflows": {name: _latest_workflow_run(repo, f"{name}.yml", branch, token=token) for name in ("ci", "tests")},
            "star_history": _star_history(repo, token=token)}

def _read_patch_count(repo_root):
    try:
        patches = json.loads((Path(repo_root) / "patches-list.json").read_text(encoding="utf-8")).get("patches")
        if isinstance(patches, list) and patches: return len(patches)
    except Exception: pass
    return 69

def aggregate_metrics(raw_data, patch_count=70, generated_at=None):
    repo_info, total_dl, mpp_dl, apk_dl, other_dl, published = raw_data.get("repo_info") or {}, 0, 0, 0, 0, []
    for rel in raw_data.get("releases") or []:
        if not isinstance(rel, dict) or rel.get("draft"): continue
        rel_dl = 0
        for asset in rel.get("assets") or []:
            if not isinstance(asset, dict): continue
            cnt, name = max(0, int(asset.get("download_count") or 0)), str(asset.get("name") or "")
            total_dl += cnt; rel_dl += cnt
            if name.endswith(".mpp"): mpp_dl += cnt
            elif name.endswith(".apk"): apk_dl += cnt
            else: other_dl += cnt
        published.append({"tag": str(rel.get("tag_name") or "").strip(), "published_at": str(rel.get("published_at") or rel.get("created_at") or ""), "downloads": rel_dl, "prerelease": bool(rel.get("prerelease", False))})
    published.sort(key=lambda r: r["published_at"], reverse=True)
    latest = published[0] if published else {"tag": "v0.0.0", "published_at": "", "downloads": 0}
    ic = sum(1 for it in raw_data.get("issues") or [] if isinstance(it, dict) and "pull_request" not in it and str(it.get("state") or "").lower() == "closed")
    io = sum(1 for it in raw_data.get("issues") or [] if isinstance(it, dict) and "pull_request" not in it and str(it.get("state") or "").lower() == "open")
    itot = io + ic
    return {
        "repo": str(raw_data.get("repo") or repo_info.get("full_name") or DEFAULT_REPO),
        "generated_at": generated_at or datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "stars": max(0, int(repo_info.get("stargazers_count") or 0)), "forks": max(0, int(repo_info.get("forks_count") or 0)),
        "published_releases": len(published), "total_downloads": total_dl, "mpp_downloads": mpp_dl, "apk_downloads": apk_dl, "other_downloads": other_dl,
        "latest_tag": latest["tag"], "latest_downloads": latest["downloads"], "issues_closed": ic, "issues_open": io, "issues_total": itot,
        "issue_resolution_pct": int(round((ic * 100.0) / itot) if itot > 0 else 100), "patch_count": int(patch_count),
        "recent_releases": [{"tag": r["tag"], "date": r["published_at"][:10], "downloads": r["downloads"]} for r in reversed(published[:8])],
        "license": (repo_info.get("license") or {}).get("spdx_id") or "unknown",
        "star_history": [str(x) for x in (raw_data.get("star_history") or [])],
        "ci_status": _workflow_state(raw_data, "ci"), "tests_status": _workflow_state(raw_data, "tests"),
    }

def _workflow_state(raw_data, name):
    """Map the newest run of a workflow to the word shown on its badge."""
    run = ((raw_data.get("workflows") or {}).get(name) or {})
    conclusion, status = str(run.get("conclusion") or "").lower(), str(run.get("status") or "").lower()
    if conclusion == "success": return "passing"
    if conclusion in ("failure", "timed_out", "cancelled", "action_required", "startup_failure"): return "failing"
    if status in ("in_progress", "queued", "waiting", "requested", "pending"): return "running"
    return "unknown"

def _fmt_compact(v): n = int(v); return f"{n / 1_000_000:.1f}M" if n >= 1_000_000 else (f"{n / 1_000:.1f}k" if n >= 10_000 else f"{n:,}")

def render_stats_svg(metrics):
    total_dl, mpp_dl, apk_dl = f"{int(metrics['total_downloads']):,}", f"{int(metrics['mpp_downloads']):,}", f"{int(metrics['apk_downloads']):,}"
    rel_count, latest_tag, latest_dl = f"{int(metrics['published_releases']):,}", metrics["latest_tag"] or "v0.0.0", f"{int(metrics['latest_downloads']):,}"
    stars, forks = f"{int(metrics['stars']):,}", int(metrics["forks"])
    stars_sub = f"{forks:,} forks · GPL-3.0 open source" if forks > 0 else "GPL-3.0 open source · zero telemetry"
    res_pct, ic, it = f"{int(metrics['issue_resolution_pct'])}%", int(metrics["issues_closed"]), int(metrics["issues_total"])
    issues_sub = f"{ic} / {it} community issues closed" if it > 0 else "0 open issues · actively maintained"
    updated = escape(str(metrics["generated_at"]).replace("T", " ").replace("Z", " UTC"))
    kpi_cards = "\n".join(
        f'  <g transform="translate({x} 58)"><rect width="292" height="92" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/>'
        f'<rect x="16" y="0" width="260" height="3" rx="1.5" fill="{accent}" fill-opacity="0.9"/>'
        f'<text x="20" y="25" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">{hdr}</text>'
        f'<text x="20" y="59" font-family="{_FONT}" font-size="31" font-weight="800" fill="#F8FAFC">{escape(val)}</text>'
        f'<text x="20" y="79" font-family="{_FONT}" font-size="11.5" font-weight="600" fill="{scol}">{escape(sub)}</text></g>'
        for x, accent, hdr, val, sub, scol in (
            (32, "#34D399", "ALL-TIME DOWNLOADS", total_dl, f"{mpp_dl} Morphe .mpp · {apk_dl} Signed APKs", "#86EFAC"),
            (340, "#F6B13E", "RELEASES SHIPPED", rel_count, f"Latest {latest_tag} · {latest_dl} downloads", "#FCD34D"),
            (648, "#FBBF24", "GITHUB STARS", stars, stars_sub, "#CBD5E1"), (956, "#38BDF8", "ISSUES RESOLVED", res_pct, issues_sub, "#7DD3FC"),
        )
    )
    recent = metrics.get("recent_releases") or []
    if recent:
        max_dl, slot = max([r["downloads"] for r in recent] + [1]), 708.0 / len(recent); bw = min(56.0, slot * 0.56)
        bars_block = "\n".join(
            f'    <rect x="{cx - bw / 2:.1f}" y="{264 - bh:.1f}" width="{bw:.1f}" height="{bh:.1f}" rx="6" fill="url(#{"barGold" if last else "barCyan"})"/>'
            f'<text x="{cx:.1f}" y="{258 - bh:.1f}" text-anchor="middle" font-family="{_MONO}" font-size="11" font-weight="700" fill="{"#FCD34D" if last else "#E2E8F0"}">{escape(_fmt_compact(dl))}</text>'
            f'<text x="{cx:.1f}" y="280" text-anchor="middle" font-family="{_MONO}" font-size="10.5" font-weight="600" fill="{"#F6B13E" if last else "#94A3B8"}">{escape(tag if len(tag) <= 8 else tag[:7] + "…")}</text>'
            for i, item in enumerate(recent) for cx, dl, last, tag in [(54 + slot * (i + 0.5), int(item["downloads"]), i == len(recent) - 1, str(item["tag"] or "").strip())]
            for bh in [max(6.0, (dl / float(max_dl)) * 52) if dl > 0 else 4.0]
        )
    else: bars_block = f'    <text x="408" y="232" text-anchor="middle" font-family="{_FONT}" font-size="12" fill="#94A3B8">No published releases yet</text>'
    pills_block = "\n".join(
        f'  <rect x="{x}" y="{y}" width="{w}" height="34" rx="9" fill="#071222" stroke="#1E3A5F" stroke-width="1"/><text x="{x + 14}" y="{y + 21}" font-family="{_FONT}" font-size="12" font-weight="700" fill="{col}">{txt}</text>'
        for x, y, w, col, txt in ((822, 200, 194, "#38BDF8", f"{int(metrics['patch_count'])} Morphe 2.6 Patches"), (1030, 200, 196, "#34D399", "0 Telemetry · 100% Local"), (822, 244, 194, "#FCD34D", "150,887 BD Lexicon"), (1030, 244, 196, "#C4B5FD", "SHA-256 Signed OTA"))
    )
    title = escape(f"Rambler Bangla Live Traction — {total_dl} Downloads, {rel_count} Releases, {stars} Stars")
    desc = escape(f"Auto-updated GitHub popularity and release traction card for {metrics['repo']}: {total_dl} all-time downloads ({mpp_dl} Morphe bundles, {apk_dl} signed APKs), {rel_count} published releases, {stars} GitHub stars, and {res_pct} community issue resolution.")
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="316" viewBox="0 0 1280 316" role="img" aria-labelledby="title desc">\n  <title id="title">{title}</title><desc id="desc">{desc}</desc>\n  <defs>\n'
        '    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#050A14"/><stop offset="0.52" stop-color="#0A1529"/><stop offset="1" stop-color="#0F213D"/></linearGradient>\n'
        '    <radialGradient id="mintGlow" cx="0.16" cy="0.22" r="0.42"><stop offset="0" stop-color="#34D399" stop-opacity="0.16"/><stop offset="1" stop-color="#34D399" stop-opacity="0"/></radialGradient>\n'
        '    <radialGradient id="cyanGlow" cx="0.82" cy="0.28" r="0.40"><stop offset="0" stop-color="#38BDF8" stop-opacity="0.18"/><stop offset="1" stop-color="#38BDF8" stop-opacity="0"/></radialGradient>\n'
        '    <radialGradient id="amberGlow" cx="0.52" cy="0.92" r="0.38"><stop offset="0" stop-color="#F59E0B" stop-opacity="0.13"/><stop offset="1" stop-color="#F59E0B" stop-opacity="0"/></radialGradient>\n'
        '    <linearGradient id="card" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#0E2039" stop-opacity="0.94"/><stop offset="1" stop-color="#081426" stop-opacity="0.96"/></linearGradient>\n'
        '    <linearGradient id="barCyan" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#38BDF8"/><stop offset="1" stop-color="#0284C7" stop-opacity="0.72"/></linearGradient>\n'
        '    <linearGradient id="barGold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FCD34D"/><stop offset="1" stop-color="#F59E0B"/></linearGradient>\n  </defs>\n'
        '  <rect width="1280" height="316" rx="22" fill="url(#bg)"/><rect width="1280" height="316" rx="22" fill="url(#mintGlow)"/><rect width="1280" height="316" rx="22" fill="url(#cyanGlow)"/><rect width="1280" height="316" rx="22" fill="url(#amberGlow)"/><rect x="0.75" y="0.75" width="1278.5" height="314.5" rx="21.25" fill="none" stroke="#1E3A5F" stroke-width="1.5"/>\n'
        f'  <circle cx="42" cy="34" r="5" fill="#34D399"/><text x="56" y="38.5" font-family="{_FONT}" font-size="12" font-weight="700" fill="#34D399" letter-spacing="1.4">LIVE GITHUB TRACTION &amp; POPULARITY</text>\n'
        f'  <rect x="920" y="20" width="328" height="28" rx="14" fill="#0B192E" stroke="#1E3A5F" stroke-width="1"/><text x="1084" y="38" text-anchor="middle" font-family="{_MONO}" font-size="11" font-weight="600" fill="#94A3B8">Synced {updated}</text>\n{kpi_cards}\n'
        f'  <rect x="32" y="164" width="752" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/><text x="52" y="186" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">RECENT RELEASE DOWNLOAD MOMENTUM</text><text x="764" y="186" text-anchor="end" font-family="{_FONT}" font-size="11" font-weight="600" fill="#94A3B8">Morphe .mpp + Signed APK per tag</text><line x1="52" y1="264.5" x2="764" y2="264.5" stroke="#1E3A5F" stroke-width="1"/>\n{bars_block}\n'
        f'  <rect x="800" y="164" width="448" height="128" rx="15" fill="url(#card)" stroke="#1E3A5F" stroke-width="1.2"/><text x="822" y="186" font-family="{_FONT}" font-size="11.5" font-weight="700" fill="#94A3B8" letter-spacing="0.9">VERIFIED SUITE SNAPSHOT</text>\n{pills_block}\n</svg>\n'
    )

def render_badge_svg(label, value, color, label_color="#0B192E"):
    """Render a self-hosted flat badge so the README never depends on a third-party renderer."""
    lw, vw = int(len(label) * 6.6) + 12, int(len(value) * 6.6) + 12
    total = lw + vw
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{total}" height="20" role="img" aria-label="{escape(label)}: {escape(value)}">\n'
        f'  <title>{escape(label)}: {escape(value)}</title>\n'
        '  <linearGradient id="s" x2="0" y2="100%"><stop offset="0" stop-color="#bbb" stop-opacity=".1"/><stop offset="1" stop-opacity=".1"/></linearGradient>\n'
        f'  <clipPath id="r"><rect width="{total}" height="20" rx="3" fill="#fff"/></clipPath>\n'
        f'  <g clip-path="url(#r)"><rect width="{lw}" height="20" fill="{label_color}"/><rect x="{lw}" width="{vw}" height="20" fill="{color}"/><rect width="{total}" height="20" fill="url(#s)"/></g>\n'
        '  <g fill="#fff" text-anchor="middle" font-family="Verdana,Geneva,DejaVu Sans,sans-serif" font-size="11">\n'
        f'    <text x="{lw / 2:.0f}" y="14">{escape(label)}</text>\n'
        f'    <text x="{lw + vw / 2:.0f}" y="14">{escape(value)}</text>\n'
        '  </g>\n</svg>\n'
    )


def render_star_history_svg(metrics):
    """Self-hosted replacement for the third-party star history chart."""
    stamps = sorted(metrics.get("star_history") or [])
    total = int(metrics.get("stars") or len(stamps))
    w, h, pad_l, pad_b, pad_t, pad_r = 860, 320, 58, 44, 26, 26
    plot_w, plot_h = w - pad_l - pad_r, h - pad_t - pad_b

    def day(s):
        return s[:10]

    if len(stamps) >= 2:
        first, last = day(stamps[0]), day(stamps[-1])
        d0 = datetime.date.fromisoformat(first); d1 = datetime.date.fromisoformat(last)
        span = max(1, (d1 - d0).days)
        pts = []
        for idx, stamp in enumerate(stamps, start=1):
            d = datetime.date.fromisoformat(day(stamp))
            x = pad_l + plot_w * ((d - d0).days / span)
            y = pad_t + plot_h - plot_h * (idx / max(1, total))
            pts.append((x, y))
        line = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
        area = f"{pad_l},{pad_t + plot_h} " + line + f" {pts[-1][0]:.1f},{pad_t + plot_h}"
        x_labels = [(pad_l, first), (pad_l + plot_w, last)]
    else:
        line = f"{pad_l},{pad_t} {pad_l + plot_w},{pad_t}"
        area = f"{pad_l},{pad_t + plot_h} {line} {pad_l + plot_w},{pad_t + plot_h}"
        x_labels = [(pad_l, "start"), (pad_l + plot_w, "today")]

    grid = "".join(
        f'<line x1="{pad_l}" y1="{pad_t + plot_h * i / 4:.1f}" x2="{pad_l + plot_w}" y2="{pad_t + plot_h * i / 4:.1f}" stroke="#1E3A5F" stroke-width="1"/>'
        + f'<text x="{pad_l - 10}" y="{pad_t + plot_h * i / 4 + 4:.1f}" text-anchor="end" font-family="{_MONO}" font-size="11" fill="#94A3B8">{int(round(total * (4 - i) / 4))}</text>'
        for i in range(5))
    x_axis = "".join(f'<text x="{x:.1f}" y="{h - 16}" text-anchor="{"start" if i == 0 else "end"}" font-family="{_MONO}" font-size="11" fill="#94A3B8">{escape(label)}</text>'
                     for i, (x, label) in enumerate(x_labels))
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" role="img" aria-label="Star history: {total} stars">\n'
        f'  <title>Star history: {total} stars</title>\n'
        '  <defs><linearGradient id="starFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#F6B13E" stop-opacity="0.45"/><stop offset="1" stop-color="#F6B13E" stop-opacity="0"/></linearGradient></defs>\n'
        f'  <rect width="{w}" height="{h}" rx="16" fill="#0B192E"/>\n'
        f'  <text x="{pad_l}" y="{pad_t - 4}" font-family="{_FONT}" font-size="13" font-weight="700" fill="#F6B13E">STAR HISTORY</text>\n'
        f'  <text x="{w - pad_r}" y="{pad_t - 4}" text-anchor="end" font-family="{_MONO}" font-size="12" fill="#94A3B8">{total} stars</text>\n'
        f'{grid}\n'
        f'  <polygon points="{area}" fill="url(#starFill)"/>\n'
        f'  <polyline points="{line}" fill="none" stroke="#F6B13E" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round"/>\n'
        f'{x_axis}\n</svg>\n'
    )


def render_action_badge(label, value, color, label_color="#0B192E", value_text="#071222"):
    """Render a static for-the-badge style action badge (no upstream data, nothing to fetch)."""
    lw = int(len(label) * 7.6) + 24
    vw = int(len(value) * 7.6) + 24
    total = lw + vw
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{total}" height="28" viewBox="0 0 {total} 28" role="img" aria-label="{escape(label)}: {escape(value)}">\n'
        f'  <title>{escape(label)}: {escape(value)}</title>\n'
        f'  <rect width="{lw}" height="28" rx="4" fill="{label_color}"/><rect x="{lw}" width="{vw}" height="28" rx="4" fill="{color}"/>'
        f'<path d="M{lw} 0h6v28h-6z" fill="{color}"/>\n'
        '  <g text-anchor="middle" dominant-baseline="central" font-family="Verdana,Geneva,DejaVu Sans,sans-serif" font-size="10.5" font-weight="700" letter-spacing="0.6">\n'
        f'    <text x="{lw / 2:.1f}" y="14" fill="#FFFFFF">{escape(label.upper())}</text>\n'
        f'    <text x="{lw + vw / 2:.1f}" y="14" fill="{value_text}">{escape(value.upper())}</text>\n'
        '  </g>\n</svg>\n'
    )


def render_action_badges():
    """Self-hosted replacements for the decorative shields badges on the README."""
    return {
        "badge-coffee.svg": render_action_badge("Buy Me a Coffee", "Support", "#FFDD00"),
        "badge-download-apk.svg": render_action_badge("Download", "Signed APK", "#F6B13E"),
        "badge-morphe.svg": render_action_badge("Add to", "Morphe", "#38BDF8", value_text="#0B192E"),
        "badge-obtainium.svg": render_action_badge("Add to", "Obtainium", "#34D399"),
        "badge-orion.svg": render_action_badge("Orion Store", "Catalog", "#8B5CF6", value_text="#FFFFFF"),
    }


def render_badges(metrics):
    """Self-hosted replacements for every dynamic shields.io badge on the README."""
    status_color = {"passing": "#34D399", "failing": "#EF4444", "running": "#F6B13E"}
    return {
        "badge-release.svg": render_badge_svg("release", metrics["latest_tag"] or "v0.0.0", "#F6B13E"),
        "badge-downloads.svg": render_badge_svg("Downloads", _fmt_compact(metrics["total_downloads"]), "#38BDF8"),
        "badge-stars.svg": render_badge_svg("Stars", f"{int(metrics['stars']):,}", "#F6B13E"),
        "badge-forks.svg": render_badge_svg("Forks", f"{int(metrics['forks']):,}", "#38BDF8"),
        "badge-license.svg": render_badge_svg("license", str(metrics.get("license") or "unknown"), "#F6B13E"),
        "badge-ci.svg": render_badge_svg("CI", str(metrics.get("ci_status") or "unknown"), status_color.get(metrics.get("ci_status"), "#94A3B8")),
        "badge-tests.svg": render_badge_svg("Static test suite", str(metrics.get("tests_status") or "unknown"), status_color.get(metrics.get("tests_status"), "#94A3B8")),
    }


def main(argv=None):
    ap = argparse.ArgumentParser(description="Generate Rambler Bangla live stats SVG card.")
    for f, k in (("--repo", {"default": DEFAULT_REPO}), ("--input-json", {"default": ""}), ("--out-svg", {"default": "docs/stats-card.svg"}), ("--out-json", {"default": "docs/stats.json"}), ("--preserve-timestamp-if-unchanged", {"action": "store_true"})):
        ap.add_argument(f, **k)
    args = ap.parse_args(argv); repo_root = str(Path(__file__).resolve().parent.parent)
    raw_data = json.loads(Path(args.input_json).read_text(encoding="utf-8")) if args.input_json else fetch_raw_github_data(args.repo, token=os.environ.get("GITHUB_TOKEN", ""))
    metrics = aggregate_metrics(raw_data, patch_count=_read_patch_count(repo_root))
    if args.preserve_timestamp_if_unchanged and Path(args.out_json).is_file():
        try:
            prev = json.loads(Path(args.out_json).read_text(encoding="utf-8"))
            if {k: v for k, v in prev.items() if k != "generated_at"} == {k: v for k, v in metrics.items() if k != "generated_at"} and prev.get("generated_at"): metrics["generated_at"] = prev["generated_at"]
        except Exception: pass
    outputs = [(args.out_svg, render_stats_svg(metrics)), (args.out_json, json.dumps(metrics, indent=2) + "\n")]
    badge_dir = Path(args.out_svg).parent
    outputs += [(str(badge_dir / name), content) for name, content in render_badges(metrics).items()]
    outputs += [(str(badge_dir / name), content) for name, content in render_action_badges().items()]
    outputs += [(str(badge_dir / "star-history.svg"), render_star_history_svg(metrics))]
    for out_path, content in outputs:
        p = Path(out_path); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(content, encoding="utf-8", newline="\n")
    print(f"Stats card written: {args.out_svg} (downloads={metrics['total_downloads']}, releases={metrics['published_releases']}, stars={metrics['stars']}, issues={metrics['issues_closed']}/{metrics['issues_total']})"); return 0

if __name__ == "__main__":
    raise SystemExit(main())
