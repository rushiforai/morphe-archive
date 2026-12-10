/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

internal const val TRANSLATE_BAR = "$EXTENSION_PACKAGE/misc/TranslateBar;"
internal const val TRANSLATE_CONTROLLER = "Lorg/telegram/messenger/TranslateController;"
internal const val BAR_HIDDEN = "$TRANSLATE_CONTROLLER->isTranslateDialogHidden(J)Z"
internal const val TRANSLATING = "$TRANSLATE_CONTROLLER->isTranslatingDialog(J)Z"
internal const val MESSAGE_OBJECT = "Lorg/telegram/messenger/MessageObject;"
private const val SWIPE_BACK = "isSwipeBackEnabled(Landroid/view/MotionEvent;)Z"

@Suppress("unused")
val hideTranslateBarPatch = bytecodePatch(
    name = "Hide translate bar",
    description = "Hides the translate bar at the top of chats in another language. Translate moves to the chat's menu." +
        " Starts off. Turn it on in HushTelegram settings > Conversations.",
    default = true,
) {
    category("Conversations")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val sites = resolveTranslateBar()
        val pinned = resolvePinnedBar(sites.first().method.definingClass)
        val always = resolveAlwaysBar(sites)
        // Assembled on copies first, so a refusal leaves the app untouched.
        sites.forEach { it.replace(MutableMethod(ImmutableMethod.of(it.method))) }
        val pinnedMissing = pinned.rehearse()
        val resume = if (pinnedMissing == null) resolvePinnedResume(pinned.method!!) else null
        val resumeMissing = resume?.rehearse()
        val alwaysMissing = always.rehearse()
        writeStub(TRANSLATE_BAR, "stockHidden", 3, controllerBridge(BAR_HIDDEN))
        writeStub(TRANSLATE_BAR, "translating", 3, controllerBridge(TRANSLATING))
        sites.forEach { it.replace(it.method) }
        enableStatus("hideTranslateBar")
        // The pinned message bar is a switch of its own: a chat screen shaped another way keeps its
        // bar and the translate bar switch still works.
        if (pinnedMissing == null) {
            pinned.apply(pinned.method!!)
            // Without it the switch still works, from the next time a chat is opened.
            if (resumeMissing == null) {
                resume!!.apply(resume.method!!)
                resume.decideStub()?.let { writeStub(TRANSLATE_BAR, "decidePinnedBar", 3, it) }
            } else {
                patchLog.warning("Hide translate bar: $resumeMissing. A chat left open keeps its pinned message bar until it's opened again.")
            }
            enableCapability("hidePinnedBar")
        } else {
            patchLog.warning("Hide translate bar: $pinnedMissing. The patch goes on without the pinned message bar switch.")
        }
        // Always show is a switch of its own too, with the same way out.
        if (alwaysMissing == null) {
            always.install(this)
            enableCapability("alwaysTranslateBar")
        } else {
            patchLog.warning("Hide translate bar: $alwaysMissing. The patch goes on without the Always show translate bar switch.")
        }
    }
}

/** A stub body that asks Telegram's translate controller [target] about the chat. */
internal fun controllerBridge(target: String) = """
    check-cast p0, $TRANSLATE_CONTROLLER
    invoke-virtual {p0, p1, p2}, $target
    move-result p0
    return p0
"""

/** The instance call at [index] goes to the static [hook] instead, with the same registers. */
internal fun MutableMethod.swapForHook(index: Int, hook: String) {
    val call = getInstruction(index)
    val registers = call.namedRegisters()
    replaceInstruction(index, if (call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
        "invoke-static/range {v${registers.first()} .. v${registers.last()}}, $hook"
    } else {
        "invoke-static {${registers.joinToString { "v$it" }}}, $hook"
    })
}

/** One read of whether the bar is hidden on the chat screen, at instruction [index] of [method]. */
internal class TranslateBarSite(val method: MutableMethod, val index: Int) {
    /** The same registers, the controller and the chat id, go to the extension instead. */
    fun replace(target: MutableMethod) = target.swapForHook(index, BAR_HIDDEN_HOOK)
}

/**
 * TranslateController.isTranslateDialogHidden answers both the chat screen, which shows the bar when
 * it's false and the menu's Translate when it's true, and message translation, which stops when it's
 * true. Only the chat screen's reads change: every caller outside the controller, MessageObject and
 * methods handed a message (13.4.6's channel feed translating its posts) is one screen, and each
 * reads the answer.
 */
internal fun BytecodePatchContext.resolveTranslateBar(): List<TranslateBarSite> {
    requireStatusMethod("hideTranslateBar")
    controlHook(TRANSLATE_BAR, "hidden", listOf("Ljava/lang/Object;", "J"), "Z")
    controlHook(TRANSLATE_BAR, "stockHidden", listOf("Ljava/lang/Object;", "J"), "Z")
    controlHook(TRANSLATE_BAR, "translating", listOf("Ljava/lang/Object;", "J"), "Z")

    val controller = tgMutableClassDefByOrNull(TRANSLATE_CONTROLLER)
    controlShape(controller != null && AccessFlags.PUBLIC.isSet(controller.accessFlags), "TranslateController is missing")
    for (wanted in listOf(BAR_HIDDEN, TRANSLATING)) {
        val method = controller!!.methods.singleOrNull { it.origString() == wanted }
        controlShape(method != null && AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags),
            "${wanted.substringAfter("->")} isn't a public TranslateController method")
    }

    val found = mutableListOf<Pair<String, Pair<String, Int>>>()
    forEachClassMentioning(Mention.reference(BAR_HIDDEN)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || cls.origType == TRANSLATE_CONTROLLER || cls.origType == MESSAGE_OBJECT) return@forEachClassMentioning
        cls.methods.forEach { method ->
            // 13.4.6's channel feed (Play's Lni7, web's Lui7) asks about each post it's handed before it
            // translates that post, the way the controller does: message translation, which stays Telegram's.
            if (MESSAGE_OBJECT in method.origDescriptor.substringBefore(')')) return@forEach
            method.controlBody().forEachIndexed { index, instruction ->
                if (instruction.controlRef() == BAR_HIDDEN) found += cls.type to ("${method.origName}${method.origDescriptor}" to index)
            }
        }
    }
    controlShape(found.isNotEmpty(), "the chat screen no longer asks whether the translate bar is hidden")
    val screen = found.map { it.first }.distinct().singleOrNull()
    controlShape(screen != null, "the translate bar is read outside the chat screen (${found.map { it.first }.distinct().take(3).joinToString()})")
    val screenClass = tgMutableClassDefBy(screen!!)
    controlShape(screenClass.methods.any { "${it.origName}${it.origDescriptor}" == SWIPE_BACK },
        "$screen isn't a screen")

    return found.map { (_, site) ->
        val (signature, index) = site
        val method = screenClass.methods.single { "${it.origName}${it.origDescriptor}" == signature }
        val body = method.controlBody()
        controlShape(body[index].opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) && body.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT,
            "the chat screen no longer reads the translate bar answer in ${method.name}")
        TranslateBarSite(method, index)
    }
}
