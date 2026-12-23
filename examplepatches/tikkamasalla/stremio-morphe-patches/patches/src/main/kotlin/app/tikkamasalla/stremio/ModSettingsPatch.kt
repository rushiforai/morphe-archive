package app.tikkamasalla.stremio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.MainActivityOnCreateFingerprint
import app.tikkamasalla.stremio.introskip.wrapScreen
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val ACTIVITY_NAME = "app.tikkamasalla.stremio.ModSettingsActivity"
private const val MOD_SETTINGS = "Lapp/tikkamasalla/stremio/ModSettingsActivity;"
private const val SETTINGS_FRAGMENT = "Lcom/stremio/tv/views/settings/SettingsFragment;"
private const val WRAP_SETTINGS = "$MOD_SETTINGS->wrapSettingsScreen(Landroid/view/View;)Landroid/view/View;"
private const val HOOK_STATUS = "Lapp/tikkamasalla/stremio/introskip/HookStatus;"
private const val MAIN_ACTIVITY = "Lcom/stremio/tv/MainActivity;"
private const val LEANBACK_SETTINGS = "Landroidx/leanback/preference/LeanbackSettingsFragmentCompat;"

/**
 * Holding Back anywhere outside the player opens the Mod settings: the entry that no Stremio screen can hide.
 * It needs only the TV MainActivity (named in the manifest) and Android's own Activity.onKeyLongPress, which
 * the framework calls for Back wherever a normal Back press works. No Stremio build overrides it.
 */
private fun BytecodePatchContext.openOnLongBack() {
    val activity = mutableClassDefBy(MAIN_ACTIVITY)
    check(activity.methods.none { it.name == "onKeyLongPress" }) { "MainActivity has its own onKeyLongPress" }
    val parameters = listOf("I", "Landroid/view/KeyEvent;").map { ImmutableMethodParameter(it, null, null) }
    val longPress = ImmutableMethod(
        MAIN_ACTIVITY, "onKeyLongPress", parameters, "Z", AccessFlags.PUBLIC.value, null, null,
        MutableMethodImplementation(4), // v0, this, key code, event
    ).toMutable()
    longPress.addInstructionsWithLabels(
        0,
        """
            invoke-static {p0, p1}, $MOD_SETTINGS->onLongPress(Landroid/app/Activity;I)Z
            move-result v0
            if-nez v0, :handled
            invoke-super {p0, p1, p2}, Landroid/app/Activity;->onKeyLongPress(ILandroid/view/KeyEvent;)Z
            move-result v0
            :handled
            return v0
        """.trimIndent(),
    )
    activity.methods.add(longPress)
}

/** Phone (2.x) launcher activity; the shortcut is installed from its onCreate. */
object PhoneMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/android/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Declares the Mod settings activity. It also answers the system "app settings" intent (App info > Settings). */
val modSettingsManifestPatch = resourcePatch(
    name = "Mod settings manifest",
    description = "Declares the Mod settings screen in the manifest. Runs with Mod settings.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.documentElement.getElementsByTagName("application").item(0) ?: return@execute
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                if (activities.item(i).attributes?.getNamedItem("android:name")?.nodeValue == ACTIVITY_NAME) {
                    return@execute
                }
            }
            val activity = doc.createElement("activity")
            activity.setAttributeNS(ANDROID_NS, "android:name", ACTIVITY_NAME)
            activity.setAttributeNS(ANDROID_NS, "android:label", "Mod settings")
            // Exported so System settings can open it from App info; it only edits the mod's own switches.
            activity.setAttributeNS(ANDROID_NS, "android:exported", "true")
            activity.setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Material.NoActionBar")
            activity.setAttributeNS(
                ANDROID_NS, "android:configChanges",
                "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|keyboard|uiMode",
            )
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttributeNS(ANDROID_NS, "android:name", "android.intent.action.APPLICATION_PREFERENCES")
            val category = doc.createElement("category")
            category.setAttributeNS(ANDROID_NS, "android:name", "android.intent.category.DEFAULT")
            filter.appendChild(action)
            filter.appendChild(category)
            activity.appendChild(filter)
            application.appendChild(activity)
            // CR-2b: test switch for `adb shell am broadcast`. The sender must hold DUMP: the shell does, installed apps do not.
            val receiver = doc.createElement("receiver")
            receiver.setAttributeNS(ANDROID_NS, "android:name", "app.tikkamasalla.stremio.introskip.TestSourcesReceiver")
            receiver.setAttributeNS(ANDROID_NS, "android:exported", "true")
            receiver.setAttributeNS(ANDROID_NS, "android:permission", "android.permission.DUMP")
            application.appendChild(receiver)
        }
    }
}

/**
 * One "Mod settings" screen for every setting of the patches, reachable on the Compose TV builds
 * (a row at the top of Stremio's Settings, or hold Back) and on phone 2.x (launcher shortcut and App info).
 * The older Preference-based rows of 1.6.12 stay where they are.
 */
val modSettingsPatch = bytecodePatch(
    name = "Mod settings",
    description = "Adds one Mod settings screen with every setting of these patches: from the top of Stremio Settings or by holding Back on TV 1.10.4 and newer, from the launcher shortcut or App info on phone 2.x.",
    default = true,
) {
    dependsOn(modSettingsManifestPatch)
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val onTv = classDefByOrNull(MAIN_ACTIVITY) != null || classDefByOrNull(SETTINGS_FRAGMENT) != null
        // 1.6.12 has every row in Stremio's own (Leanback) settings and keeps them; it gets no other entry.
        if (onTv && classDefByOrNull(SETTINGS_FRAGMENT)?.superclass != LEANBACK_SETTINGS) {
            tryHook("settings screen") { wrapScreen(SETTINGS_FRAGMENT, WRAP_SETTINGS) } ?: inactive("Mod settings row in Stremio Settings")
            tryHook("MainActivity.onKeyLongPress") { openOnLongBack() } ?: inactive("Hold Back for the Mod settings")
        }
        // Phone: a dynamic launcher shortcut (long press the icon).
        val shortcut = tryHook("phone main activity") {
            PhoneMainActivityOnCreateFingerprint.method.addInstructions(
                0,
                "invoke-static {p0}, $MOD_SETTINGS->installShortcut(Landroid/app/Activity;)V",
            )
        }
        if (!onTv && shortcut == null) inactive("Mod settings shortcut of the app icon")
        // The list of what does not work in this version, in the device log at every app start.
        val start = if (onTv) MainActivityOnCreateFingerprint else PhoneMainActivityOnCreateFingerprint
        tryHook("feature list at app start") {
            start.method.addInstructions(0, "invoke-static/range {p0 .. p0}, $HOOK_STATUS->onAppStart(Landroid/app/Activity;)V")
        }
    }
}
