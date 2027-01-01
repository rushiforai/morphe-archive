/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.web.webSessionFallbackPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/subreddit/SubredditInfoInterceptor;"
private const val SIDEBAR = "Lapp/mix/extension/syncforreddit/subreddit/SubredditSidebar;"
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

        val parse = SubredditInfoParseFingerprint.method.instructions
        val conversion = parse.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.let { method ->
                method.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    method.returnType == "Ljava/lang/String;"
            } == true
        }
        val toHtml = parse[conversion].getReference<MethodReference>()!!
        val description = parse[conversion + 2].getReference<FieldReference>()!!
        val id = parse.take(conversion).last {
            it.opcode == Opcode.IPUT_OBJECT && it.getReference<FieldReference>()?.type == "Ljava/lang/String;"
        }.getReference<FieldReference>()!!

        // Tells the extension which description the sheet shows, so it can add the sidebar below it.
        lateinit var showHtml: MethodReference
        mutableClassDefBy(ABOUT_FRAGMENT).methods.single { method ->
            method.implementation?.instructions?.any {
                it.getReference<FieldReference>()?.toString() == description.toString()
            } == true
        }.apply {
            val read = instructions.indexOfFirst {
                it.getReference<FieldReference>()?.toString() == description.toString()
            }
            val show = getInstruction<FiveRegisterInstruction>(read + 1)
            showHtml = show.getReference<MethodReference>()!!
            val info = getInstruction(read - 1).getReference<FieldReference>()!!
            check(info.type == description.definingClass && showHtml.parameterTypes == listOf("Ljava/lang/String;"))
            val subreddit = instructions.take(read).mapNotNull { it.getReference<FieldReference>() }
                .last { it.definingClass == ABOUT_FRAGMENT && it.type == "Ljava/lang/String;" }
            addInstructions(
                read + 2,
                """
                    iget-object t0, p0, $subreddit
                    iget-object t1, p1, $info
                    iget-object t1, t1, $id
                    invoke-static {v${show.registerC}, v${show.registerD}, t0, t1}, $SIDEBAR->shown(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                """,
            )
        }
        mutableClassDefBy(SIDEBAR).define(
            "render",
            listOf("Landroid/view/View;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
            "V",
            """
                invoke-static {p2, p3}, $toHtml
                move-result-object v0
                invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                check-cast p0, ${showHtml.definingClass}
                invoke-virtual {p0, v0}, $showHtml
                return-void
            """.trimIndent(),
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        )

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
