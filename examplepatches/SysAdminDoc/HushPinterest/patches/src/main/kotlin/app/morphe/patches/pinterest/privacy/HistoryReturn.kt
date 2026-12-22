/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.localRegisterCount
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.requireThisIntact
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.methodsWithString
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val HISTORY_RETURN = "$EXTENSION_PACKAGE/settings/HistoryReturn;"
internal const val SCREEN_CLOSING_HOOK = "$HISTORY_RETURN->closing(Ljava/lang/Object;)V"

/** What Pinterest logs in the one class that keeps the open screens of each tab. */
internal const val SCREEN_MANAGER_LOG = "PinterestScreenManager.add re-entrancy guard (BUG-301877)"

/** One of those open screens, a name Pinterest keeps. */
internal const val SCREEN_DESCRIPTION = "Lcom/pinterest/framework/screens/ScreenDescription;"

/** What a screen was opened for, a name Pinterest keeps, and the key a screen's arguments hold it under. */
internal const val NAVIGATION = "Lcom/pinterest/navigation/Navigation;"
internal const val NAVIGATION_KEY = "NAVIGATION_MODEL_BUNDLE_KEY"

private const val BUNDLE = "Landroid/os/Bundle;"

/**
 * How Pinterest closes the screen on top of a tab. [back] answers the Back button and [close] the
 * back arrow and a pin swiped away; each takes the last screen off [screens] through one call, at
 * the index beside it. [arguments] are the screen's own getters for what it was opened with.
 */
internal class ScreenClosing(
    val back: Pair<Method, Int>,
    val close: Pair<Method, Int>,
    val screens: Method,
    val arguments: List<Method>,
)

/** Reads [ScreenClosing] off Pinterest's code and changes nothing. */
internal fun screenClosing(what: String): ScreenClosing {
    val manager = methodsWithString(SCREEN_MANAGER_LOG).map { it.definingClass }
        .filterNot { it.startsWith(EXTENSION_ROOT) }.distinct().one("$what: the class that keeps the open screens")
        .let { classDefByOrNull(it) } ?: throw PatchException("$what: the class that keeps the open screens is gone")
    fun own(returned: String, vararg parameters: String) = manager.methods.filter {
        it.returnType == returned && it.parameterTypes.map(CharSequence::toString) == parameters.toList() &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    }

    val back = own("Z").filter { method -> method.calls().any { it.name == "onBackPressed" && it.parameterTypes.isEmpty() } }
        .one("$what: the Back button")
    // The Back button reads the screen on show through a method of the same shape, and uses its answer.
    val pops = own(SCREEN_DESCRIPTION).map { it.toString() }
    val pop = back.instructions().let { body ->
        body.indices.filter { at -> body[at].target() in pops && body.getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT }
    }.one("$what: the Back button taking a screen off")
    val taken = back.instructions()[pop].target()

    val close = own(SCREEN_DESCRIPTION, "I").filter { method -> method.instructions().any { it.target() == taken } }
        .one("$what: a screen closed by its place")
    val at = close.instructions().let { body -> body.indices.filter { body[it].target() == taken } }
        .one("$what: a closed screen taken off")
    val lists = own("Ljava/util/List;").filter { list -> close.instructions().any { it.target() == list.toString() } }
    val screens = lists.one("$what: the open screens of a tab")
    if (!AccessFlags.PUBLIC.isSet(manager.accessFlags) || !AccessFlags.PUBLIC.isSet(screens.accessFlags)) {
        throw PatchException("$what: the open screens of a tab can't be read from outside")
    }
    back.requireThisIntact(what, listOf(pop))
    close.requireThisIntact(what, listOf(at))

    val arguments = publicInterface(what, SCREEN_DESCRIPTION).methods
        .filter { it.returnType == BUNDLE && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .sortedBy { it.name }
    if (arguments.isEmpty()) throw PatchException("$what: a screen doesn't say what it was opened with")
    if (publicInterface(what, NAVIGATION).methods.none { it.name == "getId" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }) {
        throw PatchException("$what: a screen doesn't name what it was opened for")
    }
    return ScreenClosing(back to pop, close to at, screens, arguments)
}

private fun Instruction.target(): String? = (this as? ReferenceInstruction)?.reference?.toString()

private fun publicInterface(what: String, type: String): ClassDef = classDefByOrNull(type)
    ?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) }
    ?: throw PatchException("$what: no public interface $type")

/**
 * #48: tells the extension right before Pinterest takes the screen on top off for Back, so Back
 * from a pin opened out of a list on the phone can go back to that list, then turns on
 * [capability]. The like and comment list and the download list share the hooks, so whichever
 * patch comes second finds them in place.
 */
internal fun installHistoryReturn(patch: String, capability: String) {
    val closing = screenClosing(patch)
    val sites = listOf(closing.back, closing.close)
    val hooked = sites.count { (method, _) -> method.instructions().any { it.target() == SCREEN_CLOSING_HOOK } }
    if (hooked == sites.size) {
        enableCapability(capability)
        return
    }
    if (hooked != 0) throw PatchException("$patch: only $hooked of ${sites.size} ways to close a screen are hooked")
    requireStub(HISTORY_RETURN, "screens")
    requireStub(HISTORY_RETURN, "pinOf")

    val manager = closing.screens.definingClass
    writeStub(HISTORY_RETURN, "screens", 1, """
        check-cast p0, $manager
        invoke-virtual { p0 }, ${closing.screens}
        move-result-object p0
        return-object p0
    """)
    val reads = closing.arguments.mapIndexed { index, getter -> """
        invoke-interface { p0 }, $getter
        move-result-object v0
        if-eqz v0, :next$index
        const-string v1, "$NAVIGATION_KEY"
        invoke-virtual { v0, v1 }, $BUNDLE->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;
        move-result-object v0
        instance-of v1, v0, $NAVIGATION
        if-eqz v1, :next$index
        check-cast v0, $NAVIGATION
        invoke-interface { v0 }, $NAVIGATION->getId()Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :next$index
        return-object v0
        :next$index
    """.trimEnd() }.joinToString("")
    writeStub(HISTORY_RETURN, "pinOf", 3, """
        instance-of v0, p0, $SCREEN_DESCRIPTION
        if-eqz v0, :none
        check-cast p0, $SCREEN_DESCRIPTION$reads
        :none
        const/4 v0, 0x0
        return-object v0
    """)
    for ((method, at) in sites) {
        val self = method.localRegisterCount()
        mutable(method).addInstructionsAtControlFlowLabel(at, "invoke-static/range { v$self .. v$self }, $SCREEN_CLOSING_HOOK")
    }
    enableCapability(capability)
}
