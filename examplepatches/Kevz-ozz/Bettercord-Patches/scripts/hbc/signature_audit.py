#!/usr/bin/env python3
"""Static HBC98 contract & signature auditor for Bettercord bootstrap.js against Discord 352.17."""
import os
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE))
import hbc

BUNDLE_DEFAULT = ROOT / "work/new/assets/index.android.bundle"
BOOTSTRAP = ROOT / "patches/src/main/resources/bettercord/bootstrap.js"

# Explicit deep signature assertions for critical hooks & Phase 11 plugins.
CRITICAL_SIGNATURES = {
    8652: ["getAssetIds", "fetchAssetIds"],
    11095: ["ClearAfterValues", "DONT_CLEAR", "HOURS_4", "TODAY"],
    11098: ["default", "clearAfter"],
    11654: ["maxVolume", "onValueChange", "perceptualToAmplitude"],
    7663: ["getDraft", "DRAFT_CHANGE", "DRAFT_SAVE"],
    8336: ["saveDraft", "changeDraft", "clearDraft"],
    13782: ["shouldNotify"],
    13794: ["playInAppMessageSound"],
    1087: ["RTC_CONNECTED", "DISCONNECTED"],
    11535: ["requestLock", "releaseLock"],
    11536: ["NativeScreenWakeLockModule"],
    14371: ["getNote"],
    4831: ["ShowCurrentGame", "StatusSetting"],
    13090: ["onStartShouldSetResponder"],
    10107: ["default"],
    9603: ["claimQuestReward", "fetchQuestRewardCode"],
    6758: ["getGuildEmojis"],
    6799: ["getStickersByGuildId"],
    4945: ["getSince"],
    9897: ["getIconById", "getIcons", "getOfficialAlternateIcons", "getLimitedAlternateIcons"],
    14083: ["canUseAllAppIcons", "canUsePremiumAppIcons"],
    14799: ["getAvailableIcons", "getCurrentIcon", "fetchCurrentAppIcon"],
    16918: ["modules/user_settings/app_icon/native/UserSettingsAppIcons.tsx", "fetchCurrentAppIcon", "setAppIcon"],
    16919: ["modules/app_icons/native/AppIconRows.tsx", "officialAppIcons", "limitedTimeAppIcons"],
    18782: ["AppIconPremiumManager", "validateAndResetIfNeeded", "resetIcon", "canUseAllAppIcons"],
    5027: ["ClientThemesBackgroundStore", "isPreview", "gradientPreset", "canUseClientThemes"],
    16416: ["resetBackgroundGradientPreset"],
    16659: ["gradientPreset", "handleSaveTheme"],
    5700: ["BaseIconImage"],
    11762: ["RootThemeContextProvider"],
}


def parse_patch_contracts(source: str) -> dict[str, list[tuple[int, str]]]:
    m = re.search(r"const PATCH_CONTRACTS\s*=\s*\{(.*?)\n\s*\};", source, re.S)
    if not m:
        raise SystemExit("Could not locate PATCH_CONTRACTS in bootstrap.js")
    block = m.group(1)
    contracts = {}
    for line in block.splitlines():
        line = line.strip()
        if not line or line.startswith("//"):
            continue
        fm = re.match(r"([A-Za-z0-9_]+)\s*:\s*\[(.+)\],?$", line)
        if not fm:
            continue
        feat = fm.group(1)
        pairs = [(int(mid), exp) for mid, exp in re.findall(r"\[\s*(\d+)\s*,\s*\"([^\"]+)\"\s*\]", fm.group(2))]
        if pairs:
            contracts[feat] = pairs
    return contracts


def main():
    bundle_path = Path(sys.argv[1]) if len(sys.argv) > 1 else BUNDLE_DEFAULT
    if not bundle_path.is_file():
        raise SystemExit(f"HBC bundle not found: {bundle_path}")
    source = BOOTSTRAP.read_text(encoding="utf-8")
    contracts = parse_patch_contracts(source)
    b = hbc.Bundle(str(bundle_path))

    failures = []
    checked_pairs = 0
    for feat, pairs in sorted(contracts.items()):
        for mid, exp in pairs:
            checked_pairs += 1
            if mid not in b.modules:
                failures.append(f"{feat}: module #{mid} missing from bundle")
                continue
            shallow = b.strs(mid, deep=False)
            deep = b.strs(mid, deep=True)
            if exp == "default":
                if "default" not in shallow and "exports" not in shallow and "__esModule" not in shallow and "default" not in deep:
                    # CommonJS modules (like MurmurHashV3 or RN native modules) may export directly without "default" string
                    if len(shallow) == 0 and len(deep) == 0:
                        failures.append(f"{feat}: module #{mid} has no strings/exports")
            else:
                if exp not in shallow and exp not in deep:
                    failures.append(f"{feat}: #{mid}.{exp} not found in module bytecode strings")

    for mid, required in sorted(CRITICAL_SIGNATURES.items()):
        if mid not in b.modules:
            failures.append(f"CRITICAL: module #{mid} missing from bundle")
            continue
        deep = b.strs(mid, deep=True)
        for sym in required:
            if sym not in deep:
                failures.append(f"CRITICAL: #{mid} missing required symbol {sym!r}")

    # Every activatePlugins(id, exports) case must be selected in targetModules so metroRequire inspects it.
    selected = set()
    for nums in re.findall(r"selectModules\(\[([^\]]+)\]\)", source):
        selected.update(int(x.strip()) for x in nums.split(",") if x.strip().isdigit())
    for mid_s in re.findall(r"targetModules\[(\d+)\]\s*=\s*1", source):
        selected.add(int(mid_s))
    ap_m = re.search(r"function activatePlugins\(id,\s*exports\)\s*\{(.*?)\n\s*const INSTRUMENT_HOOK_KEYS", source, re.S)
    if ap_m:
        for case_s in re.findall(r"case\s+(\d+)\s*:", ap_m.group(1)):
            if int(case_s) not in selected:
                failures.append(f"SELECT: activatePlugins case #{case_s} is not in selectModules/targetModules")

    # Every PATCH_CONTRACTS feature must have runtime telemetry via patchHit(), patchHitOnce(), wireFeature(), or MODULE_TELEMETRY.
    telemetry = set(re.findall(r'(?:patchHit|patchHitOnce|wireFeature)\("([^"]+)"\)', source))
    mt_m = re.search(r"const MODULE_TELEMETRY\s*=\s*\{(.*?)\n\s*\};", source, re.S)
    if mt_m:
        telemetry.update(re.findall(r'"([A-Za-z0-9_]+)"', mt_m.group(1)))
    for feat in sorted(contracts):
        if feat not in telemetry:
            failures.append(f"TELEMETRY: {feat} has no patchHit()/wireFeature()/MODULE_TELEMETRY hook")

    print(f"Signature audit: {len(contracts)} features, {checked_pairs} contract pairs, {len(CRITICAL_SIGNATURES)} critical modules checked.")
    if failures:
        print(f"FAILED ({len(failures)} issues):")
        for item in failures:
            print("  -", item)
        sys.exit(1)
    print("Signature audit: PASS (0 failures)")


if __name__ == "__main__":
    main()
