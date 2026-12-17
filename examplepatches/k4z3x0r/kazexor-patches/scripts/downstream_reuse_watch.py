#!/usr/bin/env python3
"""
KazeXor Patches — 3-Tier Downstream Code, Feature & GPL-3.0 Attribution Watch.

Detects external repositories, Morphe patch bundles, and diverged forks that reuse
KazeXor Patches source code, flagship patch definitions, or exclusive features, and
audits whether GPL-3.0 Section 7(b)/(c) attribution (`NOTICE` + `k4z3x0r/kazexor-patches`)
is preserved.

Tiers:
  1. Morphe Ecosystem Catalog (`morphe-patches.software/data/catalog.json`) + Direct
     GitHub Forks (`ahead_by` / commit divergence) — uses zero GitHub Search API quota.
  2. Rate-Limit-Safe GitHub Code Search — scans unique KazeXor package/class/engine
     signatures across public repositories with explicit pacing and Retry-After handling.
  3. GPL-3.0 §7(b)/(c) Attribution Audit — checks `NOTICE`, `README.md`,
     `THIRD_PARTY_NOTICES.md`, description, and SPDX license on every flagged repo.

Owner-review only: emits JSON + Markdown reports locally and optionally updates a single
private/owner tracking issue inside `k4z3x0r/kazexor-patches` (`--publish-issue`). Never
files external reports or makes unsupported accusations.
"""
from __future__ import annotations

import argparse
import base64
import datetime
import json
import os
import pathlib
import re
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from typing import Any, Callable, Dict, Iterable, List, Optional, Set, Tuple

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

OWNER_REPO = "k4z3x0r/kazexor-patches"
OWNER_URL = "https://github.com/k4z3x0r/kazexor-patches"
MORPHE_CATALOG_URL = "https://morphe-patches.software/data/catalog.json"
GITHUB_API_BASE = "https://api.github.com"
USER_AGENT = "KazeXor-DownstreamWatch/1.0 (+https://github.com/k4z3x0r/kazexor-patches)"
TRACKING_ISSUE_TITLE = "[Downstream Watch] KazeXor Code & Feature Reuse Report"

ALLOWED_API_HOSTS = {
    "api.github.com",
    "morphe-patches.software",
}

# Known legitimate indexers, registries, and archives that mirror metadata or cite bundles.
DEFAULT_ALLOWLIST_REPOS: Set[str] = {
    "k4z3x0r/kazexor-patches",
    "rushiforai/morphe-archive",
    "nvbangg/awesome-morphe",
    "jman-github/awesome-android-patching",
    "jman-github/patch-bundle-registry",
    "drnx64/fresh-morphe",
}

# Generic patch names common across the Morphe ecosystem — excluded from exact-name alerts.
GENERIC_PATCH_NAMES: Set[str] = {
    "custom app name",
    "custom branding",
    "disable play store auto-updates",
    "disable play store updates",
    "remove ads",
    "amoled",
    "amoled dark theme",
    "change package name",
    "gmscore support",
    "settings",
    "settings menu",
    "side-by-side app clone",
}

# High-signal unique KazeXor code symbols (ordered from highest signal to app-specific).
CODE_SIGNATURES: Tuple[Tuple[str, str], ...] = (
    ("app.zaxor", "core_namespace"),
    ("AuroraRedactor", "shared_aurora"),
    ("AuroraProfileBackup", "shared_aurora"),
    ("ReturnVoidSafety", "core_bytecode"),
    ("LocketPolicyKernel", "locket_kernel"),
    ("ZaloPolicyKernel", "zalo_kernel"),
    ("PhotosPatchKernel", "photos_kernel"),
    ("MapsPatchKernel", "maps_kernel"),
    ("libkxguard", "netflix_native"),
    ("PrismOpticsRenderer", "zalo_optics"),
    ("ZaloVietQrStudio", "zalo_studio"),
    ("PhotosMicroGMddBridge", "photos_mdd"),
    ("MapsWindshieldHudProjector", "maps_apex"),
    ("LocketBurstPhotoboothEngine", "locket_studio"),
    ("LocketGalleryPhotoUploader", "locket_studio"),
    ("JavaAudioCaptureSession", "zalo_audio"),
    ("KAZEXOR_PRISM_AGSL", "zalo_optics"),
    ("ReturnHookSafety", "core_bytecode"),
)

# High-signal exclusive feature phrases that survive casual package/class renaming.
FEATURE_SIGNATURES: Tuple[Tuple[str, str], ...] = (
    ("aurora x0r", "shared_aurora_hub"),
    (".kxprof", "shared_kxprof_backup"),
    (".kxfilm", "locket_film_recipe"),
    (".kxv", "shared_kxv_vault"),
    ("libkxguard", "netflix_kxguard"),
    ("prismglass", "zalo_prismglass"),
    ("cauchy-dispersion agsl", "zalo_prismglass"),
    ("microg-re mdd", "photos_mdd_bridge"),
    ("auto 4k xl", "photos_device_profile"),
    ("windshield hud", "maps_apex_hud"),
    ("tsp 2-opt", "maps_apex_route"),
    ("gnss l5", "maps_apex_gnss"),
    ("laplacian best-shot", "locket_sharpness_ranker"),
    ("cccd anti-fraud", "zalo_cccd_watermark"),
    ("cccd privacy mosaic", "photos_cccd_mosaic"),
    ("vietqr invoice", "zalo_vietqr"),
    ("group bill splitter", "zalo_bill_splitter"),
    ("crash flight recorder", "shared_hook_health"),
    ("dual when on/off", "shared_aurora_cards"),
    ("spatial glass", "shared_aurora_ui"),
    ("kazexor", "brand_marker"),
    ("zaxor", "brand_marker"),
)

