#!/usr/bin/env python3
"""Generate a zero-dependency, theme-matched live traction SVG card for Rambler Bangla."""
import argparse, datetime, json, os, urllib.request
from pathlib import Path
from xml.sax.saxutils import escape

DEFAULT_REPO, API_BASE = "muhib-karim/Rambler-Bangla", "https://api.github.com"
_FONT = "'Google Sans Text', 'DejaVu Sans', system-ui, -apple-system, 'Segoe UI', sans-serif"
_MONO = "'JetBrains Mono', 'DejaVu Sans Mono', ui-monospace, SFMono-Regular, Menlo, monospace"

def _github_get_json(url, token=""):
    headers = {"Accept": "application/vnd.github+json", "User-Agent": "Rambler-Bangla-Stats-Generator/1.0", "X-GitHub-Api-Version": "2022-11-28"}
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

def fetch_raw_github_data(repo, token=""):
    return {"repo": repo, "repo_info": _github_get_json(f"{API_BASE}/repos/{repo}", token=token),
            "releases": _paginate_github(f"{API_BASE}/repos/{repo}/releases", token=token), "issues": _paginate_github(f"{API_BASE}/repos/{repo}/issues?state=all", token=token)}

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
    }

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
    for out_path, content in ((args.out_svg, render_stats_svg(metrics)), (args.out_json, json.dumps(metrics, indent=2) + "\n")):
        p = Path(out_path); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(content, encoding="utf-8", newline="\n")
    print(f"Stats card written: {args.out_svg} (downloads={metrics['total_downloads']}, releases={metrics['published_releases']}, stars={metrics['stars']}, issues={metrics['issues_closed']}/{metrics['issues_total']})"); return 0

if __name__ == "__main__":
    raise SystemExit(main())
