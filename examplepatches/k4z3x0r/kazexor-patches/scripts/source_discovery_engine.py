#!/usr/bin/env python3
"""
KazeXor Patches — Executable Global Source Discovery, Morphe Catalog Extractor & Feature Union Engine.

Pulls live catalog data from https://morphe-patches.software/data/catalog.json (765+ bundles),
combines with independent GitHub/Codeberg/GitLab discovery and local patches-list.json, fetches
live repository metadata (SPDX license, HEAD commit SHA, branch, activity), and emits persistent
machine-readable registries under docs/registries/:
  - app-registry.json
  - provider-registry.json
  - source-inventory.json
  - upstream-tracking.json
  - feature-union.json
  - feature-gap-registry.json
"""
from __future__ import annotations

import argparse
import concurrent.futures
import datetime
import json
import pathlib
import re
import subprocess
import sys
import urllib.parse
import urllib.request
from collections import defaultdict
from typing import Any, Dict, List, Optional, Set, Tuple

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

MORPHE_BASE = "https://morphe-patches.software"
USER_AGENT = "KazeXor-SourceDiscovery/2.1 (+https://github.com/k4z3x0r/kazexor-patches)"
OWN_REPOS = {"k4z3x0r/kazexor-patches"}

PORTFOLIO_APPS: Dict[str, str] = {
    "com.instagram.android": "Instagram",
    "com.discord": "Discord",
    "com.facebook.katana": "Facebook",
    "com.lemon.lvoverseas": "CapCut",
    "com.facebook.orca": "Messenger",
    "com.locket.Locket": "Locket Widget",
    "com.zing.zalo": "Zalo",
    "com.google.android.apps.maps": "Google Maps",
    "com.soundcloud.android": "SoundCloud",
    "com.instagram.barcelona": "Threads",
    "com.netflix.mediaclient": "Netflix",
    "com.spotify.music": "Spotify",
    "com.chess": "Chess.com",
    "com.tinder": "Tinder",
    "com.google.android.apps.photos": "Google Photos",
    # Wave P — 7 New Portfolio Applications
    "com.google.android.inputmethod.latin": "Gboard",
    "com.whatsapp": "WhatsApp",
    "com.google.android.youtube.tv": "YouTube for Android TV",
    "com.google.android.apps.youtube.kids": "YouTube Kids",
    "com.google.android.apps.youtube.unplugged": "YouTube TV",
    "com.google.android.youtube.tvunplugged": "YouTube TV (Android TV)",
    "com.google.android.apps.youtube.vr.oculus": "YouTube VR",
    # Wave U — 14 New Morphe Catalog Applications (22 -> 36 Apps)
    "org.telegram.messenger": "Telegram",
    "com.king.candycrushsaga": "Candy Crush Saga",
    "com.kiloo.subwaysurf": "Subway Surfers",
    "com.zhiliaoapp.musically": "TikTok",
    "com.twitter.android": "Twitter / X",
    "tv.twitch.android.app": "Twitch",
    "jp.naver.line.android": "LINE",
    "com.truecaller": "Truecaller",
    "com.facebook.lite": "Facebook Lite",
    "com.duolingo": "Duolingo",
    "com.intsig.camscanner": "CamScanner",
    "com.netflix.ninja": "Netflix (Android TV)",
    "com.picsart.studio": "PicsArt",
    "com.cloudflare.onedotonedotonedotone": "1.1.1.1",
}

