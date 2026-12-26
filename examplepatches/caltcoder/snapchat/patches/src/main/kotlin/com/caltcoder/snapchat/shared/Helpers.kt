package com.caltcoder.snapchat.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

fun BytecodePatchContext.prepend(method: MutableMethod, smali: String) {
    method.addInstructions(0, smali)
}

fun BytecodePatchContext.prependIf(method: MutableMethod, conditionMethod: String) {
    val reg = (method.implementation?.instructions?.firstOrNull { it is OneRegisterInstruction } as? OneRegisterInstruction)?.registerA ?: 0
    val smali = """
        invoke-static {}, $conditionMethod()Z
        move-result v$reg
        if-nez v$reg, :cond_skip
        return-void
        :cond_skip
    """.trimIndent()
    method.addInstructions(0, smali)
}

fun ResourcePatchContext.removeUsesPermissions(vararg permissionNames: String) {
    document("AndroidManifest.xml").use { manifest ->
        val permissions = manifest.getElementsByTagName("uses-permission")
        val toRemove = mutableListOf<Element>()
        for (i in 0 until permissions.length) {
            val item = permissions.item(i) as Element
            val name = item.getAttribute("android:name")
            if (permissionNames.contains(name)) {
                toRemove.add(item)
            }
        }
        for (item in toRemove) {
            item.parentNode?.removeChild(item)
        }
    }
}

fun ResourcePatchContext.disableComponents(vararg componentNames: String) {
    document("AndroidManifest.xml").use { manifest ->
        val tags = listOf("service", "receiver", "activity", "provider")
        for (tag in tags) {
            val nodes = manifest.getElementsByTagName(tag)
            for (i in 0 until nodes.length) {
                val elem = nodes.item(i) as Element
                val name = elem.getAttribute("android:name")
                for (comp in componentNames) {
                    if (name.endsWith(comp) || name.contains(comp)) {
                        elem.setAttribute("android:enabled", "false")
                    }
                }
            }
        }
    }
}
