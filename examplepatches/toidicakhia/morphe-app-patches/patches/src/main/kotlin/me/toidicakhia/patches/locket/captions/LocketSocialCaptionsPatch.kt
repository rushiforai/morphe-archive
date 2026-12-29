/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketSendCaptionSectionsCollectorFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/captions/social/LocketSocialCaptionSettings;"
private const val SOCIAL = "Lme/toidicakhia/extension/locket/captions/social/LocketSocialCaptions;"

/** Inserts after CHECK_CAST List: native p0 is the Collector's regular input argument. */
private fun addToNativeCaptionCollector(hostMethod: String) {
    LocketSendCaptionSectionsCollectorFingerprint.matchSingle().method.apply {
        val cast = instructions.indexOfLast {
            it.opcode == Opcode.CHECK_CAST &&
                (it as? ReferenceInstruction)?.reference.toString() == "Ljava/util/List;"
        }
        if (cast < 0) throw PatchException("Caption sections collector must produce a checked List")
        val sections = (instructions[cast] as OneRegisterInstruction).registerA
        addInstructions(
            cast + 1,
            """
                invoke-static/range {v$sections .. v$sections}, $SOCIAL->$hostMethod(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$sections
                check-cast v$sections, Ljava/util/List;
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val locketMapLocationCaptionPatch = patch(
    name = "Map location caption",
    description = "Optional custom static caption for a user Map URL or signed latitude/longitude " +
        "and label; never a native Map card or a location lookup.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketCustomCaptionsPatch)
    extendWith("extensions/extension.mpe")
    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markMapLocationCaptionPatchApplied()V",
        )
        addToNativeCaptionCollector("addMapLocationCaptions")
    }
}

@Suppress("unused")
val locketInstagramCaptionPatch = patch(
    name = "Instagram branded caption",
    description = "Optional custom locally supplied username/ID with plain branded text and gradient; " +
        "never an Instagram platform card or profile lookup.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketCustomCaptionsPatch)
    extendWith("extensions/extension.mpe")
    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markInstagramCaptionPatchApplied()V",
        )
        addToNativeCaptionCollector("addInstagramCaptions")
    }
}
