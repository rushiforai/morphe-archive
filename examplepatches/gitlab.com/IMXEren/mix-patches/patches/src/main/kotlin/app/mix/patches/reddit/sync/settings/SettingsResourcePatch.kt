/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

internal val settingsResourcePatch = patch {
    execute {
        copyResources(
            "reddit/sync/settings",
            ResourceGroup("xml", "morphe_settings.xml", "morphe_spoof_client.xml", "morphe_restore.xml", "morphe_web.xml"),
        )
        document("res/xml/cat_root.xml").use { document ->
            val category = document.getElementsByTagName("PreferenceCategory").item(0)
            val entry = document.createElement("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference")
            entry.setAttribute("android:title", "Morphe Settings")
            entry.setAttribute("android:summary", "Configure patches")
            entry.setAttribute("app:custom_icon", "@drawable/outline_settings_24")
            entry.setAttribute("app:preference_ref", "-101")
            val firstSetting = (category as org.w3c.dom.Element)
                .getElementsByTagName("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference")
                .item(0)
            category.insertBefore(entry, firstSetting)
        }
    }
}
