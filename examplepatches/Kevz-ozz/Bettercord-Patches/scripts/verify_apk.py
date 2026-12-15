#!/usr/bin/env python3
"""Cross-platform end-to-end check of the built .mpp against an original Discord APKM."""
import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "work" / "tools"
OUT = ROOT / "work" / "verify"


def cp(*paths):
    return os.pathsep.join(str(p) for p in paths)


def main():
    parser = argparse.ArgumentParser(description="Verify built .mpp against a Discord APKM")
    parser.add_argument("apkm_pos", nargs="?", help="Path to Discord APKM")
    parser.add_argument("--apkm", dest="apkm_flag", help="Path to Discord APKM")
    parser.add_argument("--reuse", action="store_true", help="Reuse existing work/verify/patched.apk")
    parser.add_argument("--unsigned", action="store_true", help="Skip APK signature verification")
    parser.add_argument("--recommended", action="store_true", help="Test recommended patches + Custom branding only")
    ns = parser.parse_args()

    apkm_arg = ns.apkm_flag or ns.apkm_pos
    reuse = ns.reuse or bool(os.environ.get("REUSE"))
    unsigned = ns.unsigned or bool(os.environ.get("UNSIGNED"))
    recommended = ns.recommended

    if apkm_arg:
        apkm = Path(apkm_arg).resolve()
    else:
        apkm_str = subprocess.check_output([sys.executable, str(ROOT / "scripts/hbc/find_apkm.py")], cwd=ROOT, text=True).strip()
        apkm = Path(apkm_str).resolve()
    if not apkm.is_file():
        raise SystemExit(f"APKM not found: {apkm}")

    mpps = sorted((ROOT / "patches/build/libs").glob("*.mpp"),
                  key=lambda p: tuple(int(n) for n in re.findall(r"\d+", p.stem)))
    if not mpps or not (ROOT / "patches/build/classes.jar").is_file():
        raise SystemExit("Run python scripts/build.py first")
    mpp = mpps[-1]

    patched_apk = OUT / "patched.apk"
    patch_log = OUT / "patch.log"

    if reuse and patched_apk.is_file() and patch_log.is_file():
        print(f"Reusing {patched_apk}")
    else:
        if OUT.exists():
            shutil.rmtree(OUT)
        OUT.mkdir(parents=True, exist_ok=True)
        input_apkm = OUT / "input.apkm"
        try:
            os.link(apkm, input_apkm)
        except OSError:
            shutil.copy2(apkm, input_apkm)

        cli = os.environ.get("MORPHE_CLI")
        if not cli:
            cli = subprocess.check_output([sys.executable, str(ROOT / "scripts/morphe_cli.py")], cwd=ROOT, text=True).strip()
        cli_path = Path(cli)
        print(f"Patching with {cli_path.name}...", flush=True)

        heap = os.environ.get("MORPHE_HEAP", "2g")
        all_names = [p["name"] for p in json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))["patches"]]
        cmd = ["java", f"-Xmx{heap}", "-jar", str(cli_path), "patch", "-p", str(mpp)]
        if recommended:
            cmd += ["-e", "Custom branding"]
        else:
            for name in all_names:
                cmd += ["-e", name]
        cmd += ["-t", str(OUT / "tmp"), "-o", str(patched_apk)]
        if unsigned:
            cmd.append("--unsigned")
        cmd.append(str(input_apkm))

        res = subprocess.run(cmd, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace")
        if res.returncode != 0 and not os.environ.get("MORPHE_CLI") and re.search(r"ClassNotFoundException|NoClassDefFoundError", res.stdout):
            cached_jars = sorted((TOOLS / "morphe-cli").glob("*-all.jar"), key=lambda p: p.stat().st_mtime, reverse=True)
            for alt in cached_jars:
                if alt.resolve() == cli_path.resolve():
                    continue
                print(f"WARN: {cli_path.name} failed to load ({alt.name} fallback)...", flush=True)
                shutil.rmtree(OUT / "tmp", ignore_errors=True)
                alt_cmd = [str(alt) if x == str(cli_path) else x for x in cmd]
                res = subprocess.run(alt_cmd, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace")
                if res.returncode == 0:
                    break
        patch_log.write_text(res.stdout, encoding="utf-8")
        for line in res.stdout.splitlines():
            if re.search(r"SEVERE|WARNING|failed", line):
                print(line)
        if res.returncode != 0:
            raise SystemExit(f"Morphe exited with {res.returncode}; see {patch_log}")
        with zipfile.ZipFile(patched_apk) as z:
            bad = z.testzip()
            if bad is not None:
                raise SystemExit(f"{patched_apk} is corrupt at {bad}")
        if re.search(r"SEVERE|failed", res.stdout):
            raise SystemExit(f"A patch failed; see {patch_log}")

        for p in [OUT / "tmp", input_apkm, *OUT.glob("*-merged.apk"), *OUT.glob("tmp_*")]:
            if p.is_dir():
                shutil.rmtree(p, ignore_errors=True)
            elif p.exists():
                p.unlink()

    listed = {p["name"] for p in json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))["patches"]}
    applied = set(re.findall(r"Applied: (.+?)\s*$", patch_log.read_text(encoding="utf-8"), re.M))
    missing, extra = sorted(listed - applied), sorted(applied - listed)
    if (not recommended and missing) or extra or not applied:
        raise SystemExit(f"Patches not applied: {missing}; applied but not in patches-list.json: {extra}")
    print(f"All {len(listed)} patches applied!", flush=True)

    verify_jar = OUT / "verify.jar"
    subprocess.run([
        "java", "-Xmx384m", "-jar", str(TOOLS / "kotlinc/lib/kotlin-compiler.jar"),
        "-no-stdlib", "-no-reflect", f"-Xfriend-paths={ROOT / 'patches/build/classes.jar'}",
        "-cp", cp(ROOT / "patches/build/classes.jar", TOOLS / "morphe.jar"),
        str(ROOT / "tests/native/VerifyApk.kt"), "-d", str(verify_jar),
    ], cwd=ROOT, check=True)

    verify_args = [str(patched_apk)] + ([] if unsigned else ["signed"]) + (["--some"] if recommended else [])
    subprocess.run([
        "java", "-Xmx700m", "-cp", cp(verify_jar, ROOT / "patches/build/classes.jar", TOOLS / "morphe.jar"),
        "VerifyApkKt", *verify_args,
    ], cwd=ROOT, check=True)


if __name__ == "__main__":
    main()
