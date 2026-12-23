/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.maintabs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val NEWS_TAB_ALLOWED = "$MAIN_TABS->newsTabAllowed(Z)Z"
internal const val CALLS_TAB_LABEL = "Lorg/telegram/messenger/R\$string;->GroupCallShowInMainTabs:I"

/** A single call to {@code MessagesController.newsFeedAllowed()} whose result goes through [NEWS_TAB_ALLOWED]. */
internal class NewsAllowedCall(val method: MutableMethod, val at: Int, val register: Int)

/**
 * The four tab-related call sites of {@code MessagesController.newsFeedAllowed()} (main screen init,
 * main screen optional-tab check, MessagesController.callsTabShown, and CallLogActivity's Calls-tab
 * row), or [missing] explaining why this build cannot support Hide News tab.
 */
internal class HideNewsTabPlan(
    val newsAllowedRef: String?,
    val sites: List<NewsAllowedCall>,
    val missing: String?,
) {
    /** Rehearses every insert on copies so a refusal leaves the app untouched. */
    fun rehearse() {
        if (missing != null) return
        sites.groupBy { it.method }.forEach { (method, calls) ->
            insertAll(MutableMethod(ImmutableMethod.of(method)), calls)
        }
    }

    fun apply() {
        if (missing != null) return
        sites.groupBy { it.method }.forEach { (method, calls) ->
            insertAll(method, calls)
        }
    }

    private fun insertAll(target: MutableMethod, calls: List<NewsAllowedCall>) {
        calls.sortedByDescending { it.at }.forEach { site ->
            val invoke = if (site.register <= 15) {
                "invoke-static {v${site.register}}, $NEWS_TAB_ALLOWED"
            } else {
                "invoke-static/range {v${site.register} .. v${site.register}}, $NEWS_TAB_ALLOWED"
            }
            target.addInstructions(
                site.at + 2,
                """
                    $invoke
                    move-result v${site.register}
                """.trimIndent(),
            )
        }
    }
}

/**
 * Resolves {@code MessagesController.newsFeedAllowed()} from the main screen's constructor (where it
 * initializes [MainTabsPlan.news]) and collects the four tab-related call sites: MainTabsActivity
 * init, MainTabsActivity optional-tabs refresh, MessagesController.callsTabShown, and CallLogActivity's
 * Show Calls in Main Tabs button. ChatActivity's channel bottom bar is intentionally left untouched so
 * Hide News tab and Classic channel bottom bar stay independent switches.
 */
