/*
 * Copyright (C) 2026 finni (graff-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de graff-patches-main (patches/src/main/kotlin/app/finni/patches/
 * telegraph/analytics/DisableAnalyticsPatch.kt — só a parte de manifest):
 *
 * A parte de bytecode do AppMetrica já é neutralizada em RemoveTrackersPatch.
 * Aqui ficam os interruptores de manifest:
 *  - remove o ContentProvider de preload do AppMetrica, que se auto-inicia
 *    antes de qualquer código do app;
 *  - desliga a coleta do Firebase Analytics pelos metadados documentados.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

internal val disableAnalyticsManifestPatch = resourcePatch {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val providers = doc.getElementsByTagName("provider")
            for (i in providers.length - 1 downTo 0) {
                val node = providers.item(i) as? Element ?: continue
                if (node.getAttribute("android:name") ==
                    "io.appmetrica.analytics.internal.PreloadInfoContentProvider"
                ) {
                    node.parentNode?.removeChild(node)
                }
            }

            val application = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            fun meta(name: String, value: String) {
                val metas = doc.getElementsByTagName("meta-data")
                for (i in 0 until metas.length) {
                    val e = metas.item(i) as? Element ?: continue
                    if (e.getAttribute("android:name") == name) {
                        e.setAttribute("android:value", value)
                        return
                    }
                }
                val e = doc.createElement("meta-data")
                e.setAttribute("android:name", name)
                e.setAttribute("android:value", value)
                application.appendChild(e)
            }
            meta("firebase_analytics_collection_deactivated", "true")
            meta("google_analytics_adid_collection_enabled", "false")
            meta("google_analytics_ssaid_collection_enabled", "false")
            meta("google_analytics_default_allow_ad_personalization_signals", "false")
        }
    }
}
