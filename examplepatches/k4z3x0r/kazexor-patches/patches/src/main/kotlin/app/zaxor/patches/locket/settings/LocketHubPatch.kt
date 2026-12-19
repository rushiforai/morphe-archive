/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/settings/LocketHubPatch.kt
// Kotlin / Morphe Patcher 2.7 / Independent Locket Aurora Control Hub & Firebase Release Signature Bridge

package app.zaxor.patches.locket.settings

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CORE_HUB
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.EXTENSION_FILE
import app.zaxor.patches.locket.shared.LocketConstants.ORIGINAL_RELEASE_SHA1
import app.zaxor.patches.locket.shared.LocketConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.ensureLocketBootHook
import app.zaxor.patches.locket.shared.installFirebaseReleaseCertBridge
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import org.w3c.dom.Element

private val SHA1_PATTERN = Regex("^[0-9A-Fa-f]{40}$")

private val locketHubManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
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
        }
    }
}

@Suppress("unused")
val locketAuroraHubPatch = bytecodePatch(
    name = "Locket Aurora Control Hub",
    description = "Installs Firebase release signature compatibility, exclusive native Settings entry, dynamic launcher shortcut, Aurora v6.0 Hub (222+ languages & .kxprof backup), and opt-in floating pill (default OFF).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketHubManifestPatch)
    extendWith(EXTENSION_FILE)

    val releaseCertSha1 by stringOption(
        key = "releaseCertSha1",
        default = ORIGINAL_RELEASE_SHA1,
        title = "Release Signing SHA-1",
        description = "40-character uppercase SHA-1 sent in Firebase X-Android-Cert headers on re-signed builds.",
        required = true,
    ) { value -> value != null && SHA1_PATTERN.matches(value.trim()) }

    execute {
        val sha1 = releaseCertSha1?.trim()?.uppercase() ?: ORIGINAL_RELEASE_SHA1
        installFirebaseReleaseCertBridge(sha1)
        ensureLocketBootHook()
        markLocketFeatureApplied(LocketFeatureId.AURORA_HUB)
    }
}
