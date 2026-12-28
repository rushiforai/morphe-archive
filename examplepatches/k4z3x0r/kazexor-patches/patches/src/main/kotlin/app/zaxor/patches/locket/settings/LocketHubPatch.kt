/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/settings/LocketHubPatch.kt
// Kotlin / Morphe Patcher 2.7 / Locket Aurora Control Hub

package app.zaxor.patches.locket.settings

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CORE_HUB
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.EXTENSION_FILE
import app.zaxor.patches.locket.shared.LocketConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.ensureLocketBootHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import app.zaxor.patches.locket.shared.installLocketUiFlags
import app.zaxor.patches.locket.shared.installProfileEntry
import org.w3c.dom.Element

internal fun requireUnpatchedLocket(application: Element) {
    val activities = application.getElementsByTagName("activity")
    for (i in 0 until activities.length) {
        val activity = activities.item(i) as? Element ?: continue
        require(activity.getAttribute("android:name") != SETTINGS_ACTIVITY_CLASS) {
            "Locket is already patched. Select the original, unmodified Locket APK or APKM instead of the installed app."
        }
    }
}

private val locketHubManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            requireUnpatchedLocket(appNode)
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "Locket X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")

            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)

            val cat = doc.createElement("category")
            cat.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(cat)

            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-locket")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)

            act.appendChild(filter)
            appNode.appendChild(act)
            val receiver = doc.createElement("receiver")
            receiver.setAttribute("android:name", "app.zaxor.extension.locket.LocketWidgetTap")
            receiver.setAttribute("android:exported", "false")
            appNode.appendChild(receiver)
            for (name in listOf("LocketArchiveActivity", "LocketStudioActivity", "LocketMonthlyZipActivity")) {
                val tool = doc.createElement("activity")
                tool.setAttribute("android:name", "app.zaxor.extension.locket.$name")
                tool.setAttribute("android:exported", "false")
                tool.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                appNode.appendChild(tool)
            }
        }
    }
}

@Suppress("unused")
val locketAuroraHubPatch = bytecodePatch(
    name = "Locket Aurora Control Hub",
    description = "Installs an exclusive native Settings entry, dynamic launcher shortcut, Aurora v7.0 Hub (222+ languages & .kxprof backup), and opt-in floating pill (default OFF).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketHubManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureLocketBootHook()
        installProfileEntry()
        markLocketFeatureApplied(LocketFeatureId.AURORA_HUB)
    }
}

internal val locketConfigReaderPatch = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installLocketUiFlags() }
}
