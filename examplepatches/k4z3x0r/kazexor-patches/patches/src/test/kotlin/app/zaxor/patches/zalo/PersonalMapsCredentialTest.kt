/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.w3c.dom.Element

class PersonalMapsCredentialTest {
    private val syntheticKey = "AIza" + "0".repeat(35)
    private val mapsKey = "com.google.android.geo.API_KEY"
    private val legacy = "com.google.android.maps.v2.API_KEY"

    private fun manifest(children: String): Element = DocumentBuilderFactory.newInstance()
        .apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.zing.zalo">
            <uses-permission android:name="android.permission.INTERNET"/>
            <application>$children</application>
        </manifest>""".byteInputStream()).documentElement

    @Test fun replacesOnlyApplicationCredential() {
        val root = manifest("""
            <meta-data android:name="$legacy" android:resource="@string/existing"/>
            <activity android:name=".Example"><meta-data android:name="$mapsKey" android:value="activity"/></activity>
        """)
        setPersonalMapsCredential(root, syntheticKey)
        val metadata = root.getElementsByTagName("meta-data")
        assertEquals(2, metadata.length)
        val app = metadata.item(0) as Element
        val activity = metadata.item(1) as Element
        assertEquals(mapsKey, app.getAttribute("android:name"))
        assertEquals(syntheticKey, app.getAttribute("android:value"))
        assertEquals("", app.getAttribute("android:resource"))
        assertEquals("activity", activity.getAttribute("android:value"))
        assertEquals("com.zing.zalo", root.getAttribute("package"))
        assertEquals(1, root.getElementsByTagName("uses-permission").length)
    }

    @Test fun addsOneEntryWhenApplicationCredentialWasMissing() {
        val root = manifest("")
        repeat(2) { setPersonalMapsCredential(root, syntheticKey) }
        val metadata = root.getElementsByTagName("meta-data")
        assertEquals(1, metadata.length)
        assertEquals(syntheticKey, (metadata.item(0) as Element).getAttribute("android:value"))
    }

    @Test fun rejectsAmbiguousAliasesAndInvalidInputWithoutMutatingManifest() {
        val root = manifest("""
            <meta-data android:name="$mapsKey" android:value="one"/>
            <meta-data android:name="$legacy" android:value="two"/>
        """)
        assertFailsWith<IllegalArgumentException> { setPersonalMapsCredential(root, "invalid") }
        assertFailsWith<IllegalStateException> { setPersonalMapsCredential(root, syntheticKey) }
        val metadata = root.getElementsByTagName("meta-data")
        assertEquals(2, metadata.length)
        assertEquals("one", (metadata.item(0) as Element).getAttribute("android:value"))
        assertEquals("two", (metadata.item(1) as Element).getAttribute("android:value"))
    }
}
