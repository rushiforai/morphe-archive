/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.web.webSessionFallbackPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/subreddit/SubredditInfoInterceptor;"
private const val COLORS = "Lapp/mix/extension/syncforreddit/subreddit/SubredditColors;"

@Suppress("unused")
val fixSubredditInfoPatch = patch(
    name = "Fix subreddit About and Wiki",
    description = "Fills empty About and Wiki pages from the subreddit's sidebar widgets and wiki pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, webSessionFallbackPatch)

    execute {
        installOkHttpInterceptor(INTERCEPTOR)

        // The failure message is chosen from the error, which the method overwrites before showing it.
        WikiErrorFingerprint.method.apply {
            val message = indexOfFirstInstructionOrThrow(Opcode.CONST_STRING)
            removeInstruction(message)
            addInstructions(
                0,
                """
                    invoke-static {p1}, $INTERCEPTOR->wikiError(Lcom/android/volley/VolleyError;)Ljava/lang/String;
                    move-result-object v0
                """,
            )
        }

        // The About sheet's request and the header's finish together and parse at once.
        SubredditColorsFingerprint.method.apply {
            val create = indexOfFirstInstructionOrThrow {
                opcode == Opcode.NEW_INSTANCE && getReference<TypeReference>()?.type == "Ljava/util/HashMap;"
            }
            val register = getInstruction<OneRegisterInstruction>(create).registerA
            check(getInstruction(create + 1).getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/util/HashMap;" && it.name == "<init>" && it.parameterTypes.isEmpty()
            } == true)
            replaceInstruction(create, "new-instance v$register, $COLORS")
            replaceInstruction(create + 1, "invoke-direct {v$register}, $COLORS-><init>()V")
        }

        // The open subreddit's info is null until its header has loaded, so the sheet requests it itself.
        AboutLoadFingerprint.method.apply {
            val reuse = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.let {
                    it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType.startsWith("L")
                        && it.returnType != "Ljava/lang/String;"
                } == true
            }
            val result = getInstruction<OneRegisterInstruction>(reuse + 1)
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
            // The About sheet's own request, built after the reuse branch.
            val request = implementation!!.instructions.withIndex().first { (index, instruction) ->
                index > reuse && instruction.opcode == Opcode.NEW_INSTANCE
            }.index
            addInstructions(
                reuse + 2,
                "if-eqz v${result.registerA}, :request",
                ExternalLabel("request", getInstruction(request)),
            )
        }
    }
}
