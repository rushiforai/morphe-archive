package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val EXTRA_ACTIVITY_CLASS = "me.toidicakhia.extension.warp.WarpExtraActivity"
private const val APP_CLASS = "Lcom/cloudflare/app/App;"
private const val SETTINGS_ACTIVITY = "Lcom/cloudflare/app/presentation/settings/WarpSettingsActivity;"

private fun addExtraActivity(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("1.1.1.1 Extra: AndroidManifest.xml has no application element")
    for (index in 0 until application.childNodes.length) {
        val child = application.childNodes.item(index) as? Element ?: continue
        if (child.tagName == "activity" &&
            (child.getAttribute("android:name") == EXTRA_ACTIVITY_CLASS ||
                child.getAttributeNS(ANDROID_NS, "name") == EXTRA_ACTIVITY_CLASS)) {
            return
        }
    }
    val activity = document.createElement("activity").apply {
        setAttributeNS(ANDROID_NS, "android:name", EXTRA_ACTIVITY_CLASS)
        setAttributeNS(ANDROID_NS, "android:exported", "false")
        setAttributeNS(ANDROID_NS, "android:label", "1.1.1.1 Extra")
        setAttributeNS(ANDROID_NS, "android:screenOrientation", "sensorPortrait")
        setAttributeNS(ANDROID_NS, "android:theme", "@style/AppTheme.Settings")
    }
    application.appendChild(activity)
}

/**
 * Hidden always-on patch: unnamed so Morphe does not list it, and pulled in as a
 * dependency by every WARP patch. It adds the Extra settings row next to
 * Advanced in WARP Settings and registers the Extra screen.
 */
@Suppress("unused")
val warpExtraPatch = patch(
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Register the full-screen Extra settings activity.
        document(ANDROID_MANIFEST).use(::addExtraActivity)

        // Bind the Extra preferences as early as possible so runtime switches
        // saved by the user apply from the next process start.
        val appClass = mutableClassDefBy(APP_CLASS)
        val appOnCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("1.1.1.1 Extra: App.onCreate() not found")
        val appInstructions = appOnCreate.implementation?.instructions
            ?: throw PatchException("1.1.1.1 Extra: App.onCreate() has no implementation")
        val superIndex = appInstructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        if (superIndex < 0) {
            throw PatchException("1.1.1.1 Extra: App.onCreate() super call not found")
        }
        appOnCreate.addInstructions(
            superIndex + 1,
            "invoke-static {p0}, $WARP_EXTRA_RUNTIME->install(Landroid/content/Context;)V",
        )

        // Add the Extra settings row next to Advanced in the WARP Settings screen.
        val settingsClass = mutableClassDefBy(SETTINGS_ACTIVITY)
        val settingsOnCreate = settingsClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("1.1.1.1 Extra: WarpSettingsActivity.onCreate(Bundle) not found")
        val settingsInstructions = settingsOnCreate.implementation?.instructions
            ?: throw PatchException("1.1.1.1 Extra: WarpSettingsActivity.onCreate(Bundle) has no implementation")
        val returnIndex = settingsInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) {
            throw PatchException("1.1.1.1 Extra: WarpSettingsActivity.onCreate(Bundle) return not found")
        }
        settingsOnCreate.addInstructions(
            returnIndex,
            "invoke-static {p0}, $WARP_EXTRA_RUNTIME->attachSettingsRow(Landroid/app/Activity;)V",
        )
    }
}
