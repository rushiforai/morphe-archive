/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed.postbuttons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.ads.descriptor
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.parameterRegister
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.FUNCTION0
import app.zaxor.patches.threads.misc.settings.implementFunction0
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COUNTS_PATCH = "Hide engagement counts (Zen mode)"
private const val CONFIRM_PATCH = "Confirm before Like & Repost"
private const val ENGAGEMENT_COUNTS = "$EXTENSION_PACKAGE/feed/EngagementCounts;"
private const val CONFIRM_ACTIONS = "$EXTENSION_PACKAGE/feed/ConfirmPostActions;"
private const val CONFIRM_ACTION_CLASS = "$EXTENSION_PACKAGE/feed/ConfirmPostActions\$ConfirmingAction;"
private const val COUNT_STAGGER = "Lcom/instagram/barcelona/feed/post/ui/animation/CountStaggerKt;"

@Suppress("unused")
val hideEngagementCountsPatch = bytecodePatch(
    name = COUNTS_PATCH,
    description = "Hides like, reply, repost, and share numbers under posts (Zen mode) while keeping every " +
        "action button visible and tappable. Starts off in Threads X0R settings > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideEngagementCounts")

        val ufiRenderer = findUnifiedUfiButtonRenderer()
        val params = ufiRenderer.parameterTypes.map { it.toString() }
        val countIdx = params.indexOf("I")
        if (countIdx < 0) {
            throw PatchException("$COUNTS_PATCH: unified UFI renderer has no int count parameter")
        }
        val stringIndices = params.withIndex().filter { it.value == "Ljava/lang/String;" }.map { it.index }
        if (stringIndices.size < 2) {
            throw PatchException("$COUNTS_PATCH: unified UFI renderer has fewer than 2 String parameters")
        }
        val countTextIdx = stringIndices[1]

        val countRegNum = ufiRenderer.parameterRegisterNumber(countIdx)
        val countTextRegNum = ufiRenderer.parameterRegisterNumber(countTextIdx)
        if (countRegNum > 255 || countTextRegNum > 255) {
            throw PatchException("$COUNTS_PATCH: UFI count registers (v$countRegNum, v$countTextRegNum) exceed 8-bit bound")
        }
        val countReg = ufiRenderer.parameterRegister(countIdx)
        val countTextReg = ufiRenderer.parameterRegister(countTextIdx)

        mutableClassDefBy(ufiRenderer.definingClass).findMutableMethodOf(ufiRenderer).addInstructions(
            0,
            """
                invoke-static/range { $countReg .. $countReg }, $ENGAGEMENT_COUNTS->filterCount(I)I
                move-result $countReg
                invoke-static/range { $countTextReg .. $countTextReg }, $ENGAGEMENT_COUNTS->filterCountText(Ljava/lang/String;)Ljava/lang/String;
                move-result-object $countTextReg
            """,
        )

        enableStatus("hideEngagementCounts")
    }
}

/**
 * Structurally locates Threads' unified UFI action button composable (used by Like, Reply,
 * Repost, and Share buttons): the single static void method invoking `CountStaggerKt` whose
 * parameters include 3 Strings, 2 Function0s, at least 5 ints, 2 longs, and at least 5 booleans.
 */
private fun BytecodePatchContext.findUnifiedUfiButtonRenderer(): Method {
    val matches = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in classDef.methods) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V") continue
            val params = method.parameterTypes.map { it.toString() }
            if (params.size < 20) continue
            if (params.count { it == "Ljava/lang/String;" } != 3) continue
            if (params.count { it == FUNCTION0 } != 2) continue
            if (params.count { it == "I" } < 5 || params.count { it == "J" } < 2 || params.count { it == "Z" } < 5) continue
            val insns = method.implementation?.instructions ?: continue
            val usesCountStagger = insns.any { ins ->
                (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ins.getReference<MethodReference>()?.definingClass == COUNT_STAGGER
            }
            if (usesCountStagger) matches += method
        }
    }
    return matches.distinctBy { it.descriptor() }
        .singleOrPatchException("$COUNTS_PATCH: the unified UFI button renderer invoking $COUNT_STAGGER")
}

@Suppress("unused")
val confirmPostActionsPatch = bytecodePatch(
    name = CONFIRM_PATCH,
    description = "Asks for confirmation before liking or reposting a post so accidental taps while scrolling " +
        "never trigger likes or reposts. Each action has its own instant toggle in Threads X0R settings > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("confirmPostActions")

        val likeButton = postButtonFunction(PostButton.LIKE)
        val likeClickIndices = likeButton.parameterTypes.withIndex()
            .filter { it.value.toString() == FUNCTION0 }
            .map { it.index }
        val likeClickIdx = likeClickIndices
            .singleOrPatchException("$CONFIRM_PATCH: LikeButton's single Function0 click parameter")
        val likeClickNum = likeButton.parameterRegisterNumber(likeClickIdx)
        if (likeClickNum > 255) {
            throw PatchException("$CONFIRM_PATCH: Like click register v$likeClickNum exceeds 8-bit move-result-object bound")
        }
        val likeClickReg = likeButton.parameterRegister(likeClickIdx)

        val repostButton = postButtonFunction(PostButton.REPOST)
        val repostClickIndices = repostButton.parameterTypes.withIndex()
            .filter { it.value.toString() == FUNCTION0 }
            .map { it.index }
        if (repostClickIndices.size < 2) {
            throw PatchException("$CONFIRM_PATCH: RepostButton expected at least 2 Function0 parameters (onClick, onLongClick)")
        }
        val repostClickIdx = repostClickIndices[0]
        val repostClickNum = repostButton.parameterRegisterNumber(repostClickIdx)
        if (repostClickNum > 255) {
            throw PatchException("$CONFIRM_PATCH: Repost click register v$repostClickNum exceeds 8-bit move-result-object bound")
        }
        val repostClickReg = repostButton.parameterRegister(repostClickIdx)

        implementFunction0(CONFIRM_ACTION_CLASS)
        writeStub(
            CONFIRM_ACTIONS,
            "invokeDelegate",
            2,
            """
                check-cast p0, $FUNCTION0
                invoke-interface { p0 }, $FUNCTION0->invoke()Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
        )

        likeButton.addInstructions(
            0,
            """
                invoke-static/range { $likeClickReg .. $likeClickReg }, $CONFIRM_ACTIONS->wrapLike(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $likeClickReg
                check-cast $likeClickReg, $FUNCTION0
            """,
        )

        repostButton.addInstructions(
            0,
            """
                invoke-static/range { $repostClickReg .. $repostClickReg }, $CONFIRM_ACTIONS->wrapRepost(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $repostClickReg
                check-cast $repostClickReg, $FUNCTION0
            """,
        )

        enableStatus("confirmPostActions")
    }
}
