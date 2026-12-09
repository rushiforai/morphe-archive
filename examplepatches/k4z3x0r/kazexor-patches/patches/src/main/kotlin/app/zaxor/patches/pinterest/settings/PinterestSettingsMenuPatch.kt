// patches/src/main/kotlin/app/zaxor/patches/pinterest/settings/PinterestSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Core Aurora X0R v4.0 Control Hub for Pinterest X0R

package app.zaxor.patches.pinterest.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.pinterest.shared.PinterestConstants.CATEGORY_SETTINGS
import app.zaxor.patches.pinterest.shared.PinterestConstants.COMPATIBILITY_PINTEREST
import app.zaxor.patches.pinterest.shared.PinterestConstants.EXTENSION_MPE
import app.zaxor.patches.pinterest.shared.PinterestConstants.PACKAGE_NAME
import app.zaxor.patches.pinterest.shared.PinterestConstants.RUNTIME_CLASS
import app.zaxor.patches.pinterest.shared.PinterestConstants.SETTINGS_ACTIVITY_NAME
import org.w3c.dom.Element

@Suppress("unused")
val pinterestSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center, Quick Profiles & CrashGuard) into Pinterest via zaxor-pinterest://settings, launcher shortcut, and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_MPE)

    execute {
        var appClassDescriptor: String? = null
        var launcherDescriptor: String? = null

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { PACKAGE_NAME }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Pinterest: AndroidManifest.xml missing <application> element.")

            val rawAppName = appEl.getAttribute("android:name").trim()
            if (rawAppName.isNotEmpty()) {
                val fqcn = if (rawAppName.startsWith(".")) pkg + rawAppName else rawAppName
                appClassDescriptor = "L${fqcn.replace('.', '/')};"
            }

            val activities = appEl.getElementsByTagName("activity")
            var hasSettingsAct = false
            var launchActEl: Element? = null
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val nm = act.getAttribute("android:name")
                if (nm == SETTINGS_ACTIVITY_NAME) hasSettingsAct = true
                if (launchActEl == null) {
                    val actions = act.getElementsByTagName("action")
                    for (j in 0 until actions.length) {
                        val a = actions.item(j) as? Element ?: continue
                        if (a.getAttribute("android:name") == "android.intent.action.MAIN") {
                            launchActEl = act
                            val fqcn = if (nm.startsWith(".")) pkg + nm else nm
                            launcherDescriptor = "L${fqcn.replace('.', '/')};"
                            break
                        }
                    }
                }
            }
            if (!hasSettingsAct) {
                val settingsAct = manifest.createElement("activity")
                settingsAct.setAttribute("android:name", SETTINGS_ACTIVITY_NAME)
                settingsAct.setAttribute("android:label", "Pinterest X0R")
                settingsAct.setAttribute("android:exported", "false")
                settingsAct.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                settingsAct.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                settingsAct.setAttribute("android:windowSoftInputMode", "adjustResize")
                appEl.appendChild(settingsAct)
            }

            if (launchActEl != null) {
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action")
                action.setAttribute("android:name", "android.intent.action.VIEW")
                val catDefault = manifest.createElement("category")
                catDefault.setAttribute("android:name", "android.intent.category.DEFAULT")
                val catBrowsable = manifest.createElement("category")
                catBrowsable.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data")
                data.setAttribute("android:scheme", "zaxor-pinterest")
                data.setAttribute("android:host", "settings")
                filter.appendChild(action)
                filter.appendChild(catDefault)
                filter.appendChild(catBrowsable)
                filter.appendChild(data)
                launchActEl.appendChild(filter)
            }
        }

        val appTargets = listOfNotNull(
            appClassDescriptor,
            "Lcom/pinterest/ReleaseHiltApplication;",
            "Lcom/pinterest/PinterestApplication;",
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
            throw PatchException("Pinterest: Could not locate Application.onCreate() among $appTargets.")
        }

        launcherDescriptor?.let { desc ->
            Fingerprint(
                definingClass = desc,
                name = "onNewIntent",
                returnType = "V",
                parameters = listOf("Landroid/content/Intent;"),
            ).methodOrNull?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }
    }
}
