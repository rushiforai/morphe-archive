"""A check of gate G6 itself: a build that reaches one more host at the start must fail it.

Until 2026-12-01, G6 read no capture at all and passed on 0 hosts against 0 hosts (GATES-1). This builds Twitch with
the gates-only patch "ViolaTV gates: one more host at start" (patches/src/tools/.../ExtraHostAtStart.kt, never
shipped: the start screen runs ViolaTV's new version check, which reaches raw.githubusercontent.com), runs G6
(gates/offdiff.py) against the store's APKM with that check's switch on and every other off, and exits 1 (G6
rejected it, as it must) only when G6 failed on that host. G6 passing, failing for another reason only, or seeing
nothing exits 2: the gate did not prove it sees an added host.

usage: python -I gates/hostcanary.py <serial> <twitch.apkm> <out-dir>
"""
import json
import os
import pathlib
import sys
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import offdiff  # noqa: E402
import patch  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[1]
TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
CANARY = "ViolaTV gates: one more host at start"
SWITCH = "core.update_notice"
HOST = "raw.githubusercontent.com"


def canary_mpp(out):
    source, target = patch.newest_mpp(), out / "canary.mpp"
    classes = list(TOOL_CLASSES.rglob("ExtraHostAtStart*.class"))
    if not classes:
        sys.exit(f"no ExtraHostAtStart classes under {TOOL_CLASSES}: build :patches:toolsClasses first")
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            dst.writestr(item, src.read(item.filename))
        for f in classes:
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
    return target


def verdict(code, report):
    """1 when G6 failed on the added host, else 2 (and why)."""
    if code != 1:
        return 2, f"G6 exited {code}, not 1: it did not reject the build that reaches {HOST}"
    if HOST not in report.get("differences", {}).get("tls", {}).get("onlyPatched", []):
        return 2, f"G6 failed, but not on {HOST}: {json.dumps(report)[:300]}"
    return 1, f"G6 rejected the build that reaches {HOST}, as it must"


def main(argv):
    if len(argv) != 4:
        sys.exit(__doc__)
    serial, apkm, out = argv[1], argv[2], pathlib.Path(argv[3])
    out.mkdir(parents=True, exist_ok=True)
    os.environ["VIOLATV_MPP"] = str(canary_mpp(out))
    if patch.main(["patch.py", apkm, str(out / "canary"), "-e", CANARY]) != 0:
        sys.exit("patching the canary build failed")
    code = offdiff.main(["offdiff.py", serial, apkm, str(out / "canary" / "patched.apk"), str(out / "offdiff"), "--on", SWITCH])
    report_path = out / "offdiff" / "offdiff.json"
    report = json.loads(report_path.read_text(encoding="utf-8")) if report_path.exists() else {}
    result, why = verdict(code, report)
    print(why)
    print("G6 canary", "REJECTED (good)" if result == 1 else "NOT REJECTED")
    return result


if __name__ == "__main__":
    sys.exit(main(sys.argv))
