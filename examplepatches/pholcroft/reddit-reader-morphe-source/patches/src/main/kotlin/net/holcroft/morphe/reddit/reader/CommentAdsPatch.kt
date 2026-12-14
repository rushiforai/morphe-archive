package net.holcroft.morphe.reddit.reader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.ad.hideAdsPatch
import app.morphe.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val HIDE = "Lapp/morphe/extension/reddit/patches/HideAdsPatch;->hideCommentAds()Z"
private const val EMPTY = "Lcom/reddit/ads/impl/postdetail/RedditPostDetailAdLoader\$loadPostDetailAds\$2;"

@Suppress("unused")
val commentAdsPatch = patch(
    name = "Complete hidden comment ads",
    description = "Uses Reddit's empty ad result when Hide comment ads is on. Keeps comment loading active."
) {
    compatibleWith(COMPATIBILITY_REDDIT.excluding(
        *COMPATIBILITY_REDDIT.targets.mapNotNull { it.version }.filter { it != "2026.40.0" }.toTypedArray()
    ))
    dependsOn(hideAdsPatch)

    execute {
        // Pinned Morphe dev.11 returns before LoadAdsCombinedCall. Keep its feed
        // filters and placeholder handling, but let Reddit run the comment event.
        mutableClassDefBy("Lcom/reddit/comments/presentation/CommentsViewModel;").methods.single {
            it.name == "K" && it.parameterTypes == listOf("Z", "Li7c;", "I") && it.returnType == "V"
        }.apply {
            val body = implementation!!.instructions.toList()
            check(body.take(5).map { it.opcode } == listOf(
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP
            ) && (body.first() as ReferenceInstruction).reference.toString() == HIDE)
            removeInstructions(0, 5)
        }

        // On 2640091 this loader has a single caller, OnLoadPostDetailAdsEventHandler.
        // Reuse its own no-ad Flow so the same reducer clears ad maps and publishes
        // Loaded(false) to RedditCommentTreeStore without starting the ad request.
        mutableClassDefBy("Lcom/reddit/ads/impl/postdetail/b;").methods.single {
            it.name == "b" && it.parameterTypes == listOf("Lyg20;") && it.returnType == "Lneb0;"
        }.apply {
            val body = implementation!!.instructions.toList()
            val empty = body.indices.single {
                body[it].opcode == Opcode.NEW_INSTANCE && (body[it] as ReferenceInstruction).reference.toString() == EMPTY
            }
            val ctor = body[empty + 1] as FiveRegisterInstruction
            check(implementation!!.registerCount == 6 && body[0].opcode == Opcode.IGET_OBJECT &&
                (body[0] as ReferenceInstruction).reference.toString() == "Lyg20;->a:Ljava/lang/String;" &&
                ctor.opcode == Opcode.INVOKE_DIRECT && ctor.registerD == 3 &&
                (ctor as ReferenceInstruction).reference.toString() == "$EMPTY-><init>(Lurc;)V" &&
                body[empty + 4].opcode == Opcode.RETURN_OBJECT)
            addInstructions(0, """
                invoke-static {}, $HIDE
                move-result v0
                if-eqz v0, :stock
                const/4 v3, 0x0
                goto :empty
            """, ExternalLabel("stock", getInstruction(0)), ExternalLabel("empty", getInstruction(empty)))
        }
    }
}
