#!/usr/bin/env python3
"""Generate per-app patch update metadata (app-updates.json) from git history.

Each app tracks the latest Aqua release version in which files affecting that
app actually changed, along with commit notes scoped to that app. In-app patch
update checkers compare against their own entry instead of the global bundle
version so unrelated releases (e.g. CI or other apps) do not trigger popups.
"""

from __future__ import annotations

import argparse
import datetime
import json
import re
import subprocess
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Optional, Sequence, Tuple

SHARED_CONSTANTS_PATH = "patches/src/main/kotlin/app/aqua/patches/shared/Constants.kt"
MAX_NOTES_LINES = 15


@dataclass(frozen=True)
class AppSpec:
    key: str
    package: str
    paths: Tuple[str, ...]
    constants_symbol: Optional[str] = None


APP_SPECS: Tuple[AppSpec, ...] = (
    AppSpec(
        key="zalo",
        package="com.zing.zalo",
        paths=(
            "patches/src/main/kotlin/app/aqua/patches/zalo/",
            "extensions/extension/src/main/java/app/aqua/extension/zalo/",
            "extensions/extension/src/main/java/app/aqua/extension/glass/",
        ),
        constants_symbol="COMPATIBILITY_ZALO",
    ),
    AppSpec(
        key="facebook",
        package="com.facebook.katana",
        paths=(
            "patches/src/main/kotlin/app/aqua/patches/facebook/",
            "extensions/extension/src/main/java/app/aqua/extension/facebook/",
            "extensions/extension/src/main/java/app/aqua/extension/glass/",
        ),
        constants_symbol="COMPATIBILITY_FACEBOOK",
    ),
    AppSpec(
        key="messenger",
        package="com.facebook.orca",
        paths=(
            "patches/src/main/kotlin/app/aqua/patches/messenger/",
            "extensions/extension/src/main/java/app/aqua/extension/messenger/",
            "extensions/extension/src/main/java/app/aqua/extension/glass/",
        ),
        constants_symbol="COMPATIBILITY_MESSENGER",
    ),
    AppSpec(
        key="locket",
        package="com.locket.Locket",
        paths=(
            "patches/src/main/kotlin/app/aqua/patches/locket/",
            "extensions/extension/src/main/java/app/aqua/extension/locket/",
            "extensions/extension/src/main/java/app/aqua/extension/glass/",
        ),
        constants_symbol="COMPATIBILITY_LOCKET",
    ),
    AppSpec(
        key="blockblast",
        package="com.block.juggle",
        paths=("patches/src/main/kotlin/app/aqua/patches/blockblast/",),
        constants_symbol="COMPATIBILITY_BLOCK_BLAST",
    ),
    AppSpec(
        key="gboard",
        package="com.google.android.inputmethod.latin",
        paths=(
            "patches/src/main/kotlin/app/aqua/patches/gboard/",
            "extensions/coloros17/",
        ),
    ),
)


def run_git(args: Sequence[str], check: bool = True) -> str:
    proc = subprocess.run(
        ["git", *args],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        check=False,
    )
    if check and proc.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {proc.stderr.strip()}")
    return proc.stdout


def normalize_version(raw: str) -> str:
    s = raw.strip()
    if s.startswith(("v", "V")):
        s = s[1:]
    return s


def version_sort_key(tag: str) -> Tuple[int, ...]:
    nums = [int(x) for x in re.findall(r"\d+", normalize_version(tag))]
    return tuple(nums)


def extract_compatibility_block(source: str, symbol: str) -> str:
    """Extract the `val <symbol> = Compatibility(...)` block with balanced parens."""
    pattern = re.compile(rf"\bval\s+{re.escape(symbol)}\s*=\s*Compatibility\s*\(")
    match = pattern.search(source)
    if not match:
        return ""
    start = match.start()
    idx = match.end() - 1  # position of opening '('
    depth = 0
    in_string = False
    escape = False
    while idx < len(source):
        ch = source[idx]
        if in_string:
            if escape:
                escape = False
            elif ch == "\\":
                escape = True
            elif ch == '"':
                in_string = False
        else:
            if ch == '"':
                in_string = True
            elif ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
                if depth == 0:
                    return source[start : idx + 1]
        idx += 1
    return source[start:]


def git_show_file(ref: str, path: str) -> Optional[str]:
    proc = subprocess.run(
        ["git", "show", f"{ref}:{path}"],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        check=False,
    )
    if proc.returncode != 0:
        return None
    return proc.stdout


def changed_files_between(old_ref: Optional[str], new_ref: str) -> List[str]:
    if not old_ref:
        out = run_git(["ls-tree", "-r", "--name-only", new_ref])
    else:
        out = run_git(["diff", "--name-only", f"{old_ref}..{new_ref}"])
    return [line.strip() for line in out.splitlines() if line.strip()]


