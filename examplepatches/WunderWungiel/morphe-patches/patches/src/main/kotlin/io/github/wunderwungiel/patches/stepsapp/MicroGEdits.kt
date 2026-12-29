/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported by hxreborn from MorpheApp/morphe-patches:
 * https://github.com/MorpheApp/morphe-patches/commit/31a66d95932f6ccf4e39a5804c750af72a606d15
 *
 * Based on GmsCoreNames.kt and GmsCoreSupport.kt (commit 4d9f274); modified for StepsApp on 2026-12-28.
 */
package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal object MicroGEdits {
    private const val vendor = "app.morphe"
    private const val services = "$vendor.android.gms"

    // The names from hxreborn's list that this build contains. Binder interfaces and SDK classes keep their names.
    val names = buildMap {
        put("com.google", vendor)
        put("com.google.android.gms", services)
        for (suffix in listOf(
            "ads.service.CACHE", "ads.service.HTTP", "auth.GOOGLE_SIGN_IN",
            "auth.api.credentials.service.START", "auth.api.identity.service.authorization.START",
            "auth.api.identity.service.signin.START", "auth.api.signin.service.START",
            "auth.blockstore.service.START", "chimera",
            "common.telemetry.service.START", "fitness.ConfigApi", "fitness.HistoryApi",
            "gass.START", "measurement.START", "permission.AD_ID", "phenotype.service.START", "signin.service.START",
        )) put("com.google.android.gms.$suffix", "$services.$suffix")
        put("content://com.google.android.gms.phenotype/", "content://$services.phenotype/")
        put("com.google.iid.TOKEN_REQUEST", "$vendor.iid.TOKEN_REQUEST")
        for (suffix in listOf("intent.RECEIVE", "intent.REGISTER", "permission.RECEIVE", "permission.SEND")) {
            put("com.google.android.c2dm.$suffix", "$vendor.android.c2dm.$suffix")
        }
        put("com.google.android.gms.appid", "$services.appid")
        put("com.google.android.gms.appid-no-backup", "$services.appid-no-backup")
    }

    fun editManifest(manifest: Document) {
        val android = "http://schemas.android.com/apk/res/android"
        fun elements(tag: String): List<Element> {
            val nodes = manifest.getElementsByTagName(tag)
            return (0 until nodes.length).map { nodes.item(it) as Element }
        }
        val application = elements("application").singleOrNull() ?: throw PatchException("Expected one StepsApp application.")
        val queries = elements("queries").singleOrNull() ?: throw PatchException("Expected one StepsApp queries element.")
        val metadata = mapOf(
            // MicroG 8 still uses this metadata key. Its value identifies the service package.
            "app.revanced.MICROG_PACKAGE_NAME" to services,
            "$services.SPOOFED_PACKAGE_NAME" to StepsAppBuild.packageName,
            "$services.SPOOFED_PACKAGE_SIGNATURE" to "1cb0961feb42be1d1b9e0f277b1fd217c1055bd4",
        )
        if (elements("meta-data").any { it.getAttributeNS(android, "name") in metadata }) {
            throw PatchException("StepsApp already declares MicroG.")
        }
        for ((key, value) in metadata) {
            val item = manifest.createElement("meta-data")
            item.setAttributeNS(android, "android:name", key)
            item.setAttributeNS(android, "android:value", value)
            application.appendChild(item)
        }
        val provider = manifest.createElement("provider")
        provider.setAttributeNS(android, "android:name", "io.github.wunderwungiel.patches.stepsapp.runtime.MicroGStartupProvider")
        provider.setAttributeNS(android, "android:authorities", "${StepsAppBuild.packageName}.wunder.microg")
        provider.setAttributeNS(android, "android:exported", "false")
        provider.setAttributeNS(android, "android:initOrder", Int.MAX_VALUE.toString())
        application.appendChild(provider)
        val query = manifest.createElement("package")
        query.setAttributeNS(android, "android:name", services)
        queries.appendChild(query)
        // The advertising ID permission keeps its Google name, so MicroG gives the trackers an empty ID.
        for (element in elements("uses-permission") + elements("action") + elements("receiver")) {
            val attribute = if (element.tagName == "receiver") "permission" else "name"
            val original = element.getAttributeNS(android, attribute)
            if (original.startsWith("com.google.android.c2dm.")) {
                element.setAttributeNS(android, "android:$attribute", names.getValue(original))
            }
        }
    }
}
