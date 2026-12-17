"""Gate S2: every Twitch version ViolaTV declares takes the features it says it does.

ViolaTV supports the newest Twitch and the one before it (supportedTwitch in Core.kt, written to JSON by
`gradlew :patches:twitchVersions`). For each declared version this patches the store's APKM with every patch, the way
Morphe Manager does (no --force: a version Morphe doesn't take as declared leaves every patch out), reads the ledger
the patches wrote into the app, and fails when the features left out there differ from the declared ones, either way:
a feature that newly breaks on a version, or one that now works while Manager still says it doesn't. The newest must
leave nothing out, and the version before it, among the APKMs here, must be declared. With a serial, each older
version's app is also launched (gates/smoke.py), as the newest is in G7.

usage: python -I gates/versions.py <versions.json> <apks-dir> <newest-patched.apk> <out-dir> [--serial <serial>]
"""
import argparse
import json
import os
import pathlib
import re
import subprocess
import sys
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import smoke  # noqa: E402


def version_of(name):
    """`twitch-32.2.0-3202006.apkm` is (32, 2, 0); a name without a version is None."""
    found = re.search(r"(\d+)\.(\d+)\.(\d+)", name)
    return tuple(int(part) for part in found.groups()) if found else None


def text(version):
    return ".".join(map(str, version))


def apkms(folder):
    """The Twitch APKMs in [folder] by version."""
    return {version_of(p.name): p for p in pathlib.Path(folder).glob("twitch-*.apkm") if version_of(p.name)}


def problems_of(declared, newest_ledger, found):
    """What is wrong with the declaration before any older version is patched: the newest declared version must be
    the one the gates patch and leave nothing out, and the version before it among [found] (versions to APKMs) must
    be declared and have its APKM."""
    problems = []
    if not declared:
        return ["no Twitch version is declared"]
    newest = declared[0]
    if newest["leftOut"]:
        problems.append(f"the newest Twitch {newest['version']} is declared to leave out {newest['leftOut']}")
    if newest_ledger.get("twitch") != newest["version"]:
        problems.append(f"the gates patch Twitch {newest_ledger.get('twitch')}, but the newest declared is {newest['version']}")
    versions = [version_of(d["version"]) for d in declared]
    if None in versions:
        return problems + [f"a declared Twitch version is not a version: {[d['version'] for d in declared]}"]
    older = sorted(v for v in found if v < versions[0])
    if not older:
        # With no older APKM here, the one before the newest can't be told, let alone patched: that is no pass.
        problems.append(f"no APKM of a Twitch before {newest['version']} to check the one before it")
    elif older[-1] not in versions:
        problems.append(f"Twitch {text(older[-1])}, the one before {newest['version']}, is not declared")
    for version in versions[1:]:
        if version not in found:
            problems.append(f"no APKM of the declared Twitch {text(version)} to patch")
    return problems


def differences(version, declared_left_out, ledger, every=()):
    """How a version's ledger differs from what is declared of it. [every] is each feature the newest version's ledger
    names: a feature in neither the applied nor the left-out of this one had its whole patch left out by Morphe (a patch
    that declares fewer versions than the bundle), which a comparison of the left-out alone would pass."""
    if ledger.get("twitch") != version:
        return [f"{version}: the patched app holds no ledger of {version} (found {ledger.get('twitch')}): did Morphe take the version?"]
    skipped = ledger.get("skipped") or {}
    named = set(ledger.get("applied") or {}) | set(skipped)
    missing = sorted(set(every) - named)
    if missing:
        return [f"{version}: not in the ledger at all, so their patch never ran: {missing}"]
    problems = [f"{version}: {feature} is left out but not declared: {skipped[feature][:200]}"
                for feature in skipped if feature not in declared_left_out]
    problems += [f"{version}: {feature} is declared left out but now works: take it out of supportedTwitch"
                 for feature in declared_left_out if feature not in skipped]
    return problems


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("versions")
    parser.add_argument("apks")
    parser.add_argument("newest")
    parser.add_argument("out")
    parser.add_argument("--serial")
    a = parser.parse_args(argv[1:])
    declared = json.loads(pathlib.Path(a.versions).read_text(encoding="utf-8"))
    found = apkms(a.apks)
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    newest_ledger = smoke.ledger(a.newest)
    problems = problems_of(declared, newest_ledger, found)
    if declared:
        problems += differences(declared[0]["version"], [], newest_ledger)
    report = {declared[0]["version"]: sorted((newest_ledger.get("skipped") or {}))} if declared else {}
    every = set(newest_ledger.get("applied") or {}) | set(newest_ledger.get("skipped") or {})
    for entry in declared[1:]:
        apkm = found.get(version_of(entry["version"]))
        if apkm is None:
            continue
        build = out / entry["version"]
        patched = subprocess.run([sys.executable, "-I", str(GATES / "patch.py"), str(apkm), str(build), "--all"]).returncode
        if patched != 0:
            problems.append(f"{entry['version']}: patching failed (exit {patched}, {build / 'patch.log'})")
            continue
        ledger = smoke.ledger(build / "patched.apk")
        report[entry["version"]] = sorted((ledger.get("skipped") or {}))
        problems += differences(entry["version"], entry["leftOut"], ledger, every)
        if a.serial:
            # G2 for this version too: code a launch never reaches (chat, the player) is still checked by the verifier.
            original = build / "original-base.apk"
            with zipfile.ZipFile(apkm) as z, open(original, "wb") as f:
                f.write(z.read("base.apk"))
            art_cache = pathlib.Path(os.environ.get("BUILD_TEMP", GATES.parent / "build" / "tmp")) / "violatv-art-cache"
            verify = [sys.executable, "-I", str(GATES / "art_verify.py"), a.serial, str(original), str(build / "patched.apk"),
                      str(build / "art"), "--original-cache", str(art_cache)]
            if subprocess.run(verify).returncode != 0:
                problems.append(f"{entry['version']}: the ART verifier rejects the patched app ({build / 'art'})")
            original.unlink(missing_ok=True)
            launch = [sys.executable, "-I", str(GATES / "smoke.py"), a.serial, str(build / "patched.apk"), str(build / "smoke"),
                      "--left-out", ",".join(entry["leftOut"])]
            if subprocess.run(launch).returncode != 0:
                problems.append(f"{entry['version']}: the patched app did not launch cleanly ({build / 'smoke'})")
        (build / "patched.apk").unlink(missing_ok=True)
    (out / "left-out.json").write_text(json.dumps(report, indent=1) + "\n", encoding="utf-8")
    for version, left in report.items():
        print(f"Twitch {version}: {len(left)} left out{': ' + ', '.join(left) if left else ''}")
    for p in problems:
        print(f"  {p}")
    print("VERSIONS", "FAIL" if problems else "PASS")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