internal fun BytecodePatchContext.resolveHideNewsTab(plan: MainTabsPlan): HideNewsTabPlan {
    requireStatusMethod("hideNewsTab")
    controlHook(MAIN_TABS, "newsTabAllowed", listOf("Z"), "Z")
    fun missing(why: String) = HideNewsTabPlan(null, emptyList(), why)

    val screen = tgMutableClassDefBy(plan.screen)
    val inits = screen.methods.filter { it.name == "<init>" && it.implementation != null }
    val initWrites = inits.flatMap { m ->
        val body = m.controlBody()
        body.indices.filter { body[it].opcode == Opcode.IPUT_BOOLEAN && body[it].controlRef() == plan.news }.map { m to it }
    }
    if (initWrites.size != 1) {
        return missing("the main screen no longer sets its News tab flag once in its constructor (${initWrites.size})")
    }
    val (initMethod, putAt) = initWrites.single()
    val initBody = initMethod.controlBody()
    if (putAt < 2 || initBody[putAt - 1].opcode != Opcode.MOVE_RESULT || initBody[putAt - 2].opcode != Opcode.INVOKE_VIRTUAL) {
        return missing("the main screen no longer initializes its News tab flag straight from newsFeedAllowed()")
    }
    val putReg = initBody[putAt].namedRegisters().firstOrNull()
    val moveReg = initBody[putAt - 1].namedRegisters().singleOrNull()
    if (putReg == null || putReg != moveReg) {
        return missing("the main screen's News tab flag write no longer stores newsFeedAllowed()'s result")
    }
    val newsCallRef = (initBody[putAt - 2] as? ReferenceInstruction)?.reference as? MethodReference
        ?: return missing("the News tab check is no longer a plain method call")
    if (newsCallRef.parameterTypes.isNotEmpty() || newsCallRef.returnType != "Z") {
        return missing("the News tab check no longer has a ()Z signature")
    }
    val rawNewsRef = "${newsCallRef.definingClass}->${newsCallRef.name}()Z"

    // Verify the MessagesController class is present and declares both newsFeedAllowed() and callsTabShown().
    val controller = tgMutableClassDefByOrNull(newsCallRef.definingClass)
        ?: return missing("the controller declaring newsFeedAllowed() is missing")
    val newsMethod = controller.methods.singleOrNull {
        it.name == newsCallRef.name && it.parameterTypes.isEmpty() && it.returnType == "Z" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    } ?: return missing("newsFeedAllowed() is no longer a concrete instance method")
    val newsStrings = newsMethod.controlBody().filter { it.opcode == Opcode.CONST_STRING }.mapNotNull { it.controlRef() }.toSet()
    if ("disabled" !in newsStrings || "premium" !in newsStrings) {
        return missing("newsFeedAllowed() no longer checks Telegram's disabled/premium News app config")
    }

    // 1 & 2: MainTabsActivity constructor + optional-tabs refresh (both write plan.news from newsFeedAllowed()).
    val screenSites = screen.methods.filter { it.implementation != null }.flatMap { m ->
        findNewsCalls(m, rawNewsRef)
    }
    if (screenSites.size != 2 || screenSites.none { it.method === initMethod } || screenSites.count { it.method !== initMethod } != 1) {
        return missing("the main screen no longer checks newsFeedAllowed() in init and optional-tabs refresh (${screenSites.size})")
    }

    // 3: MessagesController.callsTabShown().
    val callsShownMethods = controller.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.origReturnType == "Z" &&
            m.implementation != null && m.controlBody().any { rawMethodRef(it) == rawNewsRef }
    }
    if (callsShownMethods.size != 1) {
        return missing("MessagesController no longer has one callsTabShown() check (${callsShownMethods.size})")
    }
    val callsShownSites = findNewsCalls(callsShownMethods.single(), rawNewsRef)
    if (callsShownSites.size != 1) {
        return missing("callsTabShown() no longer calls newsFeedAllowed() once (${callsShownSites.size})")
    }

    // 4: CallLogActivity's Show Calls in Main Tabs row.
    val callLogCandidates = mutableListOf<MutableMethod>()
    forEachClassMentioning(Mention.reference(CALLS_TAB_LABEL)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        val matched = cls.methods.filter { m ->
            m.implementation != null && m.controlBody().let { body ->
                body.any { it.controlRef() == CALLS_TAB_LABEL } && body.any { rawMethodRef(it) == rawNewsRef }
            }
        }
        if (matched.isNotEmpty()) {
            val mutable = tgMutableClassDefBy(cls.type)
            matched.forEach { target ->
                mutable.methods.singleOrNull {
                    it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
                }?.let { callLogCandidates += it }
            }
        }
    }
    if (callLogCandidates.size != 1) {
        return missing("CallLogActivity no longer has one Show Calls in Main Tabs check (${callLogCandidates.size})")
    }
    val callLogSites = findNewsCalls(callLogCandidates.single(), rawNewsRef)
    if (callLogSites.size != 1) {
        return missing("CallLogActivity's Calls-tab row no longer calls newsFeedAllowed() once (${callLogSites.size})")
    }

    val allSites = screenSites + callsShownSites + callLogSites
    for (site in allSites) {
        val body = site.method.controlBody()
        if (site.at + 2 >= body.size) return missing("a newsFeedAllowed() call ends the method unexpectedly")
        val flow = ControlFlow.of(site.method)
        val preds = flow.normal.indices.filter { from -> (site.at + 2) in flow.normal[from] || (site.at + 2) in flow.exceptional[from] }
        if (preds != listOf(site.at + 1)) {
            return missing("a branch lands between newsFeedAllowed()'s move-result and its use")
        }
    }
    return HideNewsTabPlan(rawNewsRef, allSites, null)
}

private fun findNewsCalls(method: MutableMethod, rawNewsRef: String): List<NewsAllowedCall> {
    val body = method.controlBody()
    return body.indices.mapNotNull { at ->
        if (body[at].opcode != Opcode.INVOKE_VIRTUAL || rawMethodRef(body[at]) != rawNewsRef) return@mapNotNull null
        val move = body.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } ?: return@mapNotNull null
        val reg = move.namedRegisters().singleOrNull() ?: return@mapNotNull null
        NewsAllowedCall(method, at, reg)
    }
}

private fun rawMethodRef(instruction: Instruction): String? {
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
}
