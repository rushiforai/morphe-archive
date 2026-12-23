/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.freeproxies

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstruction
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val PROXY_CHECK = "$EXTENSION_PACKAGE/misc/ProxyCheck;"
internal const val PROXY_CHECK_RESUMED = "$PROXY_CHECK->resumed(Ljava/lang/Object;)V"
internal const val CHECK_PROXY = "$CONNECTIONS_MANAGER->checkProxy("
internal const val PROXY_CHECKING = "$PROXY_INFO->checking:Z"
internal const val PROXY_CHECKED_AT = "$PROXY_INFO->availableCheckTime:J"
private const val VIEW = "Landroid/view/View;"

/**
 * Check all now on the proxy screen (#163): [resume], the screen's onResume, hands the screen to
 * the extension first, and [stubs] reach the screen's view, each entry's checking state and last
 * check time, [update], the screen's row update that times every proxy that's due, and [row], what
 * has one row show its proxy's state.
 */
internal class ProxyCheckPlan(val resume: MutableMethod, val update: Method, val row: String, val stubs: List<Triple<String, Int, String>>) {
    fun apply(context: BytecodePatchContext) {
        stubs.forEach { (name, registers, smali) -> context.writeStub(PROXY_CHECK, name, registers, smali) }
        resume.addInstruction(0, "invoke-static {p0}, $PROXY_CHECK_RESUMED")
    }
}

/**
 * Telegram's proxy screen times each saved proxy from its row update, either in it or in a method
 * of its own the update calls, and skips one that's being timed or was timed in the last two
 * minutes. Every stub is built and checked here, so a refusal comes before anything changes.
 */
internal fun BytecodePatchContext.resolveProxyCheck(): ProxyCheckPlan {
    requireStatusMethod("proxyCheckAll")
    controlHook(PROXY_CHECK, "resumed", listOf("Ljava/lang/Object;"), "V")
    val screen = tgMutableClassDefByOrNull(PROXY_LIST_SCREEN)
    controlShape(screen != null, "Telegram's proxy screen is missing")
    fun Method.instance() = !AccessFlags.STATIC.isSet(accessFlags)
    fun Method.takes(vararg types: String) = parameterTypes.map(CharSequence::toString) == types.toList()
    val check = screen!!.methods.filter { method ->
        method.instance() && method.controlBody().any { it.controlRef()?.startsWith(CHECK_PROXY) == true }
    }.controlSingle("the proxy screen's proxy check")
    val checkBody = check.controlBody()
    controlShape(checkBody.any { it.controlRef() == PROXY_CHECKING } && checkBody.any { it.controlRef() == PROXY_CHECKED_AT },
        "the proxy screen's check no longer skips a proxy by its checking state and last check time")
    val update = if (check.returnType == "V" && check.takes("Z")) check else {
        controlShape(check.returnType == "V" && check.takes(), "the proxy screen's proxy check changed shape")
        val call = "$PROXY_LIST_SCREEN->${check.name}()V"
        screen.methods.filter { method ->
            method.instance() && method.returnType == "V" && method.takes("Z") && method.controlBody().any { it.controlRef() == call }
        }.controlSingle("the proxy screen's row update")
    }
    controlShape(AccessFlags.PUBLIC.isSet(screen.accessFlags) && AccessFlags.PUBLIC.isSet(update.accessFlags),
        "the proxy screen's row update is no longer public")
    val resume = screen.methods.filter { it.name == "onResume" && it.instance() && it.returnType == "V" && it.takes() }
        .controlSingle("the proxy screen's onResume")
    controlShape(resume.implementation?.instructions?.any() == true, "the proxy screen's onResume has no body")
    val flow = ControlFlow.of(resume)
    controlShape(resume.controlBody().indices.none { 0 in flow.normal[it] }, "something in the proxy screen's onResume branches to its start")
    val base = screen.superclass
    val fragment = base?.let { tgClassDefByOrNull(it) }
    controlShape(fragment != null && fragment.methods.any {
        it.name == "getFragmentView" && it.instance() && it.takes() && it.returnType == VIEW && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }, "the proxy screen's base no longer hands out its view")
    // Telegram's own answer to a finished check: it has the proxy's row write its state again.
    val told = screen.methods.filter { it.name == "didReceivedNotification" }.controlSingle("the proxy screen's notifications")
    val row = told.controlBody().mapNotNull { it.controlRef() }.distinct().mapNotNull { ref ->
        val owner = ref.substringBefore("->").takeIf { ref.endsWith("()V") && it != PROXY_LIST_SCREEN }?.let { tgClassDefByOrNull(it) }
        val name = ref.substringAfter("->").substringBefore('(')
        owner?.methods?.singleOrNull { it.origName == name && it.takes() && it.returnType == "V" }?.takeIf { method ->
            method.instance() && method.controlBody().any { it.controlRef() == PROXY_CHECKING }
        }?.let { Triple(ref, owner, it) }
    }.controlSingle("the proxy row's own state").let { (ref, owner, method) ->
        controlShape(AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags),
            "the proxy row's own state is no longer public")
        ref
    }
    val rowType = row.substringBefore("->")
    val stubs = listOf(
        Triple("screenView", 2, """
            check-cast p0, $PROXY_LIST_SCREEN
            invoke-virtual { p0 }, $base->getFragmentView()$VIEW
            move-result-object v0
            return-object v0
        """),
        Triple("isChecking", 2, """
            check-cast p0, $PROXY_INFO
            iget-boolean v0, p0, $PROXY_CHECKING
            return v0
        """),
        Triple("setCheckedAt", 3, """
            check-cast p0, $PROXY_INFO
            iput-wide p1, p0, $PROXY_CHECKED_AT
            return-void
        """),
        Triple("updateRows", 2, """
            check-cast p0, $PROXY_LIST_SCREEN
            const/4 v0, 0x1
            invoke-virtual { p0, v0 }, $PROXY_LIST_SCREEN->${update.name}(Z)V
            return-void
        """),
        Triple("refreshRow", 2, """
            instance-of v0, p0, $rowType
            if-eqz v0, :hush_other
            check-cast p0, $rowType
            invoke-virtual { p0 }, $row
            :hush_other
            return v0
        """),
    )
    for ((name, registers, smali) in stubs) {
        try {
            writeStub(PROXY_CHECK, name, registers, smali, install = false)
        } catch (refused: PatchException) {
            throw PatchException("Check all now's $name: ${refused.message}")
        }
    }
    return ProxyCheckPlan(resume, update, row, stubs)
}