STOPWORDS: Set[str] = {
    "a", "an", "and", "or", "the", "to", "for", "of", "in", "on", "with", "by", "from",
    "at", "as", "is", "are", "be", "into", "over", "all", "your", "app", "android",
    "patch", "patches", "mode", "live", "custom", "enable", "disable", "hide", "show",
    "add", "adds", "remove", "removes", "support", "settings", "menu", "features",
    "feature", "studio", "pro", "plus", "opt", "default", "free", "clean", "smart",
}

GPL3_SPDX_IDS: Set[str] = {
    "GPL-3.0",
    "GPL-3.0-only",
    "GPL-3.0-or-later",
}

# Only accept GitHub Code Search hits in actual source, build, manifest, or bundle files
# so extensionless dumps / domain lists (e.g., "06/23/52") never cause false positives.
CODE_SEARCH_EXTENSIONS: Set[str] = {
    ".kt", ".kts", ".java", ".smali", ".c", ".cpp", ".h", ".hpp",
    ".py", ".xml", ".json", ".gradle", ".js", ".ts", ".mjs", ".cjs",
}

SEVERITY_ORDER = {
    "HIGH": 0,
    "MEDIUM": 1,
    "LOW": 2,
    "INFO": 3,
}


def normalize_text(value: str) -> str:
    return re.sub(r"[^a-z0-9.+/-]+", " ", (value or "").lower()).strip()


def tokenize_meaningful(value: str) -> Set[str]:
    raw = re.findall(r"[a-z0-9][a-z0-9._-]{2,}", (value or "").lower())
    return {tok for tok in raw if tok not in STOPWORDS and not tok.isdigit()}


def jaccard_similarity(a: Set[str], b: Set[str]) -> float:
    if not a or not b:
        return 0.0
    inter = len(a & b)
    if inter == 0:
        return 0.0
    return inter / float(len(a | b))


def load_local_fingerprints(root: pathlib.Path) -> Dict[str, Any]:
    """Extract live KazeXor package names, flagship patch names, and description tokens."""
    plist_path = root / "patches-list.json"
    packages: Set[str] = set()
    by_pkg: Dict[str, List[Dict[str, Any]]] = {}
    distinctive_names: Dict[str, Dict[str, str]] = {}

    if plist_path.is_file():
        data = json.loads(plist_path.read_text(encoding="utf-8"))
        patches = data.get("patches", data) if isinstance(data, dict) else data
        for p in patches:
            if not isinstance(p, dict):
                continue
            pname = str(p.get("name") or "").strip()
            pdesc = str(p.get("description") or "").strip()
            if not pname:
                continue
            norm_name = normalize_text(pname)
            tokens = tokenize_meaningful(f"{pname} {pdesc}")
            compat = p.get("compatiblePackages") or []
            pkgs: List[str] = []
            if isinstance(compat, dict):
                pkgs = [str(k) for k in compat.keys() if k]
            elif isinstance(compat, list):
                for item in compat:
                    if isinstance(item, dict):
                        pk = item.get("packageName") or item.get("name")
                        if pk:
                            pkgs.append(str(pk))
                    elif isinstance(item, str) and item:
                        pkgs.append(item)
            for pk in pkgs:
                packages.add(pk)
                by_pkg.setdefault(pk, []).append({
                    "name": pname,
                    "norm_name": norm_name,
                    "description": pdesc,
                    "tokens": tokens,
                })
                if norm_name not in GENERIC_PATCH_NAMES and len(norm_name) >= 8:
                    distinctive_names.setdefault(pk, {})[norm_name] = pname

    return {
        "packages": packages,
        "by_pkg": by_pkg,
        "distinctive_names": distinctive_names,
    }


