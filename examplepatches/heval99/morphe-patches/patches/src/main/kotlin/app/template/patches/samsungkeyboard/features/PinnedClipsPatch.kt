package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.choiceFeatures
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.Constants.COMPATIBILITY_SAMSUNG_KEYBOARD
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings ids of the pin limits; `controls/PinnedClips.java` lists the same ones. */
internal const val PINNED_CLIPS_PREFIX = "samsungkeyboard.pinned_clips_"
internal val PINNED_CLIPS_LIMITS = listOf(50, 100)

/** How many clips can be pinned in stock. */
internal const val STOCK_PINNED_CLIPS = 20

/** The clipboard panel's view model and its two "pin these clips" methods, all named by the app's data binding. */
internal const val CLIPBOARD_VIEW_MODEL = "Lcom/samsung/android/honeyboard/icecone/clipboard/viewmodel/ClipboardViewModel;"
internal val PIN_CLIPS_METHODS = setOf("updatePinnedByItemSelection", "updatePinnedByPinSelection")

/** Logged by the method that puts clips from a backup back and pins no more than the limit. */
internal const val RESTORE_CLIPS_LOG = "restoreClipList"

internal const val PINNED_CLIPS = "${SAMSUNG_CONTROLS_PACKAGE}PinnedClips;"
internal const val PIN_LIMIT_HELPER = "morpheHevalPinLimit"
internal const val PIN_MESSAGE_HELPER = "morpheHevalPinMessage"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"
private fun Method.params() = parameterTypes.map(CharSequence::toString)

private fun Method.shows20Toast() = code().any { it.call()?.let { c -> c.definingClass == "Landroid/widget/Toast;" && c.name == "makeText" } == true }

/** The one place of a method that loads the limit: the constant's index and its register. */
private class PinLimit(val method: MutableMethod, val index: Int, val register: Int)

private fun BytecodePatchContext.pinLimit(method: Method, what: String): PinLimit {
    val mutable = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
    }
    val code = mutable.code()
    val limits = code.indices.filter {
        code[it].opcode in setOf(Opcode.CONST_16, Opcode.CONST) && (code[it] as NarrowLiteralInstruction).narrowLiteral == STOCK_PINNED_CLIPS
    }
    if (limits.size != 1) throw PatchException("$what: expected one constant $STOCK_PINNED_CLIPS in ${method.sig()}, found ${limits.size}")
    val index = limits.single()
    mutable.requireNoBranchTargetAt(index + 1, what)
    return PinLimit(mutable, index, (code[index] as OneRegisterInstruction).registerA)
}

