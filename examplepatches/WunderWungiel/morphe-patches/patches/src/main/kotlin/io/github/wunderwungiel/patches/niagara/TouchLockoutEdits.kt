package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import org.w3c.dom.Document
import org.w3c.dom.Element

internal object TouchLockoutEdits {
    const val homeActivityName = "bitpit.launcher.ui.HomeActivity"
    const val homeActivityType = "Lbitpit/launcher/ui/HomeActivity;"
    const val releaseActivityName = "io.github.wunderwungiel.patches.niagara.runtime.TouchReleaseActivity"
    const val settingsPermission = "android.permission.WRITE_SECURE_SETTINGS"
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    private const val SERVICE_TYPE = "Lbitpit/launcher/lock_screen/LockScreenService;"
    private const val RELEASE_ACTIVITY_TYPE = "${MethodHooks.RUNTIME_PACKAGE}TouchReleaseActivity;"
    private const val OVERLAY_TYPE = "${MethodHooks.RUNTIME_PACKAGE}TouchOverlay;"
    private const val ACTIVITY_TYPE = "Landroid/app/Activity;"
    private const val ACCESSIBILITY_TYPE = "Landroid/accessibilityservice/AccessibilityService;"
    private const val INTENT_TYPE = "Landroid/content/Intent;"
    private val hooks = listOf(
        MethodHook(homeActivityType, "onNewIntent", listOf(INTENT_TYPE), "V", ACTIVITY_TYPE, RELEASE_ACTIVITY_TYPE, "onHomeIntent"),
        MethodHook(homeActivityType, "onWindowFocusChanged", listOf("Z"), "V", ACTIVITY_TYPE, OVERLAY_TYPE, "onHomeFocusChanged"),
        MethodHook(homeActivityType, "onPause", emptyList(), "V", ACTIVITY_TYPE, OVERLAY_TYPE, "onHomePause"),
        MethodHook(SERVICE_TYPE, "onServiceConnected", emptyList(), "V", ACCESSIBILITY_TYPE, OVERLAY_TYPE, "onServiceConnected"),
        MethodHook(SERVICE_TYPE, "onUnbind", listOf(INTENT_TYPE), "Z", ACCESSIBILITY_TYPE, OVERLAY_TYPE, "onServiceUnbind"),
    )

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

    fun hookTouches(lookup: (String) -> MutableClass) = MethodHooks.apply(hooks, lookup)
}
