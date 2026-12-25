package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * #207: Messenger's plugin gate and the search bar's QR code button.
 *
 * Each plugin holder asks one overrider, by the plugin's full class name, whether the plugin may be built, before it asks
 * the server's kill switch (LX/1ll;->A00(String)Boolean on 591, the method that traces under "SpectraImplementationOverrider").
 * A TRUE skips the kill switch, a FALSE means no plugin, and null leaves it to the kill switch. Three switches answer there:
 *
 *     Show People tab           lets the People tab's content in, so the tab Hush adds isn't dropped again for want of it
 *     Hide QR code              keeps the QR code out of the top bar, the side menu and the profile screen
 *     Hide the Get started tip  keeps out the plugin that writes the empty chat list's prompt
 *
 * The hook asks PluginGate.answer(name) at the gate's entry, while p1 is still the name: 1 answers TRUE, -1 answers FALSE
 * and 0 runs Messenger's own gate. Whichever of the three controls goes in first writes it, and the rest find it there.
 *
 * The QR code button in the chat list's search bar isn't a plugin. A static (FbUserSession)Z check (LX/2iq;->A01 on 591)
 * decides it right before the search bar makes the button, so the second hook asks PluginGate.hideSearchQr() there first
 * and a yes answers false.
 */
internal const val PLUGIN_GATE = "plugin_gate"
internal const val SEARCH_QR = "search_qr"

internal const val PLUGIN_GATE_HELPER = "Lapp/hushmessenger/extension/PluginGate;->answer(Ljava/lang/String;)I"
internal const val SEARCH_QR_HELPER = "Lapp/hushmessenger/extension/PluginGate;->hideSearchQr()Z"
/** Messenger traces its plugin allowlist under this tag, from the gate and nowhere else. */
internal const val PLUGIN_GATE_TAG = "SpectraImplementationOverrider"
/** The test key of the QR code button in the chat list's search bar. */
internal const val QR_SEARCH_BUTTON_MARK = "qr_code_search_bar_button"

internal val pluginGateTags = MethodCheck(loadsString(PLUGIN_GATE_TAG))
internal val qrSearchButtons = MethodCheck(loadsString(QR_SEARCH_BUTTON_MARK))

private fun Method.isPluginGate() = !AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/Boolean;" &&
    parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")

/** The one instance (String)Boolean method that traces under the allowlist's tag. */
internal fun findPluginGate(classes: Iterable<ClassDef>): List<Method> =
    pluginGateTags.methods(classes).filter { it.isPluginGate() }.let { if (it.size == 1) it else emptyList() }

/**
 * The search bar's QR check: wherever the button's class (the one holding its test key) is made, the nearest static
 * (FbUserSession)Z call before it whose answer skips past the making. Every place must name the same check.
 */
internal fun findSearchQr(classes: Iterable<ClassDef>): List<Method> {
    val button = qrSearchButtons.methods(classes).map { it.definingClass }.distinct().singleOrNull() ?: return emptyList()
    val checks = mutableSetOf<String>()
    for ((_, method) in codeReferrers(classes, types = listOf(button))) {
        val code = method.implementation?.instructions?.toList() ?: continue
        val addresses = IntArray(code.size + 1)
        for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
        val indexAt = code.indices.associateBy { addresses[it] }
        code.forEachIndexed { made, instruction ->
            if (instruction.opcode != Opcode.NEW_INSTANCE || ((instruction as ReferenceInstruction).reference as TypeReference).type != button) return@forEachIndexed
            for (call in made - 3 downTo 0) {
                val ref = (code[call] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (code[call].opcode != Opcode.INVOKE_STATIC || ref.returnType != "Z" ||
                    ref.parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION)) continue
                val result = code[call + 1]
                val skip = code[call + 2]
                if (result.opcode != Opcode.MOVE_RESULT || skip.opcode != Opcode.IF_EQZ ||
                    (skip as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA) continue
                val landing = indexAt[addresses[call + 2] + (skip as OffsetInstruction).codeOffset] ?: continue
                if (landing <= made) continue
                checks += "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                break
            }
        }
    }
    val check = checks.singleOrNull() ?: return emptyList()
    val byType = classes.classesByType()
    return listOfNotNull(byType[check.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == check })
}

internal fun MutableMethod.validateOverrideGate() {
    if (!isPluginGate()) throw PatchException("Messenger controls: the plugin gate ${hookId()} changed its shape")
    validateScratch()
    if (0 in jumpTargets()) throw PatchException("Messenger controls: a branch lands on the start of the plugin gate ${hookId()}")
}

internal fun MutableMethod.validateSearchQr() {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION)) {
        throw PatchException("Messenger controls: the search bar's QR check ${hookId()} changed its shape")
    }
    validateScratch()
    if (0 in jumpTargets()) throw PatchException("Messenger controls: a branch lands on the start of the search bar's QR check ${hookId()}")
}

private fun MutableMethod.asksFirst(helper: String) = implementation!!.instructions.firstOrNull()?.let {
    it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.toString() == helper
} == true

/** At entry, so p1 is still the plugin's name. Shared by three controls, so the second and third find it in place. */
internal fun MutableMethod.injectPluginGate() {
    validateOverrideGate()
    if (asksFirst(PLUGIN_GATE_HELPER)) return
    addInstructionsWithLabels(0, """
        invoke-static {p1}, $PLUGIN_GATE_HELPER
        move-result v0
        if-eqz v0, :stock
        if-gtz v0, :allow
        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object v0
        :allow
        sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        return-object v0
    """.trimIndent(), ExternalLabel("stock", getInstruction(0)))
}

/** A yes answers false, so the search bar makes no QR code button. */
internal fun MutableMethod.injectSearchQr() {
    validateSearchQr()
    if (asksFirst(SEARCH_QR_HELPER)) return
    addInstructionsWithLabels(0, """
        invoke-static {}, $SEARCH_QR_HELPER
        move-result v0
        if-eqz v0, :stock
        const/4 v0, 0x0
        return v0
    """.trimIndent(), ExternalLabel("stock", getInstruction(0)))
}
