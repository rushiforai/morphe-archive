/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles network security for Locket.

package me.toidicakhia.patches.locket.network

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import me.toidicakhia.patches.util.addUserTrustAnchors
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

internal sealed interface NetworkSecurityPlan {
    data class Existing(val configPath: String) : NetworkSecurityPlan
    data class CreateDefault(val cleartextPermitted: Boolean) : NetworkSecurityPlan
}

internal fun resolveLocketNetworkSecurityPlan(manifest: Document): NetworkSecurityPlan {
    val application = manifest.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("$ANDROID_MANIFEST has no application element")
    val existingRef = application.getAttribute("android:networkSecurityConfig").trim()
    if (existingRef.startsWith("@xml/")) {
        val resName = existingRef.removePrefix("@xml/")
        if (resName.isBlank() || '/' in resName || '\\' in resName || ".." in resName) {
            throw PatchException("Invalid android:networkSecurityConfig reference: $existingRef")
        }
        return NetworkSecurityPlan.Existing("res/xml/$resName.xml")
    }
    if (existingRef.isNotBlank()) {
        throw PatchException("Unsupported android:networkSecurityConfig reference: $existingRef")
    }
    val cleartext = application.getAttribute("android:usesCleartextTraffic")
        .equals("true", ignoreCase = true)
    application.setAttribute("android:networkSecurityConfig", "@xml/network_security_config")
    return NetworkSecurityPlan.CreateDefault(cleartext)
}

internal fun buildDefaultNetworkSecurityConfig(cleartextPermitted: Boolean): String =
    """
    <?xml version="1.0" encoding="utf-8"?>
    <network-security-config>
        <base-config cleartextTrafficPermitted="$cleartextPermitted">
            <trust-anchors>
                <certificates src="system" />
                <certificates src="user" overridePins="true" />
            </trust-anchors>
        </base-config>
    </network-security-config>
    """.trimIndent() + "\n"

internal fun ResourcePatchContext.trustUserCertificates() {
    val plan = document(ANDROID_MANIFEST).use(::resolveLocketNetworkSecurityPlan)

    // 🐉 network-security-4347f5
    when (plan) {
        is NetworkSecurityPlan.Existing -> {
            if (!get(plan.configPath).exists()) {
                throw PatchException("Referenced network security config not found: ${plan.configPath}")
            }
            document(plan.configPath).use { config ->
                config.addUserTrustAnchors(createIfMissing = true)
            }
        }
        is NetworkSecurityPlan.CreateDefault -> {
            val targetFile = get(NETWORK_SECURITY_CONFIG)
            targetFile.parentFile?.mkdirs()
            targetFile.writeText(buildDefaultNetworkSecurityConfig(plan.cleartextPermitted))
        }
    }
}
