package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.skipHomeThreadsWhen
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideVideoPostsPatch = patch(
    name = "Hide Video Posts",
    description = "Filters video posts from the home and forum feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        skipHomeThreadsWhen("isVideoThreadType")

        val thread = "Lcom/baidu/tbadk/core/data/ThreadData;"
        val legacy = classDefByStrings("frs_service_version_").flatMap { it.methods }.single {
            it.name == "convertThreadInfoToThreadData" && it.returnType == "V" &&
                it.parameterTypes == listOf("Ltbclient/FrsPage/DataRes;", "Ljava/util/List;", "J")
        }.getMutableMethod()
        val parse = legacy.referenceIndex(Opcode.INVOKE_VIRTUAL, "$thread->parserProtobuf(Ltbclient/ThreadInfo;)V")
        val next = legacy.referenceIndex(Opcode.INVOKE_INTERFACE, "Ljava/util/Iterator;->hasNext()Z")
        val data = legacy.registerName((checkNotNull(legacy.implementation).instructions[parse] as FiveRegisterInstruction).registerC)
        legacy.addInstructions(
            parse + 1,
            """
                invoke-virtual {$data}, $thread->isVideoThreadType()Z
                move-result t0
                if-nez t0, :next
            """,
            ExternalLabel("next", next)
        )

        val layout = "Ltbclient/LayoutFactory;"
        val businessInfo = classDefByStrings("feed_stagger_layout").flatMap { it.methods }.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes == listOf(layout, "Ljava/lang/String;") && it.returnType == "Ljava/lang/String;" &&
                it.hasString("feed_stagger_layout") && it.hasString("multi_thread_card")
        }

        fun MutableMethod.skipVideo(index: Int, item: String, skip: Int) {
            addInstructions(
                index,
                """
                    const-string t0, "is_video_card"
                    invoke-static {$item, t0}, $businessInfo
                    move-result-object t0
                    const-string t1, "1"
                    invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result t0
                    if-nez t0, :skip
                """,
                ExternalLabel("skip", skip)
            )
        }

        val home = classDefByStrings("commonLogParams").flatMap { it.methods }.single {
            it.parameterTypes == listOf(layout, "Ljava/util/Map;", "Z") &&
                it.hasString("layoutFactory") && it.hasString("commonLogParams")
        }.getMutableMethod()
        val body = checkNotNull(home.implementation).instructions
        val read = home.referenceIndex(Opcode.IGET_OBJECT, "$layout->layout:Ljava/lang/String;")
        val item = home.registerName((body[read] as TwoRegisterInstruction).registerB)
        val skip = (read until body.lastIndex).single {
            body[it].opcode == Opcode.CONST_4 && (body[it] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                body[it + 1].opcode == Opcode.RETURN_OBJECT &&
                (body[it] as OneRegisterInstruction).registerA == (body[it + 1] as OneRegisterInstruction).registerA
        }
        home.skipVideo(read, item, skip)

        val forum = classDefByStrings("BaseForumResParser").flatMap { it.methods }.single {
            it.returnType == "Ljava/util/List;" && it.hasString("template_stub_hot_forum_group") &&
                it.hasString("BaseForumResParser")
        }.getMutableMethod()
        val cast = forum.referenceIndex(Opcode.CHECK_CAST, layout)
        val instructions = checkNotNull(forum.implementation).instructions
        val loop = (0 until cast).single {
            instructions[it].getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->hasNext()Z"
        }
        forum.skipVideo(cast + 1, forum.registerName((instructions[cast] as OneRegisterInstruction).registerA), loop)
    }
}
