package app.morphe.patches.lastextract

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch

private val LAST_EXTRACT_COMPATIBILITY = Compatibility(
    name = "Last Extract",
    packageName = "com.xiaomo.lastextract",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x2E7D32,
    targets = listOf(
        AppTarget(version = "0.0.45", isExperimental = false),
        AppTarget(version = "0.0.47", isExperimental = true),
    ),
)

@Suppress("unused")
val lastExtractZeroCostAll = rawResourcePatch(
    name = "Last Extract | Zero Cost Shop, Upgrades, Blueprints & Skins",
    description = "Makes Chip Chests, Gold, Stamina, Chip Slots/Recast, Armor/Part upgrades, Weapon Blueprints, and Character/Weapon Skins free without breaking in-match money.",
    default = true,
) {
    compatibleWith(LAST_EXTRACT_COMPATIBILITY)

    execute {
        val arm64 = get(LastExtractNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${LastExtractNativeEditor.ARM64}" }
        arm64.writeBytes(LastExtractNativeEditor.zeroCostShopAndUpgrades(arm64.readBytes()))
    }
}

@Suppress("unused")
val lastExtractCrashFix = rawResourcePatch(
    name = "Last Extract | Fix Return-to-Base & Sweep Crash",
    description = "Prevents null-pointer SIGSEGV in ActivityManager.OnBattleGiveUp when returning to base or sweeping chapters.",
    default = true,
) {
    compatibleWith(LAST_EXTRACT_COMPATIBILITY)

    execute {
        val arm64 = get(LastExtractNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${LastExtractNativeEditor.ARM64}" }
        arm64.writeBytes(LastExtractNativeEditor.fixReturnToBaseCrash(arm64.readBytes()))
    }
}

@Suppress("unused")
val lastExtract120Fps = rawResourcePatch(
    name = "Last Extract | Unlock 120 FPS",
    description = "Forces UnityEngine.Application.set_targetFrameRate to 120 FPS.",
    default = true,
) {
    compatibleWith(LAST_EXTRACT_COMPATIBILITY)

    execute {
        val arm64 = get(LastExtractNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${LastExtractNativeEditor.ARM64}" }
        arm64.writeBytes(LastExtractNativeEditor.unlock120Fps(arm64.readBytes()))
    }
}

@Suppress("unused")
val lastExtractNoAdsExp = rawResourcePatch(
    name = "Last Extract | No-Ads Premium & 8x EXP Boost",
    description = "Enables IsNoAdsPremium and multiplies Player EXP gained via MoneyManager.AddMoney by 8x.",
    default = false,
) {
    compatibleWith(LAST_EXTRACT_COMPATIBILITY)

    execute {
        val arm64 = get(LastExtractNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${LastExtractNativeEditor.ARM64}" }
        arm64.writeBytes(LastExtractNativeEditor.noAdsAndExpBoost(arm64.readBytes()))
    }
}
