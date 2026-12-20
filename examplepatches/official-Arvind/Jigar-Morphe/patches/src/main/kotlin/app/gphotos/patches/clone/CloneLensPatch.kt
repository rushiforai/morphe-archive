/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gphotos.patches.clone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

/**
 * Photos' OneLens launcher: builds the "google://lens" intent with the photo in "lens_activity_params" and its own
 * "Install the Google app" text as "launch_error_message", then starts it. The four strings occur only here.
 */
private val oneLensLaunch = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("google://lens", "lens_activity_params", "launch_error_message", "postcapture_image"),
)

private val lensProvider = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val pkg = document.documentElement.getAttribute("package")
            val application = document.getElementsByTagName("application").item(0) as Element
            val provider = document.createElement("provider")
            listOf(
                "android:name" to "app.jigar.extension.PhotosLens",
                "android:authorities" to "$pkg.jigar.lens",
                "android:exported" to "false",
                "android:grantUriPermissions" to "true",
            ).forEach { (name, value) -> provider.setAttribute(name, value) }
            application.appendChild(provider)
        }
    }
}

/**
 * Google Lens for the renamed copy. The Google app opens Lens from Photos only for package names on Google's list,
 * which the copy's name is not, so its Lens button showed "Install the Google app to use Lens." The launch now goes
 * through PhotosLens, which sends the same photo to the Google app's share-to-Lens screen (open to every app) when
 * the package is renamed, and starts Photos' own intent otherwise.
 */
internal val cloneLensPatch = bytecodePatch {
    dependsOn(lensProvider)

    execute {
        val method = oneLensLaunch.method
        val starts = method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            val params = ref.parameterTypes.map { it.toString() }
            (ref.name == "startActivity" && ref.returnType == "V") && (
                params == listOf("Landroid/content/Intent;") ||
                    (ref.definingClass == "Lapp/jigar/extension/PhotosCleanShare;" &&
                        params == listOf("Landroid/content/Context;", "Landroid/content/Intent;"))
                )
        }
        if (starts.size != 1) throw PatchException("Google Lens: expected one startActivity in the OneLens launcher, found ${starts.size}")
        val (index, instruction) = starts.single()
        val call = instruction as FiveRegisterInstruction
        method.replaceInstruction(
            index,
            "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                "Lapp/jigar/extension/PhotosLens;->start(Landroid/content/Context;Landroid/content/Intent;)V",
        )
    }
}
