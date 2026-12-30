"""Cloud verification for apps whose developer publishes the APK themselves (GitHub releases).

    python -m maintenance.verify_public prepare --constants-list C1[,C2] --version V --asset-url U [--asset-digest ..]
                                                --work D --out F
    (build the bundle: ./gradlew :patches:buildAndroid)
    python -m maintenance.verify_public apply --work D --out F --cli JAR --bundle MPP

prepare: download the developer's APK, check its digest (when GitHub publishes one), the signing certificate
against the Compatibility's pins, package / versionName / arm64-v8a with aapt2, then point the constant's single
AppTarget at the new version in the checkout (never committed). apply: Morphe CLI without -f, --exclusive with
every patch for the package, --validate (each fingerprint match must be unique), --result-file as the only
authority. The APK stays in the work directory and is never uploaded.

Evidence: `applied` (and `matcher` uniqueness through --validate) at most. Smoke tests, bytecode comparison,
semantic review and runtime are NOT_RUN here; they belong to the local verification.
"""
import argparse
import glob
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

if __package__ in (None, ""):
    sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
    __package__ = "maintenance"

from . import classify as C  # noqa: E402
from .targets import CONSTANTS, matching_paren, parse_constants, strip_comments  # noqa: E402
from .versions import version_key  # noqa: E402

MAX_APK_BYTES = 700 * 1024 * 1024
NOT_RUN = {"smoke_test": "NOT_RUN", "bytecode_compared": "NOT_RUN", "semantic": "NOT_RUN", "runtime": "NOT_RUN"}


def _now():
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def build_tool(name):
    roots = [os.environ.get("ANDROID_HOME"), os.environ.get("ANDROID_SDK_ROOT")]
    found = []
    for root in filter(None, roots):
        for suffix in ("", ".bat", ".exe"):  # Linux runners use the plain name; Windows has .bat/.exe
            found += glob.glob(os.path.join(root, "build-tools", "*", name + suffix))
    if not found:
        raise FileNotFoundError(f"{name} not found under ANDROID_HOME/build-tools")
    return sorted(found, key=lambda p: [int(x) if x.isdigit() else 0 for x in re.split(r"[.\-]", Path(p).parent.name)])[-1]


def download(url, dst, expected_digest=None, opener=urllib.request.urlopen):
    h = hashlib.sha256()
    size = 0
    req = urllib.request.Request(url, headers={"User-Agent": "heval-morphe-maintenance/1"})
    with opener(req, timeout=120) as resp, open(dst, "wb") as f:
        while True:
            chunk = resp.read(1 << 20)
            if not chunk:
                break
            size += len(chunk)
            if size > MAX_APK_BYTES:
                raise ValueError("APK larger than the download limit")
            h.update(chunk)
            f.write(chunk)
    digest = h.hexdigest()
    if expected_digest and expected_digest.lower().removeprefix("sha256:") != digest:
        raise ValueError(f"asset digest mismatch: published {expected_digest}, downloaded sha256:{digest}")
    return digest, size


def signer_certs(apk, run=subprocess.run):
    out = run([build_tool("apksigner"), "verify", "--print-certs", "--max-sdk-version", "36", str(apk)],
              capture_output=True, text=True, timeout=300)
    if out.returncode != 0:
        raise ValueError("apksigner: " + (out.stderr or out.stdout).strip()[:200])
    return sorted(set(re.findall(r"(?m)^(?!Source Stamp).*certificate SHA-256 digest: ([0-9a-f]{64})", out.stdout)))


def badging(apk, run=subprocess.run):
    out = run([build_tool("aapt2"), "dump", "badging", str(apk)], capture_output=True, text=True, timeout=300)
    if out.returncode != 0:
        raise ValueError("aapt2: " + (out.stderr or out.stdout).strip()[:200])
    return parse_badging(out.stdout)


def parse_badging(text):
    m = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'", text)
    abis = re.search(r"native-code: (.*)", text)
    return {"package": m.group(1) if m else None, "versionCode": int(m.group(2)) if m else None,
            "versionName": m.group(3) if m else None,
            "abis": re.findall(r"'([^']+)'", abis.group(1)) if abis else []}


