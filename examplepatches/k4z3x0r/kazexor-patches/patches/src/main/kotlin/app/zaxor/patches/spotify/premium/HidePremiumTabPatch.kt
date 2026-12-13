/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/premium/HidePremiumTabPatch.kt
// Kotlin / Morphe Patcher / Live-toggleable hide of Spotify's Premium bottom-nav tab and marketing entry flags.

package app.zaxor.patches.spotify.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_ADS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.resolveFlagGettersByKeys
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val PREMIUM_FLAG_KEYS = listOf(
    "enable_premium_marketing",
    "premium_tab_enabled",
    "premium_tab_shows_on_tablets",
)

internal fun premiumGetterNames(owner: String, instructions: List<Instruction>): Set<String> =
    resolveFlagGettersByKeys(owner, instructions, PREMIUM_FLAG_KEYS)

internal fun isPremiumFlagBuilder(m: Method): Boolean =
    m.returnType == "Ljava/util/List;" && m.parameterTypes.isEmpty() && m.implementation?.instructions?.any {
        it is ReferenceInstruction && (it.reference as? StringReference)?.string == "premium_tab_enabled"
    } == true

internal fun isPremiumConfigClass(cd: ClassDef): Boolean = cd.methods.any(::isPremiumFlagBuilder)

@Suppress("unused")
val hidePremiumTabPatch = patch(
    name = "Strip Premium tab & upgrade banners",
    description = "Turns off Spotify's Premium bottom-navigation tab and Premium marketing entry flags (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_PREMIUM_TAB)
        var patched = 0
        classDefForEach { cd ->
            if (!isPremiumConfigClass(cd)) return@classDefForEach
            val builder = cd.methods.first(::isPremiumFlagBuilder)
            val getters = premiumGetterNames(cd.type, builder.implementation!!.instructions.toList())
            if (getters.isEmpty()) throw PatchException("Premium flag getters not found in ${cd.type}")
            val mutable = mutableClassDefBy(cd)
            for (name in getters) {
                val m = mutable.methods.first { it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                if ((m.implementation?.registerCount ?: 0) < 2) throw PatchException("No free register in $name")
                val origEntry = m.getInstruction(0)
                val lbl = "zx_prem_$patched"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isHidePremiumTabEnabled()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel(lbl, origEntry),
                )
                patched++
            }
        }
        if (patched == 0) throw PatchException("Premium tab configuration class not found")
    }
}
