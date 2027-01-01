/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.CreateOkHttpClientFingerprint
import app.mix.patches.reddit.sync.shared.captureOkHttpClient
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PRELOAD = "Lapp/mix/extension/syncforreddit/subreddit/PostsPreload;"
private const val POSTS_ADDRESS = "mix_postsAddress"

@Suppress("unused")
val preloadSubredditPostsPatch = patch(
    name = "Preload subreddit posts",
    description = "Opens subreddits faster by loading their posts and details at the same time.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        captureOkHttpClient(PRELOAD)
        // Later than the other interceptors, which are added as soon as the builder exists.
        CreateOkHttpClientFingerprint.method.apply {
            val protocols = instructions.indexOfFirst { it.getReference<MethodReference>()?.name == "protocols" }
            val builder = getInstruction<OneRegisterInstruction>(protocols + 1).registerA
            addInstructions(
                protocols + 2,
                "invoke-static {v$builder}, $PRELOAD->install(Lokhttp3/OkHttpClient\$Builder;)Lokhttp3/OkHttpClient\$Builder;",
            )
        }

        val presenter = LoadPostsFingerprint.classDef
        fun isRequest(reference: MethodReference?) =
            reference?.name == "<init>" && reference.parameterTypes.size == 10

        val load = presenter.methods.single { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions?.any { isRequest(it.getReference<MethodReference>()) } == true
        }
        // Builds Sync's own posts request for its address, without sending it.
        val address = MutableMethod(
            ImmutableMethod(
                load.definingClass, POSTS_ADDRESS, load.parameters, "Ljava/lang/String;", load.accessFlags,
                null, null, load.implementation,
            ),
        )
        address.apply {
            val create = instructions.indexOfFirst { isRequest(it.getReference<MethodReference>()) }
            val request = instructions.take(create).last { it.opcode == Opcode.NEW_INSTANCE &&
                it.getReference<TypeReference>()?.type ==
                    instructions[create].getReference<MethodReference>()?.definingClass } as OneRegisterInstruction
            check(instructions[create + 1].opcode == Opcode.INVOKE_STATIC)
            check(instructions[create + 2].opcode == Opcode.RETURN_VOID)
            // Replaces sending the request.
            replaceInstruction(
                create + 1,
                "invoke-virtual/range {v${request.registerA} .. v${request.registerA}}, Lcom/android/volley/Request;->getUrl()Ljava/lang/String;",
            )
            replaceInstruction(create + 2, "move-result-object v0")
            addInstructions(create + 3, "return-object v0")
            // The second flag records a visit to the subreddit, which is left to the real request.
            val visit = getInstruction<RegisterRangeInstruction>(create).startRegister + 8
            addInstructions(create, "const/16 v$visit, 0x0")
            val limited = instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            replaceInstruction(limited, "const/4 v0, 0x0")
            addInstructions(limited + 1, "return-object v0")
        }
        presenter.methods.add(address)

        LoadPostsFingerprint.method.apply {
            val about = instructions.indexOfFirst {
                it.opcode == Opcode.NEW_INSTANCE &&
                    it.getReference<TypeReference>()?.type == SubredditInfoParseFingerprint.classDef.type
            }
            check(about > 0)
            addInstructions(
                about,
                """
                    invoke-virtual/range {p0 .. p1}, ${load.definingClass}->$POSTS_ADDRESS(Z)Ljava/lang/String;
                    move-result-object t0
                    invoke-static {t0}, $PRELOAD->expect(Ljava/lang/String;)V
                """,
            )
        }
    }
}
