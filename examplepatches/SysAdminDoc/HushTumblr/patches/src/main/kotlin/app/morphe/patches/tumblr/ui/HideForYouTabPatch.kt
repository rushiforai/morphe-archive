/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PATCH = "Hide the For you tab"
internal const val DASHBOARD_TAB_HIDDEN_HOOK = "$EXTENSION_PACKAGE/ui/DashboardTabs;->hidden(Ljava/lang/Object;I)Z"

/** One of the tabs at the top of the dashboard, a kept name. */
internal const val DASHBOARD_TAB = "Lcom/tumblr/tabs/Tab;"

/** What a tab's description prints its hidden answer after. */
internal const val TAB_HIDDEN_LABEL = ", isHidden="

/** The parts of a tab's description the extension tells For you from the other tabs by. */
internal val TAB_DESCRIPTION_LABELS = listOf("Tab(id=", ", timelineUri=", ", loggingId=")

private const val TEXT_BUILDER = "Ljava/lang/StringBuilder;"
private const val COLLECTION = "Ljava/util/Collection;"

/**
 * Where the dashboard keeps the tabs that aren't hidden: in [method], [getter] is asked at [asked],
 * its answer lands in [hidden] and decides the branch right after, and the tab that's kept is in [tab].
 */
internal class VisibleTabs(val method: Method, val asked: Int, val tab: Int, val hidden: Int, val getter: String)

/**
 * The dashboard's row of tabs is built from the tabs Tumblr's own tab settings don't hide: one loop
 * asks each [DASHBOARD_TAB] whether it's hidden and adds the ones that aren't to the list the row is
 * drawn from. Tumblr's settings can't hide For you. The loop's answer goes through the extension
 * with the tab right before the branch on it, and the extension answers hidden for For you when its
 * switch is on, so the row is built without it. The list in Tumblr's tab settings asks elsewhere and
 * still shows every tab.
 *
 * The hidden answer is [DASHBOARD_TAB]'s `()Z` getter of the boolean its description prints after
 * [TAB_HIDDEN_LABEL], and the loop is the one place that asks it, branches on the answer and adds
 * the tab to a collection. In Tumblr 47.7.0.108 the getter is `Tab.s` and the loop is in
 * `h87$e$b.emit` (2026-12-25).
 */
@Suppress("unused")
val hideForYouTabPatch = bytecodePatch(
    name = PATCH,
    description = "Takes For you out of the tabs at the top of your dashboard. Starts off. Turn it on in Tumblr settings >" +
        " HushTumblr > Interface.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideForYouTab")
        requireStatusMethod("forYouTab")
        hookVisibleTabs(resolveVisibleTabs())
        enableCapability("forYouTab")
        enableStatus("hideForYouTab")
    }
}

/**
 * The name of [owner]'s `()Z` getter of the boolean its description prints right after [label], or
 * null. R8 reads every field up front and appends them afterwards, so the printed register is
 * followed back to the read that filled it.
 */
internal fun hiddenGetterOf(owner: ClassDef, label: String): String? {
    val described = owner.methods.singleOrNull { it.name == "toString" && it.hasShape(emptyList(), "Ljava/lang/String;") } ?: return null
    val body = described.instructionList()
    val named = body.indexOfFirst { it.stringRef() == label }
    if (named < 0) return null
    val shown = (named + 1 until body.size).firstOrNull { body[it].stringRef() != null || body[it].appendsBoolean() } ?: return null
    if (!body[shown].appendsBoolean()) return null
    val printed = (body[shown] as? FiveRegisterInstruction)?.registerD ?: return null
    val read = (shown - 1 downTo 0).firstOrNull { writesRegister(body[it], printed) } ?: return null
    val field = body[read].takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.fieldRef()?.takeIf { it.definingClass == owner.type }?.name
        ?: return null
    return owner.methods.filter { method ->
        val steps = method.instructionList()
        !method.isStatic() && method.hasShape(emptyList(), "Z") && steps.size == 2 &&
            steps[0].opcode == Opcode.IGET_BOOLEAN && steps[0].fieldRef()?.name == field && steps[1].opcode == Opcode.RETURN
    }.singleOrNull()?.name
}

