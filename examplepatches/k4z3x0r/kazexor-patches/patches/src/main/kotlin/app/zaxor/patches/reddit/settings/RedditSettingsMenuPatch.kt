// patches/src/main/kotlin/app/zaxor/patches/reddit/settings/RedditSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Core Aurora X0R v4.0 Hub & Lifecycle integration for Reddit X0R

package app.zaxor.patches.reddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETTINGS
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY_REDDIT
import app.zaxor.patches.reddit.shared.RedditConstants.EXTENSION_MPE
import app.zaxor.patches.reddit.shared.RedditConstants.RUNTIME_CLASS
import app.zaxor.patches.reddit.shared.RedditConstants.SETTINGS_ACTIVITY_NAME
import org.w3c.dom.Element

@Suppress("unused")
val redditSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center, Quick Profiles & CrashGuard) into Reddit via zaxor-reddit://settings, launcher shortcut, and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_MPE)

    execute {
        var appClassDescriptor: String? = null
        var mainActivityDescriptor = "Lcom/reddit/launch/main/MainActivity;"

        // 1. Register RedditSettingsActivity & deep-link intent-filter in AndroidManifest.xml
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { "com.reddit.frontpage" }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Reddit: AndroidManifest.xml missing <application> element.")

            val rawAppName = appEl.getAttribute("android:name").trim()
            if (rawAppName.isNotEmpty()) {
                val fqcn = if (rawAppName.startsWith(".")) pkg + rawAppName else rawAppName
                appClassDescriptor = "L${fqcn.replace('.', '/')};"
            }

            // Register dedicated Aurora X0R Settings Activity (exported=false, internal launch only)
            val activities = appEl.getElementsByTagName("activity")
            var hasSettingsAct = false
            var mainActEl: Element? = null
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val nm = act.getAttribute("android:name")
                if (nm == SETTINGS_ACTIVITY_NAME) hasSettingsAct = true
                if (nm.endsWith("MainActivity") && mainActEl == null) {
                    mainActEl = act
                    val fqcn = if (nm.startsWith(".")) pkg + nm else nm
                    mainActivityDescriptor = "L${fqcn.replace('.', '/')};"
                }
            }
            if (!hasSettingsAct) {
                val settingsAct = manifest.createElement("activity")
                settingsAct.setAttribute("android:name", SETTINGS_ACTIVITY_NAME)
                settingsAct.setAttribute("android:label", "Reddit X0R")
                settingsAct.setAttribute("android:exported", "false")
                settingsAct.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                settingsAct.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                settingsAct.setAttribute("android:windowSoftInputMode", "adjustResize")
                appEl.appendChild(settingsAct)
            }

            // Attach zaxor-reddit://settings deep-link to MainActivity
            if (mainActEl != null) {
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action")
                action.setAttribute("android:name", "android.intent.action.VIEW")
                val catDefault = manifest.createElement("category")
                catDefault.setAttribute("android:name", "android.intent.category.DEFAULT")
                val catBrowsable = manifest.createElement("category")
                catBrowsable.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data")
                data.setAttribute("android:scheme", "zaxor-reddit")
                data.setAttribute("android:host", "settings")
                filter.appendChild(action)
                filter.appendChild(catDefault)
                filter.appendChild(catBrowsable)
                filter.appendChild(data)
                mainActEl.appendChild(filter)
            }
        }

        // 2. Hook Application.onCreate()
        val appTargets = listOfNotNull(
            appClassDescriptor,
            "Lcom/reddit/frontpage/FrontpageApplication;",
        ).distinct()
        var hookedApp = false
        for (desc in appTargets) {
            val onCreate = mutableClassDefByOrNull(desc)?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onCreate != null) {
                onCreate.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
                )
                hookedApp = true
                break
            }
        }
        if (!hookedApp) {
            throw PatchException("Reddit: Could not locate Application.onCreate() among $appTargets.")
        }

        // 3. Hook MainActivity.onNewIntent(Intent) if overridden
        Fingerprint(
            definingClass = mainActivityDescriptor,
            name = "onNewIntent",
            returnType = "V",
            parameters = listOf("Landroid/content/Intent;"),
        ).methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
    }
}
