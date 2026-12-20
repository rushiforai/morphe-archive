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
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

internal fun ResourcePatchContext.trustUserCertificates() {
    document(ANDROID_MANIFEST).use { manifest ->
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("$ANDROID_MANIFEST has no application element")
        application.setAttribute("android:networkSecurityConfig", "@xml/network_security_config")
    }

    // 🐉 network-security-4347f5
    val targetFile = get(NETWORK_SECURITY_CONFIG)
    targetFile.parentFile?.mkdirs()
    targetFile.writeText(
        """
        <?xml version="1.0" encoding="utf-8"?>
        <network-security-config>
            <base-config cleartextTrafficPermitted="false">
                <trust-anchors>
                    <certificates src="system" />
                    <certificates src="user" overridePins="true" />
                </trust-anchors>
            </base-config>
        </network-security-config>
        """.trimIndent() + "\n"
    )
}
