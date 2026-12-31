/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram declarations of the same names. See scripts/port-hushgram.py.
 */
package app.hushgram.patches.instagram.misc.extension

import app.crimera.patches.instagram.misc.extension.hooks.instagramInitHook
import app.crimera.patches.instagram.misc.extension.sharedExtensionPatch
import app.hushgram.patches.shared.misc.extension.HUSH_UTILS_DESCRIPTOR
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.registersUsed
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val CONTEXT = "$HUSH_UTILS_DESCRIPTOR->setContext(Landroid/content/Context;)V"
private const val START = "$HUSH_EXTENSION_PACKAGE/VetraStart;->onApplicationCreate(Landroid/content/Context;)V"

/**
 * Merges Vetra's extension and starts the ported features in the application's onCreate. Vetra's own
 * hook there goes in last and in the same place, so it has the context before this call.
 */
internal val instagramExtensionPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        instagramInitHook.fingerprint.method.apply {
            val superCall = indexOfFirstInstructionOrThrow(Opcode.INVOKE_SUPER)
            val application = getInstruction(superCall).registersUsed[0]
            addInstructions(
                superCall + 1,
                """
                    invoke-static/range { v$application .. v$application }, $CONTEXT
                    invoke-static/range { v$application .. v$application }, $START
                """,
            )
        }
    }
}