PRIORITY_PACKAGES: Set[str] = {
    "com.instagram.android",
    "com.discord",
    "com.facebook.katana",
    "com.lemon.lvoverseas",
    "com.google.android.inputmethod.latin",
    "com.whatsapp",
    "com.google.android.youtube.tv",
    "com.google.android.apps.youtube.kids",
    "com.google.android.apps.youtube.unplugged",
    "com.google.android.youtube.tvunplugged",
    "com.google.android.apps.youtube.vr.oculus",
    "org.telegram.messenger",
    "com.king.candycrushsaga",
    "com.kiloo.subwaysurf",
    "com.zhiliaoapp.musically",
    "com.twitter.android",
    "tv.twitch.android.app",
    "jp.naver.line.android",
    "com.truecaller",
    "com.facebook.lite",
    "com.duolingo",
    "com.intsig.camscanner",
    "com.netflix.ninja",
    "com.picsart.studio",
    "com.cloudflare.onedotonedotonedotone",
}

# Known self-hosted/external mirrors discovered outside GitHub when repos migrated
KNOWN_EXTERNAL_MIRRORS: Dict[str, Dict[str, str]] = {
    "kvelden9/kveld-extra-morphe-patches": {
        "host": "forgejo",
        "api_base": "https://git.kvkdns.org/api/v1/repos/kveld9/kveld-extra-morphe-patches",
        "html_url": "https://git.kvkdns.org/kveld9/kveld-extra-morphe-patches",
        "raw_base": "https://git.kvkdns.org/kveld9/kveld-extra-morphe-patches/raw/branch",
    },
    "kvelden9/kveld-morphe-patches": {
        "host": "forgejo",
        "api_base": "https://git.kvkdns.org/api/v1/repos/kveld9/kveld-morphe-patches",
        "html_url": "https://git.kvkdns.org/kveld9/kveld-morphe-patches",
        "raw_base": "https://git.kvkdns.org/kveld9/kveld-morphe-patches/raw/branch",
    },
}

# Verified LICENSE files inspected directly where forge API omits SPDX metadata
VERIFIED_LICENSE_OVERRIDES: Dict[str, str] = {
    "kveld9/kveld-extra-morphe-patches": "GPL-3.0",
    "kveld9/kveld-morphe-patches": "GPL-3.0",
}

# Independently discovered public repositories outside the morphe-patches.software catalog JSON
EXTRA_DISCOVERED_REPOS: Dict[str, List[Tuple[str, str, str, str]]] = {
    "com.instagram.android": [
        ("github", "SysAdminDoc/HushGram", "HushGram", "SysAdminDoc"),
        ("github", "SatanMerde/D-moniakPatches", "D-moniakPatches", "SatanMerde"),
    ],
    "com.facebook.katana": [
        ("github", "SysAdminDoc/HushFacebook", "HushFacebook", "SysAdminDoc"),
    ],
    "com.facebook.orca": [
        ("github", "SysAdminDoc/HushMessenger", "HushMessenger", "SysAdminDoc"),
    ],
    "com.instagram.barcelona": [
        ("github", "SysAdminDoc/HushThreads", "HushThreads", "SysAdminDoc"),
    ],
}


def http_get_json(url: str, timeout: int = 20) -> Optional[Any]:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return json.loads(resp.read().decode("utf-8", "replace"))
    except Exception:
        return None


def gh_api_json(endpoint: str) -> Optional[Any]:
    try:
        out = subprocess.check_output(
            ["gh", "api", endpoint],
            stderr=subprocess.DEVNULL,
            timeout=20,
        )
        return json.loads(out.decode("utf-8", "replace"))
    except Exception:
        return None


def normalize_name(s: str) -> str:
    return re.sub(r"[^a-z0-9]+", " ", (s or "").lower()).strip()


