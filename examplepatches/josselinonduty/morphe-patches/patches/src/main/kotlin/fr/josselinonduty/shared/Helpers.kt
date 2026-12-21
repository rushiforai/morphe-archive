package fr.josselinonduty.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.Document
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element
import org.w3c.dom.Node

/** Fails at patch time (not at launch) if v0 is not a free local. */
private fun MutableMethod.checkFreeRegister() {
    val argRegisters = parameterTypes.sumOf { if (it.toString() in listOf("J", "D")) 2 else 1 as Int } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    check(implementation!!.registerCount > argRegisters) { "No free local register in $this" }
}

/** Prepends smali using v0. */
fun MutableMethod.prepend(smali: String) {
    checkFreeRegister()
    addInstructions(0, smali)
}

/** Runs [body] only when the static boolean method [condition] returns true. */
fun MutableMethod.prependIf(condition: String, body: String) {
    checkFreeRegister()
    val original = getInstruction(0)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $condition
            move-result v0
            if-eqz v0, :original
            $body
        """,
        ExternalLabel("original", original),
    )
}

private fun Node.androidName() = attributes?.getNamedItem("android:name")?.nodeValue

fun Document.removeUsesPermissions(names: Set<String>) {
    val nodes = getElementsByTagName("uses-permission")
    for (i in nodes.length - 1 downTo 0) {
        nodes.item(i).takeIf { it.androidName() in names }?.let { it.parentNode.removeChild(it) }
    }
}

fun Document.disableComponents(names: Set<String>) {
    for (tag in listOf("service", "receiver")) {
        val nodes = getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            (nodes.item(i) as Element).takeIf { it.androidName() in names }?.setAttribute("android:enabled", "false")
        }
    }
}
