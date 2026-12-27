"""Run feature hook verifiers against the three applied APKs.

Usage: python scripts/audit-parity-dex.py <dexlib-fat-jar> <191.apk> <226.apk> <242.apk>
Requires a JDK. The checks inspect DEX instructions, not runtime behavior.
"""
import argparse
import json
from pathlib import Path
import subprocess
import tempfile


# These verifiers accept one or more patched APK paths. Version-specific and
# original/patched comparison verifiers need their own arguments and are excluded.
CHECKS = (
    "VerifyArchiveOriginHooks", "VerifyBeAutoLogoutBindings",
    "VerifyClipboardHistory", "VerifyFilterPositionHooks", "VerifyImageListMediaHooks",
    "VerifyNativeDraftSaveHooks", "VerifyPatrolImageHooks",
    "VerifyPatrolToolbarPatch", "VerifyPostEditorTextSize", "VerifyPosterIdHiddenApk",
    "VerifyProgrammableNgHooks", "VerifyReadDeleteBindings", "VerifyStockChmatePostingBindings",
    "VerifyThreadArchiveHooks", "VerifyThreadTitleSpacingApk", "VerifyVideoGestureProfile",
    "VerifyWacchoiNgHooks", "VerifyXPostPreviewHooks",
)
VERSION_CHECKS = {"191": ("VerifyBakusaiReadTimeoutHooks", "VerifyUpdateConnectionHooks", "VerifyNativeRestoreHooks"),
                  "226": ("VerifyAutoScrollColors", "VerifyBakusaiReadTimeoutHooks"),
                  "242": ("VerifyAutoScrollColors", "VerifyLegacyAutoReloadHooks", "VerifyBakusaiReadTimeoutHooks", "VerifyHomeRefreshHooks")}
