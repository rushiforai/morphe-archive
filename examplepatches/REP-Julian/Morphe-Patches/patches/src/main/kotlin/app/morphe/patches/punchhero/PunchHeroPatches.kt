package app.morphe.patches.punchhero

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch

private val PUNCH_HERO_COMPATIBILITY = Compatibility(
    name = "Punch Hero",
    packageName = "com.gamevil.punchhero.glo",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x99CC00,
    targets = listOf(
        AppTarget(version = "1.3.8", isExperimental = false),
    ),
)

@Suppress("unused")
val punchHeroZeroCostShop = rawResourcePatch(
    name = "Punch Hero | Zero Cost Shop & Upgrades",
    description = "Forces all ShopItemInfo coin and star prices to 0.",
    default = true,
) {
    compatibleWith(PUNCH_HERO_COMPATIBILITY)

    execute {
        val arm64 = get(PunchHeroNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${PunchHeroNativeEditor.ARM64}" }
        arm64.writeBytes(PunchHeroNativeEditor.zeroCostShop(arm64.readBytes()))
    }
}

@Suppress("unused")
val punchHeroUnlockCostumes = rawResourcePatch(
    name = "Punch Hero | Unlock All Costumes & Sets",
    description = "Unlocks all hidden, event-league, and regular costumes and sets.",
    default = true,
) {
    compatibleWith(PUNCH_HERO_COMPATIBILITY)

    execute {
        val arm64 = get(PunchHeroNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${PunchHeroNativeEditor.ARM64}" }
        arm64.writeBytes(PunchHeroNativeEditor.unlockAllCostumes(arm64.readBytes()))
    }
}

@Suppress("unused")
val punchHeroUnlockBoxers = rawResourcePatch(
    name = "Punch Hero | Unlock All Arcade Boxers",
    description = "Unlocks all Arcade Mode opponents immediately.",
    default = false,
) {
    compatibleWith(PUNCH_HERO_COMPATIBILITY)

    execute {
        val arm64 = get(PunchHeroNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${PunchHeroNativeEditor.ARM64}" }
        arm64.writeBytes(PunchHeroNativeEditor.unlockAllBoxers(arm64.readBytes()))
    }
}

@Suppress("unused")
val punchHeroFixSkillUnlockPopup = rawResourcePatch(
    name = "Punch Hero | Fix Skill Unlock Popup",
    description = "Fixes the post-match skill unlock popup getting stuck by calling GUIEventHandler.instance.EndPopup() in UIPopupSkillUnlocked.Close().",
    default = true,
) {
    compatibleWith(PUNCH_HERO_COMPATIBILITY)

    execute {
        val arm64 = get(PunchHeroNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${PunchHeroNativeEditor.ARM64}" }
        arm64.writeBytes(PunchHeroNativeEditor.fixSkillUnlockPopup(arm64.readBytes()))
    }
}