def resolve_github_token() -> Optional[str]:
    env_tok = (os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN") or "").strip()
    if env_tok:
        return env_tok
    try:
        out = subprocess.check_output(
            ["gh", "auth", "token"],
            stderr=subprocess.DEVNULL,
            timeout=5,
            text=True,
        ).strip()
        return out or None
    except Exception:
        return None


class HttpClient:
    """Strict HTTPS-only stdlib HTTP client with GitHub token auth and rate-limit safety."""

    def __init__(self, github_token: Optional[str] = None, timeout_sec: int = 20) -> None:
        self.github_token = github_token
        self.timeout_sec = timeout_sec
        self.rate_limited = False

    def _validate_url(self, url: str) -> None:
        parsed = urllib.parse.urlparse(url)
        if (parsed.scheme != "https" or parsed.hostname not in ALLOWED_API_HOSTS
                or parsed.username is not None or parsed.password is not None
                or parsed.port not in (None, 443)):
            raise ValueError(f"Blocked disallowed URL host/scheme: {url}")

    def request_json(
        self,
        url: str,
        method: str = "GET",
        payload: Optional[Dict[str, Any]] = None,
        extra_headers: Optional[Dict[str, str]] = None,
    ) -> Tuple[int, Optional[Any], Dict[str, str]]:
        self._validate_url(url)
        github_api = urllib.parse.urlparse(url).hostname == "api.github.com"
        headers: Dict[str, str] = {
            "User-Agent": USER_AGENT,
            "Accept": "application/vnd.github+json" if github_api else "application/json",
        }
        if self.github_token and github_api:
            headers["X-GitHub-Api-Version"] = "2022-11-28"
        if extra_headers:
            if any(k.lower() in {"authorization", "host", "proxy-authorization"} for k in extra_headers):
                raise ValueError("Reserved request header")
            headers.update(extra_headers)

        body_bytes = None
        if payload is not None:
            body_bytes = json.dumps(payload, ensure_ascii=False).encode("utf-8")
            headers["Content-Type"] = "application/json"

        req = urllib.request.Request(url, data=body_bytes, headers=headers, method=method)
        if self.github_token and github_api:
            req.add_unredirected_header("Authorization", f"Bearer {self.github_token}")
        try:
            with urllib.request.urlopen(req, timeout=self.timeout_sec) as resp:
                resp_headers = {k.lower(): v for k, v in resp.headers.items()}
                raw = resp.read().decode("utf-8", errors="replace")
                return resp.status, (json.loads(raw) if raw.strip() else None), resp_headers
        except urllib.error.HTTPError as exc:
            resp_headers = {k.lower(): v for k, v in (exc.headers.items() if exc.headers else [])}
            if exc.code in (403, 429) and (
                resp_headers.get("x-ratelimit-remaining") == "0"
                or "retry-after" in resp_headers
            ):
                self.rate_limited = True
            try:
                raw = exc.read().decode("utf-8", errors="replace")
                parsed = json.loads(raw) if raw.strip() else None
            except Exception:
                parsed = None
            return exc.code, parsed, resp_headers
        except Exception:
            return 0, None, {}


def index_catalog_compatibilities(catalog: Dict[str, Any]) -> Dict[int, List[str]]:
    compat_pkgs: Dict[int, List[str]] = {}
    for idx, entry in enumerate(catalog.get("compatibilities") or []):
        pkgs: List[str] = []
        if isinstance(entry, dict):
            pkgs = [str(k) for k in entry.keys() if k]
        elif isinstance(entry, list):
            for c in entry:
                if isinstance(c, dict):
                    pk = c.get("packageName") or c.get("name")
                    if pk:
                        pkgs.append(str(pk))
        compat_pkgs[idx] = pkgs
    return compat_pkgs


def scan_morphe_catalog(
    catalog: Dict[str, Any],
    fingerprints: Dict[str, Any],
    allowlist: Set[str],
) -> Dict[str, Dict[str, Any]]:
    """Tier 1A: Scan Morphe catalog bundles for KazeXor patch-name or feature reuse."""
    compat_pkgs = index_catalog_compatibilities(catalog)
    our_packages: Set[str] = fingerprints["packages"]
    our_by_pkg: Dict[str, List[Dict[str, Any]]] = fingerprints["by_pkg"]
    distinctive_names: Dict[str, Dict[str, str]] = fingerprints["distinctive_names"]

    findings: Dict[str, Dict[str, Any]] = {}

    for bundle in catalog.get("bundles") or []:
        if not isinstance(bundle, dict):
            continue
        source = str(bundle.get("source") or "github").strip().lower()
        repo = str(bundle.get("repo") or "").strip()
        if not repo or repo.lower() in allowlist:
            continue
        bundle_name = str(bundle.get("name") or repo)
        author = str(bundle.get("author") or "")
        patches = bundle.get("patches") or []

        exact_name_hits: List[Dict[str, Any]] = []
        feature_sig_hits: Set[str] = set()
        feature_sig_samples: List[Dict[str, str]] = []
        desc_overlap_hits: List[Dict[str, Any]] = []
        matched_packages: Set[str] = set()

        for p in patches:
            if not isinstance(p, dict):
                continue
            pname = str(p.get("name") or "").strip()
            pdesc = str(p.get("description") or "").strip()
            if not pname and not pdesc:
                continue

            ck = p.get("compatiblePackagesKey")
            if ck is None:
                ck = p.get("compatibilityKey")
            p_pkgs = compat_pkgs.get(ck, []) if ck is not None else []
            relevant_pkgs = [pk for pk in p_pkgs if pk in our_packages]
            if not relevant_pkgs:
                continue

            norm_name = normalize_text(pname)
            combined_low = f"{pname} {pdesc}".lower()

            # 1. Exact distinctive patch-name match
            for pk in relevant_pkgs:
                if norm_name in distinctive_names.get(pk, {}):
                    matched_packages.add(pk)
                    exact_name_hits.append({
                        "package": pk,
                        "external_patch": pname,
                        "kazexor_patch": distinctive_names[pk][norm_name],
                    })

            # 2. Exclusive KazeXor feature phrase match
            for phrase, category in FEATURE_SIGNATURES:
                if phrase in combined_low:
                    matched_packages.update(relevant_pkgs)
                    key = f"{category}:{phrase}"
                    if key not in feature_sig_hits:
                        feature_sig_hits.add(key)
                        feature_sig_samples.append({
                            "signature": phrase,
                            "category": category,
                            "external_patch": pname,
                        })

            # 3. High description token overlap (catches renamed suites with copied descriptions)
            ext_tokens = tokenize_meaningful(f"{pname} {pdesc}")
            if len(ext_tokens) >= 8:
                for pk in relevant_pkgs:
                    best_score = 0.0
                    best_kz = ""
                    best_shared = 0
                    for kz in our_by_pkg.get(pk, []):
                        shared = len(ext_tokens & kz["tokens"])
                        if shared < 8:
                            continue
                        score = jaccard_similarity(ext_tokens, kz["tokens"])
                        if score > best_score:
                            best_score = score
                            best_kz = kz["name"]
                            best_shared = shared
                    if best_score >= 0.55:
                        matched_packages.add(pk)
                        desc_overlap_hits.append({
                            "package": pk,
                            "external_patch": pname,
                            "kazexor_patch": best_kz,
                            "jaccard": round(best_score, 3),
                            "shared_tokens": best_shared,
                        })

        if exact_name_hits or feature_sig_hits or desc_overlap_hits:
            repo_key = repo.lower()
            entry = findings.setdefault(repo_key, {
                "repo": repo,
                "source": source,
                "bundle_names": [],
                "author": author,
                "matched_packages": [],
                "exact_name_hits": [],
                "feature_signature_hits": [],
                "description_overlap_hits": [],
            })
            if bundle_name not in entry["bundle_names"]:
                entry["bundle_names"].append(bundle_name)
            entry["matched_packages"] = sorted(set(entry["matched_packages"]) | matched_packages)
            entry["exact_name_hits"].extend(exact_name_hits)
            # Deduplicate feature signature samples
            existing_sigs = {(x["category"], x["signature"]) for x in entry["feature_signature_hits"]}
            for sample in feature_sig_samples:
                if (sample["category"], sample["signature"]) not in existing_sigs:
                    entry["feature_signature_hits"].append(sample)
                    existing_sigs.add((sample["category"], sample["signature"]))
            entry["description_overlap_hits"].extend(desc_overlap_hits)

    return findings


def scan_github_forks(
    client: HttpClient,
    owner_repo: str = OWNER_REPO,
    max_pages: int = 5,
) -> List[Dict[str, Any]]:
    """Tier 1B: Inspect all direct GitHub forks and compare divergence against main."""
    forks_out: List[Dict[str, Any]] = []
    for page in range(1, max_pages + 1):
        status, data, _ = client.request_json(
            f"{GITHUB_API_BASE}/repos/{owner_repo}/forks?per_page=100&sort=newest&page={page}"
        )
        if status != 200 or not isinstance(data, list) or not data:
            break
        for f in data:
            full_name = str(f.get("full_name") or "").strip()
            owner_login = str((f.get("owner") or {}).get("login") or "").strip()
            default_branch = str(f.get("default_branch") or "main").strip()
            if not full_name or not owner_login:
                continue

            ahead_by = 0
            behind_by = 0
            compare_status = "unknown"
            recent_commits: List[str] = []
            enc_head = urllib.parse.quote(f"{owner_login}:{default_branch}", safe=":")
            c_status, comp, _ = client.request_json(
                f"{GITHUB_API_BASE}/repos/{owner_repo}/compare/main...{enc_head}"
            )
            if c_status == 200 and isinstance(comp, dict):
                ahead_by = int(comp.get("ahead_by") or 0)
                behind_by = int(comp.get("behind_by") or 0)
                compare_status = str(comp.get("status") or "unknown")
                for cm in (comp.get("commits") or [])[-5:]:
                    msg = str(((cm.get("commit") or {}).get("message") or "")).splitlines()[0][:120]
                    sha = str(cm.get("sha") or "")[:8]
                    recent_commits.append(f"{sha}: {msg}")

            forks_out.append({
                "repo": full_name,
                "html_url": str(f.get("html_url") or f"https://github.com/{full_name}"),
                "default_branch": default_branch,
                "pushed_at": str(f.get("pushed_at") or ""),
                "stars": int(f.get("stargazers_count") or 0),
                "archived": bool(f.get("archived", False)),
                "ahead_by": ahead_by,
                "behind_by": behind_by,
                "compare_status": compare_status,
                "recent_commits": recent_commits,
            })
        if len(data) < 100:
            break
    return forks_out


def scan_github_code_search(
    client: HttpClient,
    allowlist: Set[str],
    max_queries: int = 8,
    delay_sec: float = 7.0,
    sleep_fn: Callable[[float], None] = time.sleep,
) -> Tuple[Dict[str, Dict[str, Any]], Dict[str, Any]]:
    """Tier 2: Rate-limit-safe GitHub Code Search for unique KazeXor code symbols."""
    hits: Dict[str, Dict[str, Any]] = {}
    stats: Dict[str, Any] = {
        "queries_planned": min(max_queries, len(CODE_SIGNATURES)),
        "queries_executed": 0,
        "rate_limited": False,
        "skipped_queries": [],
    }
    if not client.github_token:
        stats["skipped_reason"] = "missing_github_token"
        return hits, stats

    selected = CODE_SIGNATURES[: max(0, max_queries)]
    for idx, (symbol, category) in enumerate(selected):
        if idx > 0 and delay_sec > 0:
            sleep_fn(delay_sec)
        q = urllib.parse.quote(f'"{symbol}" -repo:{OWNER_REPO}', safe="")
        url = f"{GITHUB_API_BASE}/search/code?q={q}&per_page=30"
        status, data, headers = client.request_json(url)
        if status in (403, 429):
            retry_after = int(headers.get("retry-after") or 0)
            if retry_after > 0 and retry_after <= 20:
                sleep_fn(float(retry_after) + 1.0)
                status, data, headers = client.request_json(url)
        if status in (403, 429):
            stats["rate_limited"] = True
            stats["skipped_queries"] = [s for s, _ in selected[idx:]]
            break
        stats["queries_executed"] += 1
        if status != 200 or not isinstance(data, dict):
            continue

        for item in data.get("items") or []:
            repo_obj = item.get("repository") or {}
            repo_name = str(repo_obj.get("full_name") or "").strip()
            path = str(item.get("path") or "").strip()
            if not repo_name or repo_name.lower() in allowlist:
                continue
            ext = pathlib.PurePosixPath(path).suffix.lower()
            if ext not in CODE_SEARCH_EXTENSIONS:
                continue
            key = repo_name.lower()
            entry = hits.setdefault(key, {
                "repo": repo_name,
                "source": "github",
                "code_symbols": [],
                "sample_paths": [],
            })
            sig_label = f"{symbol} ({category})"
            if sig_label not in entry["code_symbols"]:
                entry["code_symbols"].append(sig_label)
            if path and path not in entry["sample_paths"] and len(entry["sample_paths"]) < 10:
                entry["sample_paths"].append(path)

    return hits, stats


def fetch_github_text_file(client: HttpClient, repo: str, path: str) -> Optional[str]:
    status, data, _ = client.request_json(f"{GITHUB_API_BASE}/repos/{repo}/contents/{path}")
    if status != 200 or not isinstance(data, dict):
        return None
    content = data.get("content")
    if isinstance(content, str) and content.strip():
        try:
            return base64.b64decode(content).decode("utf-8", errors="replace")
        except Exception:
            return None
    sha = data.get("sha")
    if isinstance(sha, str) and sha:
        b_status, blob, _ = client.request_json(f"{GITHUB_API_BASE}/repos/{repo}/git/blobs/{sha}")
        if b_status == 200 and isinstance(blob, dict) and isinstance(blob.get("content"), str):
            try:
                return base64.b64decode(blob["content"]).decode("utf-8", errors="replace")
            except Exception:
                return None
    return None


def audit_github_repo_attribution(client: HttpClient, repo: str) -> Dict[str, Any]:
    """Tier 3: Inspect repo metadata, LICENSE, NOTICE, and README for GPL-3.0 §7(b)/(c) credit."""
    audit: Dict[str, Any] = {
        "accessible": False,
        "html_url": f"https://github.com/{repo}",
        "is_fork": False,
        "archived": False,
        "stars": 0,
        "pushed_at": "",
        "license": "UNKNOWN",
        "description": "",
        "has_notice_file": False,
        "notice_credits_kazexor": False,
        "readme_credits_kazexor": False,
        "description_credits_kazexor": False,
        "third_party_credits_kazexor": False,
    }
    status, info, _ = client.request_json(f"{GITHUB_API_BASE}/repos/{repo}")
    if status != 200 or not isinstance(info, dict) or not info.get("full_name"):
        return audit

    audit["accessible"] = True
    audit["html_url"] = str(info.get("html_url") or audit["html_url"])
    audit["is_fork"] = bool(info.get("fork", False))
    audit["archived"] = bool(info.get("archived", False))
    audit["stars"] = int(info.get("stargazers_count") or 0)
    audit["pushed_at"] = str(info.get("pushed_at") or "")
    audit["license"] = str((info.get("license") or {}).get("spdx_id") or "NONE")
    desc = str(info.get("description") or "")
    audit["description"] = desc[:240]
    audit["description_credits_kazexor"] = _text_credits_kazexor(desc)

    notice_txt = fetch_github_text_file(client, repo, "NOTICE")
    if notice_txt is not None:
        audit["has_notice_file"] = True
        audit["notice_credits_kazexor"] = _text_credits_kazexor(notice_txt)

    readme_txt = fetch_github_text_file(client, repo, "README.md")
    if readme_txt is not None:
        audit["readme_credits_kazexor"] = _text_credits_kazexor(readme_txt)

    tp_txt = fetch_github_text_file(client, repo, "THIRD_PARTY_NOTICES.md")
    if tp_txt is not None:
        audit["third_party_credits_kazexor"] = _text_credits_kazexor(tp_txt)

    return audit


def _text_credits_kazexor(text: str) -> bool:
    low = (text or "").lower()
    return (
        "k4z3x0r/kazexor-patches" in low
        or "kazexor-patches" in low
        or "kazexor patches" in low
    )


def classify_candidate(
    catalog_hit: Optional[Dict[str, Any]],
    code_hit: Optional[Dict[str, Any]],
    fork_info: Optional[Dict[str, Any]],
    attribution: Optional[Dict[str, Any]],
) -> Tuple[str, str, str]:
    """Return deterministic (status, severity, rationale) from objective evidence."""
    has_code = bool(code_hit and code_hit.get("code_symbols"))
    exact_names = len((catalog_hit or {}).get("exact_name_hits") or [])
    feat_sigs = len((catalog_hit or {}).get("feature_signature_hits") or [])
    desc_overlaps = len((catalog_hit or {}).get("description_overlap_hits") or [])
    is_fork = bool(fork_info) or bool((attribution or {}).get("is_fork"))
    ahead_by = int((fork_info or {}).get("ahead_by") or 0)

    if is_fork and ahead_by == 0 and not has_code and exact_names == 0 and feat_sigs == 0 and desc_overlaps == 0:
        return (
            "MIRROR_FORK_SYNC",
            "INFO",
            "Unmodified GitHub fork (ahead_by=0); no independent divergence detected.",
        )

    att = attribution or {}
    any_credit = bool(
        att.get("notice_credits_kazexor")
        or att.get("readme_credits_kazexor")
        or att.get("description_credits_kazexor")
        or att.get("third_party_credits_kazexor")
    )
    has_notice = bool(att.get("has_notice_file") and att.get("notice_credits_kazexor"))
    gpl3_ok = str(att.get("license") or "") in GPL3_SPDX_IDS

    strong_reuse = has_code or exact_names >= 2 or desc_overlaps >= 1 or (is_fork and ahead_by > 0)

    if strong_reuse:
        if not att.get("accessible"):
            return (
                "NEEDS_MANUAL_REVIEW",
                "MEDIUM",
                "Code/catalog/fork signal detected, but repository metadata could not be audited via GitHub REST API.",
            )
        if not any_credit:
            if is_fork or has_code:
                return (
                    "STRIPPED_NOTICE",
                    "HIGH",
                    "Direct code/fork reuse detected with zero attribution to k4z3x0r/kazexor-patches and missing/stripped NOTICE.",
                )
            return (
                "UNATTRIBUTED_REUSE",
                "HIGH",
                "Strong patch/description reuse detected in Morphe catalog with zero attribution to k4z3x0r/kazexor-patches.",
            )
        if has_notice and gpl3_ok:
            return (
                "ATTRIBUTION_INTACT",
                "INFO",
                "Attribution to k4z3x0r/kazexor-patches, NOTICE file, and GPL-3.0 license are all preserved.",
            )
        missing_parts: List[str] = []
        if not has_notice:
            missing_parts.append("NOTICE file crediting k4z3x0r/kazexor-patches")
        if not gpl3_ok:
            missing_parts.append(f"GPL-3.0 license (found: {att.get('license', 'NONE')})")
        return (
            "PARTIAL_ATTRIBUTION",
            "MEDIUM",
            "Credits k4z3x0r/kazexor-patches, but missing: " + ", ".join(missing_parts) + ".",
        )

    # Weak/single signal from catalog feature keywords or single exact patch name
    if any_credit and has_notice:
        return (
            "ATTRIBUTION_INTACT",
            "INFO",
            "Feature overlap with intact NOTICE attribution to k4z3x0r/kazexor-patches.",
        )
    return (
        "FEATURE_OVERLAP_REVIEW",
        "LOW",
        "Possible feature-level overlap detected in Morphe catalog; review manually before drawing conclusions.",
    )


def build_markdown_report(report: Dict[str, Any]) -> str:
    summary = report["summary"]
    lines: List[str] = [
        "# KazeXor Downstream Code & Feature Reuse Report",
        "",
        f"- **Generated (UTC):** `{report['generated_at']}`",
        f"- **Target Repo:** [`{OWNER_REPO}`]({OWNER_URL})",
        f"- **Tracked Local Packages:** `{len(report['tracked_packages'])}` (`{', '.join(report['tracked_packages'])}`)",
        f"- **Morphe Catalog Bundles Scanned:** `{summary['catalog_bundles_scanned']}`",
        f"- **Direct GitHub Forks Checked:** `{summary['forks_checked']}` (`{summary['forks_diverged']}` diverged)",
        f"- **GitHub Code Search Queries Executed:** `{summary['code_search_queries_executed']}`"
        + (" *(rate-limited early)*" if summary.get("code_search_rate_limited") else ""),
        f"- **Findings:** `HIGH={summary['high']}` · `MEDIUM={summary['medium']}` · `LOW={summary['low']}` · `INFO={summary['info']}`",
        "",
    ]

    findings = report.get("findings") or []
    actionable = [f for f in findings if f["severity"] in ("HIGH", "MEDIUM", "LOW")]
    informational = [f for f in findings if f["severity"] == "INFO"]

    if actionable:
        lines.extend([
            "## Actionable & Review Findings",
            "",
            "| Severity | Status | Repository | Signals | Attribution |",
            "| :--- | :--- | :--- | :--- | :--- |",
        ])
        for f in actionable:
            sig_parts: List[str] = []
            if f.get("code_symbols"):
                sig_parts.append(f"Code: `{len(f['code_symbols'])}` ({', '.join(f['code_symbols'][:3])})")
            if f.get("exact_name_hits"):
                sig_parts.append(f"Exact patches: `{len(f['exact_name_hits'])}`")
            if f.get("description_overlap_hits"):
                sig_parts.append(f"Desc overlap: `{len(f['description_overlap_hits'])}`")
            if f.get("feature_signature_hits"):
                sigs = [x["signature"] for x in f["feature_signature_hits"][:3]]
                sig_parts.append(f"Features: `{', '.join(sigs)}`")
            if f.get("fork_ahead_by"):
                sig_parts.append(f"Fork `+{f['fork_ahead_by']}` commits")
            att = f.get("attribution") or {}
            att_summary = (
                f"NOTICE={'OK' if att.get('notice_credits_kazexor') else 'NO'}, "
                f"README={'OK' if att.get('readme_credits_kazexor') else 'NO'}, "
                f"Lic=`{att.get('license', 'N/A')}`"
            )
            url = f.get("html_url") or f"https://github.com/{f['repo']}"
            lines.append(
                f"| **{f['severity']}** | `{f['status']}` | [`{f['repo']}`]({url}) | "
                f"{'; '.join(sig_parts) or '—'} | {att_summary} |"
            )
        lines.append("")
    else:
        lines.extend([
            "## Actionable & Review Findings",
            "",
            "No unattributed reuse, stripped `NOTICE`, or suspicious feature overlap detected in this scan.",
            "",
        ])

    if informational:
        lines.extend([
            "## Informational (Attribution Intact & Mirror Forks)",
            "",
            "| Status | Repository | Details |",
            "| :--- | :--- | :--- |",
        ])
        for f in informational:
            url = f.get("html_url") or f"https://github.com/{f['repo']}"
            lines.append(f"| `{f['status']}` | [`{f['repo']}`]({url}) | {f['rationale']} |")
        lines.append("")

    lines.append(
        "> *Automated owner-review report only. Verify code diffs manually before contacting maintainers.*"
    )
    return "\n".join(lines) + "\n"


def publish_owner_tracking_issue(client: HttpClient, owner_repo: str, markdown_body: str) -> Dict[str, Any]:
    """Create or update a single owner-review tracking issue inside k4z3x0r/kazexor-patches."""
    if not client.github_token:
        return {"published": False, "reason": "missing_github_token"}
    status, issues, _ = client.request_json(
        f"{GITHUB_API_BASE}/repos/{owner_repo}/issues?state=open&per_page=50"
    )
    existing_num: Optional[int] = None
    if status == 200 and isinstance(issues, list):
        for iss in issues:
            if isinstance(iss, dict) and not iss.get("pull_request") and iss.get("title") == TRACKING_ISSUE_TITLE:
                existing_num = int(iss["number"])
                break
    if existing_num is not None:
        u_status, updated, _ = client.request_json(
            f"{GITHUB_API_BASE}/repos/{owner_repo}/issues/{existing_num}",
            method="PATCH",
            payload={"body": markdown_body},
        )
        return {
            "published": u_status == 200,
            "action": "updated",
            "issue_number": existing_num,
            "html_url": (updated or {}).get("html_url", ""),
        }
    c_status, created, _ = client.request_json(
        f"{GITHUB_API_BASE}/repos/{owner_repo}/issues",
        method="POST",
        payload={"title": TRACKING_ISSUE_TITLE, "body": markdown_body},
    )
    return {
        "published": c_status == 201,
        "action": "created",
        "issue_number": (created or {}).get("number"),
        "html_url": (created or {}).get("html_url", ""),
    }


def run_watch(
    root: pathlib.Path,
    client: HttpClient,
    allowlist: Set[str],
    skip_catalog: bool = False,
    skip_forks: bool = False,
    enable_code_search: bool = True,
    max_search_queries: int = 8,
    search_delay_sec: float = 7.0,
    catalog_snapshot: Optional[Dict[str, Any]] = None,
    sleep_fn: Callable[[float], None] = time.sleep,
) -> Dict[str, Any]:
    now_iso = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    fingerprints = load_local_fingerprints(root)

    # Tier 1A: Morphe catalog
    catalog_hits: Dict[str, Dict[str, Any]] = {}
    catalog_bundles_scanned = 0
    if not skip_catalog:
        cat_data = catalog_snapshot
        if cat_data is None:
            c_status, fetched, _ = client.request_json(MORPHE_CATALOG_URL)
            if c_status == 200 and isinstance(fetched, dict):
                cat_data = fetched
        if isinstance(cat_data, dict):
            catalog_bundles_scanned = len(cat_data.get("bundles") or [])
            catalog_hits = scan_morphe_catalog(cat_data, fingerprints, allowlist)

    # Tier 1B: Direct GitHub forks
    forks_list: List[Dict[str, Any]] = []
    forks_by_key: Dict[str, Dict[str, Any]] = {}
    if not skip_forks:
        forks_list = scan_github_forks(client, OWNER_REPO)
        for fk in forks_list:
            rk = fk["repo"].lower()
            if rk not in allowlist:
                forks_by_key[rk] = fk

    # Tier 2: Rate-limit-safe GitHub Code Search
    code_hits: Dict[str, Dict[str, Any]] = {}
    code_stats: Dict[str, Any] = {
        "queries_planned": 0,
        "queries_executed": 0,
        "rate_limited": False,
        "skipped_queries": [],
    }
    if enable_code_search:
        code_hits, code_stats = scan_github_code_search(
            client,
            allowlist=allowlist,
            max_queries=max_search_queries,
            delay_sec=search_delay_sec,
            sleep_fn=sleep_fn,
        )

    # Merge all candidate repositories
    all_keys = sorted(set(catalog_hits.keys()) | set(code_hits.keys()) | set(forks_by_key.keys()))
    findings: List[Dict[str, Any]] = []

    for key in all_keys:
        cat = catalog_hits.get(key)
        code = code_hits.get(key)
        fork = forks_by_key.get(key)

        repo_name = (
            (code or {}).get("repo")
            or (cat or {}).get("repo")
            or (fork or {}).get("repo")
            or key
        )
        source = (code or {}).get("source") or (cat or {}).get("source") or "github"

        # Tier 3: Attribution audit for GitHub repos (skip pure unmodified mirror forks to save API calls)
        needs_audit = (
            source == "github"
            and (
                bool(code)
                or bool(cat)
                or (fork is not None and int(fork.get("ahead_by") or 0) > 0)
            )
        )
        attribution = audit_github_repo_attribution(client, repo_name) if needs_audit else None
        status, severity, rationale = classify_candidate(cat, code, fork, attribution)

        if source == "github":
            html_url = (attribution or {}).get("html_url") or (fork or {}).get("html_url") or f"https://github.com/{repo_name}"
        elif source == "codeberg":
            html_url = f"https://codeberg.org/{repo_name}"
        elif source == "gitlab":
            html_url = f"https://gitlab.com/{repo_name}"
        else:
            html_url = f"https://github.com/{repo_name}"

        findings.append({
            "repo": repo_name,
            "source": source,
            "html_url": html_url,
            "status": status,
            "severity": severity,
            "rationale": rationale,
            "bundle_names": (cat or {}).get("bundle_names") or [],
            "matched_packages": (cat or {}).get("matched_packages") or [],
            "exact_name_hits": (cat or {}).get("exact_name_hits") or [],
            "feature_signature_hits": (cat or {}).get("feature_signature_hits") or [],
            "description_overlap_hits": (cat or {}).get("description_overlap_hits") or [],
            "code_symbols": (code or {}).get("code_symbols") or [],
            "sample_paths": (code or {}).get("sample_paths") or [],
            "fork_ahead_by": int((fork or {}).get("ahead_by") or 0) if fork else 0,
            "fork_behind_by": int((fork or {}).get("behind_by") or 0) if fork else 0,
            "fork_recent_commits": (fork or {}).get("recent_commits") or [],
            "attribution": attribution,
        })

    findings.sort(key=lambda x: (SEVERITY_ORDER.get(x["severity"], 9), x["repo"].lower()))

    sev_counts = {"HIGH": 0, "MEDIUM": 0, "LOW": 0, "INFO": 0}
    for f in findings:
        sev_counts[f["severity"]] = sev_counts.get(f["severity"], 0) + 1

    return {
        "schema_version": "1.0.0",
        "generated_at": now_iso,
        "owner_repo": OWNER_REPO,
        "tracked_packages": sorted(fingerprints["packages"]),
        "summary": {
            "catalog_bundles_scanned": catalog_bundles_scanned,
            "forks_checked": len(forks_list),
            "forks_diverged": sum(1 for fk in forks_list if int(fk.get("ahead_by") or 0) > 0),
            "code_search_queries_executed": code_stats.get("queries_executed", 0),
            "code_search_rate_limited": bool(code_stats.get("rate_limited", False)),
            "total_candidates": len(findings),
            "high": sev_counts["HIGH"],
            "medium": sev_counts["MEDIUM"],
            "low": sev_counts["LOW"],
            "info": sev_counts["INFO"],
        },
        "code_search_stats": code_stats,
        "findings": findings,
    }


def main(argv: Optional[List[str]] = None) -> int:
    ap = argparse.ArgumentParser(
        description="KazeXor 3-Tier Downstream Code, Feature & GPL-3.0 Attribution Watch"
    )
    ap.add_argument("--root", default=".", help="Repository root containing patches-list.json")
    ap.add_argument("--json-out", default="", help="Optional path to save JSON report")
    ap.add_argument("--md-out", default="", help="Optional path to save Markdown report")
    ap.add_argument("--skip-catalog", action="store_true", help="Skip Morphe catalog scan")
    ap.add_argument("--skip-forks", action="store_true", help="Skip GitHub fork divergence scan")
    ap.add_argument("--skip-code-search", action="store_true", help="Skip GitHub Code Search tier")
    ap.add_argument("--max-search-queries", type=int, default=8, help="Max code-search queries (default: 8)")
    ap.add_argument("--search-delay-sec", type=float, default=7.0, help="Delay between code-search queries (default: 7.0s)")
    ap.add_argument("--timeout-sec", type=int, default=20, help="HTTP request timeout seconds")
    ap.add_argument("--allowlist", action="append", default=[], help="Extra owner/repo to ignore (repeatable)")
    ap.add_argument("--publish-issue", action="store_true", help="Create/update owner-review issue in k4z3x0r/kazexor-patches")
    ap.add_argument("--fail-on-high", action="store_true", help="Exit 1 if any HIGH severity finding is detected")
    args = ap.parse_args(argv)

    allowlist = {r.lower() for r in DEFAULT_ALLOWLIST_REPOS} | {r.strip().lower() for r in args.allowlist if r.strip()}
    token = resolve_github_token()
    client = HttpClient(github_token=token, timeout_sec=args.timeout_sec)

    report = run_watch(
        root=pathlib.Path(args.root).resolve(),
        client=client,
        allowlist=allowlist,
        skip_catalog=args.skip_catalog,
        skip_forks=args.skip_forks,
        enable_code_search=not args.skip_code_search,
        max_search_queries=args.max_search_queries,
        search_delay_sec=args.search_delay_sec,
    )
    md = build_markdown_report(report)

    if args.json_out:
        jp = pathlib.Path(args.json_out)
        jp.parent.mkdir(parents=True, exist_ok=True)
        jp.write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")
    if args.md_out:
        mp = pathlib.Path(args.md_out)
        mp.parent.mkdir(parents=True, exist_ok=True)
        mp.write_text(md, encoding="utf-8")

    s = report["summary"]
    print(
        f"[DOWNSTREAM WATCH] bundles={s['catalog_bundles_scanned']} forks={s['forks_checked']} "
        f"(diverged={s['forks_diverged']}) code_queries={s['code_search_queries_executed']} "
        f"HIGH={s['high']} MEDIUM={s['medium']} LOW={s['low']} INFO={s['info']}"
    )
    for f in report["findings"]:
        if f["severity"] in ("HIGH", "MEDIUM", "LOW"):
            print(f"  [{f['severity']}] {f['status']} | {f['repo']} | {f['rationale']}")

    if args.publish_issue:
        pub = publish_owner_tracking_issue(client, OWNER_REPO, md)
        print(f"[DOWNSTREAM WATCH] issue_publish={pub}")

    if args.fail_on_high and s["high"] > 0:
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
