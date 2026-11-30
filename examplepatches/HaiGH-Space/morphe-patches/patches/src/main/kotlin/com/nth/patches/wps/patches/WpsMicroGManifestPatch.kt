package com.nth.patches.wps.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.nth.patches.wps.shared.MICROG_C2DM
import com.nth.patches.wps.shared.MICROG_PACKAGE
import com.nth.patches.wps.shared.MICROG_VENDOR
import com.nth.patches.wps.shared.PLAY_SERVICES_PACKAGES
import com.nth.patches.wps.shared.WPS_ORIGINAL_PACKAGE
import com.nth.patches.wps.shared.WPS_ORIGINAL_SIGNER_SHA1
import com.nth.patches.wps.shared.WpsConstants.COMPATIBILITY_WPS
import org.w3c.dom.Element

/*
 * Resource patch to inject spoofed metadata, package queries, and intent rewrites for MicroG RE.
 *
 * Adapted from ginDoki19/GinArena-patch (GPLv3):
 * https://github.com/ginDoki19/GinArena-patch/tree/main/patches/src/main/kotlin/app/template/patches/wps
 */

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val wpsMicroGManifestPatch = patch(
    name = "MicroG Support (Manifest)",
    description = "Prepares AndroidManifest.xml for MicroG and Google Sign-In support.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WPS)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement ?: throw PatchException(
                "WPS MicroG patch: AndroidManifest.xml has no root element"
            )
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("WPS MicroG patch: AndroidManifest.xml has no <application> element")

            // 1. Inject spoofed package name & signature metadata for MicroG RE
            val existing = application.childNodes
            val present = (0 until existing.length).mapNotNull { index ->
                val node = existing.item(index)
                if (node is Element && node.tagName == "meta-data") {
                    node.getAttributeNS(ANDROID_NS, "name")
                } else {
                    null
                }
            }.toSet()

            mapOf(
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to WPS_ORIGINAL_PACKAGE,
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to WPS_ORIGINAL_SIGNER_SHA1,
                "$MICROG_VENDOR.MICROG_PACKAGE_NAME" to MICROG_PACKAGE
            ).forEach { (name, value) ->
                if (name !in present) {
                    val entry = document.createElement("meta-data")
                    entry.setAttributeNS(ANDROID_NS, "android:name", name)
                    entry.setAttributeNS(ANDROID_NS, "android:value", value)
                    application.appendChild(entry)
                }
            }

            // 2. Add queries for Google Play Services & MicroG packages
            val existingQueries = document.getElementsByTagName("queries")
            val queries = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifest.insertBefore(it, application) }
            }

            PLAY_SERVICES_PACKAGES.forEach { packageName ->
                val alreadyDeclared = (0 until queries.childNodes.length).any { index ->
                    val node = queries.childNodes.item(index)
                    node is Element && node.tagName == "package" && node.getAttributeNS(ANDROID_NS, "name") == packageName
                }
                if (!alreadyDeclared) {
                    val entry = document.createElement("package")
                    entry.setAttributeNS(ANDROID_NS, "android:name", packageName)
                    queries.appendChild(entry)
                }
            }

            // 3. Rewrite c2dm permissions and actions
            val transformations = mapOf("com.google.android.c2dm" to MICROG_C2DM)
            val elements = document.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val attributes = elements.item(i).attributes ?: continue
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val original = attribute.nodeValue ?: continue
                    val rewritten = transformations.entries.fold(original) { acc, (from, to) ->
                        acc.replace(from, to)
                    }
                    if (rewritten != original) attribute.nodeValue = rewritten
                }
            }
        }
    }
}