def fetch_repo_metadata(source: str, repo_slug: str) -> Dict[str, Any]:
    src = (source or "github").lower()
    slug = (repo_slug or "").strip()
    meta: Dict[str, Any] = {
        "source": src,
        "repo": slug,
        "accessible": False,
        "license": "UNKNOWN",
        "default_branch": "",
        "head_sha": "",
        "pushed_at": "",
        "stars": 0,
        "archived": False,
        "html_url": "",
        "description": "",
    }
    if not slug:
        return meta

    # Check Forgejo/Codeberg mirror fallback for migrated repos
    mirror = KNOWN_EXTERNAL_MIRRORS.get(slug.lower())
    if src == "github":
        meta["html_url"] = f"https://github.com/{slug}"
        info = gh_api_json(f"repos/{slug}")
        if isinstance(info, dict) and info.get("full_name"):
            meta["accessible"] = True
            meta["repo"] = info["full_name"]
            meta["license"] = (info.get("license") or {}).get("spdx_id") or "NONE"
            meta["default_branch"] = info.get("default_branch") or "main"
            meta["pushed_at"] = info.get("pushed_at") or ""
            meta["stars"] = int(info.get("stargazers_count") or 0)
            meta["archived"] = bool(info.get("archived", False))
            meta["description"] = (info.get("description") or "")[:240]
            c = gh_api_json(f"repos/{info['full_name']}/commits/{meta['default_branch']}")
            if isinstance(c, dict) and c.get("sha"):
                meta["head_sha"] = c["sha"]
            return meta
    if src == "codeberg":
        meta["html_url"] = f"https://codeberg.org/{slug}"
        info = http_get_json(f"https://codeberg.org/api/v1/repos/{slug}")
        if isinstance(info, dict) and info.get("full_name"):
            meta["accessible"] = True
            meta["default_branch"] = info.get("default_branch") or "main"
            meta["pushed_at"] = info.get("updated_at") or ""
            meta["stars"] = int(info.get("stars_count") or 0)
            meta["archived"] = bool(info.get("archived", False))
            meta["description"] = (info.get("description") or "")[:240]
            commits = http_get_json(f"https://codeberg.org/api/v1/repos/{slug}/commits?limit=1")
            if isinstance(commits, list) and commits and isinstance(commits[0], dict):
                meta["head_sha"] = commits[0].get("sha") or ""
            override_lic = VERIFIED_LICENSE_OVERRIDES.get(slug.lower())
            if override_lic and meta.get("license") in ("UNKNOWN", "NONE", ""):
                meta["license"] = override_lic
            return meta
    if src == "gitlab":
        meta["html_url"] = f"https://gitlab.com/{slug}"
        enc = urllib.parse.quote(slug, safe="")
        info = http_get_json(f"https://gitlab.com/api/v4/projects/{enc}?license=true")
        if isinstance(info, dict) and info.get("path_with_namespace"):
            meta["accessible"] = True
            meta["default_branch"] = info.get("default_branch") or "main"
            meta["pushed_at"] = info.get("last_activity_at") or ""
            meta["stars"] = int(info.get("star_count") or 0)
            meta["archived"] = bool(info.get("archived", False))
            meta["description"] = (info.get("description") or "")[:240]
            lic = (info.get("license") or {}).get("key") or "NONE"
            meta["license"] = lic.upper() if lic else "NONE"
            commits = http_get_json(f"https://gitlab.com/api/v4/projects/{enc}/repository/commits?per_page=1")
            if isinstance(commits, list) and commits and isinstance(commits[0], dict):
                meta["head_sha"] = commits[0].get("id") or ""
            return meta
    if mirror:
        meta["html_url"] = mirror["html_url"]
        info = http_get_json(mirror["api_base"])
        if isinstance(info, dict) and info.get("full_name"):
            meta["source"] = mirror["host"]
            meta["accessible"] = True
            meta["default_branch"] = info.get("default_branch") or "main"
            meta["pushed_at"] = info.get("updated_at") or ""
            meta["stars"] = int(info.get("stars_count") or 0)
            meta["description"] = (info.get("description") or "")[:240]
            commits = http_get_json(f"{mirror['api_base']}/commits?limit=1")
            if isinstance(commits, list) and commits and isinstance(commits[0], dict):
                meta["head_sha"] = commits[0].get("sha") or ""
    # Apply verified direct-inspection LICENSE overrides where Forgejo/Codeberg omits SPDX field
    override_lic = VERIFIED_LICENSE_OVERRIDES.get(slug.lower()) or VERIFIED_LICENSE_OVERRIDES.get(
        meta.get("repo", "").lower()
    )
    if override_lic and meta.get("license") in ("UNKNOWN", "NONE", ""):
        meta["license"] = override_lic
    return meta


