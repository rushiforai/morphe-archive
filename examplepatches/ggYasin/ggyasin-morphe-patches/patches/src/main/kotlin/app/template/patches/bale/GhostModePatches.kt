package app.template.patches.bale

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.bale.shared.COMPATIBILITY_BALE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val baleHideReadReceiptsPatch = bytecodePatch(
    name = "Hide read receipts",
    description = "Does not tell the server that you read messages. Chats are still marked as read on this phone. " +
        "Choosing Mark as read in the chat list still tells the server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        // Skip the request and run the app's own success path, so local read state stays consistent.
        MessageReadFingerprint.method.addInstructions(
            0,
            """
            new-instance v0, Lir/nasim/dk6;
            invoke-direct {v0, p1, p2, p3}, Lir/nasim/dk6;-><init>(Lir/nasim/ikh;J)V
            invoke-virtual {p0}, Lir/nasim/u4d;->i0()Lir/nasim/ae;
            move-result-object v1
            const/4 v2, 0x0
            invoke-virtual {v1, v0, v2}, Lir/nasim/ae;->a(Ljava/lang/Object;Lir/nasim/ae;)V
            return-void
            """,
        )
    }
}

@Suppress("unused")
val baleHideTypingPatch = bytecodePatch(
    name = "Hide typing status",
    description = "Does not send typing, recording or uploading activity to others.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        TypingFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                instance-of v0, p1, Lir/nasim/zwg;
                if-eqz v0, :original
                return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

@Suppress("unused")
val baleAppearOfflinePatch = bytecodePatch(
    name = "Appear offline",
    description = "Always reports your presence as offline, also while the app is open.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        SetOnlineFingerprint.method.apply {
            // `val online = this.l0` right before the request is built.
            val reads = instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).name == "l0"
            }
            check(reads.size == 1) { "Expected one online-state read, found ${reads.size}" }
            val (index, instruction) = reads.single()
            replaceInstruction(index, "const/4 v${(instruction as TwoRegisterInstruction).registerA}, 0x0")
        }
    }
}

@Suppress("unused")
val baleHideStoryViewsPatch = bytecodePatch(
    name = "Hide story views",
    description = "Does not report that you viewed a story. The story is still marked as seen on this phone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        StoryViewFingerprint.method.apply {
            val builders = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.name == "newBuilder" &&
                    reference.definingClass == "Lai/bale/proto/StoryOuterClass\$RequestReactToStory;"
            }
            check(builders.size == 1) { "Expected one story view request, found ${builders.size}" }
            // Return Unit instead of building and sending the "view" reaction.
            addInstructions(
                builders.single().index,
                """
                sget-object v0, Lir/nasim/i5p;->a:Lir/nasim/i5p;
                return-object v0
                """,
            )
        }
    }
}

@Suppress("unused")
val baleNoPostViewCountPatch = bytecodePatch(
    name = "Do not count channel post views",
    description = "Still shows view counts on channel posts without adding your view to them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        MessageViewsFingerprint.method.apply {
            // R8 folded setIncrement(true) into a one-argument static setter; removing it leaves false.
            val request = "Lai/bale/proto/AbacusOuterClass\$RequestGetMessagesViews;"
            val setters = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == request && reference.returnType == "V" &&
                    reference.parameterTypes.map { it.toString() } == listOf(request)
            }
            check(setters.size == 1) { "Expected one view increment setter, found ${setters.size}" }
            removeInstruction(setters.single().index)
        }
    }
}
