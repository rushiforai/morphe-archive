#!/usr/bin/env python3
"""Static HBC98 contract & signature auditor for Bettercord bootstrap.js against Discord 359.20."""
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
    7799: ["getAssetIds", "fetchAssetIds"],
    14827: ["ClearAfterValues", "DONT_CLEAR", "HOURS_4", "TODAY"],
    14830: ["default", "clearAfter"],
    14479: ["maxVolume", "onValueChange", "perceptualToAmplitude"],
    8282: ["getDraft", "DRAFT_CHANGE", "DRAFT_SAVE"],
    8305: ["saveDraft", "changeDraft", "clearDraft"],
    10929: ["shouldNotify"],
    10948: ["playInAppMessageSound"],
    1071: ["RTC_CONNECTED", "DISCONNECTED"],
    13691: ["requestLock", "releaseLock"],
    13692: ["NativeScreenWakeLockModule"],
    15728: ["getNote"],
    5068: ["ShowCurrentGame", "StatusSetting"],
    12983: ["onStartShouldSetResponder"],
    12091: ["default"],
    9738: ["claimQuestReward", "claimQuestSeriesReward", "fetchQuestRewardCode"],
    6119: ["getGuildEmojis"],
    6160: ["getStickersByGuildId"],
    5186: ["getSince"],
    10100: ["getIconById", "getIcons", "getOfficialAlternateIcons", "getLimitedAlternateIcons"],
    14107: ["getAvailableIcons", "getCurrentIcon", "fetchCurrentAppIcon"],
    17727: ["modules/user_settings/app_icon/native/UserSettingsAppIcons.tsx", "fetchCurrentAppIcon", "setAppIcon"],
    17728: ["modules/app_icons/native/AppIconRows.tsx", "officialAppIcons", "limitedTimeAppIcons"],
    20338: ["AppIconPremiumManager", "validateAndResetIfNeeded", "resetIcon"],
    5268: ["ClientThemesBackgroundStore", "isPreview", "gradientPreset", "canUseClientThemes"],
    17335: ["resetBackgroundGradientPreset"],
    17451: ["gradientPreset", "handleSaveTheme"],
    5957: ["BaseIconImage"],
    14588: ["RootThemeContextProvider"],
    14861: ["nitroUpsellCta"],
    8364: ["extractPriceByPurchaseTypes", "getFormattedPriceForCollectiblesProduct"],
    6030: ["formatPrice"],
    17238: ["trackPlayableEvent"],
    19921: ["QuestContentImpressionTrackerNative", "PLAYABLE"],
    20443: ["trackImageLoadMetric", "handleImageLoadMetricsBatch"],
    18749: ["useIsCheckpointRelaunchCoachmarkEligible"],
    18750: ["useIsCheckpointRelaunchCoachmarkEligible"],
}


CONTRACTS_JSON = ROOT / "tests" / "patch_contracts.json"


def parse_patch_contracts(_source: str = "") -> dict[str, list[tuple[int, str]]]:
    import json
    if not CONTRACTS_JSON.is_file():
        raise SystemExit(f"Could not locate {CONTRACTS_JSON}")
    raw = json.loads(CONTRACTS_JSON.read_text(encoding="utf-8"))
    return {feat: [(int(mid), str(exp)) for mid, exp in pairs] for feat, pairs in raw.items()}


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

    # Every PATCH_CONTRACTS feature and MODULE_TELEMETRY module must have valid telemetry & module selection.
    telemetry = set(re.findall(r'(?:patchHit|patchHitOnce|wireFeature)\("([^"]+)"\)', source))
    mt_m = re.search(r"const MODULE_TELEMETRY\s*=\s*\{(.*?)\n\s*\};", source, re.S)
    if mt_m:
        telemetry.update(re.findall(r'"([A-Za-z0-9_]+)"', mt_m.group(1)))
        mt_ids = [int(x) for x in re.findall(r"\b(\d+)\s*:\s*\[", mt_m.group(1))]
        case_ids = set(int(x) for x in re.findall(r"case\s+(\d+)\s*:", ap_m.group(1))) if ap_m else set()
        for mid in mt_ids:
            if mid not in selected or (case_ids and mid not in case_ids):
                failures.append(f"TELEMETRY_ID: MODULE_TELEMETRY #{mid} missing in selectModules or activatePlugins")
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