/** A public static helper on [this] class: [PINNED_CLIPS].[target] with the value and the clipboard history's size ([cap]). */
private fun MutableClass.addPinHelper(name: String, type: String, target: String, cap: FieldReference): MethodReference {
    val move = if (type == "I") "" else "-object"
    val helper = ImmutableMethod(
        this.type, name, listOf(ImmutableMethodParameter(type, null, null)), type,
        // Public: the clipboard panel and the clipboard's restore call it from their own packages.
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    helper.addInstructionsChecked(
        0,
        """
            sget v0, $cap
            invoke-static {p0, v0}, $PINNED_CLIPS->$target(${type}I)$type
            move-result$move v0
            return$move v0
        """,
    )
    methods.add(helper)
    return ImmutableMethodReference(this.type, name, listOf(type), type)
}

@Suppress("unused")
val morePinnedClipsPatch = bytecodePatch(
    name = "More pinned clips",
    description = "Lets you pin more than 20 clipboard items; phones that keep only 40 also need Bigger clipboard history.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)
    // With more clips pinned the history could be full of them, which the stock clean-up does not expect.
    dependsOn(samsungKeyboardControls.patch, emptyClipboardListGuardPatch)

    val size = intOption(
        key = "pinnedClips",
        default = 50,
        values = PINNED_CLIPS_LIMITS.associateBy { "$it" },
        title = "Pinned items",
        description = "How many clipboard items can be pinned (stock: 20). Pinning stops 20 places before the clipboard history is full.",
        required = true,
    ) { it != null && it in PINNED_CLIPS_LIMITS }

    execute {
        val what = "More pinned clips"
        val limit = size.value?.takeIf { it in PINNED_CLIPS_LIMITS } ?: throw PatchException("$what: the limit must be one of $PINNED_CLIPS_LIMITS")

        // Validate every site first, then edit.
        // 1. The clipboard panel's two "pin these clips" actions compare with the limit and show the message.
        val panel = mutableListOf<Method>()
        val restore = mutableListOf<Method>()
        classDefForEach { c ->
            for (m in c.methods) {
                val code = m.code()
                if (code.any { it.call()?.let { r -> r.definingClass == CLIPBOARD_VIEW_MODEL && r.name in PIN_CLIPS_METHODS } == true } && m.shows20Toast()) panel += m
                if (m.params() == listOf("Ljava/util/ArrayList;") && code.any { it.string() == RESTORE_CLIPS_LOG }) restore += m
            }
        }
        if (panel.size != PIN_CLIPS_METHODS.size) throw PatchException("$what: expected ${PIN_CLIPS_METHODS.size} pin actions, found ${panel.map { it.sig() }}")
        val panelLimits = panel.map { pinLimit(it, what) }
        val messages = panelLimits.map { site ->
            val code = site.method.code()
            val formats = code.indices.filter { it > site.index && code[it].call()?.let { r -> r.definingClass == "Ljava/lang/String;" && r.name == "format" } == true }
            val result = formats.singleOrNull()?.plus(1)?.takeIf { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT }
                ?: throw PatchException("$what: the message of ${site.method.sig()} is not one String.format")
            site.method.requireNoBranchTargetAt(result + 1, what)
            result to (code[result] as OneRegisterInstruction).registerA
        }
        // 2. Clips put back from a backup stay pinned up to the same limit.
        if (restore.size != 1) throw PatchException("$what: expected one \"$RESTORE_CLIPS_LOG\" method, found ${restore.map { it.sig() }}")
        val restoreLimit = pinLimit(restore.single(), what)

        // 3. The limit depends on the clipboard history's size, so the helpers sit in the class that holds it.
        val cap = clipboardCapField(what)
        val holder = mutableClassDefBy(cap.definingClass)
        if (!AccessFlags.PUBLIC.isSet(holder.accessFlags)) throw PatchException("$what: ${cap.definingClass} is not public")
        val limitHelper = holder.addPinHelper(PIN_LIMIT_HELPER, "I", "limit", cap)
        val messageHelper = holder.addPinHelper(PIN_MESSAGE_HELPER, "Ljava/lang/String;", "message", cap)

        // 4. The stock 20 goes through PinnedClips.limit right after it is loaded; the finished message through
        //    PinnedClips.message, because its text has the 20 written in it. The message comes later: edit it first.
        for ((site, message) in panelLimits.zip(messages)) {
            val (result, register) = message
            site.method.addInstructionsChecked(
                result + 1,
                """
                    invoke-static/range { v$register .. v$register }, $messageHelper
                    move-result-object v$register
                """,
            )
        }
        for (site in panelLimits + restoreLimit) {
            site.method.filterThroughHevalHelper(site.index + 1, site.register, limitHelper)
            log.info("$what: ${site.method.sig()} asks PinnedClips.limit")
        }

        choiceFeatures(
            idPrefix = PINNED_CLIPS_PREFIX, choice = "Pinned items", category = SamsungKeyboardControlsCategory.CLIPBOARD,
            values = PINNED_CLIPS_LIMITS, selected = limit, restartRequired = false, icon = "list",
            name = { "$it items" },
            description = { "Pins up to $it items. At least 20 places in the clipboard history stay free for other items." },
        ).forEach(samsungKeyboardControls::register)
    }
}
