/*
 * Copyright (C) 2026 gogamid
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Journey (and other presets) use an icon pack. Projectivy resolves pack art by
 * exact `package/activity`, but compiled appfilters keep stale component names:
 *
 *   CloudStream    -> AccountSelectActivity   (app now exposes ...Activity2)
 *   GeForce NOW    -> com.nvidia.tegrazone3   (app renamed to com.nvidia.geforcenow)
 *
 * On a miss the card falls back to the app's TV banner and skips the pack tint.
 * This patch adds a tiny alias fallback in front of the pack lookup. It only
 * returns a URI when the active pack really ships the named drawable, so packs
 * with correct mappings (or without that art) behave exactly as before.
 */
package app.gogamid.morphed.patches.projectivy

import app.gogamid.morphed.patches.shared.Constants.COMPATIBILITY_PROJECTIVY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val ALIASES = "Lapp/gogamid/morphed/extension/projectivy/IconPackAliases;"

private object IconPackLookupFingerprint : Fingerprint(
    returnType = "Landroid/net/Uri;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    custom = { method, classDef ->
        method.name == "a" &&
            classDef.fields.any { it.name == "c" && it.type == "Landroid/content/res/Resources;" } &&
            classDef.fields.any { it.name == "d" && it.type == "Ljava/lang/String;" } &&
            method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference
                    ?.toString()?.contains("Ljava/util/Locale;->ROOT:") == true
            } == true
    },
)

@Suppress("unused")
val fixIconPackComponentMismatchPatch = bytecodePatch(
    name = "Fix icon pack for renamed apps",
    description = "Optional: uses the icon pack's art when its appfilter still names an old package or activity (CloudStream, GeForce NOW). Off by default because it switches those two cards from their colourful banners to the pack's tinted artwork.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PROJECTIVY)
    extendWith("extensions/extension.mpe")

    execute {
        val method = IconPackLookupFingerprint.method
        val holder = method.definingClass
        method.addInstructions(
            0,
            """
                sget-object v1, $holder->c:Landroid/content/res/Resources;
                sget-object v2, $holder->d:Ljava/lang/String;
                invoke-static {p0, p1, v1, v2}, $ALIASES->resolve(Ljava/lang/String;Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v0
                if-eqz v0, :morphed_iconpack_lookup
                return-object v0
                :morphed_iconpack_lookup
            """.trimIndent(),
        )
    }
}