def app_changed(
    spec: AppSpec,
    changed_files: Sequence[str],
    old_constants: Optional[str],
    new_constants: Optional[str],
) -> Tuple[bool, bool]:
    """Return (direct_path_changed, compatibility_changed)."""
    path_hit = any(
        f.startswith(prefix) for f in changed_files for prefix in spec.paths
    )
    compat_hit = False
    if spec.constants_symbol and SHARED_CONSTANTS_PATH in changed_files:
        old_block = extract_compatibility_block(old_constants or "", spec.constants_symbol)
        new_block = extract_compatibility_block(new_constants or "", spec.constants_symbol)
        if old_block != new_block:
            compat_hit = True
    return path_hit, compat_hit


def commit_changed_app(spec: AppSpec, commit_hash: str) -> bool:
    """Return True if a single commit touched the app's own paths or COMPATIBILITY block."""
    files = run_git(
        ["diff-tree", "--no-commit-id", "--name-only", "-r", commit_hash],
        check=False,
    ).splitlines()
    if any(f.startswith(p) for f in files for p in spec.paths):
        return True
    if spec.constants_symbol and SHARED_CONSTANTS_PATH in files:
        old_c = git_show_file(f"{commit_hash}^", SHARED_CONSTANTS_PATH) or ""
        new_c = git_show_file(commit_hash, SHARED_CONSTANTS_PATH) or ""
        return extract_compatibility_block(old_c, spec.constants_symbol) != extract_compatibility_block(
            new_c, spec.constants_symbol
        )
    return False


def collect_app_notes(
    spec: AppSpec,
    old_ref: Optional[str],
    new_ref: str,
    include_constants: bool,
) -> str:
    paths = list(spec.paths)
    if include_constants:
        paths.append(SHARED_CONSTANTS_PATH)
    rev_range = f"{old_ref}..{new_ref}" if old_ref else new_ref
    out = run_git(
        ["log", rev_range, "--no-merges", "--pretty=format:%H\t* %s (%h)", "--", *paths],
        check=False,
    )
    lines: List[str] = []
    for raw in out.splitlines():
        if not raw.strip():
            continue
        commit_hash, _, formatted = raw.partition("\t")
        if not formatted:
            continue
        if include_constants and not commit_changed_app(spec, commit_hash.strip()):
            continue
        lines.append(formatted.strip())
        if len(lines) >= MAX_NOTES_LINES:
            break
    return "\n".join(lines)


PATCHES_ROOT = Path("patches/src/main/kotlin/app/aqua/patches")
EXTENSION_ROOT = Path("extensions/extension/src/main/java/app/aqua/extension")


def _extract_pkg_from_block(block: str, const_map: Dict[str, str]) -> str:
    pkg_m = re.search(r'packageName\s*=\s*(?:"([^"]+)"|(\w+))', block)
    if not pkg_m:
        return ""
    return pkg_m.group(1) or const_map.get(pkg_m.group(2), "")


def discover_app_specs(repo_root: Path = Path(".")) -> Tuple[AppSpec, ...]:
    """Return known APP_SPECS plus any newly added apps found under patches/*/Constants.kt or shared/Constants.kt."""
    specs: List[AppSpec] = list(APP_SPECS)
    seen_keys = {s.key for s in specs}
    seen_pkgs = {s.package for s in specs}

    patches_root = repo_root / PATCHES_ROOT
    ext_root = repo_root / EXTENSION_ROOT

    if patches_root.is_dir():
        for constants_path in sorted(patches_root.glob("*/Constants.kt")):
            key = constants_path.parent.name
            if key == "shared" or key in seen_keys:
                continue
            text = constants_path.read_text(encoding="utf-8")
            const_map = dict(re.findall(r'const\s+val\s+(\w+)\s*=\s*"([^"]+)"', text))
            for block in text.split("Compatibility(")[1:]:
                pkg = _extract_pkg_from_block(block, const_map)
                if not pkg or pkg in seen_pkgs:
                    continue
                paths: List[str] = [f"{PATCHES_ROOT.as_posix()}/{key}/"]
                if (ext_root / key).is_dir():
                    paths.append(f"{EXTENSION_ROOT.as_posix()}/{key}/")
                specs.append(AppSpec(key=key, package=pkg, paths=tuple(paths)))
                seen_keys.add(key)
                seen_pkgs.add(pkg)
                break

    shared_constants = repo_root / SHARED_CONSTANTS_PATH
    if shared_constants.is_file():
        text = shared_constants.read_text(encoding="utf-8")
        const_map = dict(re.findall(r'const\s+val\s+(\w+)\s*=\s*"([^"]+)"', text))
        for match in re.finditer(r'\bval\s+(COMPATIBILITY_(\w+))\s*=\s*Compatibility\s*\(', text):
            symbol = match.group(1)
            raw_key = match.group(2).lower().replace("_", "")
            block = extract_compatibility_block(text, symbol)
            pkg = _extract_pkg_from_block(block, const_map)
            if not pkg or pkg in seen_pkgs:
                continue
            key = raw_key if raw_key not in seen_keys else pkg.split(".")[-1].lower()
            paths = [f"{PATCHES_ROOT.as_posix()}/{key}/"]
            if (ext_root / key).is_dir():
                paths.append(f"{EXTENSION_ROOT.as_posix()}/{key}/")
            specs.append(AppSpec(key=key, package=pkg, paths=tuple(paths), constants_symbol=symbol))
            seen_keys.add(key)
            seen_pkgs.add(pkg)

    return tuple(specs)


