/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Full-res avatar viewer & save.

package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import me.toidicakhia.patches.locket.LocketAvatarComposableFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketRemoteImageComposableFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val AVATAR_HOOK = "Lme/toidicakhia/extension/locket/ui/LocketAvatarHook;"

private fun requireLocalRegisters(method: Method, minLocals: Int, label: String) {
    val implementation = method.implementation
        ?: throw PatchException("$label has no mutable implementation.")
    val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
    val paramRegisters = (if (isStatic) 0 else 1) + method.parameters.sumOf {
        if (it.type == "J" || it.type == "D") 2 else 1
    }
    val localRegisters = implementation.registerCount - paramRegisters
    if (localRegisters < minLocals) {
        throw PatchException(
            "Expected at least $minLocals local registers in $label, found $localRegisters."
        )
    }
}

@Suppress("unused")
val locketFullResAvatarPatch = bytecodePatch(
    name = "Full-res avatar viewer & save",
    description = "Long-press any profile avatar to preview it in full resolution, save it to " +
        "Pictures/Locket, or copy its URL. Toggleable in Locket Extra.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markFullResAvatarPatchApplied()V")
        }

        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $AVATAR_HOOK->onActivityResumed(Landroid/app/Activity;)V"
        )

        // Lud7;->k: regCount=94, paramRegs=15 (p0=r79 url, p4=r83 Modifier, p14=r93 $default), locals=79.
        // Because p0/p4/p14 are >= 16, copy into low locals v0..v2 before 4-bit invoke-static.
        // If caller omitted modifier (p4 == null, p14 & 8 != 0), pass Modifier.Companion (Lj3a;->a)
        // and clear default bit 3 of p14 only when wrapAvatarModifier returns a wrapped Modifier.
        val avatarMethod = LocketAvatarComposableFingerprint.matchSingle().method
        requireLocalRegisters(avatarMethod, 3, "avatar composable (ud7.k)")
        avatarMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p4
                if-nez v1, :locket_avatar_wrap
                sget-object v1, Lj3a;->a:Lj3a;
                :locket_avatar_wrap
                invoke-static {v0, v1}, $AVATAR_HOOK->wrapAvatarModifier(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lm3a;
                if-eq v2, v1, :locket_avatar_done
                move-object/16 p4, v2
                move/from16 v0, p14
                and-int/lit8 v0, v0, -0x9
                move/16 p14, v0
                :locket_avatar_done
                nop
            """.trimIndent()
        )

        // Lxu9;->e: regCount=48, paramRegs=16 (p0=r32 url, p1=r33 tag, p2=r34 required Modifier), locals=32.
        val remoteImageMethod = LocketRemoteImageComposableFingerprint.matchSingle().method
        requireLocalRegisters(remoteImageMethod, 3, "remote image composable (xu9.e)")
        remoteImageMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                move-object/from16 v2, p2
                invoke-static {v0, v1, v2}, $AVATAR_HOOK->wrapTaggedImageModifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lm3a;
                move-object/16 p2, v2
            """.trimIndent()
        )
    }
}