def load_local_patches(root: pathlib.Path) -> Dict[str, List[Dict[str, Any]]]:
    p = root / "patches-list.json"
    by_pkg: Dict[str, List[Dict[str, Any]]] = defaultdict(list)
    if not p.is_file():
        return by_pkg
    raw = json.loads(p.read_text(encoding="utf-8"))
    items = raw.get("patches", raw) if isinstance(raw, dict) else raw
    for patch in items:
        compat = patch.get("compatiblePackages") or {}
        if isinstance(compat, dict):
            pkgs = list(compat.keys())
        elif isinstance(compat, list):
            pkgs = [
                (c.get("packageName") or c.get("name")) if isinstance(c, dict) else str(c)
                for c in compat
            ]
        else:
            pkgs = []
        for pk in pkgs:
            if pk:
                by_pkg[pk].append(patch)
    return by_pkg


def run_discovery(root: pathlib.Path, refresh_catalog: bool, fetch_meta: bool, priority_only: bool) -> Dict[str, Any]:
    now_iso = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    out_dir = root / "docs" / "registries"
    out_dir.mkdir(parents=True, exist_ok=True)
    snap_path = out_dir / "_morphe_catalog_snapshot.json"

    if refresh_catalog or not snap_path.is_file():
        print(f"[discovery] Fetching live {MORPHE_BASE}/data/catalog.json ...", flush=True)
        catalog = http_get_json(f"{MORPHE_BASE}/data/catalog.json", timeout=30)
        if not isinstance(catalog, dict):
            raise RuntimeError("Failed to fetch morphe-patches.software/data/catalog.json")
        snap_path.write_text(json.dumps(catalog, indent=2, ensure_ascii=False), encoding="utf-8")
    else:
        catalog = json.loads(snap_path.read_text(encoding="utf-8"))

    bundles = catalog.get("bundles") or []
    compats = catalog.get("compatibilities") or []
    store = catalog.get("store") or {}
    our_patches = load_local_patches(root)

    # Index compatibilities -> packages + versions (supports both Morphe v2 list-of-dicts AND legacy dict-of-versions!)
    compat_pkgs: Dict[int, List[Tuple[str, List[str]]]] = {}
    for idx, entry in enumerate(compats):
        items: List[Tuple[str, List[str]]] = []
        if isinstance(entry, dict):
            for pk, vers in entry.items():
                if not pk:
                    continue
                vlist = [str(v) for v in vers if v] if isinstance(vers, list) else []
                items.append((str(pk), vlist))
        elif isinstance(entry, list):
            for c in entry:
                if not isinstance(c, dict):
                    continue
                pk = c.get("packageName") or c.get("name") or ""
                if not pk:
                    continue
                vers = []
                for t in c.get("targets") or []:
                    if isinstance(t, dict) and t.get("version"):
                        vers.append(str(t["version"]))
                if not vers and isinstance(c.get("versions"), list):
                    vers = [str(v) for v in c["versions"] if v]
                items.append((pk, vers))
        compat_pkgs[idx] = items

    # Collect per-app providers and patch definitions
    app_providers: Dict[str, Dict[str, Dict[str, Any]]] = {pk: {} for pk in PORTFOLIO_APPS}
    all_relevant_repos: Dict[str, Tuple[str, str]] = {}

    for b in bundles:
        if not isinstance(b, dict):
            continue
        source = str(b.get("source") or "github")
        repo = str(b.get("repo") or "").strip()
        bundle_name = str(b.get("name") or repo)
        author = str(b.get("author") or "")
        patches = b.get("patches") or []

        per_app_hits: Dict[str, List[Dict[str, Any]]] = defaultdict(list)
        per_app_vers: Dict[str, Set[str]] = defaultdict(set)

        for p in patches:
            if not isinstance(p, dict):
                continue
            ck = p.get("compatiblePackagesKey")
            if ck is None:
                ck = p.get("compatibilityKey")
            if ck is None or ck not in compat_pkgs:
                continue
            for pk, vers in compat_pkgs[ck]:
                if pk in PORTFOLIO_APPS:
                    per_app_hits[pk].append({
                        "name": str(p.get("name") or ""),
                        "description": str(p.get("description") or ""),
                        "default": bool(p.get("default", True)),
                        "options": p.get("options") or [],
                        "versions": vers,
                    })
                    for v in vers:
                        per_app_vers[pk].add(v)

        for pk, plist in per_app_hits.items():
            key = f"{source}:{repo}"
            app_providers[pk][key] = {
                "source": source,
                "repo": repo,
                "bundle_name": bundle_name,
                "author": author,
                "is_self": repo.lower() in OWN_REPOS,
                "patch_count": len(plist),
                "versions": sorted(per_app_vers[pk]),
                "patches": plist,
            }
            if repo and repo.lower() not in OWN_REPOS:
                if not priority_only or pk in PRIORITY_PACKAGES:
                    all_relevant_repos[key] = (source, repo)

    # Merge independently discovered public repositories outside morphe-patches.software catalog.json
    for pk, extras in EXTRA_DISCOVERED_REPOS.items():
        if pk not in app_providers:
            continue
        for src, repo_slug, bundle_name, author in extras:
            key = f"{src}:{repo_slug}"
            # Avoid duplicating if Morphe catalog already listed the same repo (case-insensitive)
            existing_keys = {k.lower() for k in app_providers[pk].keys()}
            if key.lower() not in existing_keys:
                app_providers[pk][key] = {
                    "source": src,
                    "repo": repo_slug,
                    "bundle_name": f"{bundle_name} (Independent Discovery)",
                    "author": author,
                    "is_self": False,
                    "patch_count": 0,
                    "versions": [],
                    "patches": [],
                    "discovery_origin": "independent_public_search",
                }
                if not priority_only or pk in PRIORITY_PACKAGES:
                    all_relevant_repos[key] = (src, repo_slug)

    # Fetch live repository metadata concurrently
    repo_meta: Dict[str, Dict[str, Any]] = {}
    if fetch_meta and all_relevant_repos:
        print(f"[discovery] Fetching live repo metadata for {len(all_relevant_repos)} providers ...", flush=True)
        with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
            futs = {
                pool.submit(fetch_repo_metadata, src, slug): key
                for key, (src, slug) in all_relevant_repos.items()
            }
            for fut in concurrent.futures.as_completed(futs):
                key = futs[fut]
                try:
                    repo_meta[key] = fut.result()
                except Exception as exc:
                    repo_meta[key] = {"accessible": False, "error": str(exc)}

    # Build registries
    app_registry: List[Dict[str, Any]] = []
    provider_registry: Dict[str, Any] = {"generated_at": now_iso, "providers": {}}
    source_inventory: Dict[str, Any] = {"generated_at": now_iso, "applications": {}}
    feature_union: Dict[str, Any] = {"generated_at": now_iso, "applications": {}}

    for pk, app_name in PORTFOLIO_APPS.items():
        provs = app_providers[pk]
        ext_provs = [v for v in provs.values() if not v["is_self"]]
        ext_provs.sort(key=lambda x: (-x["patch_count"], x["repo"].lower()))

        # Deduplicate external patches by normalized name for initial feature union
        union_map: Dict[str, Dict[str, Any]] = {}
        total_ext_defs = 0
        for pr in ext_provs:
            key = f"{pr['source']}:{pr['repo']}"
            meta = repo_meta.get(key, {})
            provider_entry = {
                "source": pr["source"],
                "repo": pr["repo"],
                "bundle_name": pr["bundle_name"],
                "author": pr["author"],
                "patch_count": pr["patch_count"],
                "versions": pr["versions"],
                "accessible": meta.get("accessible"),
                "license": meta.get("license", "UNKNOWN"),
                "head_sha": meta.get("head_sha", ""),
                "default_branch": meta.get("default_branch", ""),
                "pushed_at": meta.get("pushed_at", ""),
                "html_url": meta.get("html_url", ""),
            }
            if key not in provider_registry["providers"]:
                provider_registry["providers"][key] = dict(provider_entry)
                provider_registry["providers"][key]["apps"] = []
            provider_registry["providers"][key]["apps"].append({
                "package": pk,
                "app_name": app_name,
                "patch_count": pr["patch_count"],
                "versions": pr["versions"],
            })

            for p in pr["patches"]:
                total_ext_defs += 1
                norm = normalize_name(p["name"])
                if not norm:
                    continue
                if norm not in union_map:
                    union_map[norm] = {
                        "normalized_name": norm,
                        "display_name": p["name"],
                        "description": p["description"],
                        "providers": [],
                        "versions": set(),
                        "options_count": len(p.get("options") or []),
                    }
                union_map[norm]["providers"].append({
                    "repo": pr["repo"],
                    "source": pr["source"],
                    "patch_name": p["name"],
                    "license": meta.get("license", "UNKNOWN"),
                    "head_sha": meta.get("head_sha", ""),
                    "accessible": meta.get("accessible"),
                })
                for v in p.get("versions") or []:
                    union_map[norm]["versions"].add(v)

        union_list = []
        for idx, (norm, item) in enumerate(sorted(union_map.items()), 1):
            union_list.append({
                "feature_id": f"{pk.split('.')[-1].upper()}-EXT-{idx:04d}",
                "package": pk,
                "normalized_name": norm,
                "display_name": item["display_name"],
                "description": item["description"],
                "provider_count": len(item["providers"]),
                "providers": item["providers"],
                "versions": sorted(item["versions"]),
                "options_count": item["options_count"],
            })

        our_cnt = len(our_patches.get(pk, []))
        app_registry.append({
            "package": pk,
            "app_name": app_name,
            "priority": pk in PRIORITY_PACKAGES,
            "kazexor_live_patch_count": our_cnt,
            "morphe_total_collections": len(provs),
            "morphe_external_collections": len(ext_provs),
            "morphe_total_external_patch_defs": total_ext_defs,
            "morphe_unique_external_names": len(union_list),
            "store_meta": store.get(pk) or {},
        })
        source_inventory["applications"][pk] = {
            "app_name": app_name,
            "kazexor_live_patch_count": our_cnt,
            "collections": [
                {
                    "source": pr["source"],
                    "repo": pr["repo"],
                    "bundle_name": pr["bundle_name"],
                    "author": pr["author"],
                    "is_self": pr["is_self"],
                    "patch_count": pr["patch_count"],
                    "versions": pr["versions"],
                    "meta": repo_meta.get(f"{pr['source']}:{pr['repo']}", {}),
                    "patch_names": [p["name"] for p in pr["patches"]],
                }
                for pr in sorted(provs.values(), key=lambda x: (-x["patch_count"], x["repo"].lower()))
            ],
        }
        feature_union["applications"][pk] = {
            "app_name": app_name,
            "kazexor_live_patch_count": our_cnt,
            "unique_external_count": len(union_list),
            "features": union_list,
        }

    (out_dir / "app-registry.json").write_text(
        json.dumps({"generated_at": now_iso, "applications": app_registry}, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )
    (out_dir / "provider-registry.json").write_text(
        json.dumps(provider_registry, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )
    (out_dir / "source-inventory.json").write_text(
        json.dumps(source_inventory, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )
    (out_dir / "feature-union.json").write_text(
        json.dumps(feature_union, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )

    # Emit upstream-tracking.json from live provider metadata
    upstream_rows = []
    for key, pdata in sorted(provider_registry["providers"].items()):
        upstream_rows.append({
            "key": key,
            "source": pdata.get("source"),
            "repo": pdata.get("repo"),
            "bundle_name": pdata.get("bundle_name"),
            "author": pdata.get("author"),
            "license": pdata.get("license", "UNKNOWN"),
            "accessible": pdata.get("accessible"),
            "default_branch": pdata.get("default_branch", ""),
            "head_sha": pdata.get("head_sha", ""),
            "pushed_at": pdata.get("pushed_at", ""),
            "html_url": pdata.get("html_url", ""),
            "apps": pdata.get("apps", []),
        })
    (out_dir / "upstream-tracking.json").write_text(
        json.dumps({"generated_at": now_iso, "total_upstreams": len(upstream_rows), "upstreams": upstream_rows}, indent=2, ensure_ascii=False),
        encoding="utf-8",
    )

    # Mirror docs/FEATURE_GAP_MATRIX.json into docs/registries/feature-gap-registry.json if present
    fgm_path = root / "docs" / "FEATURE_GAP_MATRIX.json"
    if fgm_path.is_file():
        fgm_data = json.loads(fgm_path.read_text(encoding="utf-8"))
        (out_dir / "feature-gap-registry.json").write_text(
            json.dumps({"generated_at": now_iso, "source_file": "docs/FEATURE_GAP_MATRIX.json", **fgm_data}, indent=2, ensure_ascii=False),
            encoding="utf-8",
        )

    print(f"\n=== LIVE {len(app_registry)}-APP MORPHE ECOSYSTEM SUMMARY ===")
    for row in app_registry:
        mark = " [PRIORITY]" if row["priority"] else ""
        print(
            f"  {row['app_name']:14s} ({row['package']:30s}) | XOR={row['kazexor_live_patch_count']:3d} | "
            f"MorpheCollections={row['morphe_total_collections']:2d} (ext={row['morphe_external_collections']:2d}) | "
            f"ExtDefs={row['morphe_total_external_patch_defs']:4d} | UniqueNames={row['morphe_unique_external_names']:3d}{mark}"
        )

    for pk in ("com.instagram.android", "com.discord", "com.facebook.katana", "com.lemon.lvoverseas"):
        inv = source_inventory["applications"][pk]
        print(f"\n--- {inv['app_name']} ({pk}) Collections ({len(inv['collections'])}) ---")
        for c in inv["collections"]:
            m = c.get("meta") or {}
            tag = " [SELF]" if c["is_self"] else f" | lic={m.get('license','?')} | acc={m.get('accessible')} | sha={str(m.get('head_sha',''))[:8]} | push={str(m.get('pushed_at',''))[:10]}"
            print(f"  {c['patch_count']:3d} patches | {c['source']}:{c['repo']} ({c['bundle_name']}) vers={c['versions'][:4]}{tag}")

    return {"generated_at": now_iso, "apps": len(app_registry)}


def main() -> int:
    ap = argparse.ArgumentParser(description="KazeXor Global Source Discovery & Feature Union Engine")
    ap.add_argument("--root", default=".", help="Repository root")
    ap.add_argument("--refresh", action="store_true", help="Force re-download of morphe-patches.software catalog.json")
    ap.add_argument("--no-meta", action="store_true", help="Skip live GitHub/Codeberg/GitLab metadata fetch")
    ap.add_argument("--all-meta", action="store_true", help="Fetch live repo metadata for ALL 15 apps (default: 4 priority apps)")
    args = ap.parse_args()
    run_discovery(
        pathlib.Path(args.root).resolve(),
        refresh_catalog=args.refresh,
        fetch_meta=not args.no_meta,
        priority_only=not args.all_meta,
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