OPTIONAL_CHECKS = ("VerifyImgurHistory", "VerifyImgurPostingMenu", "VerifyImgurWebHooks", "VerifyVideoViewer")
# These hooks belong to the optional video viewer patch.
OPTIONAL_PAIRED_CHECKS = frozenset(("VerifyMediaCounterHooks", "VerifyMediaIntentFactoryHooks", "VerifyNativeMediaModelHook"))
# a = applied APK, o = original APK, v = version, t = native owner type.
PAIRED_CHECKS = {
    "VerifyCanonicalBackupHooks": ("voa", ("191", "226", "242")),
    "VerifyNativeToolTabsHooks": ("voa", ("191", "226", "242")),
    "VerifyPostingAuthHooks": ("voa", ("191", "226", "242")),
    "VerifySearchHistoryHooks": ("voa", ("191", "226", "242")),
    "VerifyParityActionHooks": ("va", ("191", "226", "242")),
    "VerifyDeviceInfoWarning": ("va", ("191", "226", "242")),
    "VerifyBrowsingHistoryHooks": ("av", ("191", "226", "242")),
    "VerifyBrowsingSearchHooks": ("av", ("191", "226", "242")),
    "VerifyDirectSelectionHooks": ("av", ("191", "226", "242")),
    "VerifyHiddenIdHooks": ("av", ("191", "226", "242")),
    "VerifyImageNgRuntimeSafety": ("oa", ("191",)),
    "VerifyLegacyWacchoiMenuSplit": ("oa", ("191",)),
    "VerifyMediaCounterHooks": ("oa", ("191", "226", "242")),
    "VerifyMediaIntentFactoryHooks": ("oa", ("191", "226", "242")),
    "VerifyNativeDateHook": ("oa", ("191",)),
    "VerifyNativeMediaModelHook": ("oa", ("242",)),
    "VerifyNativeAutoReloadMinimum": ("va", ("191", "226")),
    "VerifyNativeReaderUiHooks": ("oav", ("191", "226", "242")),
    "VerifyNgThreadGroupHooks": ("av", ("191", "226", "242")),
    "VerifyPersonalNgSaveHook": ("oa", ("191", "226", "242")),
    "VerifyPostedThreadCountHooks": ("at", ("191", "226", "242")),
    "VerifyPosterHighlightHooks": ("av", ("191", "226", "242")),
    "VerifyResponseArchiveMenu": ("va", ("191", "226", "242")),
    "VerifyResponseShareOrderHooks": ("oav", ("191", "226", "242")),
    "VerifyRefreshTriggerHooks": ("voa", ("191", "226", "242")),
    "VerifyThreadToolNavigation": ("va", ("191", "226", "242")),
    "VerifyThumbnailRebind242": ("oa", ("242",)),
    "VerifyViewerFilterHooks": ("oav", ("191", "226", "242")),
    "VerifyViewingUserAgentHooks": ("voa", ("191", "226", "242")),
    "VerifyWacchoiMenuOrderHooks": ("av", ("191", "226", "242")),
    "VerifyWacchoiSuffixHooks": ("av", ("191", "226", "242")),
}
OWNERS = {"191": "Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;",
          "226": "Ljp/syoboi/a2chMate/fragment/HomeFragment$RemoteActionCompatParcelizer;",
          "242": "Lo/initRenderFinish$addObserverForBackInvokerlambda0;"}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("jar", type=Path)
    parser.add_argument("apks", nargs=3, type=Path)
    parser.add_argument("--optional", action="store_true", help="APKs include Imgur and video viewer patches")
    parser.add_argument("--originals", nargs=3, type=Path, help="Original 191, 226 and 242 APKs for comparison")
    parser.add_argument("--only", nargs="+", help="Run only the named verifiers")
    args = parser.parse_args()
    import os
    jar = str(args.jar.resolve())
    records = []
    checks = CHECKS + tuple(dict.fromkeys(name for group in VERSION_CHECKS.values() for name in group))
    if args.optional:
        checks += OPTIONAL_CHECKS
    if args.originals:
        checks += tuple(name for name in PAIRED_CHECKS if args.optional or name not in OPTIONAL_PAIRED_CHECKS)
    if args.only:
        unknown = set(args.only) - set(checks)
        if unknown:
            parser.error("Unknown or unavailable checks: " + ", ".join(sorted(unknown)))
        checks = tuple(name for name in checks if name in args.only)
    with tempfile.TemporaryDirectory(prefix="haiagaru-dex-audit-") as classes:
        support = ("VerifySearchHistoryHooks",) if "VerifySearchHistoryHooks" not in checks and any(
            name in checks for name in ("VerifyCanonicalBackupHooks", "VerifyLiveTabsHooks", "VerifyOpenTabsHooks",
            "VerifyPostingAuthHooks", "VerifyPostingIpHooks", "VerifyRefreshTriggerHooks",
            "VerifyNativeAutoReloadMinimum")) else ()
        subprocess.run(["javac", "-encoding", "UTF-8", "-cp", jar, "-d", classes,
                        *[str(Path("scripts", name + ".java")) for name in checks + support]], check=True)
        cp = os.pathsep.join((jar, classes))
        for index, (version, apk) in enumerate(zip(("191", "226", "242"), args.apks)):
            paired = tuple(name for name, (_, versions) in PAIRED_CHECKS.items()
                           if version in versions) if args.originals else ()
            for name in CHECKS + VERSION_CHECKS[version] + (OPTIONAL_CHECKS if args.optional else ()) + paired:
                if name not in checks:
                    continue
                parameters = [str(apk.resolve())]
                if name == "VerifyBakusaiReadTimeoutHooks":
                    parameters = [version, str(apk.resolve())]
                if name in paired:
                    mode = PAIRED_CHECKS[name][0]
                    values = {"a": str(apk.resolve()), "o": str(args.originals[index].resolve()),
                              "v": version, "t": OWNERS[version]}
                    parameters = [values[key] for key in mode]
                try:
                    result = subprocess.run(["java", "-Xmx500m", "-cp", cp, name, *parameters],
                                            capture_output=True, text=True, encoding="utf-8",
                                            errors="replace", timeout=60)
                    row = {"version": version, "check": name, "status": "passed" if result.returncode == 0
                           else "failed", "output": (result.stdout + result.stderr)[-4000:]}
                except subprocess.TimeoutExpired:
                    row = {"version": version, "check": name, "status": "timeout"}
                records.append(row)
                print(version, name, row["status"], flush=True)
    output = "parity-dex-audit-subset.json" if args.only else ("parity-dex-audit-optional.json" if args.optional else "parity-dex-audit.json")
    Path("build", output).write_text(json.dumps(records, ensure_ascii=False, indent=2),
                                                  encoding="utf-8")
    if any(row["status"] != "passed" for row in records):
        raise SystemExit(1)


if __name__ == "__main__":
    main()
