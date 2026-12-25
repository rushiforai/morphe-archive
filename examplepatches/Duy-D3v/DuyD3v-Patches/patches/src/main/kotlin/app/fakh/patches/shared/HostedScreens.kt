/*
 * Portions based on hxreborn's morphe-patches, GPLv3:
 * https://github.com/hxreborn/morphe-patches
 *
 * Modifications copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val CORE_FACTORY = "Landroidx/core/app/CoreComponentFactory;"
private const val APP_FACTORY = "Landroid/app/AppComponentFactory;"
private const val HOSTED_SCREENS = "Lapp/fakh/extension/shared/HostedScreens;"

/**
 * Puts the extension's HostedScreens between the app's CoreComponentFactory and the platform class, so patch
 * screens also open on mount installs. The app's patch must call checkHostActivities for its hosts.
 */
val hostedScreensPatch = patch {
    execute {
        mutableClassDefBy(CORE_FACTORY).apply {
            if (superclass != APP_FACTORY) throw PatchException("$CORE_FACTORY extends $superclass")
            setSuperClass(HOSTED_SCREENS)

            methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }.apply {
                val superCall = instructions.indexOfFirst {
                    it.opcode == Opcode.INVOKE_DIRECT &&
                        ((it as ReferenceInstruction).reference as MethodReference).definingClass == APP_FACTORY
                }
                if (superCall < 0) throw PatchException("$CORE_FACTORY does not call its superclass constructor")
                replaceInstruction(superCall, "invoke-direct { p0 }, $HOSTED_SCREENS-><init>()V")
            }
        }
    }
}

/** Fails the patch when the manifest no longer has what HostedScreens relies on. */
fun Document.checkHostActivities(vararg hosts: String) {
    val application = getElementsByTagName("application").item(0) as Element
    if (application.getAttribute("android:appComponentFactory") != "androidx.core.app.CoreComponentFactory") {
        throw PatchException("The app no longer uses CoreComponentFactory")
    }
    val activities = getElementsByTagName("activity").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
    hosts.forEach { name ->
        val host = activities.singleOrNull { it.getAttribute("android:name") == name }
            ?: throw PatchException("Host activity $name is gone")
        if (host.getAttribute("android:exported") == "true" || host.getAttribute("android:process").isNotEmpty()) {
            throw PatchException("Host activity $name is now exported or runs in its own process")
        }
    }
}
