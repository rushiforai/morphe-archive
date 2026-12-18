package com.stsmorphe.patches.display

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.stsmorphe.patches.shared.Constants
import com.stsmorphe.patches.shared.findMutableMethod

@Suppress("unused")
val enableMultiWindowPatch = patch(
    name = "Enable split-screen / multi-window",
    description = "Enables android:resizeableActivity in the manifest and stops Dialog.disableMultiWin() from turning off system multi-window.",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Display & Input")

    val allowAnyOrientation by booleanOption(
        key = "allow-any-orientation",
        default = false,
        title = "Unlock screen orientation",
        description = "Changes android:screenOrientation from userLandscape to unspecified so split-screen works in portrait too.",
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").firstOrNull()
                ?: throw PatchException("Missing <application> element in AndroidManifest.xml.")
            application.setAttribute("android:resizeableActivity", "true")

            if (allowAnyOrientation == true) {
                val mainActivity = application.children("activity").firstOrNull { element ->
                    val name = element.attribute("android:name")
                    name == "android.app.NativeActivity" || name == "com.stsmorphe.extension.StsNativeActivity"
                } ?: throw PatchException("Missing game NativeActivity in AndroidManifest.xml.")
                mainActivity.setAttribute("android:screenOrientation", "unspecified")
            }
        }

        val disableMultiWinMethod = findMutableMethod(
            classDescriptor = "Lcom/humble/SlayTheSpire/TextEntry/Dialog;",
            methodName = "disableMultiWin",
            parameterTypes = listOf("Landroid/app/NativeActivity;"),
            returnType = "V",
        )
        disableMultiWinMethod.addInstructions(0, "return-void")
    }
}
