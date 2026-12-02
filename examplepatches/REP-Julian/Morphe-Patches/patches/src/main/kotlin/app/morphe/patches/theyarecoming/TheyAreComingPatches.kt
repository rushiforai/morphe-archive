package app.morphe.patches.theyarecoming

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.rawResourcePatch

private val THEY_ARE_COMING_COMPATIBILITY = Compatibility(
    name = "They Are Coming",
    packageName = "dev.onhit.theyarecoming",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x7A1C1C,
    targets = listOf(
        AppTarget(version = "1.30.1", isExperimental = false),
    ),
)

@Suppress("unused")
val theyAreComingFreeCampaignShop = rawResourcePatch(
    name = "They Are Coming | Free Campaign Shop",
    description = "Bypasses CampaignModel.balance checks and skips subtracting balance when buying non-gold items in CampaignShop.Choose.",
    default = true,
) {
    compatibleWith(THEY_ARE_COMING_COMPATIBILITY)

    execute {
        val arm64 = get(TheyAreComingNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${TheyAreComingNativeEditor.ARM64}" }
        arm64.writeBytes(TheyAreComingNativeEditor.freeCampaignShop(arm64.readBytes()))
    }
}

@Suppress("unused")
val theyAreComingFreeGoldExperimental = rawResourcePatch(
    name = "They Are Coming | Free Gold Shop (Experimental)",
    description = "Experimental: bypasses PlayerModel.gold checks and skips subtracting gold when buying gold items in CampaignShop.Choose.",
    default = false,
) {
    compatibleWith(THEY_ARE_COMING_COMPATIBILITY)

    execute {
        val arm64 = get(TheyAreComingNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${TheyAreComingNativeEditor.ARM64}" }
        arm64.writeBytes(TheyAreComingNativeEditor.freeGoldShopExperimental(arm64.readBytes()))
    }
}

@Suppress("unused")
val theyAreComingForceUnlockShopExperimental = rawResourcePatch(
    name = "They Are Coming | Force Unlock Campaign Shop (Experimental)",
    description = "Experimental: unlocks day-locked (buyableAfterDay / unbuyableAfterDay), prerequisite-locked (requireItem), and gold-locked items in CampaignShop.Start.",
    default = false,
) {
    compatibleWith(THEY_ARE_COMING_COMPATIBILITY)

    execute {
        val arm64 = get(TheyAreComingNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${TheyAreComingNativeEditor.ARM64}" }
        arm64.writeBytes(TheyAreComingNativeEditor.forceUnlockCampaignShop(arm64.readBytes()))
    }
}

@Suppress("unused")
val theyAreComingDayAdderExperimental = rawResourcePatch(
    name = "They Are Coming | Day Adder (Experimental)",
    description = "Experimental (bannable on leaderboards): adds a configurable number of days (1-9999) when finishing the shop in CampaignShop.Finish.",
    default = false,
) {
    compatibleWith(THEY_ARE_COMING_COMPATIBILITY)

    val daysToAdd by intOption(
        key = "daysToAdd",
        title = "Days to Add",
        default = 1,
        description = "Number of days added per completed shop (1 - 9999).",
        required = true,
    ) { it != null && it in 1..9999 }

    execute {
        val days = requireNotNull(daysToAdd) { "Days to Add option is required." }
        val arm64 = get(TheyAreComingNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${TheyAreComingNativeEditor.ARM64}" }
        arm64.writeBytes(TheyAreComingNativeEditor.addCampaignDays(arm64.readBytes(), days))
    }
}

@Suppress("unused")
val theyAreComingNoAds = rawResourcePatch(
    name = "They Are Coming | No Ads & Instant Rewards",
    description = "Enables PlayerModel.adFree, disables AdMob/Unity interstitial ads, and auto-grants rewarded ad bonuses without watching ads.",
    default = true,
) {
    compatibleWith(THEY_ARE_COMING_COMPATIBILITY)

    execute {
        val arm64 = get(TheyAreComingNativeEditor.ARM64)
        require(arm64.isFile) { "Missing ${TheyAreComingNativeEditor.ARM64}" }
        arm64.writeBytes(TheyAreComingNativeEditor.noAdsAndInstantRewards(arm64.readBytes()))
    }
}
