// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/CleanTopBarPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Clean top bar"

private val TOPBAR_LIVE_HOOK_REGEX = Regex(
    """(function $IDENT\(\{orientation:$IDENT="row"\}\)\{)(let $IDENT=\(0,$IDENT\.useRouter\)\(\),\{authStatus:$IDENT\}=\(0,$IDENT\.useAuthenticator\)\($IDENT=>\[$IDENT\.authStatus\]\),\{isFreeUser:$IDENT,isLoading:$IDENT\}=\(0,$IDENT\.useUser\)\(\),\{energy:$IDENT,hasLoaded:$IDENT\}=\(0,$IDENT\.useEnergy\)\(\{enabled:$IDENT&&!$IDENT\}\),\[$IDENT,$IDENT\]=($IDENT)\.useState\()""",
)

private val TOPBAR_STATS_ARRAY_END_REGEX = Regex(
    """(\])(;return"column"===$IDENT\?\(0,$IDENT\.jsx\)\("div",\{className:"flex w-full flex-col gap-1",children:$IDENT\.map\()""",
)

internal fun cleanTopBarToggle(
    hideXp: Boolean = false,
    hideStreak: Boolean = true,
    hideEnergy: Boolean = false,
): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_CLEAN_TOP_BAR,
    title = "Clean top bar",
    description = "Hide selected XP, Streak, or Energy pills from the top bar",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
    requiresReload = false,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_XP,
            title = "Hide XP",
            defaultBoolean = hideXp,
        ),
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_STREAK,
            title = "Hide Streak",
            defaultBoolean = hideStreak,
        ),
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_ENERGY,
            title = "Hide Energy",
            defaultBoolean = hideEnergy,
        ),
    ),
)

internal val CLEAN_TOP_BAR_TOGGLE: AkiraToggleSpec = cleanTopBarToggle()

internal fun cleanTopBarRules(
    hideXp: Boolean = false,
    hideStreak: Boolean = true,
    hideEnergy: Boolean = false,
): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_CLEAN_TOP_BAR,
        defaultEnabled = true,
    )
    val hideXpExpr = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_XP,
        defaultEnabled = hideXp,
    )
    val hideStreakExpr = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_STREAK,
        defaultEnabled = hideStreak,
    )
    val hideEnergyExpr = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_CLEAN_TOP_BAR_ENERGY,
        defaultEnabled = hideEnergy,
    )

    return listOf(
        ChunkRule(
            id = "CleanTopBar.subscribeLive",
            prefilter = {
                it.contains("EnergyTopBarBatteryIcon") &&
                    it.contains("useAuthenticator") &&
                    it.contains("useState")
            },
            regex = TOPBAR_LIVE_HOOK_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val reactMod = match.groupValues[3]
                "${match.groupValues[1]}let __akiraTopRef=(0,$reactMod.useRef)(null);__akiraTopRef.current||(__akiraTopRef.current={sub:()=>()=>{},snap:()=>null});let __akiraTopRt=globalThis.${AkiraRuntime.HELPER_GLOBAL}||__akiraTopRef.current;(0,$reactMod.useSyncExternalStore)(__akiraTopRt.sub,__akiraTopRt.snap,__akiraTopRt.snap);${match.groupValues[2]}"
            },
        ),
        ChunkRule(
            id = "CleanTopBar.filterStats",
            prefilter = {
                it.contains("EnergyTopBarBatteryIcon") &&
                    it.contains("flex w-full flex-col gap-1")
            },
            regex = TOPBAR_STATS_ARRAY_END_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                "${match.groupValues[1]}.filter(__i=>!($enabledCheck&&(\"xp\"===__i.key&&$hideXpExpr||\"streak\"===__i.key&&$hideStreakExpr||\"energy\"===__i.key&&$hideEnergyExpr)))${match.groupValues[2]}"
            },
        ),
    )
}

@Suppress("unused")
val cleanTopBarPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Initial defaults can be toggled live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val hideXp by booleanOption(
        key = "hideXp",
        default = false,
        title = "Hide XP",
        description = "Initial default for hiding the XP pill in the top bar (can also be toggled live in Settings -> W3Schools patches).",
    )

    val hideStreak by booleanOption(
        key = "hideStreak",
        default = true,
        title = "Hide Streak",
        description = "Initial default for hiding the Streak pill in the top bar (can also be toggled live in Settings -> W3Schools patches).",
    )

    val hideEnergy by booleanOption(
        key = "hideEnergy",
        default = false,
        title = "Hide Energy",
        description = "Initial default for hiding the Energy pill in the top bar (can also be toggled live in Settings -> W3Schools patches).",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val xp = hideXp == true
        val streak = hideStreak != false
        val energy = hideEnergy == true

        JsChunkWorkspace.registerToggle(
            cleanTopBarToggle(
                hideXp = xp,
                hideStreak = streak,
                hideEnergy = energy,
            ),
        )
        JsChunkWorkspace.registerRules(
            PATCH_NAME,
            cleanTopBarRules(
                hideXp = xp,
                hideStreak = streak,
                hideEnergy = energy,
            ),
        )
    }
}
