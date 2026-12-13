/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/share/SanitizeShareLinksPatch.kt
// Kotlin / Morphe Patcher / Strips tracking parameters (si, utm_*, context, ...) from Spotify share links.
// Own RE of 9.2.8.2987: a static helper `(String url, String token): String` (obfuscated `p.uxv1.h`) appends the
// per-share `si=` token (literals "?si=", "&si=", "si="). It is found structurally by those three literals and every
// `return-object` is routed through SpotifyShareLink.sanitize(String), so the appended token is removed again.
// Static/dexlib2 verified only; the share flow is login-gated (MANUAL_TEST_REQUIRED). Other share paths that
// bypass this helper (e.g. server-provided short links) are NOT covered.

package app.zaxor.patches.spotify.share

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val SHARE_SI_LITERALS = setOf("?si=", "&si=", "si=")
private const val STRING = "Ljava/lang/String;"

/** Static `(String, String): String` method containing all three `si=` literals. */
internal fun isShareTokenAppender(m: Method): Boolean {
    if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != STRING) return false
    if (m.parameterTypes.size != 2 || m.parameterTypes.any { it.toString() != STRING }) return false
    val impl = m.implementation ?: return false
    val strings = impl.instructions
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? StringReference }
        .map { it.string }.toSet()
    return strings.containsAll(SHARE_SI_LITERALS)
}

@Suppress("unused")
val sanitizeShareLinksPatch = patch(
    name = "Clean Spotify tracking share URLs",
    description = "Removes tracking parameters (si, utm_*, context) from Spotify links you share or copy.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SANITIZE_SHARE_LINKS)
        var patched = 0
        classDefForEach { cd ->
            val target = cd.methods.firstOrNull(::isShareTokenAppender) ?: return@classDefForEach
            val m = mutableClassDefBy(cd).methods.first { it == target }
            val insns = m.implementation!!.instructions.toList()
            for (idx in insns.indices.reversed()) {
                val i = insns[idx]
                if (i.opcode != Opcode.RETURN_OBJECT) continue
                val reg = (i as OneRegisterInstruction).registerA
                if (reg > 15) throw PatchException("Return register v$reg out of invoke range")
                m.addInstructions(
                    idx,
                    "invoke-static {v$reg}, ${EXTENSION_PREFIX}SpotifyShareLink;->sanitize($STRING)$STRING\n" +
                        "move-result-object v$reg",
                )
            }
            patched++
        }
        if (patched == 0) throw PatchException("Share-link `si=` helper not found")
    }
}