// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.booking

import app.morphe.patcher.patch.PatchException
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.w3c.dom.Element

class BookingProfileTest {
    private fun sample(): Element {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val root = doc.createElement("manifest")
        doc.appendChild(root)
        root.setAttribute("package", "com.booking")
        fun node(tag: String, name: String) = doc.createElement(tag).also {
            root.appendChild(it)
            it.setAttribute("android:name", name)
        }
        repeat(4) { node("permission", "com.booking.permission.P$it") }
        repeat(9) { node("provider", ".Provider$it").setAttribute("android:authorities", "com.booking.p$it") }
        node("uses-permission", "com.booking.permission.P0")
        node("receiver", "com.booking.events.Receiver").setAttribute("android:permission", "com.booking.permission.P1")
        node("activity-alias", ".Alias").setAttribute("android:targetActivity", "Home")
        node("activity", ".Home").setAttribute("android:taskAffinity", "com.booking.search")
        node("uses-permission", "android.permission.INTERNET")
        return root
    }

    @Test fun profileIsolatesOnlyOwnedNames() {
        val root = sample()
        isolateProfile(root)
        fun value(tag: String, attr: String, index: Int = 0) =
            (root.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$attr")
        assertEquals("com.booking.x0r", root.getAttribute("package"))
        assertEquals("com.booking.x0r.p8", value("provider", "authorities", 8))
        assertEquals("com.booking.Provider8", value("provider", "name", 8))
        assertEquals("com.booking.x0r.permission.P0", value("uses-permission", "name"))
        assertEquals("android.permission.INTERNET", value("uses-permission", "name", 1))
        assertEquals("com.booking.x0r.permission.P1", value("receiver", "permission"))
        assertEquals("com.booking.Home", value("activity-alias", "targetActivity"))
        assertEquals("com.booking.x0r.search", value("activity", "taskAffinity"))
        assertFailsWith<PatchException> { isolateProfile(root) }
    }

    @Test fun unexpectedProviderStopsBeforeMutation() {
        val root = sample()
        (root.getElementsByTagName("provider").item(0) as Element).setAttribute("android:authorities", "foreign.provider")
        assertFailsWith<PatchException> { isolateProfile(root) }
        assertEquals("com.booking", root.getAttribute("package"))
    }
}
