/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh), and Morphe Patcher 2.0.1.
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants
import me.toidicakhia.patches.util.addPermission
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val FARM_ACTIVITY_CLASS = "me.toidicakhia.extension.shopee.ShopeeFarmActivity"
private const val FARM_RECEIVER_CLASS = "me.toidicakhia.extension.shopee.ShopeeFarmReceiver"
private const val FARM_RUNNER_RESOURCE = "/shopee/shopee-farm-runner.js"

private object ShopeeFarmResourceMarker

private fun Document.hasComponent(tagName: String, className: String): Boolean {
    val elements = getElementsByTagName(tagName)
    return (0 until elements.length).any { index ->
        (elements.item(index) as? Element)?.getAttribute("android:name") == className
    }
}

internal val shopeeFarmResourcesPatch = patch {
    compatibleWith(Constants.SHOPEE_COMPATIBILITY, Constants.SHOPEE_PH_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.addPermission("android.permission.POST_NOTIFICATIONS")
            manifest.addPermission("android.permission.RECEIVE_BOOT_COMPLETED")

            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            if (!manifest.hasComponent("activity", FARM_ACTIVITY_CLASS)) {
                val activity = manifest.createElement("activity").apply {
                    setAttribute("android:name", FARM_ACTIVITY_CLASS)
                    setAttribute("android:exported", "true")
                    setAttribute("android:label", "Shopee Farm")
                    setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
                }
                application.appendChild(activity)
            }

            if (!manifest.hasComponent("receiver", FARM_RECEIVER_CLASS)) {
                val receiver = manifest.createElement("receiver").apply {
                    setAttribute("android:name", FARM_RECEIVER_CLASS)
                    setAttribute("android:exported", "false")
                }
                val intentFilter = manifest.createElement("intent-filter")
                listOf(
                    "android.intent.action.BOOT_COMPLETED",
                    "android.intent.action.TIME_SET",
                    "android.intent.action.TIMEZONE_CHANGED",
                    "android.intent.action.MY_PACKAGE_REPLACED",
                ).forEach { actionName ->
                    val action = manifest.createElement("action")
                    action.setAttribute("android:name", actionName)
                    intentFilter.appendChild(action)
                }
                receiver.appendChild(intentFilter)
                application.appendChild(receiver)
            }
        }

        val runnerStream = ShopeeFarmResourceMarker::class.java.getResourceAsStream(FARM_RUNNER_RESOURCE)
            ?: throw PatchException("Missing bundled resource: $FARM_RUNNER_RESOURCE")
        val runnerFile = resourceFile("assets/shopee-farm/shopee-farm-runner.js", copy = false)
        runnerFile.parentFile?.mkdirs()
        runnerStream.use { input ->
            runnerFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        resourceFile("assets/shopee-farm/enabled", copy = false).apply {
            parentFile?.mkdirs()
            writeText("1")
        }
    }
}