def bump_constants(text, constant, version, code):
    """Point the constant's only AppTarget at version/code. Returns the new text; refuses when the entry does not
    have exactly one AppTarget (the newest-verified convention) or uses per-ABI versionCodes."""
    clean = strip_comments(text)
    m = re.search(r"\bval\s+" + re.escape(constant) + r"\s*=\s*Compatibility\s*\(", clean)
    if not m:
        raise ValueError(f"{constant} not found")
    end = matching_paren(clean, m.end() - 1)
    starts = [a.end() for a in re.finditer(r"\bAppTarget\s*\(", clean[m.end():end])]
    if len(starts) != 1:
        raise ValueError(f"{constant} has {len(starts)} AppTargets; expected exactly one")
    a_open = m.end() + starts[0] - 1
    a_close = matching_paren(clean, a_open)
    body, cbody = text[a_open:a_close], clean[a_open:a_close]  # strip_comments keeps offsets
    if "versionCodes" in cbody:
        raise ValueError(f"{constant} uses per-ABI versionCodes; not bumped automatically")
    # Match on the comment-free text so a comment that mentions `version = "..."` is never rewritten.
    edits = []
    mv = list(re.finditer(r'\bversion\s*=\s*("[^"]*")', cbody))
    if len(mv) != 1:
        raise ValueError(f"{constant}: could not rewrite the AppTarget")
    edits.append((mv[0].start(1), mv[0].end(1), f'"{version}"'))
    mc = list(re.finditer(r"\bversionCode\s*=\s*(\d[\d_]*L?)", cbody))
    if len(mc) > 1:
        raise ValueError(f"{constant}: could not rewrite the AppTarget")
    if mc and code is not None:  # a target that pins only the version keeps doing so
        edits.append((mc[0].start(1), mc[0].end(1), str(code)))
    for start, stop, value in sorted(edits, reverse=True):
        body = body[:start] + value + body[stop:]
    return text[:a_open] + body + text[a_close:]


def result(constants, version, status, reason=None, **extra):
    evidence = {"matcher": "NOT_RUN", "applied": "NOT_RUN", **NOT_RUN}
    evidence.update(extra.pop("evidence", {}))
    return {"constants": list(constants), "version": version, "status": status, "reason": reason,
            "evidence": evidence, "at": _now(), **extra}


def prepare(args, run=subprocess.run, opener=urllib.request.urlopen):
    work = Path(args.work)
    work.mkdir(parents=True, exist_ok=True)
    constants_path = Path(args.constants)
    wanted = [c for c in args.constants_list.split(",") if c]
    by_constant = {e["constant"]: e for e in parse_constants(constants_path)}
    entries = [by_constant.get(c) for c in wanted]
    if not wanted or None in entries or len({e["package"] for e in entries}) != 1:
        return result(wanted, args.version, C.INCOMPLETE, "constants missing or not one package")
    package = entries[0]["package"]
    apk = work / "input.apk"
    try:
        digest, size = download(args.asset_url, apk, args.asset_digest, opener=opener)
    except (OSError, ValueError) as e:
        kind = C.SIGNER_MISMATCH if "digest mismatch" in str(e) else C.ACQUISITION_UNAVAILABLE
        return result(wanted, args.version, kind, str(e)[:300])
    base = {"sha256": digest, "size": size, "source": args.asset_url}
    try:
        certs = signer_certs(apk, run=run)
        info = badging(apk, run=run)
    except (OSError, ValueError) as e:
        return result(wanted, args.version, C.INCOMPLETE, str(e)[:300], apk=base)
    pins = set().union(*(e["signers"] for e in entries))
    signer = {"certs": certs, "pinned": sorted(pins), "matches": bool(pins) and bool(set(certs) & pins)}
    if not pins:
        return result(wanted, args.version, C.INCOMPLETE, "no signer pin in Constants.kt", apk=base, signer=signer)
    if not signer["matches"]:
        return result(wanted, args.version, C.SIGNER_MISMATCH, "APK signed by an unpinned certificate",
                      apk=base, signer=signer)
    # Names may carry a suffix the release tag lacks (FairEmail "1.2344a" for tag 1.2344): compare numerically.
    if info["package"] != package or version_key(info["versionName"]) != version_key(args.version):
        return result(wanted, args.version, C.INCOMPLETE,
                      f"APK is {info['package']} {info['versionName']}, expected {package} {args.version}",
                      apk=base, signer=signer, badging=info)
    if info["abis"] and "arm64-v8a" not in info["abis"]:
        return result(wanted, args.version, C.WRONG_ABI_OR_SPLITS, f"native code only for {info['abis']}",
                      apk=base, signer=signer, badging=info)
    try:
        with open(constants_path, encoding="utf-8", newline="") as f:  # keep the file's line endings
            text = f.read()
        for constant in wanted:
            text = bump_constants(text, constant, args.version, info["versionCode"])
        with open(constants_path, "w", encoding="utf-8", newline="") as f:
            f.write(text)
    except ValueError as e:
        return result(wanted, args.version, C.INCOMPLETE, str(e), apk=base, signer=signer, badging=info)
    return result(wanted, args.version, C.ACQUIRED_VERIFIED, None, apk=base, signer=signer, badging=info,
                  versionCode=info["versionCode"], package=package, apk_path=str(apk))


def patch_names(package, patches_list):
    """The package's patches that can run without the user, and those left out (needs_the_user)."""
    doc = json.loads(Path(patches_list).read_text(encoding="utf-8"))
    patches = [p for p in doc.get("patches", [])
               if any((cp or {}).get("packageName") == package for cp in (p.get("compatiblePackages") or []))]
    return (sorted(p["name"] for p in patches if not needs_the_user(p)),
            sorted(p["name"] for p in patches if needs_the_user(p)))


def needs_the_user(patch):
    """A required option has no value (a font or image file), and the run has nothing to give it."""
    return any(option.get("required") and option.get("default") in (None, "")
               for option in patch.get("options") or [])


