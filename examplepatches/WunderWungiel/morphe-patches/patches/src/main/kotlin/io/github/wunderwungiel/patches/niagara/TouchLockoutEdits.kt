package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal object TouchLockoutEdits {
    const val homeActivityName = "bitpit.launcher.ui.HomeActivity"
    const val releaseActivityName = "io.github.wunderwungiel.patches.niagara.runtime.TouchReleaseActivity"
    const val settingsPermission = "android.permission.WRITE_SECURE_SETTINGS"
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

    /** Declares the invisible activity. It only works in a task of its own, hence the separate affinity. */
    fun addActivity(manifest: Document) {
        val nodes = manifest.getElementsByTagName("activity")
        val activities = (0 until nodes.length).map { nodes.item(it) as Element }
        val names = activities.map { it.getAttributeNS(ANDROID_NS, "name") }
        if (names.count { it == homeActivityName } != 1 || releaseActivityName in names) {
            throw PatchException("Unexpected Niagara manifest; the input is not the analyzed original.")
        }
        val element = manifest.createElement("activity")
        mapOf(
            "name" to releaseActivityName,
            "exported" to "false",
            "excludeFromRecents" to "true",
            "launchMode" to "singleTask",
            "screenOrientation" to "behind",
            "taskAffinity" to "io.github.wunderwungiel.patches.niagara.touchrelease",
            "theme" to "@android:style/Theme.Translucent.NoTitleBar",
        ).forEach { (name, value) -> element.setAttributeNS(ANDROID_NS, "android:$name", value) }
        activities.single { it.getAttributeNS(ANDROID_NS, "name") == homeActivityName }.parentNode.appendChild(element)
    }

    /** Declares the permission that ending the closing animation needs. Only the shell user can grant it, through adb or Shizuku. */
    fun addSettingsPermission(manifest: Document) {
        val nodes = manifest.getElementsByTagName("uses-permission")
        val names = (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
        if (settingsPermission in names) {
            throw PatchException("Unexpected Niagara manifest; the input is not the analyzed original.")
        }
        val element = manifest.createElement("uses-permission")
        element.setAttributeNS(ANDROID_NS, "android:name", settingsPermission)
        manifest.documentElement.insertBefore(element, manifest.documentElement.firstChild)
    }

    fun hookTouches() {
        val overlay = "$RUNTIME_PACKAGE/TouchOverlay;"
        val service = "Landroid/accessibilityservice/AccessibilityService;"
        HomeNewIntentFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, " +
                "$RUNTIME_PACKAGE/TouchReleaseActivity;->onHomeIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
        HomeFocusChangedFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $overlay->onHomeFocusChanged(Landroid/app/Activity;Z)V",
        )
        HomePauseFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $overlay->onHomePause(Landroid/app/Activity;)V",
        )
        ServiceConnectedFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $overlay->onServiceConnected($service)V",
        )
        ServiceUnbindFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $overlay->onServiceUnbind(${service}Landroid/content/Intent;)V",
        )
    }

    /**
     * On the way home Niagara slides its list in with a spring that sets the list's offset on every frame for about
     * 0.5 s. Dragging the list past its end changes the same offset, so the spring undid every drag in that time.
     * This makes a drag cancel the spring and go on from where the list is. Niagara's other spring brings the list
     * back when the finger lifts, as always.
     */
    fun stopSpringOnDrag() {
        val spring = ReturnHomeFingerprint.instructionMatches.single().fieldReference
        DragListFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p0, $spring
                invoke-virtual { t0 }, ${CancelSpringFingerprint.originalMethod}
            """,
        )
    }
}
