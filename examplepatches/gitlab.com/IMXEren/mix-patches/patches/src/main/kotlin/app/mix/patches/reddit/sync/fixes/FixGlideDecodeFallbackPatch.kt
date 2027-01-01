/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Use Glide's normal decode error path so it can record the cause and try another source. */
@Suppress("unused")
val fixGlideDecodeFallbackPatch = patch(
    name = "Fix Glide decode fallback",
    description = "Lets Glide report a missing decoder and try another image source.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val method = GlideDecodeFromFetcherFingerprint.method
        val glideException = classDefBy {
            it.sourceFile == "GlideException.java" && it.superclass == "Ljava/lang/Exception;"
        }.type
        val lookup = method.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()
                ?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/Class;")
        }
        check(lookup >= 0 && method.getInstruction(lookup + 1).opcode == Opcode.MOVE_RESULT_OBJECT)
        val loadPath = (method.getInstruction(lookup + 1) as OneRegisterInstruction).registerA
        val decode = lookup + 2
        method.addInstructions(decode, """
            if-nez v$loadPath, :decode
            new-instance t0, Ljava/lang/IllegalStateException;
            const-string t1, "No Glide decode path for fetched data"
            invoke-direct {t0, t1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
            new-instance t2, $glideException
            const-string t1, "Unable to decode fetched data"
            invoke-direct {t2, t1, t0}, $glideException-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V
            throw t2
        """.trimIndent(), ExternalLabel("decode", method.getInstruction(decode)))
    }
}