def parse_cli_result(path):
    try:
        data = json.loads(Path(path).read_text(encoding="utf-8"))
        applied = [str(n) for n in data["appliedPatches"]]
        failed = [{"name": f.get("name"), "error": (str(f.get("error") or "").splitlines() or [""])[0][:300]}
                  for f in data["failedPatches"]]
        steps = data["stepResults"]
        if not isinstance(data["success"], bool) or not isinstance(steps, list):
            return None
    except (OSError, ValueError, KeyError, TypeError, AttributeError):
        return None
    return {"applied": applied, "failed": failed, "success": data["success"],
            "steps_ok": bool(steps) and all(isinstance(s, dict) and s.get("success") is True for s in steps),
            "failure_reason": data.get("failureReason")}


def classify_apply(names, cli, exit_code):
    if cli is None:
        return C.INCOMPLETE, "no structured CLI result (success is never inferred from the log)"
    if cli["failed"]:
        drift = [f for f in cli["failed"] if re.search(r"(?i)fingerprint|match", f["error"] or "")]
        return (C.FINGERPRINT_DRIFT if drift else C.REGRESSION), "; ".join(
            f"{f['name']}: {f['error']}" for f in cli["failed"])[:500]
    missing = sorted(set(names) - set(cli["applied"]))
    if exit_code != 0 or not cli["success"] or not cli["steps_ok"] or missing:
        return C.INCOMPLETE, f"exit {exit_code}, success {cli['success']}, not applied: {missing}"
    return C.APPLIES_CLEAN, None


def apply(args, run=subprocess.run):
    prep = json.loads(Path(args.prepared).read_text(encoding="utf-8"))
    if prep.get("status") != C.ACQUIRED_VERIFIED:
        return prep
    names, not_run = patch_names(prep["package"], args.patches_list)
    out = {k: v for k, v in prep.items() if k != "apk_path"}
    if not names:
        out.update(status=C.INCOMPLETE, not_run=not_run, at=_now(),
                   reason="every patch needs a file or value from the user" if not_run
                   else "no patches for the package in patches-list.json")
        return out
    if not Path(args.bundle).is_file():
        out.update(status=C.INCOMPLETE, reason="bundle build failed (see the Build bundle step)", at=_now())
        return out
    work = Path(args.work)
    result_file = work / "cli-result.json"
    cmd = ["java", "-Xmx4g", "-jar", args.cli, "patch", "-p", args.bundle, "--exclusive", "--unsigned", "--validate",
           "--result-file", str(result_file), "-o", str(work / "patched.apk")]
    for name in names:
        cmd += ["-e", name]
    proc = run([*cmd, prep["apk_path"]], capture_output=True, text=True, timeout=3000)
    (work / "cli.log").write_text((proc.stdout or "") + (proc.stderr or ""), encoding="utf-8")
    cli = parse_cli_result(result_file)
    status, reason = classify_apply(names, cli, proc.returncode)
    evidence = dict(prep.get("evidence") or {})
    if cli is not None:
        evidence["applied"] = "PASS" if status == C.APPLIES_CLEAN else "FAIL"
        evidence["matcher_source"] = "cli --validate (match uniqueness of executed fingerprints, not FingerprintProbe)"
        evidence["matcher"] = "PASS" if status == C.APPLIES_CLEAN else (
            "FAIL" if status == C.FINGERPRINT_DRIFT else "UNKNOWN")
    out.update(status=status, reason=reason, evidence=evidence, requested=names, not_run=not_run,
               applied=(cli or {}).get("applied"), failed=(cli or {}).get("failed"), at=_now(),
               bundle_sha256=_sha256(args.bundle), cli_sha256=_sha256(args.cli))
    return out


def _sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def main(argv=None):
    p = argparse.ArgumentParser(prog="maintenance.verify_public")
    sub = p.add_subparsers(dest="cmd", required=True)
    pr = sub.add_parser("prepare")
    pr.add_argument("--constants-list", required=True)
    pr.add_argument("--version", required=True)
    pr.add_argument("--asset-url", required=True)
    pr.add_argument("--asset-digest")
    pr.add_argument("--constants", default=str(CONSTANTS))
    pr.add_argument("--work", required=True)
    pr.add_argument("--out", required=True)
    ap = sub.add_parser("apply")
    ap.add_argument("--prepared", required=True)
    ap.add_argument("--work", required=True)
    ap.add_argument("--cli", required=True)
    ap.add_argument("--bundle", required=True)
    ap.add_argument("--patches-list", default="patches-list.json")
    ap.add_argument("--out", required=True)
    args = p.parse_args(argv)
    res = prepare(args) if args.cmd == "prepare" else apply(args)
    Path(args.out).write_text(json.dumps(res, indent=2, sort_keys=True), encoding="utf-8")
    print(json.dumps({k: res.get(k) for k in ("constants", "version", "status", "reason")}))
    # Exit 0 whenever a result file was written: the status is data for the report job, not a job failure.
    return 0


if __name__ == "__main__":
    sys.exit(main())
