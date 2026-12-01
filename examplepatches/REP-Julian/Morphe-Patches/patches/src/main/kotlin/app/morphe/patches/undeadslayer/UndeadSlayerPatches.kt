package app.morphe.patches.undeadslayer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch

private val UNDEAD_SLAYER_COMPATIBILITY = Compatibility(
    name = "Undead Slayer",
    packageName = "com.nhncorp.skundeadgr",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x8B0000,
    targets = listOf(
        AppTarget(version = "2.0.0", isExperimental = false),
    ),
)

@Suppress("unused")
val undeadSlayerFreeShopJadePacks = rawResourcePatch(
    name = "Undead Slayer | Free Shop (\$0 Jade Packs)",
    description = "Sets all real-money Jade bundle prices in UI_cashshop to 0 and grants Jade via Test_CashBuy without faking currency balances.",
    default = true,
) {
    compatibleWith(UNDEAD_SLAYER_COMPATIBILITY)

    execute {
        val arm64 = get(UndeadSlayerNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${UndeadSlayerNativeEditor.ARM64}" }
        arm64.writeBytes(UndeadSlayerNativeEditor.freeShopJadePacks(arm64.readBytes()))
    }
}

@Suppress("unused")
val undeadSlayerMaxForgeUpgrade = rawResourcePatch(
    name = "Undead Slayer | Max +4 Forge Upgrade & Free Gems",
    description = "Sets Forge hammer gauge to max (208f / +4) on first hit and allows upgrading without consuming gems.",
    default = true,
) {
    compatibleWith(UNDEAD_SLAYER_COMPATIBILITY)

    execute {
        val arm64 = get(UndeadSlayerNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${UndeadSlayerNativeEditor.ARM64}" }
        arm64.writeBytes(UndeadSlayerNativeEditor.maxForgeAndFreeGems(arm64.readBytes()))
    }
}

@Suppress("unused")
val undeadSlayer10xExpBoost = rawResourcePatch(
    name = "Undead Slayer | 10x EXP Boost",
    description = "Multiplies combat EXP gained via Cha_Control.GainExp by 10x.",
    default = true,
) {
    compatibleWith(UNDEAD_SLAYER_COMPATIBILITY)

    execute {
        val arm64 = get(UndeadSlayerNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${UndeadSlayerNativeEditor.ARM64}" }
        arm64.writeBytes(UndeadSlayerNativeEditor.expBoost10x(arm64.readBytes()))
    }
}

@Suppress("unused")
val undeadSlayerAlways6StarHero = rawResourcePatch(
    name = "Undead Slayer | Always 6-Star Hero Search",
    description = "Forces UI_map.GetGeneral to always summon a 6-star hero (g_grade = 5, Lv 120 cap) on both Gold and Jade searches.",
    default = true,
) {
    compatibleWith(UNDEAD_SLAYER_COMPATIBILITY)

    execute {
        val arm64 = get(UndeadSlayerNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${UndeadSlayerNativeEditor.ARM64}" }
        arm64.writeBytes(UndeadSlayerNativeEditor.always6StarHeroSearch(arm64.readBytes()))
    }
}

@Suppress("unused")
val undeadSlayerUnlockMenusAndSearch = rawResourcePatch(
    name = "Undead Slayer | Unlock All Menus & Search",
    description = "Unlocks SKILL, RECORD, TRAINING, FORGE, PET, and SEARCH in Story Mode from Stage 1.",
    default = true,
) {
    compatibleWith(UNDEAD_SLAYER_COMPATIBILITY)

    execute {
        val arm64 = get(UndeadSlayerNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${UndeadSlayerNativeEditor.ARM64}" }
        arm64.writeBytes(UndeadSlayerNativeEditor.unlockAllMenusAndSearch(arm64.readBytes()))
    }
}
