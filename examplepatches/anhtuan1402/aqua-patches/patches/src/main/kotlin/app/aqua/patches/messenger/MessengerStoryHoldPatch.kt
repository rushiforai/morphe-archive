package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STORY_FINISHED = "story_playback_finished"
private const val MONTAGE_VIEWER = "Lcom/facebook/messaging/montage/viewer/MontageViewerFragment;"

private class StoryAdvance(val index: Int, val callback: MethodReference, val scratch: Int)

private fun Method.stringLiterals(): List<String> =
    implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }.orEmpty()

private fun Method.storyAdvance(): StoryAdvance? {
    if (!AccessFlags.PUBLIC.isSet(accessFlags) ||
        AccessFlags.STATIC.isSet(accessFlags) ||
        parameterTypes.isNotEmpty() ||
        returnType != "V"
    ) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (STORY_FINISHED !in stringLiterals()) return null
    val page = implementation!!.registerCount - 1
    val calls = code.indices.filter { i ->
        val call = code[i] as? FiveRegisterInstruction ?: return@filter false
        val target = (call as ReferenceInstruction).reference as? MethodReference ?: return@filter false
        (call.opcode == Opcode.INVOKE_VIRTUAL || call.opcode == Opcode.INVOKE_INTERFACE) &&
            call.registerCount == 2 &&
            call.registerD == page &&
            target.parameterTypes.size == 1 &&
            target.returnType == "V" &&
            code.getOrNull(i + 1)?.opcode == Opcode.RETURN_VOID &&
            code.getOrNull(i - 1)?.let {
                it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == call.registerC
            } == true
    }
    val at = calls.singleOrNull() ?: return null
    if (at in jumpTargets()) return null
    val call = code[at] as FiveRegisterInstruction
    val scratch = (0 until page).firstOrNull { it != call.registerC } ?: return null
    return StoryAdvance(at, (call as ReferenceInstruction).reference as MethodReference, scratch)
}

private fun Method.isStoryAdvanceCallback(): Boolean =
    implementation?.instructions?.toList().orEmpty().any { insn ->
        val target = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC &&
            target != null &&
            target.definingClass == MONTAGE_VIEWER &&
            target.returnType == "V" &&
            target.parameterTypes.map { it.toString() } == listOf(MONTAGE_VIEWER, "Ljava/lang/Integer;")
    }

@Suppress("unused")
val messengerStoryHoldPatch = patch(
    name = "Hold stories at the end",
    description = "Keeps a Messenger story on screen when it finishes instead of auto-advancing to the next one " +
        "(starts off; toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        val classes = mutableListOf<ClassDef>()
        classDefForEach { classes.add(it) }

        val loggers = classes.asSequence()
            .filter { !it.type.startsWith("Lapp/aqua/") }
            .flatMap { it.methods }
            .filter { STORY_FINISHED in it.stringLiterals() }
            .toList()
        val completion = loggers.singleOrNull()
            ?: throw PatchException("Hold stories: expected 1 story_playback_finished logger, found ${loggers.size}")
        val advance = completion.storyAdvance()
            ?: throw PatchException("Hold stories: story hand-off changed in ${completion.definingClass}->${completion.name}")

        val callback = classes.firstOrNull { it.type == advance.callback.definingClass }?.methods?.singleOrNull {
            it.name == advance.callback.name &&
                it.parameterTypes.map { t -> t.toString() } == advance.callback.parameterTypes.map { t -> t.toString() } &&
                it.returnType == advance.callback.returnType
        } ?: throw PatchException("Hold stories: advance callback not found")

        if (callback.implementation != null) {
            if (!callback.isStoryAdvanceCallback()) {
                throw PatchException("Hold stories: advance callback shape changed")
            }
        } else {
            val byType = classes.associateBy { it.type }
            fun extendsCallback(cls: ClassDef): Boolean {
                var parent = cls.superclass
                while (parent != null) {
                    if (parent == callback.definingClass) return true
                    parent = byType[parent]?.superclass
                }
                return false
            }
            val overrides = classes.filter(::extendsCallback).flatMap { cls ->
                cls.methods.filter {
                    it.name == callback.name &&
                        it.parameterTypes.map(Any::toString) == callback.parameterTypes.map(Any::toString) &&
                        it.returnType == callback.returnType
                }
            }
            if (overrides.isEmpty() || !overrides.all { it.isStoryAdvanceCallback() }) {
                throw PatchException("Hold stories: advance callback overrides changed")
            }
        }

        val mutable = mutableClassDefBy(completion.definingClass).methods.first {
            it.name == completion.name &&
                it.returnType == completion.returnType &&
                it.parameterTypes == completion.parameterTypes
        }
        mutable.addInstructionsWithLabels(
            advance.index,
            """
                invoke-static {}, $MESSENGER_PRIVACY->holdStoryAtEnd()Z
                move-result v${advance.scratch}
                if-eqz v${advance.scratch}, :story_advance
                return-void
            """.trimIndent(),
            ExternalLabel("story_advance", mutable.getInstruction(advance.index)),
        )

        ensureMessengerEnvInit()
        attachMessengerSettings("attachHoldStories")
    }
}
