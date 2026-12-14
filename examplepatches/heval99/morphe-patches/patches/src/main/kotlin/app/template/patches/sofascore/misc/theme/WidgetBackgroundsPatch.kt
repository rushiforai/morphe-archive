package app.template.patches.sofascore.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val REMOTE_VIEWS = "Landroid/widget/RemoteViews;"
private const val WIDGET_FAVORITES = "widget_favorites"
private const val SET_BACKGROUND = "setBackgroundColor"

/**
 * The user-facing "Material You backgrounds" patch. It first pulls in the resource writer
 * (surfaces, widget layout/colours, header chip and date drawable), then removes the widget
 * provider calls that would override those resources: the body/header setBackgroundColor calls and
 * the header colour calls for the qualified widget_header_foreground (five header action
 * setColorFilter calls, the updated-time setTextColor and the progress setIndeterminateTintList).
 * The widget_stale badge and its stock surface_1 text, the logo colours and every other RemoteViews
 * action stay untouched. The body call's conditional 65% alpha is not kept: the XML body colour is
 * opaque.
 */
@Suppress("unused")
val materialYouBackgroundsPatch = bytecodePatch(
    name = BACKGROUNDS_NAME,
    description = "Tints the backgrounds with your wallpaper colours on Android 12+.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    darkStyleOption()
    dependsOn(materialYouBackgroundsResourcesPatch)

    execute {
        val favorites = resourceId(ResourceType.LAYOUT, WIDGET_FAVORITES).toInt()
        val root = resourceId(ResourceType.ID, "root").toInt()
        val header = resourceId(ResourceType.ID, "widget_header").toInt()
        val updatedTime = resourceId(ResourceType.ID, "widget_updated_time").toInt()
        val progress = resourceId(ResourceType.ID, "widget_progress").toInt()
        val headerViews = setOf(
            "widget_wordmark", "widget_delete", "widget_notification", "widget_settings", "widget_refresh",
        ).map { resourceId(ResourceType.ID, it).toInt() }.toSet()

        val candidates = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                if (method.returnType != REMOTE_VIEWS) continue
                if (insns.none { (it as? NarrowLiteralInstruction)?.narrowLiteral == favorites }) continue
                if (insns.none { it.isBackgroundString() }) continue
                candidates += classDef.type to method
            }
        }
        val (type, stockMethod) = candidates.singleOrNull()
            ?: throw PatchException("Expected one widget_favorites RemoteViews provider, found ${candidates.map { it.first }}")
        val method = mutableClassDefBy(type).methods.singleOrNull {
            it.name == stockMethod.name && it.returnType == stockMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) == stockMethod.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("$type->${stockMethod.name} disappeared")

        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("$type->${method.name} has no code")
        val backgroundCalls = insns.withIndex().filter { (_, insn) -> insn.isSetInt() }
            .filter { (index, insn) ->
                val call = insn as FiveRegisterInstruction
                resolveString(insns, index, call.registerE) == SET_BACKGROUND
            }
            .map { (index, insn) ->
                index to resolveInt(insns, index, (insn as FiveRegisterInstruction).registerD)
            }
        val rootCalls = backgroundCalls.filter { it.second == root }
        val headerCalls = backgroundCalls.filter { it.second == header }
        if (rootCalls.size != 1 || headerCalls.size != 1) {
            throw PatchException(
                "$type->${method.name} sets backgrounds on " +
                    backgroundCalls.map { it.second?.let { value -> "0x${value.toString(16)}" } ?: "unknown" } +
                    ", expected one root and one widget_header",
            )
        }

        val colorCallIndices = insns.withIndex().filter { (index, insn) ->
            val call = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            if (insn.opcode != Opcode.INVOKE_VIRTUAL || call.definingClass != REMOTE_VIEWS) return@filter false
            val registers = insn as FiveRegisterInstruction
            when {
                insn.isSetInt() && resolveString(insns, index, registers.registerE) == "setColorFilter" ->
                    resolveInt(insns, index, registers.registerD) in headerViews
                call.name == "setTextColor" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("I", "I") ->
                    resolveInt(insns, index, registers.registerD) == updatedTime
                call.name == "setColorStateList" &&
                    call.parameterTypes.map(CharSequence::toString) ==
                    listOf("I", "Ljava/lang/String;", "Landroid/content/res/ColorStateList;") ->
                    resolveString(insns, index, registers.registerE) == "setIndeterminateTintList" &&
                        resolveInt(insns, index, registers.registerD) == progress
                else -> false
            }
        }.map { it.index }
        if (colorCallIndices.size != 7) {
            throw PatchException(
                "$type->${method.name} has ${colorCallIndices.size} header colour calls, expected 7 " +
                    "(five setColorFilter, updated-time setTextColor, progress setIndeterminateTintList)",
            )
        }

        // From the highest index down, so the earlier indices stay valid.
        ((rootCalls + headerCalls).map { it.first } + colorCallIndices).sortedDescending()
            .forEach { index -> method.removeInstructions(index, 1) }
    }
}

private fun Instruction.isBackgroundString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == SET_BACKGROUND

private fun Instruction.isSetInt(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.definingClass == REMOTE_VIEWS && call.name == "setInt" &&
        call.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "I")
}

/** The last const-string before [at] that writes [register], or null when another instruction overwrites it first. */
private fun resolveString(insns: List<Instruction>, at: Int, register: Int): String? {
    for (i in (at - 1) downTo maxOf(0, at - 12)) {
        val insn = insns[i]
        if (insn.opcode == Opcode.CONST_STRING && (insn as OneRegisterInstruction).registerA == register) {
            return ((insn as ReferenceInstruction).reference as? StringReference)?.string
        }
        if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register) return null
    }
    return null
}

/** The last literal before [at] that writes [register], or null when another instruction overwrites it first. */
private fun resolveInt(insns: List<Instruction>, at: Int, register: Int): Int? {
    for (i in (at - 1) downTo maxOf(0, at - 24)) {
        val insn = insns[i]
        if (insn.opcode == Opcode.CONST_STRING) {
            if ((insn as OneRegisterInstruction).registerA == register) return null
            continue
        }
        val literal = (insn as? NarrowLiteralInstruction)?.narrowLiteral
        if (literal != null && (insn as OneRegisterInstruction).registerA == register) return literal
        if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register) return null
    }
    return null
}