def update_manifest(
    existing: Optional[dict],
    version: str,
    old_ref: Optional[str],
    new_ref: str,
    updated_at: Optional[str] = None,
) -> dict:
    norm_version = normalize_version(version)
    timestamp = updated_at
    if timestamp is None:
        timestamp = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")

    changed_files = changed_files_between(old_ref, new_ref)
    old_constants = (
        git_show_file(old_ref, SHARED_CONSTANTS_PATH)
        if old_ref and SHARED_CONSTANTS_PATH in changed_files
        else None
    )
    new_constants = (
        git_show_file(new_ref, SHARED_CONSTANTS_PATH)
        if SHARED_CONSTANTS_PATH in changed_files
        else None
    )

    prev_apps: Dict[str, dict] = {}
    if existing and isinstance(existing.get("apps"), dict):
        prev_apps = dict(existing["apps"])

    specs = discover_app_specs()
    apps_out: Dict[str, dict] = {}
    for spec in specs:
        path_hit, compat_hit = app_changed(spec, changed_files, old_constants, new_constants)
        prev_entry = prev_apps.get(spec.key)
        if path_hit or compat_hit or prev_entry is None:
            notes = collect_app_notes(spec, old_ref, new_ref, include_constants=compat_hit)
            apps_out[spec.key] = {
                "package": spec.package,
                "version": norm_version,
                "notes": notes,
            }
        else:
            apps_out[spec.key] = {
                "package": spec.package,
                "version": normalize_version(str(prev_entry.get("version", norm_version))),
                "notes": str(prev_entry.get("notes", "")),
            }

    timestamp = updated_at or datetime.datetime.now(datetime.timezone.utc).strftime(
        "%Y-%m-%dT%H:%M:%S"
    )
    return {
        "updated_at": timestamp,
        "bundle_version": norm_version,
        "apps": apps_out,
    }


def rebuild_from_tags() -> dict:
    raw_tags = run_git(["tag", "--list", "v*"]).splitlines()
    tags = sorted(
        (t.strip() for t in raw_tags if t.strip()),
        key=version_sort_key,
    )
    if not tags:
        raise RuntimeError("No v* tags found in repository")

    manifest: Optional[dict] = None
    prev_tag: Optional[str] = None
    for tag in tags:
        manifest = update_manifest(
            existing=manifest,
            version=tag,
            old_ref=prev_tag,
            new_ref=tag,
        )
        prev_tag = tag
    assert manifest is not None
    return manifest


def load_json(path: Path) -> Optional[dict]:
    if not path.is_file():
        return None
    with path.open("r", encoding="utf-8") as f:
        return json.load(f)


def write_json(path: Path, data: dict) -> None:
    with path.open("w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", default="app-updates.json", help="Output JSON path")
    parser.add_argument("--rebuild", action="store_true", help="Rebuild from all git v* tags")
    parser.add_argument("--version", default="", help="Release version being published")
    parser.add_argument("--prev-tag", default="", help="Previous release tag to diff against")
    parser.add_argument("--ref", default="HEAD", help="Target git ref (default: HEAD)")
    parser.add_argument("--existing", default="", help="Existing app-updates.json path")
    args = parser.parse_args()

    out_path = Path(args.output)
    if args.rebuild:
        manifest = rebuild_from_tags()
    else:
        if not args.version:
            parser.error("--version is required unless --rebuild is set")
        existing_path = Path(args.existing) if args.existing else out_path
        existing = load_json(existing_path)
        prev_ref = args.prev_tag.strip() or None
        manifest = update_manifest(
            existing=existing,
            version=args.version,
            old_ref=prev_ref,
            new_ref=args.ref,
        )

    write_json(out_path, manifest)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