private fun Instruction.appendsBoolean(): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL && methodRef()?.let {
        it.definingClass == TEXT_BUILDER && it.name == "append" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
    } == true

private fun Instruction.asksTab(getter: String): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL && methodRef()?.let {
        it.definingClass == DASHBOARD_TAB && it.name == getter && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } == true

private fun Instruction.addsToCollection(): Boolean =
    opcode == Opcode.INVOKE_INTERFACE && methodRef()?.let {
        it.definingClass == COLLECTION && it.name == "add" && it.returnType == "Z" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
    } == true

private fun Instruction.movesObject(): Boolean =
    opcode == Opcode.MOVE_OBJECT || opcode == Opcode.MOVE_OBJECT_FROM16 || opcode == Opcode.MOVE_OBJECT_16

internal fun BytecodePatchContext.resolveVisibleTabs(): VisibleTabs {
    requireExtensionHook(PATCH, DASHBOARD_TAB_HIDDEN_HOOK)
    val tab = classDefByOrNull(DASHBOARD_TAB)
    requireShape(PATCH, tab != null, "there's no $DASHBOARD_TAB")
    val description = tab!!.methods.filter { it.name == "toString" && it.parameterTypes.isEmpty() }
        .only(PATCH, "a dashboard tab's description").strings()
    requireShape(
        PATCH,
        TAB_DESCRIPTION_LABELS.all { it in description },
        "a dashboard tab no longer describes itself by its id, its address and its logging id",
    )
    val getter = hiddenGetterOf(tab, TAB_HIDDEN_LABEL)
    requireShape(PATCH, getter != null, "a dashboard tab has no one getter for whether it's hidden")

    val found = mutableListOf<Pair<Method, Int>>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.forEach { method ->
            val body = method.instructionList()
            for (at in 0 until body.size - 3) {
                if (!body[at].asksTab(getter!!)) continue
                val kept = body[at + 1].takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction ?: continue
                val test = body[at + 2].takeIf { it.opcode == Opcode.IF_NEZ } as? OneRegisterInstruction ?: continue
                if (test.registerA != kept.registerA || !body[at + 3].addsToCollection()) continue
                found += method to at
            }
        }
    }
    val (method, asked) = found.only(PATCH, "the dashboard's list of the tabs that aren't hidden")
    val body = method.instructionList()
    val receiver = (body[asked] as FiveRegisterInstruction).registerC
    val hidden = (body[asked + 1] as OneRegisterInstruction).registerA
    val tabRegister = (body[asked + 3] as FiveRegisterInstruction).registerD
    // The tab that's asked is the tab that's added: the same register, or a cast copy of it.
    var back = asked - 1
    while (back >= 0 && body[back].opcode == Opcode.CHECK_CAST && (body[back] as OneRegisterInstruction).registerA == receiver) back--
    val copied = body.getOrNull(back)?.takeIf { it.movesObject() } as? TwoRegisterInstruction
    requireShape(
        PATCH,
        receiver == tabRegister || (copied != null && copied.registerA == receiver && copied.registerB == tabRegister),
        "the tab the dashboard keeps isn't the tab it asks",
    )
    requireShape(PATCH, hidden != tabRegister && hidden < 16 && tabRegister < 16, "the dashboard keeps its tab where the hook can't name it")
    requireShape(PATCH, !method.isJumpTarget(asked + 2), "something jumps past the dashboard's question whether a tab is hidden")
    return VisibleTabs(method, asked, tabRegister, hidden, getter!!)
}

/** Hands the tab and Tumblr's answer to [DASHBOARD_TAB_HIDDEN_HOOK] in front of the branch, which then reads the hook's answer. */
internal fun BytecodePatchContext.hookVisibleTabs(found: VisibleTabs) {
    mutableOf(found.method).addInstructions(
        found.asked + 2,
        "invoke-static { v${found.tab}, v${found.hidden} }, $DASHBOARD_TAB_HIDDEN_HOOK\n" +
            "move-result v${found.hidden}",
    )
}
