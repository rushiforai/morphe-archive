/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessengerPermissionHardeningPatches.kt
// Manifest permission hardening patches for Messenger 591.1.0.72.94 & 590.0.0.61.199.

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import org.w3c.dom.Element

private fun removeManifestPermission(root: Element, permissionName: String) {
    val usesPerms = root.getElementsByTagName("uses-permission")
    val toRemove = mutableListOf<Element>()
    for (i in 0 until usesPerms.length) {
        val el = usesPerms.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == permissionName) {
            toRemove += el
        }
    }
    for (el in toRemove) {
        el.parentNode?.removeChild(el)
    }
}

@Suppress("unused")
val kzxMessengerReadOnlyContactsPatch = resourcePatch(
    name = "Read-only Contacts Gate",
    description = "Strip WRITE_CONTACTS from AndroidManifest.xml while keeping optional contact read access.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    execute {
        document("AndroidManifest.xml").use { doc ->
            removeManifestPermission(doc.documentElement, "android.permission.WRITE_CONTACTS")
        }
    }
}

@Suppress("unused")
val kzxMessengerApproxLocationPatch = resourcePatch(
    name = "Coarse Location Gate",
    description = "Strip ACCESS_FINE_LOCATION from AndroidManifest.xml so Messenger only accesses approximate location.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    execute {
        document("AndroidManifest.xml").use { doc ->
            removeManifestPermission(doc.documentElement, "android.permission.ACCESS_FINE_LOCATION")
        }
    }
}

@Suppress("unused")
val kzxMessengerAdIdOptOutPatch = resourcePatch(
    name = "Advertising ID Strip",
    description = "Strip com.google.android.gms.permission.AD_ID from AndroidManifest.xml on Android 13+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    execute {
        document("AndroidManifest.xml").use { doc ->
            removeManifestPermission(doc.documentElement, "com.google.android.gms.permission.AD_ID")
        }
    }
}
